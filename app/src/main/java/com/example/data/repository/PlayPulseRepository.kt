package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.Channel
import com.example.data.model.ChannelMember
import com.example.data.model.ChannelMessage
import com.example.data.model.ChannelMessageType
import com.example.data.model.FeedPost
import com.example.data.model.GameType
import com.example.data.model.MediaType
import com.example.data.model.PostComment
import com.example.data.model.PublicProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.abs

class PlayPulseRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun sanitizeHandle(raw: String, fallbackUid: String): String {
        val cleaned = raw.lowercase()
            .replace(Regex("[^a-z0-9_]+"), "_")
            .trim('_')
        return when {
            cleaned.length >= 2 -> cleaned.take(28)
            else -> "player_${fallbackUid.take(6).lowercase()}"
        }
    }

    private fun sanitizeSlug(raw: String): String {
        val cleaned = raw.lowercase()
            .replace(Regex("[^a-z0-9-]+"), "-")
            .trim('-')
        return if (cleaned.length >= 2) cleaned.take(30) else "channel-${System.currentTimeMillis() % 10000}"
    }

    suspend fun ensureUserInitializedAndStarterContent(user: FirebaseUser): Result<PublicProfile> {
        val uid = user.uid
        return try {
            val displayName = (user.displayName?.takeIf { it.isNotBlank() } ?: "Arcade Player").take(60)
            val handle = sanitizeHandle(displayName, uid)
            val colorIndex = (abs(uid.hashCode()) % 6).toLong()

            val privateRef = db.collection("users").document(uid)
            val privateSnap = privateRef.get().await()
            if (!privateSnap.exists()) {
                val privatePayload = mapOf(
                    "userId" to uid,
                    "email" to user.email?.take(200),
                    "displayName" to displayName,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                privateRef.set(privatePayload).await()
            }

            val publicRef = db.collection("public_profiles").document(uid)
            val publicSnap = publicRef.get().await()
            val profile = if (!publicSnap.exists()) {
                val publicPayload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "handle" to handle,
                    "bio" to "Playing, remixing, and competing on PlayPulse.",
                    "avatarColorIndex" to colorIndex,
                    "visibility" to "public",
                    "postsCount" to 0L,
                    "totalHighScore" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                publicRef.set(publicPayload).await()
                PublicProfile(
                    id = uid,
                    userId = uid,
                    displayName = displayName,
                    handle = handle,
                    bio = "Playing, remixing, and competing on PlayPulse.",
                    avatarColorIndex = colorIndex,
                    visibility = "public"
                )
            } else {
                publicSnap.toObject(
                    PublicProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: PublicProfile(id = uid, userId = uid, displayName = displayName, handle = handle)
            }

            // Seed starter channels & playable game posts once if the database has no public posts yet
            val existingChannels = db.collection("channels")
                .whereEqualTo("visibility", "public")
                .limit(1)
                .get()
                .await()

            if (existingChannels.isEmpty) {
                seedStarterEcosystem(uid, profile.displayName, profile.handle)
            }

            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "public_profiles/$uid")
            Result.failure(e)
        }
    }

    private suspend fun seedStarterEcosystem(uid: String, displayName: String, handle: String) {
        val batch = db.batch()
        val channels = listOf(
            Triple("ch_neon_arcade", "Neon Arcade", "neon-arcade") to Pair("Playable micro-games, high-score chases, and cyber reflex duels.", "Arcade" to 0L),
            Triple("ch_speedrun_hub", "Speedrun Hub", "speedrun-hub") to Pair("Frame-perfect runs, world-record clips, and split breakdowns.", "Speedruns" to 1L),
            Triple("ch_pixel_forge", "Pixel Forge", "pixel-forge") to Pair("Indie devlogs, isometric pixel dioramas, and level showcases.", "Indie Art" to 2L),
            Triple("ch_orbit_league", "Orbit League", "orbit-league") to Pair("Weekly community tournaments and reaction-time leaderboards.", "Esports" to 3L)
        )

        channels.forEach { (ids, meta) ->
            val (channelId, name, slug) = ids
            val (desc, catPair) = meta
            val (category, accent) = catPair
            val chRef = db.collection("channels").document(channelId)
            batch.set(
                chRef,
                mapOf(
                    "ownerId" to uid,
                    "name" to name,
                    "slug" to slug,
                    "description" to desc,
                    "category" to category,
                    "accentIndex" to accent,
                    "visibility" to "public",
                    "membersCount" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                chRef.collection("members").document(uid),
                mapOf(
                    "userId" to uid,
                    "channelId" to channelId,
                    "displayName" to displayName,
                    "handle" to handle,
                    "joinedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("users").document(uid).collection("joined_channels").document(channelId),
                mapOf(
                    "userId" to uid,
                    "channelId" to channelId,
                    "joinedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                chRef.collection("messages").document("msg_welcome_$channelId"),
                mapOf(
                    "channelId" to channelId,
                    "authorId" to uid,
                    "authorName" to displayName,
                    "authorHandle" to handle,
                    "body" to "Welcome to #$slug! Drop your latest game challenges, clips, or screenshots here.",
                    "messageType" to ChannelMessageType.TEXT.name,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
        }

        val starterPosts = listOf(
            mapOf(
                "id" to "starter_pulse_dash",
                "data" to mapOf(
                    "authorId" to uid,
                    "authorName" to displayName,
                    "authorHandle" to handle,
                    "channelId" to "ch_neon_arcade",
                    "channelSlug" to "neon-arcade",
                    "mediaType" to MediaType.GAME.name,
                    "title" to "Neon Pulse Dash",
                    "caption" to "Thread the glowing cyber gates without clipping a wall. Can you beat 15 gates?",
                    "visibility" to "public",
                    "gameType" to GameType.PULSE_DASH.name,
                    "gameDifficulty" to 2L,
                    "gameAccentIndex" to 0L,
                    "likesCount" to 18L,
                    "commentsCount" to 0L,
                    "playsCount" to 42L,
                    "highScore" to 12L,
                    "topScorerName" to displayName,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ),
            mapOf(
                "id" to "starter_reflex_grid",
                "data" to mapOf(
                    "authorId" to uid,
                    "authorName" to displayName,
                    "authorHandle" to handle,
                    "channelId" to "ch_orbit_league",
                    "channelSlug" to "orbit-league",
                    "mediaType" to MediaType.GAME.name,
                    "title" to "Reflex Grid Pro",
                    "caption" to "30 seconds on the clock. Chain neon targets before the decay ring closes!",
                    "visibility" to "public",
                    "gameType" to GameType.REFLEX_GRID.name,
                    "gameDifficulty" to 2L,
                    "gameAccentIndex" to 1L,
                    "likesCount" to 24L,
                    "commentsCount" to 0L,
                    "playsCount" to 65L,
                    "highScore" to 260L,
                    "topScorerName" to displayName,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ),
            mapOf(
                "id" to "starter_cyber_art",
                "data" to mapOf(
                    "authorId" to uid,
                    "authorName" to displayName,
                    "authorHandle" to handle,
                    "channelId" to "ch_speedrun_hub",
                    "channelSlug" to "speedrun-hub",
                    "mediaType" to MediaType.IMAGE.name,
                    "title" to "Skyline Rooftop Concept",
                    "caption" to "Keyframe shot from Sector 7 sprint level—neon rain shaders finally locked at 60fps.",
                    "visibility" to "public",
                    "imageData" to "drawable://img_showcase_cyber",
                    "likesCount" to 31L,
                    "commentsCount" to 0L,
                    "playsCount" to 89L,
                    "highScore" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ),
            mapOf(
                "id" to "starter_brick_blitz",
                "data" to mapOf(
                    "authorId" to uid,
                    "authorName" to displayName,
                    "authorHandle" to handle,
                    "channelId" to "ch_neon_arcade",
                    "channelSlug" to "neon-arcade",
                    "mediaType" to MediaType.GAME.name,
                    "title" to "Plasma Brick Blitz",
                    "caption" to "Drag the energy paddle and shatter every synth block in one combo streak!",
                    "visibility" to "public",
                    "gameType" to GameType.BRICK_BLITZ.name,
                    "gameDifficulty" to 2L,
                    "gameAccentIndex" to 2L,
                    "likesCount" to 19L,
                    "commentsCount" to 0L,
                    "playsCount" to 51L,
                    "highScore" to 180L,
                    "topScorerName" to displayName,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ),
            mapOf(
                "id" to "starter_pixel_diorama",
                "data" to mapOf(
                    "authorId" to uid,
                    "authorName" to displayName,
                    "authorHandle" to handle,
                    "channelId" to "ch_pixel_forge",
                    "channelSlug" to "pixel-forge",
                    "mediaType" to MediaType.IMAGE.name,
                    "title" to "Crystal Shrine Island",
                    "caption" to "Hand-layered isometric sky sanctuary WIP for our upcoming dungeon crawler.",
                    "visibility" to "public",
                    "imageData" to "drawable://img_showcase_pixel",
                    "likesCount" to 44L,
                    "commentsCount" to 0L,
                    "playsCount" to 112L,
                    "highScore" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ),
            mapOf(
                "id" to "starter_orbit_hop",
                "data" to mapOf(
                    "authorId" to uid,
                    "authorName" to displayName,
                    "authorHandle" to handle,
                    "channelId" to "ch_orbit_league",
                    "channelSlug" to "orbit-league",
                    "mediaType" to MediaType.GAME.name,
                    "title" to "Orbit Ring Hopper",
                    "caption" to "Switch orbits on beat and collect energy cores without touching red pulses.",
                    "visibility" to "public",
                    "gameType" to GameType.ORBIT_HOP.name,
                    "gameDifficulty" to 2L,
                    "gameAccentIndex" to 3L,
                    "likesCount" to 15L,
                    "commentsCount" to 0L,
                    "playsCount" to 37L,
                    "highScore" to 90L,
                    "topScorerName" to displayName,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        )

        starterPosts.forEach { entry ->
            val postId = entry["id"] as String
            @Suppress("UNCHECKED_CAST")
            val payload = entry["data"] as Map<String, Any>
            batch.set(db.collection("posts").document(postId), payload)
        }

        batch.commit().await()
    }

    // --- Real-time Observers ---

    fun observePublicPosts(): Flow<List<FeedPost>> = flow {
        val uid = requireUserId()
        val path = "posts"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FeedPost::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observePublicChannels(): Flow<List<Channel>> = flow {
        val uid = requireUserId()
        val path = "channels"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Channel::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.membersCount }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeMyProfile(userId: String): Flow<PublicProfile?> = flow {
        val path = "public_profiles/$userId"
        emitAll(
            db.collection("public_profiles").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        PublicProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeLikedPostIds(userId: String): Flow<Set<String>> = flow {
        val path = "users/$userId/liked_posts"
        emitAll(
            db.collection("users").document(userId).collection("liked_posts")
                .snapshots()
                .map { snapshot -> snapshot.documents.map { it.id }.toSet() }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeBookmarkedPostIds(userId: String): Flow<Set<String>> = flow {
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { snapshot -> snapshot.documents.map { it.id }.toSet() }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeJoinedChannelIds(userId: String): Flow<Set<String>> = flow {
        val path = "users/$userId/joined_channels"
        emitAll(
            db.collection("users").document(userId).collection("joined_channels")
                .snapshots()
                .map { snapshot -> snapshot.documents.map { it.id }.toSet() }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observePostComments(postId: String): Flow<List<PostComment>> = flow {
        val uid = requireUserId()
        val path = "posts/$postId/comments"
        emitAll(
            db.collection("posts").document(postId).collection("comments")
                .whereEqualTo("postId", postId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PostComment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeChannelMessages(channelId: String): Flow<List<ChannelMessage>> = flow {
        val uid = requireUserId()
        val path = "channels/$channelId/messages"
        emitAll(
            db.collection("channels").document(channelId).collection("messages")
                .whereEqualTo("channelId", channelId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChannelMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeChannelMembers(channelId: String): Flow<List<ChannelMember>> = flow {
        val uid = requireUserId()
        val path = "channels/$channelId/members"
        emitAll(
            db.collection("channels").document(channelId).collection("members")
                .whereEqualTo("channelId", channelId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChannelMember::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    private fun logStreamError(error: Throwable, op: OperationType, path: String, expectedUid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val ex = firestoreError ?: (error as? Exception)
        if (ex != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(ex, op, path)
        }
    }

    // --- Mutations ---

    suspend fun createPost(
        authorName: String,
        authorHandle: String,
        channel: Channel,
        mediaType: MediaType,
        title: String,
        caption: String,
        gameType: GameType? = null,
        gameDifficulty: Int = 2,
        gameAccentIndex: Int = 0,
        mediaUrl: String? = null,
        imageData: String? = null
    ): Result<String> {
        var docPath = "posts"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.isNotEmpty()) { "Title cannot be empty" }
            val cleanCaption = caption.trim().take(400)
            val safeName = authorName.trim().ifBlank { "Arcade Player" }.take(60)
            val safeHandle = authorHandle.trim().ifBlank { "player" }.take(32)

            val docRef = db.collection("posts").document()
            docPath = docRef.path

            val payload = mutableMapOf<String, Any?>(
                "authorId" to uid,
                "authorName" to safeName,
                "authorHandle" to safeHandle,
                "channelId" to channel.id,
                "channelSlug" to channel.slug,
                "mediaType" to mediaType.name,
                "title" to cleanTitle,
                "caption" to cleanCaption,
                "visibility" to "public",
                "gameType" to if (mediaType == MediaType.GAME) (gameType ?: GameType.PULSE_DASH).name else null,
                "gameDifficulty" to if (mediaType == MediaType.GAME) gameDifficulty.coerceIn(1, 3).toLong() else null,
                "gameAccentIndex" to if (mediaType == MediaType.GAME) gameAccentIndex.coerceIn(0, 5).toLong() else null,
                "mediaUrl" to mediaUrl?.take(1000),
                "imageData" to imageData?.take(350000),
                "likesCount" to 0L,
                "commentsCount" to 0L,
                "playsCount" to 0L,
                "highScore" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            val batch = db.batch()
            batch.set(docRef, payload)
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "postsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        val docPath = "posts/$postId"
        return try {
            requireUserId()
            require(postId.isNotBlank())
            db.collection("posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleLike(post: FeedPost, currentlyLiked: Boolean): Result<Unit> {
        val docPath = "posts/${post.id}"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            val likeRef = db.collection("users").document(uid).collection("liked_posts").document(post.id)
            val postRef = db.collection("posts").document(post.id)

            if (currentlyLiked) {
                if (post.likesCount > 0L) {
                    batch.update(
                        postRef,
                        mapOf(
                            "likesCount" to (post.likesCount - 1L).coerceAtLeast(0L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.delete(likeRef)
            } else {
                batch.set(
                    likeRef,
                    mapOf(
                        "userId" to uid,
                        "postId" to post.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    postRef,
                    mapOf(
                        "likesCount" to (post.likesCount + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(postId: String, currentlyBookmarked: Boolean): Result<Unit> {
        var docPath = "users/unauthenticated/bookmarks/$postId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("bookmarks").document(postId)
            docPath = ref.path
            if (currentlyBookmarked) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "postId" to postId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addComment(
        post: FeedPost,
        body: String,
        authorName: String,
        authorHandle: String
    ): Result<Unit> {
        val cleanBody = body.trim().take(300)
        if (cleanBody.isEmpty()) return Result.failure(IllegalArgumentException("Comment cannot be empty"))
        var docPath = "posts/${post.id}/comments"
        return try {
            val uid = requireUserId()
            val commentRef = db.collection("posts").document(post.id).collection("comments").document()
            docPath = commentRef.path
            val batch = db.batch()
            batch.set(
                commentRef,
                mapOf(
                    "postId" to post.id,
                    "authorId" to uid,
                    "authorName" to authorName.trim().ifBlank { "Player" }.take(60),
                    "authorHandle" to authorHandle.trim().ifBlank { "player" }.take(32),
                    "body" to cleanBody,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("posts").document(post.id),
                mapOf(
                    "commentsCount" to (post.commentsCount + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordGamePlay(
        post: FeedPost,
        score: Int,
        playerName: String,
        currentBestProfileScore: Long
    ): Result<Boolean> {
        val docPath = "posts/${post.id}"
        return try {
            val uid = requireUserId()
            val safeScore = score.coerceAtLeast(0).toLong()
            val isNewRecord = safeScore > post.highScore
            val batch = db.batch()
            val updates = mutableMapOf<String, Any>(
                "playsCount" to (post.playsCount + 1L),
                "highScore" to if (isNewRecord) safeScore else post.highScore,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNewRecord) {
                updates["topScorerName"] = playerName.trim().ifBlank { "Player" }.take(60)
            } else if (!post.topScorerName.isNullOrBlank()) {
                updates["topScorerName"] = post.topScorerName
            }
            batch.update(db.collection("posts").document(post.id), updates)

            if (safeScore > currentBestProfileScore) {
                batch.update(
                    db.collection("public_profiles").document(uid),
                    mapOf(
                        "totalHighScore" to safeScore,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(isNewRecord)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createChannel(
        name: String,
        description: String,
        category: String,
        accentIndex: Int,
        ownerName: String,
        ownerHandle: String
    ): Result<String> {
        val cleanName = name.trim().take(50)
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Channel name must be at least 2 characters"))
        var docPath = "channels"
        return try {
            val uid = requireUserId()
            val slug = sanitizeSlug(cleanName)
            val chRef = db.collection("channels").document()
            docPath = chRef.path
            val safeOwnerName = ownerName.trim().ifBlank { "Player" }.take(60)
            val safeOwnerHandle = ownerHandle.trim().ifBlank { "player" }.take(32)

            val batch = db.batch()
            batch.set(
                chRef,
                mapOf(
                    "ownerId" to uid,
                    "name" to cleanName,
                    "slug" to slug,
                    "description" to description.trim().take(280),
                    "category" to category.trim().ifBlank { "Gaming" }.take(30),
                    "accentIndex" to accentIndex.coerceIn(0, 5).toLong(),
                    "visibility" to "public",
                    "membersCount" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                chRef.collection("members").document(uid),
                mapOf(
                    "userId" to uid,
                    "channelId" to chRef.id,
                    "displayName" to safeOwnerName,
                    "handle" to safeOwnerHandle,
                    "joinedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("users").document(uid).collection("joined_channels").document(chRef.id),
                mapOf(
                    "userId" to uid,
                    "channelId" to chRef.id,
                    "joinedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                chRef.collection("messages").document(),
                mapOf(
                    "channelId" to chRef.id,
                    "authorId" to uid,
                    "authorName" to safeOwnerName,
                    "authorHandle" to safeOwnerHandle,
                    "body" to "Channel #$slug created! Introduce yourself or share a challenge.",
                    "messageType" to ChannelMessageType.TEXT.name,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(chRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleJoinChannel(
        channel: Channel,
        currentlyJoined: Boolean,
        displayName: String,
        handle: String
    ): Result<Unit> {
        val docPath = "channels/${channel.id}"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            val chRef = db.collection("channels").document(channel.id)
            val memberRef = chRef.collection("members").document(uid)
            val userJoinedRef = db.collection("users").document(uid).collection("joined_channels").document(channel.id)

            if (currentlyJoined) {
                batch.delete(memberRef)
                batch.delete(userJoinedRef)
                if (channel.membersCount > 0L) {
                    batch.update(
                        chRef,
                        mapOf(
                            "membersCount" to (channel.membersCount - 1L).coerceAtLeast(0L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            } else {
                batch.set(
                    memberRef,
                    mapOf(
                        "userId" to uid,
                        "channelId" to channel.id,
                        "displayName" to displayName.trim().ifBlank { "Player" }.take(60),
                        "handle" to handle.trim().ifBlank { "player" }.take(32),
                        "joinedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    userJoinedRef,
                    mapOf(
                        "userId" to uid,
                        "channelId" to channel.id,
                        "joinedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    chRef,
                    mapOf(
                        "membersCount" to (channel.membersCount + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendChannelMessage(
        channelId: String,
        body: String,
        authorName: String,
        authorHandle: String,
        messageType: ChannelMessageType = ChannelMessageType.TEXT,
        linkedPostId: String? = null
    ): Result<Unit> {
        val cleanBody = body.trim().take(500)
        if (cleanBody.isEmpty()) return Result.failure(IllegalArgumentException("Message cannot be empty"))
        var docPath = "channels/$channelId/messages"
        return try {
            val uid = requireUserId()
            val msgRef = db.collection("channels").document(channelId).collection("messages").document()
            docPath = msgRef.path
            val payload = mapOf(
                "channelId" to channelId,
                "authorId" to uid,
                "authorName" to authorName.trim().ifBlank { "Player" }.take(60),
                "authorHandle" to authorHandle.trim().ifBlank { "player" }.take(32),
                "body" to cleanBody,
                "messageType" to messageType.name,
                "linkedPostId" to linkedPostId?.take(128),
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            msgRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(displayName: String, handle: String, bio: String): Result<Unit> {
        var docPath = "public_profiles"
        return try {
            val uid = requireUserId()
            docPath = "public_profiles/$uid"
            val cleanName = displayName.trim().take(60)
            require(cleanName.isNotEmpty()) { "Display name required" }
            val cleanHandle = sanitizeHandle(handle, uid)
            val cleanBio = bio.trim().take(240)
            db.collection("public_profiles").document(uid)
                .update(
                    mapOf(
                        "displayName" to cleanName,
                        "handle" to cleanHandle,
                        "bio" to cleanBio,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
