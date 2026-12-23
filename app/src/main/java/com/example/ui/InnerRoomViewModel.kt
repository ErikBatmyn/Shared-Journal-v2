package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AppConfig
import com.example.data.local.GratitudeMomentEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.SavedBookEntity
import com.example.data.local.SharedReflectionEntity
import com.example.data.model.DailyContent
import com.example.data.model.DailyLesson
import com.example.data.model.FeelingOption
import com.example.data.model.LibraryBook
import com.example.data.model.LibraryCatalog
import com.example.data.remote.FirebaseRtdbRepository
import com.example.data.remote.RtdbConnectionStatus
import com.example.data.remote.RtdbPresenceUser
import com.example.data.remote.RtdbSharedMessage
import com.example.data.remote.SharedRoomModeration
import com.example.util.RoomAudioEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.Date

enum class InnerRoomTab(val route: String, val label: String) {
    TODAY("today", "Today"),
    EXPLORE("explore", "Explore"),
    JOURNAL("journal", "Journal"),
    SHARED("shared_room", "Shared Room"),
    MY_ROOM("my_room", "My Room")
}

class InnerRoomViewModel(application: Application) : AndroidViewModel(application) {
    val rtdb = FirebaseRtdbRepository(application.applicationContext)
    private val audioEngine = RoomAudioEngine(application.applicationContext)

    val currentUserId: String get() = rtdb.userId

    private val _currentTab = MutableStateFlow(InnerRoomTab.TODAY)
    val currentTab: StateFlow<InnerRoomTab> = _currentTab.asStateFlow()

    // Sound state backed by Firebase RTDB settings/{userId}/sound
    val soundEnabled: StateFlow<Boolean> = rtdb.soundEnabled

    // User display name backed by Firebase RTDB users/{userId}/name
    val userName: StateFlow<String> = rtdb.userName

    // Today — Gratitude / Reflection draft state
    private val _selectedFeeling = MutableStateFlow(DailyContent.feelingOptions[1])
    val selectedFeeling: StateFlow<FeelingOption> = _selectedFeeling.asStateFlow()

    private val _gratitudeDraftText = MutableStateFlow("")
    val gratitudeDraftText: StateFlow<String> = _gratitudeDraftText.asStateFlow()

    private val _draftPhotoUri = MutableStateFlow<Uri?>(null)
    val draftPhotoUri: StateFlow<Uri?> = _draftPhotoUri.asStateFlow()

    // Explore filters
    private val _selectedTopic = MutableStateFlow("All Topics")
    val selectedTopic: StateFlow<String> = _selectedTopic.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Journal prompt prefill handoff
    private val _prefilledJournalPrompt = MutableStateFlow<String?>(null)
    val prefilledJournalPrompt: StateFlow<String?> = _prefilledJournalPrompt.asStateFlow()

    // Posting state for Shared Room
    private val _isPostingShared = MutableStateFlow(false)
    val isPostingShared: StateFlow<Boolean> = _isPostingShared.asStateFlow()

    // Loading state for initial Firebase load
    private val _isInitialLoading = MutableStateFlow(true)
    val isInitialLoading: StateFlow<Boolean> = _isInitialLoading.asStateFlow()

