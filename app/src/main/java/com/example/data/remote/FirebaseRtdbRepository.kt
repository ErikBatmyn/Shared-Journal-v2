package com.example.data.remote

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.Settings
import android.util.Base64
import com.example.data.local.GratitudeMomentEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.SavedBookEntity
import com.example.data.local.SharedReflectionEntity
import com.example.data.model.LibraryBook
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

enum class RtdbConnectionStatus {
    CONNECTING,
    LIVE,
    ERROR
}

data class RtdbSharedMessage(
    val id: String,
    val senderName: String,
    val text: String,
    val time: String,
    val createdAt: Long,
    val userId: String
)

data class RtdbPresenceUser(
    val userId: String,
    val name: String,
    val lastSeen: Long,
    val online: Boolean
)

data class RtdbLessonOverride(
    val title: String,
    val text: String,
    val thoughtQuestion: String,
    val journalPrompt: String
)

/**
 * Firebase Realtime Database repository backed 100% by the REST API (no localStorage / Room / SharedPreferences).
 * Manages:
 *  1. users/{userId}               -> name, createdAt
 *  2. journal/{userId}/{key}       -> private per user: title, prompt, text, mood, date, createdAt, updatedAt
 *  3. reflections/{userId}/{key}   -> text, date, feelingLabel, feelingEmoji, timestamp, imageBase64
 *  4. shared_room/{key}            -> senderName, text, time, createdAt, userId
 *  5. presence/{userId}            -> name, lastSeen, online
 *  + saved_books, saved_ideas, reported, settings/sound, admin overrides
 */
