package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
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
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Channel
import com.example.data.model.ChannelMember
import com.example.data.model.ChannelMessage
import com.example.data.model.FeedPost
import com.example.data.model.MediaType
import com.example.data.model.UiState
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.PlayPulseAccents
import com.example.ui.components.accentAt
import com.example.ui.theme.CleanBackground
import com.example.ui.theme.CleanDivider
import com.example.ui.theme.CleanSurface
import com.example.ui.theme.CleanSurfaceAlt
import com.example.ui.theme.GoogleAmber
import com.example.ui.theme.GoogleBlue
import com.example.ui.theme.GoogleBlueSoft
import com.example.ui.theme.GoogleGreen
import com.example.ui.theme.GoogleGreenSoft
import com.example.ui.theme.GoogleRed
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import kotlin.math.abs

@Composable
fun ChannelsHubScreen(
    channelsState: UiState<List<Channel>>,
    postsState: UiState<List<FeedPost>>,
    joinedChannelIds: Set<String>,
    selectedChannelId: String?,
    channelMessages: List<ChannelMessage>,
    channelMembers: List<ChannelMember>,
    onSelectChannel: (String?) -> Unit,
    onToggleJoinChannel: (Channel) -> Unit,
    onCreateChannel: (name: String, desc: String, category: String, accentIdx: Int) -> Unit,
    onSendMessage: (channelId: String, body: String) -> Unit,
    onNavigateToFeed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateSheet by remember { mutableStateOf(false) }

    val allChannels = (channelsState as? UiState.Success)?.data ?: emptyList()
    val allPosts = (postsState as? UiState.Success)?.data ?: emptyList()
    val selectedChannel = allChannels.firstOrNull { it.id == selectedChannelId }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(CleanBackground)
    ) {
        val isWide = maxWidth >= 780.dp

        if (isWide) {
            // Canonical List-Detail Layout for Tablets / Foldables (Google Workspace style)
            Row(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(0.44f)) {
                    ChannelsDirectoryList(
                        channelsState = channelsState,
                        joinedChannelIds = joinedChannelIds,
                        selectedChannelId = selectedChannelId,
                        onSelectChannel = { onSelectChannel(it) },
                        onToggleJoin = onToggleJoinChannel,
                        onOpenCreate = { showCreateSheet = true }
                    )
                }
                VerticalDivider(modifier = Modifier.fillMaxHeight(), color = CleanDivider)
                Box(
                    modifier = Modifier
                        .weight(0.56f)
                        .fillMaxSize()
                        .background(CleanSurface)
                ) {
                    if (selectedChannel != null) {
                        ChannelDetailPane(
                            channel = selectedChannel,
                            isJoined = joinedChannelIds.contains(selectedChannel.id),
                            messages = channelMessages,
                            members = channelMembers,
                            channelPosts = allPosts.filter { it.channelId == selectedChannel.id },
                            showBack = false,
                            onBack = { onSelectChannel(null) },
                            onToggleJoin = { onToggleJoinChannel(selectedChannel) },
                            onSendMessage = { msg -> onSendMessage(selectedChannel.id, msg) },
                            onPlayPostClick = onNavigateToFeed
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Forum,
                                    contentDescription = null,
                                    tint = InkMuted,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "Select a community channel to open the workspace",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }
            }
        } else {
            if (selectedChannel != null) {
                BackHandler { onSelectChannel(null) }
                ChannelDetailPane(
                    channel = selectedChannel,
                    isJoined = joinedChannelIds.contains(selectedChannel.id),
                    messages = channelMessages,
                    members = channelMembers,
                    channelPosts = allPosts.filter { it.channelId == selectedChannel.id },
                    showBack = true,
                    onBack = { onSelectChannel(null) },
                    onToggleJoin = { onToggleJoinChannel(selectedChannel) },
                    onSendMessage = { msg -> onSendMessage(selectedChannel.id, msg) },
                    onPlayPostClick = onNavigateToFeed
                )
            } else {
                ChannelsDirectoryList(
                    channelsState = channelsState,
                    joinedChannelIds = joinedChannelIds,
                    selectedChannelId = null,
                    onSelectChannel = { onSelectChannel(it) },
                    onToggleJoin = onToggleJoinChannel,
                    onOpenCreate = { showCreateSheet = true }
                )
            }
        }

        if (showCreateSheet) {
            CreateChannelBottomSheet(
                onDismiss = { showCreateSheet = false },
                onCreate = { name, desc, cat, accent ->
                    onCreateChannel(name, desc, cat, accent)
                    showCreateSheet = false
                }
            )
        }
    }
}

