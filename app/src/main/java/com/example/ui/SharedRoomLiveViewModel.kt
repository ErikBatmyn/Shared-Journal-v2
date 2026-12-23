package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.SharedRoomFirestoreRepository
import com.example.data.remote.SharedRoomPost
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SharedRoomFeedState {
    data object Loading : SharedRoomFeedState
    data class Live(val posts: List<SharedRoomPost>) : SharedRoomFeedState
    data class Error(val message: String) : SharedRoomFeedState
}

class SharedRoomLiveViewModel(
    private val repository: SharedRoomFirestoreRepository,
    val currentUserId: String
) : ViewModel() {

    private val _isPosting = MutableStateFlow(false)
    val isPosting: StateFlow<Boolean> = _isPosting.asStateFlow()

    val feedState: StateFlow<SharedRoomFeedState> = repository.observeLivePosts()
        .map<List<SharedRoomPost>, SharedRoomFeedState> { posts ->
            SharedRoomFeedState.Live(posts)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing Shared Room", rootError)
            emit(
                SharedRoomFeedState.Error(
                    rootError.localizedMessage ?: "Unable to connect to Shared Room right now."
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = SharedRoomFeedState.Loading
        )

    fun postLive(
        rawText: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (_isPosting.value) return
        _isPosting.value = true
        viewModelScope.launch {
            val result = repository.postLiveReflection(rawText)
            _isPosting.value = false
            result.fold(
                onSuccess = { onSuccess() },
                onFailure = { err ->
                    onError(err.message ?: "Could not post right now. Please try again.")
                }
            )
        }
    }

    fun reportPost(
        postId: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.reportPost(postId))
        }
    }

    fun deleteOwnPost(
        postId: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.deleteOwnPost(postId))
        }
    }

    private companion object {
        const val TAG = "SharedRoomLiveVM"
    }
}
