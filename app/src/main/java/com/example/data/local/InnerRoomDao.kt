package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface InnerRoomDao {
    // Gratitude Moments
    @Query("SELECT * FROM inner_room_gratitude ORDER BY timestamp DESC")
    fun observeGratitudeMoments(): Flow<List<GratitudeMomentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGratitudeMoment(moment: GratitudeMomentEntity): Long

    @Query("DELETE FROM inner_room_gratitude WHERE id = :id")
    suspend fun deleteGratitudeMoment(id: Long)

    // Saved Books
    @Query("SELECT * FROM inner_room_saved_books ORDER BY savedAt DESC")
    fun observeSavedBooks(): Flow<List<SavedBookEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBook(book: SavedBookEntity)

    @Query("DELETE FROM inner_room_saved_books WHERE bookId = :bookId")
    suspend fun removeSavedBook(bookId: String)

    // Journal Entries
    @Query("SELECT * FROM inner_room_journal ORDER BY updatedAt DESC")
    fun observeJournalEntries(): Flow<List<JournalEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntry(entry: JournalEntryEntity): Long

    @Update
    suspend fun updateJournalEntry(entry: JournalEntryEntity)

    @Query("DELETE FROM inner_room_journal WHERE id = :id")
    suspend fun deleteJournalEntry(id: Long)

    // Saved Shared Room Ideas
    @Query("SELECT * FROM inner_room_shared_room ORDER BY createdAt DESC")
    fun observeSharedReflections(): Flow<List<SharedReflectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSharedReflection(reflection: SharedReflectionEntity): Long

    @Query("DELETE FROM inner_room_shared_room WHERE id = :id")
    suspend fun deleteSharedReflection(id: Long)

    @Query("SELECT COUNT(*) FROM inner_room_shared_room")
    suspend fun countSharedReflections(): Int

    // Reported / Hidden Shared Room posts
    @Query("SELECT postId FROM inner_room_reported")
    fun observeReportedPostIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markPostReported(reported: ReportedPostEntity)

    @Query("DELETE FROM inner_room_reported WHERE postId = :postId")
    suspend fun unhideReportedPost(postId: String)

    @Query("DELETE FROM inner_room_gratitude")
    suspend fun clearAllGratitude()

    @Query("DELETE FROM inner_room_saved_books")
    suspend fun clearAllSavedBooks()

    @Query("DELETE FROM inner_room_journal")
    suspend fun clearAllJournal()

    @Query("DELETE FROM inner_room_shared_room")
    suspend fun clearAllSharedIdeas()

    @Query("DELETE FROM inner_room_reported")
    suspend fun clearAllReported()
}