@Composable
private fun ChannelsDirectoryList(
    channelsState: UiState<List<Channel>>,
    joinedChannelIds: Set<String>,
    selectedChannelId: String?,
    onSelectChannel: (String) -> Unit,
    onToggleJoin: (Channel) -> Unit,
    onOpenCreate: () -> Unit
) {
    var searchCategory by remember { mutableStateOf("All") }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp)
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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.channels_title),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary
                            )
                            Text(
                                text = stringResource(R.string.channels_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary
                            )
                        }

                        // Framed subtle community banner
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CleanDivider),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_channel_banner_arcade_1796686512132),
                                    contentDescription = stringResource(R.string.cd_channels_banner),
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    Color(0xD90F1115),
                                                    Color(0x550F1115)
                                                )
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .padding(horizontal = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Creator & Player Channels",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Share builds, compare high scores, and chat live",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(color = CleanDivider)
            }

            when (channelsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = GoogleBlue)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Text(
                            text = channelsState.message,
                            color = GoogleRed,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
                is UiState.Success -> {
                    val channels = channelsState.data
                    val categories = listOf("All", "Joined") + channels.map { it.category }.distinct()

                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(categories) { cat ->
                                val selected = searchCategory == cat
                                Surface(
                                    onClick = { searchCategory = cat },
                                    shape = CircleShape,
                                    color = if (selected) GoogleBlueSoft else CleanSurface,
                                    border = BorderStroke(1.dp, if (selected) GoogleBlue else CleanDivider)
                                ) {
                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                        ),
                                        color = if (selected) GoogleBlue else InkSecondary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    val filtered = when (searchCategory) {
                        "All" -> channels
                        "Joined" -> channels.filter { joinedChannelIds.contains(it.id) }
                        else -> channels.filter { it.category == searchCategory }
                    }

                    items(filtered, key = { it.id }) { channel ->
                        ChannelDirectoryCard(
                            channel = channel,
                            isJoined = joinedChannelIds.contains(channel.id),
                            isSelected = channel.id == selectedChannelId,
                            onClick = { onSelectChannel(channel.id) },
                            onToggleJoin = { onToggleJoin(channel) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onOpenCreate,
            containerColor = GoogleBlue,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 3.dp),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("create_channel_fab")
        ) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_create_channel))
        }
    }
}

