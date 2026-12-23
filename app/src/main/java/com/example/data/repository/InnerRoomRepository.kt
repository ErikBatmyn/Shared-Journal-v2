package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.GratitudeMomentEntity
import com.example.data.local.InnerRoomDao
import com.example.data.local.JournalEntryEntity
import com.example.data.local.ReportedPostEntity
import com.example.data.local.SavedBookEntity
import com.example.data.local.SharedReflectionEntity
import com.example.data.model.LibraryBook
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class InnerRoomRepository(
    private val context: Context,
    private val dao: InnerRoomDao
) {
    val gratitudeMoments: Flow<List<GratitudeMomentEntity>> = dao.observeGratitudeMoments()
    val savedBooks: Flow<List<SavedBookEntity>> = dao.observeSavedBooks()
    val journalEntries: Flow<List<JournalEntryEntity>> = dao.observeJournalEntries()
    val sharedReflections: Flow<List<SharedReflectionEntity>> = dao.observeSharedReflections()
    val reportedPostIds: Flow<List<String>> = dao.observeReportedPostIds()

    suspend fun saveGratitudeMoment(
        feelingLabel: String,
        feelingEmoji: String,
        text: String,
        sourcePhotoUri: Uri?
    ): GratitudeMomentEntity {
        val copiedPath = sourcePhotoUri?.let { copyImageToPrivateStorage(it) }
        val now = System.currentTimeMillis()
        val formattedDate = SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault()).format(Date(now))
        val entity = GratitudeMomentEntity(
            dateFormatted = formattedDate,
            timestamp = now,
            feelingLabel = feelingLabel,
            feelingEmoji = feelingEmoji,
            text = text.trim(),
            imagePath = copiedPath
        )
        val id = dao.insertGratitudeMoment(entity)
        return entity.copy(id = id)
    }

    suspend fun deleteGratitudeMoment(moment: GratitudeMomentEntity) {
        dao.deleteGratitudeMoment(moment.id)
        moment.imagePath?.let { path ->
            withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(path)
                    if (file.exists()) file.delete()
                }
            }
        }
    }

    suspend fun toggleSavedBook(book: LibraryBook, currentlySaved: Boolean) {
        if (currentlySaved) {
            dao.removeSavedBook(book.id)
        } else {
            dao.saveBook(
                SavedBookEntity(
                    bookId = book.id,
                    title = book.title,
                    author = book.author,
                    topic = book.topic,
                    type = book.type,
                    url = book.url,
                    description = book.description
                )
            )
        }
    }

    suspend fun removeSavedBook(bookId: String) {
        dao.removeSavedBook(bookId)
    }

    suspend fun saveJournalEntry(
        existingId: Long? = null,
        title: String,
        prompt: String,
        body: String,
        feelingLabel: String,
        existingCreatedAt: Long? = null
    ) {
        val now = System.currentTimeMillis()
        val cleanTitle = title.trim().ifEmpty { "Quiet Note" }
        if (existingId != null && existingId > 0) {
            dao.updateJournalEntry(
                JournalEntryEntity(
                    id = existingId,
                    title = cleanTitle,
                    prompt = prompt,
                    body = body.trim(),
                    feelingLabel = feelingLabel,
                    createdAt = existingCreatedAt ?: now,
                    updatedAt = now
                )
            )
        } else {
            dao.insertJournalEntry(
                JournalEntryEntity(
                    title = cleanTitle,
                    prompt = prompt,
                    body = body.trim(),
                    feelingLabel = feelingLabel,
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
    }

    suspend fun deleteJournalEntry(id: Long) {
        dao.deleteJournalEntry(id)
    }

    suspend fun addSharedReflection(theme: String, text: String, authorNote: String) {
        val cleanAuthor = authorNote.trim().ifEmpty { "Saved from Shared Room" }
        dao.insertSharedReflection(
            SharedReflectionEntity(
                theme = theme,
                reflectionText = text.trim(),
                authorNote = cleanAuthor,
                isUserAuthored = true
            )
        )
    }

    suspend fun deleteSharedReflection(id: Long) {
        dao.deleteSharedReflection(id)
    }

    suspend fun markPostReported(postId: String) {
        dao.markPostReported(ReportedPostEntity(postId = postId))
    }

    suspend fun unhidePost(postId: String) {
        dao.unhideReportedPost(postId)
    }

    suspend fun deleteAllLocalData() {
        dao.clearAllGratitude()
        dao.clearAllSavedBooks()
        dao.clearAllJournal()
        dao.clearAllSharedIdeas()
        dao.clearAllReported()
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, "gratitude_photos")
                if (dir.exists()) {
                    dir.listFiles()?.forEach { it.delete() }
                }
            }
        }
    }

    suspend fun seedInitialQuietPromptsIfEmpty() {
        if (dao.countSharedReflections() == 0) {
            val baseTime = System.currentTimeMillis()
            dao.insertSharedReflection(
                SharedReflectionEntity(
                    theme = "Stoicism",
                    reflectionText = "Peace begins the moment we stop negotiating with outcomes that do not belong to us. Prepare faithfully, respond calmly, release the rest.",
                    authorNote = "Seeded Room Prompt • Dichotomy of Control",
                    createdAt = baseTime - 3_600_000L * 48,
                    isUserAuthored = false
                )
            )
            dao.insertSharedReflection(
                SharedReflectionEntity(
                    theme = "Curiosity",
                    reflectionText = "The strongest minds rarely rush to defend their first answer. They sit quietly with a better question until truth comes into focus.",
                    authorNote = "Seeded Room Prompt • Proverbs 18:15",
                    createdAt = baseTime - 3_600_000L * 24,
                    isUserAuthored = false
                )
            )
        }
    }

    suspend fun copyImageToPrivateStorage(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "gratitude_photos").apply {
                if (!exists()) mkdirs()
            }
            val destFile = File(dir, "moment_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            destFile.absolutePath
        }.getOrNull()
    }
}
