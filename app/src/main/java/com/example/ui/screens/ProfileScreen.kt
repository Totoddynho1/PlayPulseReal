package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.signOut
import com.example.data.model.FeedPost
import com.example.data.model.MediaType
import com.example.data.model.PublicProfile
import com.example.data.model.UiState
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.CleanBackground
import com.example.ui.theme.CleanDivider
import com.example.ui.theme.CleanSurface
import com.example.ui.theme.GoogleAmber
import com.example.ui.theme.GoogleBlue
import com.example.ui.theme.GoogleGreen
import com.example.ui.theme.GoogleRed
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.TikTokRose
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    currentUserId: String,
    profile: PublicProfile?,
    postsState: UiState<List<FeedPost>>,
    bookmarkedPostIds: Set<String>,
    joinedChannelIds: Set<String>,
    onUpdateProfile: (displayName: String, handle: String, bio: String) -> Unit,
    onDeletePost: (String) -> Unit,
    onOpenFeed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showEditSheet by remember { mutableStateOf(false) }

    val allPosts = (postsState as? UiState.Success)?.data ?: emptyList()
    val myPosts = remember(allPosts, currentUserId) {
        allPosts.filter { it.authorId == currentUserId }
    }
    val savedPosts = remember(allPosts, bookmarkedPostIds) {
        allPosts.filter { bookmarkedPostIds.contains(it.id) }
    }
    val totalLikesEarned = remember(myPosts) { myPosts.sumOf { it.likesCount } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CleanBackground)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                Surface(
                    color = CleanSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.profile_title),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = { showEditSheet = true },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("edit_profile_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = stringResource(R.string.cd_edit_profile),
                                        tint = GoogleBlue
                                    )
                                }
                                IconButton(
                                    onClick = { signOut(credentialManager, scope) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("sign_out_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = stringResource(R.string.cd_sign_out),
                                        tint = GoogleRed
                                    )
                                }
                            }
                        }

                        CreatorAvatar(
                            displayName = profile?.displayName ?: "Player",
                            colorIndex = (profile?.avatarColorIndex ?: abs(currentUserId.hashCode()) % 6L).toInt(),
                            sizeDp = 76
                        )

                        Text(
                            text = profile?.displayName ?: "PlayPulse Creator",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )

                        Text(
                            text = "@${profile?.handle ?: "player"}",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoogleBlue
                        )

                        if (!profile?.bio.isNullOrBlank()) {
                            Text(
                                text = profile?.bio.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatPill(
                                label = "Posts",
                                value = myPosts.size.toString(),
                                accent = GoogleBlue,
                                modifier = Modifier.weight(1f)
                            )
                            StatPill(
                                label = "Likes",
                                value = formatCompactCount(totalLikesEarned),
                                accent = TikTokRose,
                                modifier = Modifier.weight(1f)
                            )
                            StatPill(
                                label = "Best Score",
                                value = (profile?.totalHighScore ?: 0L).toString(),
                                accent = GoogleAmber,
                                modifier = Modifier.weight(1f)
                            )
                            StatPill(
                                label = "Channels",
                                value = joinedChannelIds.size.toString(),
                                accent = GoogleGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                HorizontalDivider(color = CleanDivider)
            }

            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = CleanSurface,
                    contentColor = GoogleBlue,
                    divider = { HorizontalDivider(color = CleanDivider) },
                    indicator = { tabPositions ->
                        if (selectedTab < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = GoogleBlue
                            )
                        }
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        selectedContentColor = GoogleBlue,
                        unselectedContentColor = InkSecondary,
                        text = { Text("My Posts (${myPosts.size})") },
                        icon = { Icon(Icons.Filled.SportsEsports, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        selectedContentColor = GoogleBlue,
                        unselectedContentColor = InkSecondary,
                        text = { Text("Saved (${savedPosts.size})") },
                        icon = { Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                }
            }

            val listToShow = if (selectedTab == 0) myPosts else savedPosts
            if (listToShow.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (selectedTab == 0) {
                                "You haven't published any posts yet. Tap Create to launch a game, video, or image!"
                            } else {
                                "No saved posts yet. Tap Save on any post in For You to bookmark it."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                    }
                }
            } else {
                item { Spacer(modifier = Modifier.height(8.dp)) }
                items(listToShow, key = { it.id }) { post ->
                    ProfilePostRow(
                        post = post,
                        canDelete = selectedTab == 0 && post.authorId == currentUserId,
                        onOpen = onOpenFeed,
                        onDelete = { onDeletePost(post.id) }
                    )
                }
            }
        }

        if (showEditSheet) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            var editName by remember(profile) { mutableStateOf(profile?.displayName ?: "") }
            var editHandle by remember(profile) { mutableStateOf(profile?.handle ?: "") }
            var editBio by remember(profile) { mutableStateOf(profile?.bio ?: "") }

            ModalBottomSheet(
                onDismissRequest = { showEditSheet = false },
                sheetState = sheetState,
                containerColor = CleanSurface,
                contentColor = InkPrimary
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Edit Profile",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { if (it.length <= 60) editName = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoogleBlue,
                            unfocusedBorderColor = CleanDivider,
                            focusedTextColor = InkPrimary,
                            unfocusedTextColor = InkPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editHandle,
                        onValueChange = { if (it.length <= 32) editHandle = it },
                        label = { Text("Handle") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoogleBlue,
                            unfocusedBorderColor = CleanDivider,
                            focusedTextColor = InkPrimary,
                            unfocusedTextColor = InkPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editBio,
                        onValueChange = { if (it.length <= 240) editBio = it },
                        label = { Text("Bio") },
                        minLines = 2,
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoogleBlue,
                            unfocusedBorderColor = CleanDivider,
                            focusedTextColor = InkPrimary,
                            unfocusedTextColor = InkPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showEditSheet = false },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, CleanDivider),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = InkPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                onUpdateProfile(editName, editHandle, editBio)
                                showEditSheet = false
                            },
                            enabled = editName.isNotBlank(),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = GoogleBlue, contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_profile_button")
                        ) {
                            Text("Save", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CleanBackground,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, CleanDivider),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ProfilePostRow(
    post: FeedPost,
    canDelete: Boolean,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val (icon, accent) = when (post.resolvedMediaType) {
        MediaType.GAME -> Icons.Filled.SportsEsports to GoogleGreen
        MediaType.VIDEO -> Icons.Filled.Videocam to TikTokRose
        MediaType.IMAGE -> Icons.Filled.Image to GoogleBlue
    }

    Surface(
        color = CleanSurface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, CleanDivider),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "#${post.channelSlug}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoogleBlue
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = TikTokRose,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = post.likesCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                    if (post.resolvedMediaType == MediaType.GAME) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = GoogleAmber,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = post.highScore.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = InkPrimary
                            )
                        }
                    }
                }
            }

            if (canDelete) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_post),
                        tint = GoogleRed
                    )
                }
            }
        }
    }
}