@Composable
private fun ChannelDirectoryCard(
    channel: Channel,
    isJoined: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onToggleJoin: () -> Unit
) {
    val accent = accentAt(channel.accentIndex.toInt())
    Surface(
        color = if (isSelected) GoogleBlueSoft.copy(alpha = 0.35f) else CleanSurface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) GoogleBlue else CleanDivider
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("channel_card_${channel.id}")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Tag,
                    contentDescription = null,
                    tint = accent.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = channel.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        color = CleanSurfaceAlt,
                        shape = CircleShape
                    ) {
                        Text(
                            text = channel.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = channel.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "#${channel.slug}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent.primary
                    )
                    Text(
                        text = "${channel.membersCount} members",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted
                    )
                }
            }

            OutlinedButton(
                onClick = onToggleJoin,
                shape = CircleShape,
                border = BorderStroke(1.dp, if (isJoined) GoogleGreen else GoogleBlue),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isJoined) GoogleGreenSoft else Color.Transparent,
                    contentColor = if (isJoined) GoogleGreen else GoogleBlue
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(40.dp)
                    .testTag("join_channel_button_${channel.id}")
            ) {
                if (isJoined) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Joined", style = MaterialTheme.typography.labelMedium)
                } else {
                    Text("Join", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun ChannelDetailPane(
    channel: Channel,
    isJoined: Boolean,
    messages: List<ChannelMessage>,
    members: List<ChannelMember>,
    channelPosts: List<FeedPost>,
    showBack: Boolean,
    onBack: () -> Unit,
    onToggleJoin: () -> Unit,
    onSendMessage: (String) -> Unit,
    onPlayPostClick: () -> Unit
) {
    val accent = accentAt(channel.accentIndex.toInt())
    var tabIndex by remember { mutableIntStateOf(0) }
    var draftMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CleanBackground)
    ) {
        // Clean Corporate Header
        Surface(
            color = CleanSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (showBack) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("channel_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = InkPrimary
                                )
                            }
                        }
                        Column {
                            Text(
                                text = channel.name,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "#${channel.slug} · ${channel.membersCount} members",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent.primary
                            )
                        }
                    }

                    Button(
                        onClick = onToggleJoin,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isJoined) GoogleGreenSoft else GoogleBlue,
                            contentColor = if (isJoined) GoogleGreen else Color.White
                        ),
                        modifier = Modifier.height(42.dp)
                    ) {
                        Text(if (isJoined) "Joined" else "Join Channel")
                    }
                }

                if (channel.description.isNotBlank()) {
                    Text(
                        text = channel.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
            }
        }

        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = CleanSurface,
            contentColor = GoogleBlue,
            divider = { HorizontalDivider(color = CleanDivider) },
            indicator = { tabPositions ->
                if (tabIndex < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[tabIndex]),
                        color = GoogleBlue
                    )
                }
            }
        ) {
            Tab(
                selected = tabIndex == 0,
                onClick = { tabIndex = 0 },
                selectedContentColor = GoogleBlue,
                unselectedContentColor = InkSecondary,
                text = { Text("Chat") },
                icon = { Icon(Icons.Filled.Forum, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = tabIndex == 1,
                onClick = { tabIndex = 1 },
                selectedContentColor = GoogleBlue,
                unselectedContentColor = InkSecondary,
                text = { Text("Posts (${channelPosts.size})") },
                icon = { Icon(Icons.Filled.SportsEsports, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = tabIndex == 2,
                onClick = { tabIndex = 2 },
                selectedContentColor = GoogleBlue,
                unselectedContentColor = InkSecondary,
                text = { Text("Members (${members.size})") },
                icon = { Icon(Icons.Filled.Group, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
        }

        when (tabIndex) {
            0 -> {
                Column(modifier = Modifier.weight(1f)) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (messages.isEmpty()) {
                            item {
                                Text(
                                    text = "No messages yet. Start the conversation in #${channel.slug}!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary
                                )
                            }
                        } else {
                            items(messages, key = { it.id }) { msg ->
                                Surface(
                                    color = CleanSurface,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, CleanDivider)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CreatorAvatar(
                                            displayName = msg.authorName,
                                            colorIndex = abs(msg.authorId.hashCode()) % 6,
                                            sizeDp = 36
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = msg.authorName,
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = InkPrimary
                                                )
                                                Text(
                                                    text = "@${msg.authorHandle}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = GoogleBlue
                                                )
                                            }
                                            Text(
                                                text = msg.body,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = InkPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = CleanDivider)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CleanSurface)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draftMessage,
                            onValueChange = { if (it.length <= 500) draftMessage = it },
                            placeholder = { Text("Message #${channel.slug}", color = InkMuted) },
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
                                .testTag("channel_message_input")
                        )
                        IconButton(
                            onClick = {
                                if (draftMessage.isNotBlank()) {
                                    onSendMessage(draftMessage)
                                    draftMessage = ""
                                }
                            },
                            enabled = draftMessage.isNotBlank(),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (draftMessage.isNotBlank()) GoogleBlue else CleanSurfaceAlt)
                                .testTag("send_channel_message_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = stringResource(R.string.cd_send_message),
                                tint = if (draftMessage.isNotBlank()) Color.White else InkMuted
                            )
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (channelPosts.isEmpty()) {
                        item {
                            Text(
                                text = "No posts tagged in #${channel.slug} yet. Create one from the Create tab!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary
                            )
                        }
                    } else {
                        items(channelPosts, key = { it.id }) { post ->
                            Surface(
                                color = CleanSurface,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, CleanDivider),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onPlayPostClick)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(GoogleBlueSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.SportsEsports,
                                            contentDescription = null,
                                            tint = GoogleBlue
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = post.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = "@${post.authorHandle} · ${post.resolvedMediaType.label}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkSecondary
                                        )
                                    }
                                    if (post.resolvedMediaType == MediaType.GAME && post.highScore > 0L) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.EmojiEvents,
                                                contentDescription = null,
                                                tint = GoogleAmber,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = post.highScore.toString(),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = InkPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(members, key = { it.userId }) { member ->
                        Surface(
                            color = CleanSurface,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, CleanDivider)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CreatorAvatar(
                                    displayName = member.displayName,
                                    colorIndex = abs(member.userId.hashCode()) % 6,
                                    sizeDp = 40
                                )
                                Column {
                                    Text(
                                        text = member.displayName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "@${member.handle}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoogleBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateChannelBottomSheet(
    onDismiss: () -> Unit,
    onCreate: (name: String, desc: String, category: String, accentIdx: Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Arcade") }
    var accentIndex by remember { mutableIntStateOf(0) }

    val categories = listOf("Arcade", "Speedruns", "Indie Art", "Esports", "Clips")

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
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Create Community Channel",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary
            )

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 50) name = it },
                label = { Text("Channel Name") },
                placeholder = { Text("e.g. Retro Shmups") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoogleBlue,
                    unfocusedBorderColor = CleanDivider,
                    focusedTextColor = InkPrimary,
                    unfocusedTextColor = InkPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("channel_name_input")
            )

            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= 280) description = it },
                label = { Text("Description") },
                placeholder = { Text("What do members play and post here?") },
                minLines = 2,
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoogleBlue,
                    unfocusedBorderColor = CleanDivider,
                    focusedTextColor = InkPrimary,
                    unfocusedTextColor = InkPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("channel_desc_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    val selected = category == cat
                    Surface(
                        onClick = { category = cat },
                        shape = CircleShape,
                        color = if (selected) GoogleBlueSoft else CleanSurfaceAlt,
                        border = BorderStroke(1.dp, if (selected) GoogleBlue else CleanDivider)
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) GoogleBlue else InkSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PlayPulseAccents.forEachIndexed { idx, style ->
                    val selected = accentIndex == idx
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(style.primary)
                            .clickable { accentIndex = idx },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Button(
                onClick = { onCreate(name, description, category, accentIndex) },
                enabled = name.trim().length >= 2,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = GoogleBlue, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_create_channel_button")
            ) {
                Text("Create Channel", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
            }
        }
    }
}
