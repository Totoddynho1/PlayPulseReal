package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MediaType(val label: String) {
    GAME("Playable Game"),
    VIDEO("Video Clip"),
    IMAGE("Image Shot");

    companion object {
        fun fromRaw(raw: String?): MediaType =
            entries.firstOrNull { it.name == raw } ?: GAME
    }
}

enum class GameType(
    val displayName: String,
    val tagline: String,
    val controlsHint: String
) {
    PULSE_DASH(
        displayName = "Pulse Dash",
        tagline = "Tap to thrust through cyber gates",
        controlsHint = "Tap anywhere to boost upward"
    ),
    BRICK_BLITZ(
        displayName = "Brick Blitz",
        tagline = "Deflect the plasma orb & clear neon blocks",
        controlsHint = "Drag horizontally to steer paddle"
    ),
    REFLEX_GRID(
        displayName = "Reflex Grid",
        tagline = "Strike shrinking neon targets before decay",
        controlsHint = "Tap glowing targets rapidly"
    ),
    ORBIT_HOP(
        displayName = "Orbit Hop",
        tagline = "Time your jump across rotating energy rings",
        controlsHint = "Tap to leap inward/outward & dodge red nodes"
    );

    companion object {
        fun fromRaw(raw: String?): GameType =
            entries.firstOrNull { it.name == raw } ?: PULSE_DASH
    }
}

enum class ChannelMessageType {
    TEXT,
    CHALLENGE;

    companion object {
        fun fromRaw(raw: String?): ChannelMessageType =
            entries.firstOrNull { it.name == raw } ?: TEXT
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val handle: String = "",
    val bio: String = "",
    val avatarColorIndex: Long = 0L,
    val visibility: String = "public",
    val postsCount: Long = 0L,
    val totalHighScore: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FeedPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorHandle: String = "",
    val channelId: String = "",
    val channelSlug: String = "",
    val mediaType: String = MediaType.GAME.name,
    val title: String = "",
    val caption: String = "",
    val visibility: String = "public",
    val gameType: String? = null,
    val gameDifficulty: Long? = null,
    val gameAccentIndex: Long? = null,
    val mediaUrl: String? = null,
    val imageData: String? = null,
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val playsCount: Long = 0L,
    val highScore: Long = 0L,
    val topScorerName: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedMediaType: MediaType get() = MediaType.fromRaw(mediaType)
    val resolvedGameType: GameType get() = GameType.fromRaw(gameType)
    val resolvedDifficulty: Int get() = (gameDifficulty ?: 2L).toInt().coerceIn(1, 3)
    val resolvedAccentIndex: Int get() = (gameAccentIndex ?: 0L).toInt().coerceIn(0, 5)
}

@Keep
@IgnoreExtraProperties
data class PostComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorHandle: String = "",
    val body: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Channel(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val slug: String = "",
    val description: String = "",
    val category: String = "",
    val accentIndex: Long = 0L,
    val visibility: String = "public",
    val membersCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChannelMember(
    @DocumentId val id: String = "",
    val userId: String = "",
    val channelId: String = "",
    val displayName: String = "",
    val handle: String = "",
    @ServerTimestamp val joinedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChannelMessage(
    @DocumentId val id: String = "",
    val channelId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorHandle: String = "",
    val body: String = "",
    val messageType: String = ChannelMessageType.TEXT.name,
    val linkedPostId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val resolvedMessageType: ChannelMessageType get() = ChannelMessageType.fromRaw(messageType)
}
