package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inner_room_gratitude")
data class GratitudeMomentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateFormatted: String,
    val timestamp: Long = System.currentTimeMillis(),
    val feelingLabel: String,
    val feelingEmoji: String,
    val text: String,
    val imagePath: String? = null
)

@Entity(tableName = "inner_room_saved_books")
data class SavedBookEntity(
    @PrimaryKey val bookId: String,
    val title: String,
    val author: String,
    val topic: String,
    val type: String,
    val url: String,
    val description: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "inner_room_journal")
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val prompt: String,
    val body: String,
    val feelingLabel: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "inner_room_shared_room")
data class SharedReflectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val theme: String,
    val reflectionText: String,
    val authorNote: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isUserAuthored: Boolean = true
)

@Entity(tableName = "inner_room_reported")
data class ReportedPostEntity(
    @PrimaryKey val postId: String,
    val reportedAt: Long = System.currentTimeMillis()
)
