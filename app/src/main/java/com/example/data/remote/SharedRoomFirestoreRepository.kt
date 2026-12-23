package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class SharedRoomPost(
    @DocumentId val id: String = "",
    val userId: String = "",
    val text: String = "",
    val authorLabel: String = ANONYMOUS_THINKER,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    companion object {
        const val ANONYMOUS_THINKER = "Anonymous Thinker"
    }
}

class SharedRoomFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google to enter the live Shared Room.")
        }
        return uid
    }

    /**
     * Real-time listener matching firestore.rules `allow list: if isSignedIn() && request.query.limit <= 50`.
     */
    fun observeLivePosts(): Flow<List<SharedRoomPost>> {
        val uid = requireUserId()
        return db.collection(COLLECTION_SHARED_ROOM)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(LIVE_LIMIT)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SharedRoomPost::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, COLLECTION_SHARED_ROOM)
                }
                throw error
            }
    }

    suspend fun postLiveReflection(rawText: String): Result<Unit> {
        var docPath = COLLECTION_SHARED_ROOM
        return try {
            val uid = requireUserId()
            val cleanText = rawText.trim()
            when (val check = SharedRoomModeration.validate(cleanText)) {
                is SharedRoomModeration.ValidationResult.Invalid -> {
                    return Result.failure(IllegalArgumentException(check.reason))
                }
                SharedRoomModeration.ValidationResult.Valid -> Unit
            }

            val docRef = db.collection(COLLECTION_SHARED_ROOM).document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "text" to cleanText,
                "authorLabel" to SharedRoomPost.ANONYMOUS_THINKER,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun reportPost(postId: String): Result<Unit> {
        var docPath = "reports/$postId/entries"
        return try {
            val uid = requireUserId()
            require(postId.isNotBlank()) { "Post ID cannot be blank" }
            val docRef = db.collection("reports")
                .document(postId)
                .collection("entries")
                .document(uid)
            docPath = docRef.path
            val payload = mapOf(
                "postId" to postId,
                "reporterId" to uid,
                "reportedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteOwnPost(postId: String): Result<Unit> {
        val docPath = "$COLLECTION_SHARED_ROOM/$postId"
        return try {
            requireUserId()
            require(postId.isNotBlank()) { "Post ID cannot be blank" }
            db.collection(COLLECTION_SHARED_ROOM).document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveTodayOverride(
        title: String,
        text: String,
        thoughtQuestion: String,
        journalPrompt: String
    ): Result<Unit> {
        val docPath = "admin/today_override"
        return try {
            requireUserId()
            val payload = mapOf(
                "title" to title.trim(),
                "text" to text.trim(),
                "thoughtQuestion" to thoughtQuestion.trim(),
                "journalPrompt" to journalPrompt.trim(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("admin").document("today_override").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveCommunityPrinciples(text: String): Result<Unit> {
        val docPath = "admin/community_principles"
        return try {
            requireUserId()
            val payload = mapOf(
                "text" to text.trim(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("admin").document("community_principles").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchRecentPostsForExport(): Result<List<SharedRoomPost>> {
        return try {
            requireUserId()
            val snap = db.collection(COLLECTION_SHARED_ROOM)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(LIVE_LIMIT)
                .get()
                .await()
            val posts = snap.toObjects(
                SharedRoomPost::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(posts)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, COLLECTION_SHARED_ROOM)
            Result.failure(e)
        }
    }

    suspend fun fetchReportsForPosts(postIds: Collection<String>): List<Map<String, String>> {
        val results = mutableListOf<Map<String, String>>()
        val uniqueIds = postIds.filter { it.isNotBlank() }.distinct().take(50)
        for (postId in uniqueIds) {
            try {
                val snap = db.collection("reports")
                    .document(postId)
                    .collection("entries")
                    .get()
                    .await()
                for (doc in snap.documents) {
                    results.add(
                        mapOf(
                            "postId" to postId,
                            "reporterId" to (doc.getString("reporterId") ?: doc.id),
                            "reportedAt" to (doc.getTimestamp("reportedAt")?.toDate()?.toString() ?: "")
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.LIST, "reports/$postId/entries")
            }
        }
        return results
    }

    suspend fun fetchTodayOverrideMap(): Map<String, String>? {
        return try {
            requireUserId()
            val doc = db.collection("admin").document("today_override").get().await()
            if (!doc.exists()) null
            else mapOf(
                "title" to (doc.getString("title") ?: ""),
                "text" to (doc.getString("text") ?: ""),
                "thoughtQuestion" to (doc.getString("thoughtQuestion") ?: ""),
                "journalPrompt" to (doc.getString("journalPrompt") ?: "")
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchCommunityPrinciplesText(): String? {
        return try {
            requireUserId()
            val doc = db.collection("admin").document("community_principles").get().await()
            if (doc.exists()) doc.getString("text") else null
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    suspend fun deleteAnyPostAsOwner(postId: String): Result<Unit> = deleteOwnPost(postId)

    companion object {
        const val COLLECTION_SHARED_ROOM = "shared_room"
        const val LIVE_LIMIT = 50L
    }
}
