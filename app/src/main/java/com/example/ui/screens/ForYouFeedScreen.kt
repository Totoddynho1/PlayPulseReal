package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FeedPost
import com.example.data.model.MediaType
import com.example.data.model.PostComment
import com.example.data.model.UiState
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.ImagePostRenderer
import com.example.ui.components.VideoPostPlayer
import com.example.ui.components.formatCompactCount
import com.example.ui.games.PlayableGameCard
import com.example.ui.theme.CleanBackground
import com.example.ui.theme.CleanDivider
import com.example.ui.theme.CleanSurface
import com.example.ui.theme.CleanSurfaceAlt
import com.example.ui.theme.GoogleAmber
import com.example.ui.theme.GoogleBlue
import com.example.ui.theme.GoogleBlueSoft
import com.example.ui.theme.GoogleGreen
import com.example.ui.theme.GoogleRed
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.StageDark
import com.example.ui.theme.StageScrim
import com.example.ui.theme.StageSurface
import com.example.ui.theme.TikTokRose
import kotlin.math.abs

enum class FeedFilter(val label: String) {
    FOR_YOU("For You"),
    GAMES("Games"),
    MEDIA("Clips & Media")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForYouFeedScreen(
    postsState: UiState<List<FeedPost>>,
    likedPostIds: Set<String>,
    bookmarkedPostIds: Set<String>,
    activeCommentsPostId: String?,
    comments: List<PostComment>,
    onToggleLike: (FeedPost) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenComments: (String?) -> Unit,
    onAddComment: (FeedPost, String) -> Unit,
    onGameCompleted: (FeedPost, Int) -> Unit,
    onOpenChannel: (String) -> Unit,
    onOpenCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(FeedFilter.FOR_YOU) }
    var isPlayingActiveGame by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(StageDark)
    ) {
        val isWide = maxWidth >= 650.dp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isWide) {
                        Modifier
                            .widthIn(max = 520.dp)
                            .align(Alignment.Center)
                    } else {
                        Modifier
                    }
                )
        ) {
            when (postsState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = GoogleBlue)
                            Text(
                                text = stringResource(R.string.feed_loading),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }
                }

                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SportsEsports,
                                contentDescription = null,
                                tint = GoogleRed,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = postsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = GoogleRed
                            )
                        }
                    }
                }

                is UiState.Success -> {
                    val filteredPosts = remember(postsState.data, selectedFilter) {
                        when (selectedFilter) {
                            FeedFilter.FOR_YOU -> postsState.data
                            FeedFilter.GAMES -> postsState.data.filter { it.resolvedMediaType == MediaType.GAME }
                            FeedFilter.MEDIA -> postsState.data.filter {
                                it.resolvedMediaType == MediaType.VIDEO || it.resolvedMediaType == MediaType.IMAGE
                            }
                        }
                    }

                    if (filteredPosts.isEmpty()) {
                        EmptyFeedPlaceholder(
                            filter = selectedFilter,
                            onCreateClick = onOpenCreate
                        )
                    } else {
                        val pagerState = rememberPagerState(pageCount = { filteredPosts.size })

                        VerticalPager(
                            state = pagerState,
                            userScrollEnabled = !isPlayingActiveGame,
                            beyondViewportPageCount = 1,
                            key = { idx -> filteredPosts[idx].id },
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("for_you_pager")
                        ) { pageIndex ->
                            val post = filteredPosts[pageIndex]
                            val isPageActive = pagerState.currentPage == pageIndex

                            FeedPostPage(
                                post = post,
                                isPageActive = isPageActive,
                                isLiked = likedPostIds.contains(post.id),
                                isBookmarked = bookmarkedPostIds.contains(post.id),
                                onPlayModeChanged = { playing ->
                                    if (isPageActive) isPlayingActiveGame = playing
                                },
                                onToggleLike = { onToggleLike(post) },
                                onToggleBookmark = { onToggleBookmark(post.id) },
                                onOpenComments = { onOpenComments(post.id) },
                                onGameCompleted = { score -> onGameCompleted(post, score) },
                                onOpenChannel = { onOpenChannel(post.channelId) }
                            )
                        }
                    }
                }
            }

            // TikTok-style crisp top underline tab strip (hidden during active gameplay)
            if (!isPlayingActiveGame) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(StageDark.copy(alpha = 0.72f), Color.Transparent)
                            )
                        )
                        .statusBarsPadding()
                        .padding(top = 10.dp, bottom = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FeedFilter.entries.forEach { filter ->
                            val selected = selectedFilter == filter
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedFilter = filter }
                                    .padding(horizontal = 6.dp, vertical = 6.dp)
                                    .testTag("feed_tab_${filter.name.lowercase()}")
                            ) {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.65f)
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                                Box(
                                    modifier = Modifier
                                        .width(if (selected) 24.dp else 0.dp)
                                        .height(2.5.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) Color.White else Color.Transparent)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Clean Google-style White Comments Sheet
        val commentTargetPost = (postsState as? UiState.Success)?.data?.firstOrNull { it.id == activeCommentsPostId }
        if (commentTargetPost != null) {
            CommentsBottomSheet(
                post = commentTargetPost,
                comments = comments,
                onDismiss = { onOpenComments(null) },
                onSendComment = { text -> onAddComment(commentTargetPost, text) }
            )
        }
    }
}

