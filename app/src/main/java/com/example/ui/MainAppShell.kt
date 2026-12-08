package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.repository.PlayPulseRepository
import com.example.ui.screens.ChannelsHubScreen
import com.example.ui.screens.CreatePostScreen
import com.example.ui.screens.ForYouFeedScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.CleanBackground
import com.example.ui.theme.CleanDivider
import com.example.ui.theme.CleanSurface
import com.example.ui.theme.GoogleBlue
import com.example.ui.theme.GoogleBlueSoft
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.StageDark
import com.example.ui.theme.StageSurface
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_FOR_YOU = "for_you"
const val ROUTE_CHANNELS = "channels"
const val ROUTE_CREATE = "create"
const val ROUTE_PROFILE = "profile"

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val PlayPulseTabs = listOf(
    NavTab(ROUTE_FOR_YOU, "For You", Icons.Filled.SmartDisplay, Icons.Outlined.SmartDisplay),
    NavTab(ROUTE_CHANNELS, "Channels", Icons.Filled.Forum, Icons.Outlined.Forum),
    NavTab(ROUTE_CREATE, "Post", Icons.Filled.AddBox, Icons.Outlined.AddBox),
    NavTab(ROUTE_PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun MainAppShell(
    currentUser: FirebaseUser
) {
    val currentUserId = currentUser.uid
    val viewModel: PlayPulseViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                PlayPulseViewModel(PlayPulseRepository(db), currentUser)
            }
        }
    )

    val postsState by viewModel.postsState.collectAsStateWithLifecycle()
    val channelsState by viewModel.channelsState.collectAsStateWithLifecycle()
    val myProfile by viewModel.myProfile.collectAsStateWithLifecycle()
    val likedPostIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val bookmarkedPostIds by viewModel.bookmarkedPostIds.collectAsStateWithLifecycle()
    val joinedChannelIds by viewModel.joinedChannelIds.collectAsStateWithLifecycle()
    val selectedChannelId by viewModel.selectedChannelId.collectAsStateWithLifecycle()
    val channelMessages by viewModel.selectedChannelMessages.collectAsStateWithLifecycle()
    val channelMembers by viewModel.selectedChannelMembers.collectAsStateWithLifecycle()
    val activeCommentsPostId by viewModel.activeCommentsPostId.collectAsStateWithLifecycle()
    val activeComments by viewModel.activeComments.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.actionMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_FOR_YOU
    val isFeedStage = currentRoute == ROUTE_FOR_YOU

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = if (isFeedStage) StageDark else CleanBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    val barBg = if (isFeedStage) StageDark else CleanSurface
                    val barDivider = if (isFeedStage) Color.White.copy(alpha = 0.1f) else CleanDivider
                    Column(modifier = Modifier.background(barBg)) {
                        HorizontalDivider(thickness = 1.dp, color = barDivider)
                        NavigationBar(
                            containerColor = barBg,
                            contentColor = if (isFeedStage) Color.White else GoogleBlue,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            PlayPulseTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = if (isFeedStage) {
                                        NavigationBarItemDefaults.colors(
                                            selectedIconColor = Color.White,
                                            selectedTextColor = Color.White,
                                            indicatorColor = StageSurface,
                                            unselectedIconColor = Color.White.copy(alpha = 0.55f),
                                            unselectedTextColor = Color.White.copy(alpha = 0.55f)
                                        )
                                    } else {
                                        NavigationBarItemDefaults.colors(
                                            selectedIconColor = GoogleBlue,
                                            selectedTextColor = GoogleBlue,
                                            indicatorColor = GoogleBlueSoft,
                                            unselectedIconColor = InkSecondary,
                                            unselectedTextColor = InkSecondary
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = CleanSurface,
                        contentColor = GoogleBlue,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        PlayPulseTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = GoogleBlue,
                                    selectedTextColor = GoogleBlue,
                                    indicatorColor = GoogleBlueSoft,
                                    unselectedIconColor = InkSecondary,
                                    unselectedTextColor = InkSecondary
                                ),
                                modifier = Modifier.testTag("rail_tab_${tab.route}")
                            )
                        }
                    }
                    VerticalDivider(thickness = 1.dp, color = CleanDivider)
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_FOR_YOU,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(ROUTE_FOR_YOU) {
                            ForYouFeedScreen(
                                postsState = postsState,
                                likedPostIds = likedPostIds,
                                bookmarkedPostIds = bookmarkedPostIds,
                                activeCommentsPostId = activeCommentsPostId,
                                comments = activeComments,
                                onToggleLike = viewModel::toggleLike,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onOpenComments = viewModel::openComments,
                                onAddComment = viewModel::addComment,
                                onGameCompleted = viewModel::recordGameScore,
                                onOpenChannel = { chId ->
                                    viewModel.openChannel(chId)
                                    navigateTab(ROUTE_CHANNELS)
                                },
                                onOpenCreate = { navigateTab(ROUTE_CREATE) }
                            )
                        }

                        composable(ROUTE_CHANNELS) {
                            ChannelsHubScreen(
                                channelsState = channelsState,
                                postsState = postsState,
                                joinedChannelIds = joinedChannelIds,
                                selectedChannelId = selectedChannelId,
                                channelMessages = channelMessages,
                                channelMembers = channelMembers,
                                onSelectChannel = viewModel::openChannel,
                                onToggleJoinChannel = viewModel::toggleJoinChannel,
                                onCreateChannel = { name, desc, cat, accent ->
                                    viewModel.createChannel(name, desc, cat, accent) { newId ->
                                        viewModel.openChannel(newId)
                                    }
                                },
                                onSendMessage = { chId, body ->
                                    viewModel.sendChannelMessage(chId, body)
                                },
                                onNavigateToFeed = { navigateTab(ROUTE_FOR_YOU) }
                            )
                        }

                        composable(ROUTE_CREATE) {
                            CreatePostScreen(
                                channelsState = channelsState,
                                onPublishPost = { ch, type, title, caption, gameType, diff, accent, mediaUrl, imgData ->
                                    viewModel.createPost(
                                        channel = ch,
                                        mediaType = type,
                                        title = title,
                                        caption = caption,
                                        gameType = gameType,
                                        gameDifficulty = diff,
                                        gameAccentIndex = accent,
                                        mediaUrl = mediaUrl,
                                        imageData = imgData,
                                        onCreated = { navigateTab(ROUTE_FOR_YOU) }
                                    )
                                }
                            )
                        }

                        composable(ROUTE_PROFILE) {
                            ProfileScreen(
                                currentUserId = currentUserId,
                                profile = myProfile,
                                postsState = postsState,
                                bookmarkedPostIds = bookmarkedPostIds,
                                joinedChannelIds = joinedChannelIds,
                                onUpdateProfile = { name, handle, bio ->
                                    viewModel.updateProfile(name, handle, bio)
                                },
                                onDeletePost = viewModel::deletePost,
                                onOpenFeed = { navigateTab(ROUTE_FOR_YOU) }
                            )
                        }
                    }
                }
            }
        }
    }
}