    // Transient messages
    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    // Firebase Realtime Database streams
    val gratitudeMoments: StateFlow<List<GratitudeMomentEntity>> = rtdb.gratitudeMoments
    val savedBooks: StateFlow<List<SavedBookEntity>> = rtdb.savedBooks
    val savedBookIds: StateFlow<Set<String>> = savedBooks
        .map { list -> list.map { it.bookId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())
    val journalEntries: StateFlow<List<JournalEntryEntity>> = rtdb.journalEntries
    val sharedReflections: StateFlow<List<SharedReflectionEntity>> = rtdb.sharedReflections
    val reportedPostIds: StateFlow<Set<String>> = rtdb.reportedPostIds

    // Live Shared Room (REST API polled every 3 seconds)
    val sharedRoomMessages: StateFlow<List<RtdbSharedMessage>> = rtdb.sharedRoomMessages
    val onlineUsers: StateFlow<List<RtdbPresenceUser>> = rtdb.onlineUsers
    val sharedRoomStatus: StateFlow<RtdbConnectionStatus> = rtdb.sharedRoomStatus
    val sharedRoomError: StateFlow<String?> = rtdb.lastError

    val filteredBooks: StateFlow<List<LibraryBook>> = combine(
        _selectedTopic,
        _searchQuery
    ) { topic, query ->
        val normalized = query.trim().lowercase()
        LibraryCatalog.books.filter { book ->
            val matchesTopic = topic == "All Topics" || book.topic.equals(topic, ignoreCase = true)
            val matchesQuery = normalized.isEmpty() ||
                book.title.lowercase().contains(normalized) ||
                book.author.lowercase().contains(normalized) ||
                book.topic.lowercase().contains(normalized) ||
                book.description.lowercase().contains(normalized)
            matchesTopic && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LibraryCatalog.books)

    // 30-day rotating daily lesson with optional Firebase override
    private val _activeLesson = MutableStateFlow(DailyContent.lessonForToday())
    val activeLesson: StateFlow<DailyLesson> = _activeLesson.asStateFlow()

    private val _communityPrinciples = MutableStateFlow(DailyContent.DEFAULT_COMMUNITY_PRINCIPLES)
    val communityPrinciples: StateFlow<String> = _communityPrinciples.asStateFlow()

    private val _adminUnlocked = MutableStateFlow(false)
    val adminUnlocked: StateFlow<Boolean> = _adminUnlocked.asStateFlow()

    private var pollingJob: Job? = null
    private var heartbeatJob: Job? = null

    init {
        // Mirror RTDB sound setting into AudioEngine
        viewModelScope.launch {
            rtdb.soundEnabled.collect { enabled ->
                audioEngine.setSoundEnabled(enabled)
            }
        }

        // Mirror RTDB admin overrides into live UI
        viewModelScope.launch {
            rtdb.lessonOverride.collect { override ->
                if (override != null) {
                    val base = _activeLesson.value
                    _activeLesson.value = base.copy(
                        title = override.title.ifBlank { base.title },
                        text = override.text.ifBlank { base.text },
                        thoughtQuestion = override.thoughtQuestion.ifBlank { base.thoughtQuestion },
                        journalPrompt = override.journalPrompt.ifBlank { base.journalPrompt }
                    )
                }
            }
        }

        viewModelScope.launch {
            rtdb.communityPrinciples.collect { principles ->
                if (!principles.isNullOrBlank()) {
                    _communityPrinciples.value = principles
                }
            }
        }

        // Initial fetch from Firebase Realtime Database on app load
        viewModelScope.launch {
            val ok = rtdb.loadAllFromDatabase()
            _isInitialLoading.value = false
            rtdb.updatePresence(online = true)
            if (!ok) {
                emitMessage("Could not reach Firebase right now. Retrying…")
            }
            startSharedRoomPolling()
            startPresenceHeartbeat()
        }
    }

    private fun startSharedRoomPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (isActive) {
                delay(SHARED_ROOM_POLL_INTERVAL_MS)
                rtdb.refreshSharedRoomAndPresence()
            }
        }
    }