@Composable
private fun FeedPostPage(
    post: FeedPost,
    isPageActive: Boolean,
    isLiked: Boolean,
    isBookmarked: Boolean,
    onPlayModeChanged: (Boolean) -> Unit,
    onToggleLike: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenComments: () -> Unit,
    onGameCompleted: (Int) -> Unit,
    onOpenChannel: () -> Unit
) {
    var hideOverlayDuringPlay by remember(post.id) { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Primary Content Stage
        when (post.resolvedMediaType) {
            MediaType.GAME -> {
                PlayableGameCard(
                    postId = post.id,
                    title = post.title,
                    gameType = post.resolvedGameType,
                    difficulty = post.resolvedDifficulty,
                    accentIndex = post.resolvedAccentIndex,
                    highScore = post.highScore,
                    topScorerName = post.topScorerName,
                    isPageActive = isPageActive,
                    onPlayModeChanged = { playing ->
                        hideOverlayDuringPlay = playing
                        onPlayModeChanged(playing)
                    },
                    onGameCompleted = onGameCompleted
                )
            }
            MediaType.VIDEO -> {
                VideoPostPlayer(
                    mediaUrl = post.mediaUrl,
                    title = post.title,
                    isActive = isPageActive
                )
            }
            MediaType.IMAGE -> {
                ImagePostRenderer(
                    imageData = post.imageData,
                    title = post.title
                )
            }
        }

        // Bottom Vignette & Social Overlays (hidden while playing game so touch controls stay unobstructed)
        if (!hideOverlayDuringPlay) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                StageDark.copy(alpha = 0.58f),
                                StageScrim.copy(alpha = 0.92f)
                            )
                        )
                    )
            )

            // Right-Side TikTok Action Rail
            val likeScale by animateFloatAsState(
                targetValue = if (isLiked) 1.18f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "likeScale"
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, Color.White),
                    color = Color.Transparent
                ) {
                    CreatorAvatar(
                        displayName = post.authorName,
                        colorIndex = abs(post.authorId.hashCode()) % 6,
                        sizeDp = 46
                    )
                }

                ActionRailItem(
                    icon = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    countText = formatCompactCount(post.likesCount),
                    tint = if (isLiked) TikTokRose else Color.White,
                    iconModifier = Modifier.scale(likeScale),
                    contentDescription = stringResource(R.string.cd_like_post),
                    testTag = "like_button_${post.id}",
                    onClick = onToggleLike
                )

                ActionRailItem(
                    icon = Icons.Filled.ChatBubble,
                    countText = formatCompactCount(post.commentsCount),
                    tint = Color.White,
                    contentDescription = stringResource(R.string.cd_open_comments),
                    testTag = "comment_button_${post.id}",
                    onClick = onOpenComments
                )

                ActionRailItem(
                    icon = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    countText = if (isBookmarked) "Saved" else "Save",
                    tint = if (isBookmarked) GoogleAmber else Color.White,
                    contentDescription = stringResource(R.string.cd_bookmark_post),
                    testTag = "bookmark_button_${post.id}",
                    onClick = onToggleBookmark
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = formatCompactCount(post.playsCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            // Bottom-Left Metadata Overlay
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, end = 86.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onOpenChannel,
                        color = Color.White.copy(alpha = 0.14f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                        modifier = Modifier.testTag("channel_chip_${post.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tag,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = post.channelSlug,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }

                    val (typeIcon, typeColor) = when (post.resolvedMediaType) {
                        MediaType.GAME -> Icons.Filled.SportsEsports to GoogleGreen
                        MediaType.VIDEO -> Icons.Filled.Videocam to TikTokRose
                        MediaType.IMAGE -> Icons.Filled.Image to GoogleBlue
                    }
                    Surface(
                        color = CleanSurface,
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = typeIcon,
                                contentDescription = null,
                                tint = typeColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = post.resolvedMediaType.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkPrimary
                            )
                        }
                    }
                }

                Text(
                    text = "@${post.authorHandle}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )

                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (post.caption.isNotBlank()) {
                    Text(
                        text = post.caption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionRailItem(
    icon: ImageVector,
    countText: String,
    tint: Color,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
    iconModifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(StageSurface.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = iconModifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = countText,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White
        )
    }
}

@Composable
private fun EmptyFeedPlaceholder(
    filter: FeedFilter,
    onCreateClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.SportsEsports,
                contentDescription = null,
                tint = GoogleBlue,
                modifier = Modifier.size(56.dp)
            )
            Text(
                text = "No ${filter.label} posts yet",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            Text(
                text = stringResource(R.string.feed_empty_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.72f)
            )
            Button(
                onClick = onCreateClick,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoogleBlue,
                    contentColor = Color.White
                ),
                modifier = Modifier.height(48.dp)
            ) {
                Text(stringResource(R.string.action_create_post))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentsBottomSheet(
    post: FeedPost,
    comments: List<PostComment>,
    onDismiss: () -> Unit,
    onSendComment: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CleanSurface,
        contentColor = InkPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "${post.commentsCount} Comments · ${post.title}",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = CleanDivider)
            Spacer(modifier = Modifier.height(10.dp))

            if (comments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.comments_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(comments, key = { it.id }) { comment ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            CreatorAvatar(
                                displayName = comment.authorName,
                                colorIndex = abs(comment.authorId.hashCode()) % 6,
                                sizeDp = 34
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "@${comment.authorHandle}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoogleBlue
                                )
                                Text(
                                    text = comment.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 300) draft = it },
                    placeholder = { Text(stringResource(R.string.comments_hint), color = InkMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoogleBlue,
                        unfocusedBorderColor = CleanDivider,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary,
                        focusedContainerColor = CleanBackground,
                        unfocusedContainerColor = CleanBackground
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_input")
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSendComment(draft)
                            draft = ""
                        }
                    },
                    enabled = draft.isNotBlank(),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (draft.isNotBlank()) GoogleBlue else CleanSurfaceAlt)
                        .testTag("send_comment_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.cd_send_comment),
                        tint = if (draft.isNotBlank()) Color.White else InkMuted
                    )
                }
            }
        }
    }
}