class FirebaseRtdbRepository(
    private val context: Context,
    private val client: FirebaseRtdbClient = FirebaseRtdbClient()
) {
    val userId: String = resolveDeviceUserId(context)

    // In-memory maps translating Firebase string keys to stable UI Long IDs
    private val journalKeyById = ConcurrentHashMap<Long, String>()
    private val reflectionKeyById = ConcurrentHashMap<Long, String>()
    private val ideaKeyById = ConcurrentHashMap<Long, String>()

    private val _userName = MutableStateFlow(DEFAULT_DISPLAY_NAME)
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _soundEnabled = MutableStateFlow(true)
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _gratitudeMoments = MutableStateFlow<List<GratitudeMomentEntity>>(emptyList())
    val gratitudeMoments: StateFlow<List<GratitudeMomentEntity>> = _gratitudeMoments.asStateFlow()

    private val _savedBooks = MutableStateFlow<List<SavedBookEntity>>(emptyList())
    val savedBooks: StateFlow<List<SavedBookEntity>> = _savedBooks.asStateFlow()

    private val _journalEntries = MutableStateFlow<List<JournalEntryEntity>>(emptyList())
    val journalEntries: StateFlow<List<JournalEntryEntity>> = _journalEntries.asStateFlow()

    private val _sharedReflections = MutableStateFlow<List<SharedReflectionEntity>>(emptyList())
    val sharedReflections: StateFlow<List<SharedReflectionEntity>> = _sharedReflections.asStateFlow()

    private val _reportedPostIds = MutableStateFlow<Set<String>>(emptySet())
    val reportedPostIds: StateFlow<Set<String>> = _reportedPostIds.asStateFlow()

    private val _sharedRoomMessages = MutableStateFlow<List<RtdbSharedMessage>>(emptyList())
    val sharedRoomMessages: StateFlow<List<RtdbSharedMessage>> = _sharedRoomMessages.asStateFlow()

    private val _onlineUsers = MutableStateFlow<List<RtdbPresenceUser>>(emptyList())
    val onlineUsers: StateFlow<List<RtdbPresenceUser>> = _onlineUsers.asStateFlow()

    private val _sharedRoomStatus = MutableStateFlow(RtdbConnectionStatus.CONNECTING)
    val sharedRoomStatus: StateFlow<RtdbConnectionStatus> = _sharedRoomStatus.asStateFlow()

    private val _lessonOverride = MutableStateFlow<RtdbLessonOverride?>(null)
    val lessonOverride: StateFlow<RtdbLessonOverride?> = _lessonOverride.asStateFlow()

    private val _communityPrinciples = MutableStateFlow<String?>(null)
    val communityPrinciples: StateFlow<String?> = _communityPrinciples.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    /**
     * Initial full load from Firebase Realtime Database on app startup.
     */
    suspend fun loadAllFromDatabase(): Boolean {
        var anySuccess = false

        // 1. User profile (ensure created if missing)
        val userRes = client.getJsonObject("users/$userId")
        if (userRes.isSuccess) {
            anySuccess = true
            val obj = userRes.getOrNull()
            if (obj == null) {
                val now = System.currentTimeMillis()
                client.putJson(
                    "users/$userId",
                    JSONObject().apply {
                        put("name", DEFAULT_DISPLAY_NAME)
                        put("createdAt", now)
                    }
                )
                _userName.value = DEFAULT_DISPLAY_NAME
            } else {
                val name = obj.optString("name", DEFAULT_DISPLAY_NAME).ifBlank { DEFAULT_DISPLAY_NAME }
                _userName.value = name
            }
        }

        // Settings: sound on/off
        client.getBoolean("settings/$userId/sound").onSuccess { enabled ->
            if (enabled != null) {
                _soundEnabled.value = enabled
            } else {
                client.put("settings/$userId/sound", "true")
            }
        }

        // 2. Private journal entries
        refreshJournal()

        // 3. Reflections / gratitude moments
        refreshReflections()

        // Saved books
        refreshSavedBooks()

        // Saved ideas
        refreshSavedIdeas()

        // Reported post IDs
        refreshReported()

        // Admin public overrides
        refreshAdminOverrides()

        // 4. Shared room messages & 5. Presence
        val roomOk = refreshSharedRoomAndPresence()
        return anySuccess || roomOk
    }

    suspend fun updateUserName(rawName: String): Result<String> {
        val clean = rawName.trim().take(36).ifEmpty { DEFAULT_DISPLAY_NAME }
        _userName.value = clean
        val patchObj = JSONObject().apply {
            put("name", clean)
        }
        val res = client.patch("users/$userId", patchObj)
        // Update presence display name immediately too
        updatePresence(online = true)
        return res.map { clean }
    }

    suspend fun setSoundEnabled(enabled: Boolean): Result<Unit> {
        _soundEnabled.value = enabled
        return client.put("settings/$userId/sound", if (enabled) "true" else "false")
    }

    // ---------------- JOURNAL (Private per user) ----------------

    suspend fun refreshJournal() {
        client.getJsonObject("journal/$userId").onSuccess { root ->
            journalKeyById.clear()
            val list = mutableListOf<JournalEntryEntity>()
            if (root != null) {
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val obj = root.optJSONObject(key) ?: continue
                    val id = keyToLongId(key, journalKeyById)
                    val createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    val updatedAt = obj.optLong("updatedAt", createdAt)
                    list.add(
                        JournalEntryEntity(
                            id = id,
                            title = obj.optString("title", "Quiet Note"),
                            prompt = obj.optString("prompt", ""),
                            body = obj.optString("text", obj.optString("body", "")),
                            feelingLabel = obj.optString("mood", obj.optString("feelingLabel", "Grateful")),
                            createdAt = createdAt,
                            updatedAt = updatedAt
                        )
                    )
                }
            }
            _journalEntries.value = list.sortedByDescending { it.updatedAt }
        }
    }

    suspend fun saveJournalEntry(
        existingId: Long? = null,
        title: String,
        prompt: String,
        body: String,
        feelingLabel: String,
        existingCreatedAt: Long? = null
    ): Result<Unit> {
        val now = System.currentTimeMillis()
        val dateStr = formatDate(now)
        val cleanTitle = title.trim().ifEmpty { "Quiet Note" }
        val cleanBody = body.trim()
        val payload = JSONObject().apply {
            put("title", cleanTitle)
            put("prompt", prompt)
            put("text", cleanBody)
            put("mood", feelingLabel)
            put("date", dateStr)
            put("createdAt", existingCreatedAt ?: now)
            put("updatedAt", now)
        }

        val existingKey = existingId?.let { journalKeyById[it] }
        return if (existingKey != null) {
            val res = client.putJson("journal/$userId/$existingKey", payload)
            if (res.isSuccess) {
                val updated = _journalEntries.value.map {
                    if (it.id == existingId) {
                        it.copy(
                            title = cleanTitle,
                            prompt = prompt,
                            body = cleanBody,
                            feelingLabel = feelingLabel,
                            updatedAt = now
                        )
                    } else it
                }.sortedByDescending { it.updatedAt }
                _journalEntries.value = updated
            }
            res
        } else {
            val pushRes = client.push("journal/$userId", payload)
            pushRes.onSuccess { key ->
                val id = keyToLongId(key, journalKeyById)
                val newEntry = JournalEntryEntity(
                    id = id,
                    title = cleanTitle,
                    prompt = prompt,
                    body = cleanBody,
                    feelingLabel = feelingLabel,
                    createdAt = now,
                    updatedAt = now
                )
                _journalEntries.value = (listOf(newEntry) + _journalEntries.value)
                    .sortedByDescending { it.updatedAt }
            }
            pushRes.map { }
        }
    }

    suspend fun deleteJournalEntry(id: Long): Result<Unit> {
        val key = journalKeyById[id] ?: return Result.failure(IllegalStateException("Entry key not found"))
        val res = client.delete("journal/$userId/$key")
        if (res.isSuccess) {
            journalKeyById.remove(id)
            _journalEntries.value = _journalEntries.value.filterNot { it.id == id }
        }
        return res
    }

    // ---------------- REFLECTIONS / GRATITUDE ----------------

    suspend fun refreshReflections() {
        client.getJsonObject("reflections/$userId").onSuccess { root ->
            reflectionKeyById.clear()
            val list = mutableListOf<GratitudeMomentEntity>()
            if (root != null) {
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val obj = root.optJSONObject(key) ?: continue
                    val id = keyToLongId(key, reflectionKeyById)
                    val timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    val dateStr = obj.optString("date", formatDate(timestamp))
                    val base64 = obj.optString("imageBase64", "").ifBlank { null }
                    val cachePath = if (base64 != null) {
                        writeTempPreviewFromBase64(key, base64)
                    } else null
                    list.add(
                        GratitudeMomentEntity(
                            id = id,
                            dateFormatted = dateStr,
                            timestamp = timestamp,
                            feelingLabel = obj.optString("feelingLabel", "Grateful"),
                            feelingEmoji = obj.optString("feelingEmoji", "🙏"),
                            text = obj.optString("text", ""),
                            imagePath = cachePath
                        )
                    )
                }
            }
            _gratitudeMoments.value = list.sortedByDescending { it.timestamp }
        }
    }

    suspend fun saveReflection(
        feelingLabel: String,
        feelingEmoji: String,
        text: String,
        sourcePhotoUri: Uri?
    ): Result<GratitudeMomentEntity> {
        val now = System.currentTimeMillis()
        val formattedDate = formatDate(now)
        val encodedImage = sourcePhotoUri?.let { encodeCompressedThumbnailBase64(it) }
        val payload = JSONObject().apply {
            put("text", text.trim())
            put("date", formattedDate)
            put("timestamp", now)
            put("feelingLabel", feelingLabel)
            put("feelingEmoji", feelingEmoji)
            if (encodedImage != null) {
                put("imageBase64", encodedImage)
            }
        }

        val pushRes = client.push("reflections/$userId", payload)
        return pushRes.map { key ->
            val id = keyToLongId(key, reflectionKeyById)
            val cachePath = encodedImage?.let { writeTempPreviewFromBase64(key, it) }
            val entity = GratitudeMomentEntity(
                id = id,
                dateFormatted = formattedDate,
                timestamp = now,
                feelingLabel = feelingLabel,
                feelingEmoji = feelingEmoji,
                text = text.trim(),
                imagePath = cachePath
            )
            _gratitudeMoments.value = (listOf(entity) + _gratitudeMoments.value)
                .sortedByDescending { it.timestamp }
            entity
        }
    }

    suspend fun deleteReflection(moment: GratitudeMomentEntity): Result<Unit> {
        val key = reflectionKeyById[moment.id] ?: return Result.failure(IllegalStateException("Reflection key not found"))
        val res = client.delete("reflections/$userId/$key")
        if (res.isSuccess) {
            reflectionKeyById.remove(moment.id)
            _gratitudeMoments.value = _gratitudeMoments.value.filterNot { it.id == moment.id }
            moment.imagePath?.let { path ->
                withContext(Dispatchers.IO) {
                    runCatching { File(path).takeIf { it.exists() }?.delete() }
                }
            }
        }
        return res
    }

    // ---------------- SAVED BOOKS ----------------

    suspend fun refreshSavedBooks() {
        client.getJsonObject("saved_books/$userId").onSuccess { root ->
            val list = mutableListOf<SavedBookEntity>()
            if (root != null) {
                val keys = root.keys()
                while (keys.hasNext()) {
                    val bookId = keys.next()
                    val obj = root.optJSONObject(bookId) ?: continue
                    list.add(
                        SavedBookEntity(
                            bookId = bookId,
                            title = obj.optString("title", ""),
                            author = obj.optString("author", ""),
                            topic = obj.optString("topic", ""),
                            type = obj.optString("type", ""),
                            url = obj.optString("url", ""),
                            description = obj.optString("description", ""),
                            savedAt = obj.optLong("savedAt", System.currentTimeMillis())
                        )
                    )
                }
            }
            _savedBooks.value = list.sortedByDescending { it.savedAt }
        }
    }

    suspend fun toggleSavedBook(book: LibraryBook, currentlySaved: Boolean): Result<Unit> {
        return if (currentlySaved) {
            removeSavedBook(book.id)
        } else {
            val now = System.currentTimeMillis()
            val payload = JSONObject().apply {
                put("bookId", book.id)
                put("title", book.title)
                put("author", book.author)
                put("topic", book.topic)
                put("type", book.type)
                put("url", book.url)
                put("description", book.description)
                put("savedAt", now)
            }
            val res = client.putJson("saved_books/$userId/${book.id}", payload)
            if (res.isSuccess) {
                val saved = SavedBookEntity(
                    bookId = book.id,
                    title = book.title,
                    author = book.author,
                    topic = book.topic,
                    type = book.type,
                    url = book.url,
                    description = book.description,
                    savedAt = now
                )
                _savedBooks.value = (listOf(saved) + _savedBooks.value.filterNot { it.bookId == book.id })
                    .sortedByDescending { it.savedAt }
            }
            res
        }
    }

    suspend fun removeSavedBook(bookId: String): Result<Unit> {
        val res = client.delete("saved_books/$userId/$bookId")
        if (res.isSuccess) {
            _savedBooks.value = _savedBooks.value.filterNot { it.bookId == bookId }
        }
        return res
    }

    // ---------------- SAVED IDEAS ----------------

    suspend fun refreshSavedIdeas() {
        client.getJsonObject("saved_ideas/$userId").onSuccess { root ->
            ideaKeyById.clear()
            val list = mutableListOf<SharedReflectionEntity>()
            if (root != null) {
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val obj = root.optJSONObject(key) ?: continue
                    val id = keyToLongId(key, ideaKeyById)
                    list.add(
                        SharedReflectionEntity(
                            id = id,
                            theme = obj.optString("theme", "Shared Room"),
                            reflectionText = obj.optString("reflectionText", ""),
                            authorNote = obj.optString("authorNote", "Anonymous Thinker"),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            isUserAuthored = obj.optBoolean("isUserAuthored", true)
                        )
                    )
                }
            }
            _sharedReflections.value = list.sortedByDescending { it.createdAt }
        }
    }

    suspend fun saveIdea(theme: String, text: String, authorNote: String): Result<Unit> {
        val now = System.currentTimeMillis()
        val payload = JSONObject().apply {
            put("theme", theme)
            put("reflectionText", text.trim())
            put("authorNote", authorNote.trim().ifEmpty { "Anonymous Thinker • Saved Idea" })
            put("createdAt", now)
            put("isUserAuthored", true)
        }
        val pushRes = client.push("saved_ideas/$userId", payload)
        pushRes.onSuccess { key ->
            val id = keyToLongId(key, ideaKeyById)
            val entity = SharedReflectionEntity(
                id = id,
                theme = theme,
                reflectionText = text.trim(),
                authorNote = authorNote.trim().ifEmpty { "Anonymous Thinker • Saved Idea" },
                createdAt = now,
                isUserAuthored = true
            )
            _sharedReflections.value = (listOf(entity) + _sharedReflections.value)
                .sortedByDescending { it.createdAt }
        }
        return pushRes.map { }
    }

    suspend fun deleteSavedIdea(id: Long): Result<Unit> {
        val key = ideaKeyById[id] ?: return Result.failure(IllegalStateException("Idea key not found"))
        val res = client.delete("saved_ideas/$userId/$key")
        if (res.isSuccess) {
            ideaKeyById.remove(id)
            _sharedReflections.value = _sharedReflections.value.filterNot { it.id == id }
        }
        return res
    }

    // ---------------- REPORTED POSTS ----------------

    suspend fun refreshReported() {
        client.getJsonObject("reported/$userId").onSuccess { root ->
            val set = mutableSetOf<String>()
            if (root != null) {
                val keys = root.keys()
                while (keys.hasNext()) {
                    set.add(keys.next())
                }
            }
            _reportedPostIds.value = set
        }
    }

    suspend fun markPostReported(postId: String): Result<Unit> {
        val now = System.currentTimeMillis()
        val res = client.putJson(
            "reported/$userId/$postId",
            JSONObject().apply { put("reportedAt", now) }
        )
        // Also log report for owner review
        client.putJson(
            "reports/$postId/$userId",
            JSONObject().apply {
                put("postId", postId)
                put("reporterId", userId)
                put("reportedAt", now)
            }
        )
        if (res.isSuccess) {
            _reportedPostIds.value = _reportedPostIds.value + postId
        }
        return res
    }

    suspend fun unhidePost(postId: String): Result<Unit> {
        val res = client.delete("reported/$userId/$postId")
        if (res.isSuccess) {
            _reportedPostIds.value = _reportedPostIds.value - postId
        }
        return res
    }

    // ---------------- SHARED ROOM MESSAGES + PRESENCE (POLLED EVERY 3s) ----------------

    suspend fun refreshSharedRoomAndPresence(): Boolean {
        val msgRes = client.getJsonObject("shared_room")
        val presenceRes = client.getJsonObject("presence")

        if (msgRes.isSuccess) {
            val root = msgRes.getOrNull()
            val msgs = mutableListOf<RtdbSharedMessage>()
            if (root != null) {
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val obj = root.optJSONObject(key) ?: continue
                    val createdAt = obj.optLong("createdAt", 0L)
                    val timeLabel = obj.optString(
                        "time",
                        obj.optString("date", formatTime(if (createdAt > 0) createdAt else System.currentTimeMillis()))
                    )
                    msgs.add(
                        RtdbSharedMessage(
                            id = key,
                            senderName = obj.optString("senderName", obj.optString("authorLabel", DEFAULT_DISPLAY_NAME))
                                .ifBlank { DEFAULT_DISPLAY_NAME },
                            text = obj.optString("text", ""),
                            time = timeLabel,
                            createdAt = createdAt,
                            userId = obj.optString("userId", "")
                        )
                    )
                }
            }
            _sharedRoomMessages.value = msgs.sortedByDescending { it.createdAt }.take(100)
            _sharedRoomStatus.value = RtdbConnectionStatus.LIVE
            _lastError.value = null
        } else {
            _sharedRoomStatus.value = RtdbConnectionStatus.ERROR
            _lastError.value = msgRes.exceptionOrNull()?.message
        }

        if (presenceRes.isSuccess) {
            val now = System.currentTimeMillis()
            val root = presenceRes.getOrNull()
            val online = mutableListOf<RtdbPresenceUser>()
            if (root != null) {
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val obj = root.optJSONObject(key) ?: continue
                    val isOnline = obj.optBoolean("online", false)
                    val lastSeen = obj.optLong("lastSeen", 0L)
                    if (isOnline && (now - lastSeen) < PRESENCE_TTL_MS) {
                        online.add(
                            RtdbPresenceUser(
                                userId = key,
                                name = obj.optString("name", DEFAULT_DISPLAY_NAME).ifBlank { DEFAULT_DISPLAY_NAME },
                                lastSeen = lastSeen,
                                online = true
                            )
                        )
                    }
                }
            }
            _onlineUsers.value = online.sortedByDescending { it.lastSeen }
        }

        return msgRes.isSuccess
    }

    suspend fun postSharedRoomMessage(rawText: String): Result<Unit> {
        val text = rawText.trim()
        val now = System.currentTimeMillis()
        val timeStr = formatTime(now)
        val sender = _userName.value.ifBlank { DEFAULT_DISPLAY_NAME }
        val payload = JSONObject().apply {
            put("senderName", sender)
            put("text", text)
            put("time", timeStr)
            put("date", timeStr)
            put("createdAt", now)
            put("userId", userId)
        }
        val pushRes = client.push("shared_room", payload)
        pushRes.onSuccess { key ->
            val msg = RtdbSharedMessage(
                id = key,
                senderName = sender,
                text = text,
                time = timeStr,
                createdAt = now,
                userId = userId
            )
            _sharedRoomMessages.value = (listOf(msg) + _sharedRoomMessages.value)
                .sortedByDescending { it.createdAt }
            _sharedRoomStatus.value = RtdbConnectionStatus.LIVE
        }
        return pushRes.map { }
    }

    suspend fun deleteSharedRoomMessage(postId: String): Result<Unit> {
        val res = client.delete("shared_room/$postId")
        if (res.isSuccess) {
            _sharedRoomMessages.value = _sharedRoomMessages.value.filterNot { it.id == postId }
        }
        return res
    }

    suspend fun updatePresence(online: Boolean): Result<Unit> {
        val now = System.currentTimeMillis()
        val payload = JSONObject().apply {
            put("name", _userName.value.ifBlank { DEFAULT_DISPLAY_NAME })
            put("lastSeen", now)
            put("online", online)
        }
        return client.putJson("presence/$userId", payload)
    }

    // ---------------- ADMIN OVERRIDES ----------------

    suspend fun refreshAdminOverrides() {
        client.getJsonObject("admin/today_override").onSuccess { obj ->
            if (obj != null) {
                _lessonOverride.value = RtdbLessonOverride(
                    title = obj.optString("title", ""),
                    text = obj.optString("text", ""),
                    thoughtQuestion = obj.optString("thoughtQuestion", ""),
                    journalPrompt = obj.optString("journalPrompt", "")
                )
            }
        }
        client.getString("admin/community_principles").onSuccess { txt ->
            if (!txt.isNullOrBlank()) {
                _communityPrinciples.value = txt
            }
        }
    }

    suspend fun saveTodayOverride(
        title: String,
        text: String,
        thoughtQuestion: String,
        journalPrompt: String
    ): Result<Unit> {
        return client.putJson(
            "admin/today_override",
            JSONObject().apply {
                put("title", title.trim())
                put("text", text.trim())
                put("thoughtQuestion", thoughtQuestion.trim())
                put("journalPrompt", journalPrompt.trim())
                put("updatedAt", System.currentTimeMillis())
            }
        )
    }

    suspend fun saveCommunityPrinciples(principles: String): Result<Unit> {
        return client.put("admin/community_principles", JSONObject.quote(principles.trim()))
    }

    suspend fun deleteAllUserData(): Result<Unit> {
        val r1 = client.delete("journal/$userId")
        val r2 = client.delete("reflections/$userId")
        val r3 = client.delete("saved_books/$userId")
        val r4 = client.delete("saved_ideas/$userId")
        val r5 = client.delete("reported/$userId")

        journalKeyById.clear()
        reflectionKeyById.clear()
        ideaKeyById.clear()

        _journalEntries.value = emptyList()
        _gratitudeMoments.value = emptyList()
        _savedBooks.value = emptyList()
        _sharedReflections.value = emptyList()
        _reportedPostIds.value = emptySet()

        withContext(Dispatchers.IO) {
            runCatching {
                val cacheDir = File(context.cacheDir, "rtdb_thumbs")
                if (cacheDir.exists()) cacheDir.listFiles()?.forEach { it.delete() }
            }
        }

        return if (r1.isSuccess && r2.isSuccess && r3.isSuccess && r4.isSuccess && r5.isSuccess) {
            Result.success(Unit)
        } else {
            Result.failure(IllegalStateException("Some records could not be deleted from Firebase."))
        }
    }

    suspend fun fetchReportsForBackup(): List<Map<String, String>> {
        val list = mutableListOf<Map<String, String>>()
        client.getJsonObject("reports").onSuccess { root ->
            if (root != null) {
                val postIds = root.keys()
                while (postIds.hasNext()) {
                    val postId = postIds.next()
                    val byReporter = root.optJSONObject(postId) ?: continue
                    val reporters = byReporter.keys()
                    while (reporters.hasNext()) {
                        val repKey = reporters.next()
                        val obj = byReporter.optJSONObject(repKey) ?: continue
                        list.add(
                            mapOf(
                                "postId" to obj.optString("postId", postId),
                                "reporterId" to obj.optString("reporterId", repKey),
                                "reportedAt" to obj.optLong("reportedAt", 0L).toString()
                            )
                        )
                    }
                }
            }
        }
        return list
    }

    // ---------------- HELPERS ----------------

    private fun keyToLongId(key: String, map: ConcurrentHashMap<Long, String>): Long {
        val base = (key.hashCode().toLong() and 0x7FFFFFFFL).coerceAtLeast(1L)
        var candidate = base
        while (true) {
            val existing = map.putIfAbsent(candidate, key)
            if (existing == null || existing == key) return candidate
            candidate += 1L
        }
    }

    private fun formatDate(millis: Long): String =
        SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault()).format(Date(millis))

    private fun formatTime(millis: Long): String =
        SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(millis))

    /**
     * Encodes a small compressed JPEG thumbnail so gratitude images sync to RTDB without bloating payloads.
     */
    private suspend fun encodeCompressedThumbnailBase64(uri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@withContext null
                val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    ?: return@withContext null
                val maxDim = 540
                val scale = minOf(1f, maxDim.toFloat() / maxOf(original.width, original.height))
                val scaled = if (scale < 1f) {
                    Bitmap.createScaledBitmap(
                        original,
                        (original.width * scale).toInt().coerceAtLeast(1),
                        (original.height * scale).toInt().coerceAtLeast(1),
                        true
                    )
                } else original
                val baos = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, 62, baos)
                Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            }.getOrNull()
        }

    /**
     * Writes an ephemeral preview file to cacheDir strictly so Coil can render RTDB base64 thumbnails.
     */
    private suspend fun writeTempPreviewFromBase64(key: String, base64: String): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.cacheDir, "rtdb_thumbs").apply { if (!exists()) mkdirs() }
                val safeName = key.replace(Regex("[^A-Za-z0-9_-]"), "_")
                val file = File(dir, "$safeName.jpg")
                if (!file.exists()) {
                    val decoded = Base64.decode(base64, Base64.NO_WRAP)
                    file.writeBytes(decoded)
                }
                file.absolutePath
            }.getOrNull()
        }

    companion object {
        const val DEFAULT_DISPLAY_NAME = "Anonymous Thinker"
        private const val PRESENCE_TTL_MS = 35_000L

        @SuppressLint("HardwareIds")
        fun resolveDeviceUserId(context: Context): String {
            val raw = runCatching {
                Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
            }.getOrNull().orEmpty().replace(Regex("[^A-Za-z0-9]"), "")
            val suffix = if (raw.length >= 6) raw else UUID.randomUUID().toString().replace("-", "").take(12)
            return "user_$suffix"
        }
    }
}