    private fun startPresenceHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = viewModelScope.launch {
            while (isActive) {
                delay(PRESENCE_HEARTBEAT_INTERVAL_MS)
                rtdb.updatePresence(online = true)
            }
        }
    }

    fun setAppForeground(inForeground: Boolean) {
        viewModelScope.launch {
            rtdb.updatePresence(online = inForeground)
            if (inForeground) {
                rtdb.refreshSharedRoomAndPresence()
            }
        }
    }

    fun selectTab(tab: InnerRoomTab) {
        _currentTab.value = tab
        if (tab == InnerRoomTab.SHARED) {
            viewModelScope.launch {
                rtdb.updatePresence(online = true)
                rtdb.refreshSharedRoomAndPresence()
            }
        }
    }

    fun openJournalWithPrompt(prompt: String, switchTab: Boolean = true) {
        _prefilledJournalPrompt.value = prompt
        if (switchTab) {
            _currentTab.value = InnerRoomTab.JOURNAL
        }
    }

    fun clearPrefilledPrompt() {
        _prefilledJournalPrompt.value = null
    }

    fun selectFeeling(feeling: FeelingOption) {
        _selectedFeeling.value = feeling
    }

    fun updateGratitudeText(text: String) {
        _gratitudeDraftText.value = text
    }

    fun setDraftPhotoUri(uri: Uri?) {
        _draftPhotoUri.value = uri
    }

    fun updateUserName(rawName: String) {
        viewModelScope.launch {
            val res = rtdb.updateUserName(rawName)
            emitMessage(
                if (res.isSuccess) "Display name saved to Firebase."
                else "Unable to save display name right now."
            )
        }
    }

    fun saveTodayMoment() {
        val text = _gratitudeDraftText.value.trim()
        val photo = _draftPhotoUri.value
        val feeling = _selectedFeeling.value
        if (text.isEmpty() && photo == null) {
            emitMessage("Write a few words of gratitude or choose a quiet picture first.")
            return
        }
        viewModelScope.launch {
            val res = rtdb.saveReflection(
                feelingLabel = feeling.label,
                feelingEmoji = feeling.emoji,
                text = text,
                sourcePhotoUri = photo
            )
            if (res.isSuccess) {
                _gratitudeDraftText.value = ""
                _draftPhotoUri.value = null
                emitMessage("Reflection saved to Firebase.")
            } else {
                emitMessage("Failed to save reflection. Check connection.")
            }
        }
    }

    fun deleteGratitudeMoment(moment: GratitudeMomentEntity) {
        viewModelScope.launch {
            val res = rtdb.deleteReflection(moment)
            emitMessage(
                if (res.isSuccess) "Reflection removed from Firebase."
                else "Unable to remove reflection."
            )
        }
    }

    fun selectTopic(topic: String) {
        _selectedTopic.value = topic
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleSavedBook(book: LibraryBook) {
        val isSaved = savedBookIds.value.contains(book.id)
        viewModelScope.launch {
            val res = rtdb.toggleSavedBook(book, isSaved)
            if (res.isSuccess) {
                emitMessage(
                    if (isSaved) "Removed “${book.title}” from My Room."
                    else "Saved “${book.title}” to Firebase."
                )
            } else {
                emitMessage("Unable to update saved books right now.")
            }
        }
    }

    fun removeSavedBook(book: SavedBookEntity) {
        viewModelScope.launch {
            val res = rtdb.removeSavedBook(book.bookId)
            emitMessage(
                if (res.isSuccess) "Removed “${book.title}” from My Room."
                else "Unable to remove book right now."
            )
        }
    }

    fun saveJournalEntry(
        existingId: Long? = null,
        title: String,
        prompt: String,
        body: String,
        feelingLabel: String,
        existingCreatedAt: Long? = null
    ) {
        if (body.trim().isEmpty()) {
            emitMessage("Write your reflection before saving.")
            return
        }
        viewModelScope.launch {
            val res = rtdb.saveJournalEntry(
                existingId = existingId,
                title = title,
                prompt = prompt,
                body = body,
                feelingLabel = feelingLabel,
                existingCreatedAt = existingCreatedAt
            )
            emitMessage(
                if (res.isSuccess) {
                    if (existingId != null && existingId > 0) "Journal entry updated in Firebase."
                    else "Journal entry saved to Firebase."
                } else {
                    "Could not save journal entry. Check connection."
                }
            )
        }
    }

    fun deleteJournalEntry(id: Long) {
        viewModelScope.launch {
            val res = rtdb.deleteJournalEntry(id)
            emitMessage(
                if (res.isSuccess) "Journal entry deleted from Firebase."
                else "Unable to delete journal entry."
            )
        }
    }

    fun postSharedRoomMessage(
        rawText: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        when (val check = SharedRoomModeration.validate(rawText)) {
            is SharedRoomModeration.ValidationResult.Invalid -> {
                onError(check.reason)
                return
            }
            SharedRoomModeration.ValidationResult.Valid -> Unit
        }
        viewModelScope.launch {
            _isPostingShared.value = true
            val res = rtdb.postSharedRoomMessage(rawText)
            _isPostingShared.value = false
            res.fold(
                onSuccess = {
                    onSuccess()
                    emitMessage("Message posted live to Shared Room.")
                },
                onFailure = { err ->
                    onError(err.message ?: "Unable to post right now. Check connection.")
                }
            )
        }
    }

    fun deleteSharedRoomMessage(postId: String) {
        viewModelScope.launch {
            val res = rtdb.deleteSharedRoomMessage(postId)
            emitMessage(
                if (res.isSuccess) "Message removed from Shared Room."
                else "Unable to delete message right now."
            )
        }
    }

    fun deleteSharedReflection(id: Long) {
        viewModelScope.launch {
            val res = rtdb.deleteSavedIdea(id)
            emitMessage(
                if (res.isSuccess) "Saved idea removed."
                else "Unable to remove saved idea."
            )
        }
    }

    fun markPostReported(postId: String) {
        viewModelScope.launch {
            val res = rtdb.markPostReported(postId)
            emitMessage(
                if (res.isSuccess) "Post hidden and reported."
                else "Unable to report post right now."
            )
        }
    }

    fun unhidePost(postId: String) {
        viewModelScope.launch {
            val res = rtdb.unhidePost(postId)
            if (res.isSuccess) {
                emitMessage("Post restored to your feed.")
            }
        }
    }

    fun saveIdeaFromLive(text: String, senderName: String = FirebaseRtdbRepository.DEFAULT_DISPLAY_NAME) {
        viewModelScope.launch {
            val res = rtdb.saveIdea(
                theme = "Shared Room",
                text = text,
                authorNote = "$senderName • Saved Idea"
            )
            emitMessage(
                if (res.isSuccess) "Idea saved to Firebase."
                else "Unable to save idea right now."
            )
        }
    }

    fun setAdminUnlocked(unlocked: Boolean) {
        _adminUnlocked.value = unlocked
    }

    fun saveTodayOverrideLocal(
        title: String,
        text: String,
        thoughtQuestion: String,
        journalPrompt: String
    ) {
        val current = _activeLesson.value
        val next = current.copy(
            title = title.trim().ifEmpty { current.title },
            text = text.trim().ifEmpty { current.text },
            thoughtQuestion = thoughtQuestion.trim().ifEmpty { current.thoughtQuestion },
            journalPrompt = journalPrompt.trim().ifEmpty { current.journalPrompt }
        )
        _activeLesson.value = next
        viewModelScope.launch {
            rtdb.saveTodayOverride(next.title, next.text, next.thoughtQuestion, next.journalPrompt)
        }
    }

    fun savePrinciplesLocal(text: String) {
        val clean = text.trim()
        if (clean.isNotEmpty()) {
            _communityPrinciples.value = clean
            viewModelScope.launch {
                rtdb.saveCommunityPrinciples(clean)
            }
        }
    }

    fun deleteAllLocalData() {
        viewModelScope.launch {
            val res = rtdb.deleteAllUserData()
            _gratitudeDraftText.value = ""
            _draftPhotoUri.value = null
            emitMessage(
                if (res.isSuccess) "All your personal data was deleted from Firebase."
                else "Some records could not be deleted."
            )
        }
    }

    fun buildLocalExportJson(): String {
        val root = JSONObject()
        root.put("app", "INNER ROOM")
        root.put("version", AppConfig.APP_VERSION)
        root.put("exportedAt", Date().toString())
        root.put("userId", currentUserId)
        root.put("userName", userName.value)

        val booksArr = JSONArray()
        savedBooks.value.forEach { b ->
            booksArr.put(
                JSONObject().apply {
                    put("id", b.bookId)
                    put("title", b.title)
                    put("author", b.author)
                    put("topic", b.topic)
                    put("type", b.type)
                    put("url", b.url)
                }
            )
        }
        root.put("saved_books", booksArr)

        val gratArr = JSONArray()
        gratitudeMoments.value.forEach { m ->
            gratArr.put(
                JSONObject().apply {
                    put("date", m.dateFormatted)
                    put("feeling", m.feelingLabel)
                    put("text", m.text)
                }
            )
        }
        root.put("reflections", gratArr)

        val journalArr = JSONArray()
        journalEntries.value.forEach { j ->
            journalArr.put(
                JSONObject().apply {
                    put("title", j.title)
                    put("prompt", j.prompt)
                    put("mood", j.feelingLabel)
                    put("text", j.body)
                }
            )
        }
        root.put("journal", journalArr)

        val ideasArr = JSONArray()
        sharedReflections.value.forEach { s ->
            ideasArr.put(
                JSONObject().apply {
                    put("theme", s.theme)
                    put("text", s.reflectionText)
                    put("authorNote", s.authorNote)
                }
            )
        }
        root.put("saved_ideas", ideasArr)

        val reportedArr = JSONArray()
        reportedPostIds.value.forEach { reportedArr.put(it) }
        root.put("reported", reportedArr)

        return root.toString(2)
    }

    fun emitMessage(message: String) {
        viewModelScope.launch {
            _messages.emit(message)
        }
    }

    fun unlockAudio() {
        audioEngine.unlockAudio()
    }

    fun toggleSound() {
        audioEngine.unlockAudio()
        val next = !soundEnabled.value
        audioEngine.setSoundEnabled(next)
        if (next) {
            audioEngine.playSoftToggleConfirm()
        }
        viewModelScope.launch {
            rtdb.setSoundEnabled(next)
        }
        emitMessage(if (next) "Room sound On" else "Room sound Off")
    }

    fun playRoomTransitionSound(tab: InnerRoomTab) {
        val withPageTurn = tab == InnerRoomTab.EXPLORE || tab == InnerRoomTab.JOURNAL
        audioEngine.playDoorOpen(includePageTurn = withPageTurn)
    }

    fun playSplashEnterSound() {
        audioEngine.playDoorOpen(includePageTurn = false)
    }

    override fun onCleared() {
        pollingJob?.cancel()
        heartbeatJob?.cancel()
        audioEngine.release()
        super.onCleared()
    }

    companion object {
        private const val SHARED_ROOM_POLL_INTERVAL_MS = 3_000L
        private const val PRESENCE_HEARTBEAT_INTERVAL_MS = 10_000L
    }
}
