package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Channel
import com.example.data.model.ChannelMember
import com.example.data.model.ChannelMessage
import com.example.data.model.ChannelMessageType
import com.example.data.model.FeedPost
import com.example.data.model.GameType
import com.example.data.model.MediaType
import com.example.data.model.PostComment
import com.example.data.model.PublicProfile
import com.example.data.model.UiState
import com.example.data.repository.PlayPulseRepository
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class PlayPulseViewModel(
    private val repository: PlayPulseRepository,
    private val currentUser: FirebaseUser
) : ViewModel() {

    val currentUserId: String = currentUser.uid

    private val _actionMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val actionMessage: SharedFlow<String> = _actionMessage.asSharedFlow()

    private val _selectedChannelId = MutableStateFlow<String?>(null)
    val selectedChannelId: StateFlow<String?> = _selectedChannelId.asStateFlow()

    private val _activeCommentsPostId = MutableStateFlow<String?>(null)
    val activeCommentsPostId: StateFlow<String?> = _activeCommentsPostId.asStateFlow()

    private val _isBootstrapping = MutableStateFlow(true)
    val isBootstrapping: StateFlow<Boolean> = _isBootstrapping.asStateFlow()

    init {
        viewModelScope.launch {
            val result = repository.ensureUserInitializedAndStarterContent(currentUser)
            if (result.isFailure) {
                _actionMessage.tryEmit(
                    result.exceptionOrNull()?.localizedMessage ?: "Failed to sync profile"
                )
            }
            _isBootstrapping.value = false
        }
    }

    val postsState: StateFlow<UiState<List<FeedPost>>> = repository.observePublicPosts()
        .asUiState("Failed to load feed")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val channelsState: StateFlow<UiState<List<Channel>>> = repository.observePublicChannels()
        .asUiState("Failed to load channels")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val myProfile: StateFlow<PublicProfile?> = repository.observeMyProfile(currentUserId)
        .catch { error ->
            unwrapAndRethrowIfPureCancellation(error, "profile")
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val likedPostIds: StateFlow<Set<String>> = repository.observeLikedPostIds(currentUserId)
        .catch { error ->
            unwrapAndRethrowIfPureCancellation(error, "liked posts")
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    val bookmarkedPostIds: StateFlow<Set<String>> = repository.observeBookmarkedPostIds(currentUserId)
        .catch { error ->
            unwrapAndRethrowIfPureCancellation(error, "bookmarks")
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    val joinedChannelIds: StateFlow<Set<String>> = repository.observeJoinedChannelIds(currentUserId)
        .catch { error ->
            unwrapAndRethrowIfPureCancellation(error, "joined channels")
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    val activeComments: StateFlow<List<PostComment>> = _activeCommentsPostId
        .flatMapLatest { postId ->
            if (postId.isNullOrBlank()) flowOf(emptyList())
            else repository.observePostComments(postId).catch { error ->
                unwrapAndRethrowIfPureCancellation(error, "comments")
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val selectedChannelMessages: StateFlow<List<ChannelMessage>> = _selectedChannelId
        .flatMapLatest { channelId ->
            if (channelId.isNullOrBlank()) flowOf(emptyList())
            else repository.observeChannelMessages(channelId).catch { error ->
                unwrapAndRethrowIfPureCancellation(error, "channel messages")
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val selectedChannelMembers: StateFlow<List<ChannelMember>> = _selectedChannelId
        .flatMapLatest { channelId ->
            if (channelId.isNullOrBlank()) flowOf(emptyList())
            else repository.observeChannelMembers(channelId).catch { error ->
                unwrapAndRethrowIfPureCancellation(error, "channel members")
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    fun openChannel(channelId: String?) {
        _selectedChannelId.value = channelId
    }

    fun openComments(postId: String?) {
        _activeCommentsPostId.value = postId
    }

    fun toggleLike(post: FeedPost) {
        val currentlyLiked = likedPostIds.value.contains(post.id)
        viewModelScope.launch {
            val result = repository.toggleLike(post, currentlyLiked)
            if (result.isFailure) {
                _actionMessage.tryEmit("Could not update like")
            }
        }
    }

    fun toggleBookmark(postId: String) {
        val currentlySaved = bookmarkedPostIds.value.contains(postId)
        viewModelScope.launch {
            val result = repository.toggleBookmark(postId, currentlySaved)
            if (result.isSuccess) {
                _actionMessage.tryEmit(if (currentlySaved) "Removed from saved" else "Saved to your vault")
            } else {
                _actionMessage.tryEmit("Could not update bookmark")
            }
        }
    }

    fun addComment(post: FeedPost, body: String) {
        val profile = myProfile.value
        val name = profile?.displayName ?: currentUser.displayName ?: "Player"
        val handle = profile?.handle ?: "player"
        viewModelScope.launch {
            val result = repository.addComment(post, body, name, handle)
            if (result.isFailure) {
                _actionMessage.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Failed to post comment")
            }
        }
    }

    fun recordGameScore(post: FeedPost, score: Int) {
        val profile = myProfile.value
        val name = profile?.displayName ?: currentUser.displayName ?: "Player"
        val bestProfileScore = profile?.totalHighScore ?: 0L
        viewModelScope.launch {
            val result = repository.recordGamePlay(post, score, name, bestProfileScore)
            result.onSuccess { isNewRecord ->
                if (isNewRecord && score > 0) {
                    _actionMessage.tryEmit("New record on ${post.title}: $score!")
                }
            }
        }
    }

    fun createPost(
        channel: Channel,
        mediaType: MediaType,
        title: String,
        caption: String,
        gameType: GameType? = null,
        gameDifficulty: Int = 2,
        gameAccentIndex: Int = 0,
        mediaUrl: String? = null,
        imageData: String? = null,
        onCreated: (String) -> Unit = {}
    ) {
        val profile = myProfile.value
        val name = profile?.displayName ?: currentUser.displayName ?: "Arcade Player"
        val handle = profile?.handle ?: "player"
        viewModelScope.launch {
            val result = repository.createPost(
                authorName = name,
                authorHandle = handle,
                channel = channel,
                mediaType = mediaType,
                title = title,
                caption = caption,
                gameType = gameType,
                gameDifficulty = gameDifficulty,
                gameAccentIndex = gameAccentIndex,
                mediaUrl = mediaUrl,
                imageData = imageData
            )
            result.onSuccess { postId ->
                _actionMessage.tryEmit("Published to #${channel.slug}!")
                onCreated(postId)
            }.onFailure { err ->
                _actionMessage.tryEmit(err.localizedMessage ?: "Failed to publish post")
            }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            val result = repository.deletePost(postId)
            if (result.isSuccess) {
                _actionMessage.tryEmit("Post deleted")
            } else {
                _actionMessage.tryEmit("Could not delete post")
            }
        }
    }

    fun createChannel(
        name: String,
        description: String,
        category: String,
        accentIndex: Int,
        onCreated: (String) -> Unit = {}
    ) {
        val profile = myProfile.value
        val ownerName = profile?.displayName ?: currentUser.displayName ?: "Arcade Player"
        val ownerHandle = profile?.handle ?: "player"
        viewModelScope.launch {
            val result = repository.createChannel(
                name = name,
                description = description,
                category = category,
                accentIndex = accentIndex,
                ownerName = ownerName,
                ownerHandle = ownerHandle
            )
            result.onSuccess { id ->
                _actionMessage.tryEmit("Channel created!")
                onCreated(id)
            }.onFailure { err ->
                _actionMessage.tryEmit(err.localizedMessage ?: "Could not create channel")
            }
        }
    }

    fun toggleJoinChannel(channel: Channel) {
        val currentlyJoined = joinedChannelIds.value.contains(channel.id)
        val profile = myProfile.value
        val name = profile?.displayName ?: currentUser.displayName ?: "Player"
        val handle = profile?.handle ?: "player"
        viewModelScope.launch {
            val result = repository.toggleJoinChannel(channel, currentlyJoined, name, handle)
            if (result.isSuccess) {
                _actionMessage.tryEmit(if (currentlyJoined) "Left #${channel.slug}" else "Joined #${channel.slug}")
            } else {
                _actionMessage.tryEmit("Could not update channel membership")
            }
        }
    }

    fun sendChannelMessage(
        channelId: String,
        body: String,
        messageType: ChannelMessageType = ChannelMessageType.TEXT,
        linkedPostId: String? = null
    ) {
        val profile = myProfile.value
        val name = profile?.displayName ?: currentUser.displayName ?: "Player"
        val handle = profile?.handle ?: "player"
        viewModelScope.launch {
            val result = repository.sendChannelMessage(
                channelId = channelId,
                body = body,
                authorName = name,
                authorHandle = handle,
                messageType = messageType,
                linkedPostId = linkedPostId
            )
            if (result.isFailure) {
                _actionMessage.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Could not send message")
            }
        }
    }

    fun updateProfile(displayName: String, handle: String, bio: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.updateProfile(displayName, handle, bio)
            if (result.isSuccess) {
                _actionMessage.tryEmit("Profile updated")
                onDone()
            } else {
                _actionMessage.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Update failed")
            }
        }
    }

    private fun <T> Flow<T>.asUiState(fallbackError: String): Flow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapAndRethrowIfPureCancellation(error, fallbackError)
                emit(UiState.Error(root.message ?: fallbackError))
            }

    private fun unwrapAndRethrowIfPureCancellation(error: Throwable, contextLabel: String): Throwable {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $contextLabel", rootError)
        return rootError
    }

    private companion object {
        const val TAG = "PlayPulseVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
