package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Channel
import com.example.data.model.GameType
import com.example.data.model.MediaType
import com.example.data.model.UiState
import com.example.ui.components.ImagePostRenderer
import com.example.ui.components.PlayPulseAccents
import com.example.ui.components.compressImageUriToDataUri
import com.example.ui.components.copyVideoUriToInternalStorage
import com.example.ui.theme.CleanBackground
import com.example.ui.theme.CleanDivider
import com.example.ui.theme.CleanSurface
import com.example.ui.theme.CleanSurfaceAlt
import com.example.ui.theme.GoogleBlue
import com.example.ui.theme.GoogleBlueSoft
import com.example.ui.theme.GoogleGreen
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.TikTokRose

@Composable
fun CreatePostScreen(
    channelsState: UiState<List<Channel>>,
    onPublishPost: (
        channel: Channel,
        mediaType: MediaType,
        title: String,
        caption: String,
        gameType: GameType?,
        difficulty: Int,
        accentIndex: Int,
        mediaUrl: String?,
        imageData: String?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val channels = (channelsState as? UiState.Success)?.data ?: emptyList()

    var selectedType by remember { mutableStateOf(MediaType.GAME) }
    var title by remember { mutableStateOf("") }
    var caption by remember { mutableStateOf("") }
    var selectedChannelId by remember(channels) {
        mutableStateOf(channels.firstOrNull()?.id ?: "")
    }

    // Game specific
    var selectedGameType by remember { mutableStateOf(GameType.PULSE_DASH) }
    var difficulty by remember { mutableIntStateOf(2) }
    var accentIndex by remember { mutableIntStateOf(0) }

    // Video / Image specific
    var videoUrl by remember { mutableStateOf("") }
    var pickedVideoName by remember { mutableStateOf<String?>(null) }
    var imageData by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                imageData = compressImageUriToDataUri(context, uri)
            }
        }
    )

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                val copiedPath = copyVideoUriToInternalStorage(context, uri)
                if (copiedPath != null) {
                    videoUrl = copiedPath
                    pickedVideoName = uri.lastPathSegment ?: "Selected Video Clip"
                }
            }
        }
    )

    val selectedChannel = channels.firstOrNull { it.id == selectedChannelId } ?: channels.firstOrNull()

    Column(
        modifier = modifier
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
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.create_title),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )
                Text(
                    text = stringResource(R.string.create_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            }
        }
        HorizontalDivider(color = CleanDivider)

        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Format Selector (Game | Video | Image)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        Triple(MediaType.GAME, Icons.Filled.SportsEsports, GoogleGreen),
                        Triple(MediaType.VIDEO, Icons.Filled.Videocam, TikTokRose),
                        Triple(MediaType.IMAGE, Icons.Filled.Image, GoogleBlue)
                    ).forEach { (type, icon, accent) ->
                        val selected = selectedType == type
                        Surface(
                            onClick = { selectedType = type },
                            shape = MaterialTheme.shapes.medium,
                            color = if (selected) GoogleBlueSoft else CleanSurface,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) GoogleBlue else CleanDivider
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("create_type_${type.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(icon, contentDescription = null, tint = if (selected) GoogleBlue else accent)
                                Text(
                                    text = when (type) {
                                        MediaType.GAME -> "Game"
                                        MediaType.VIDEO -> "Video"
                                        MediaType.IMAGE -> "Image"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = if (selected) GoogleBlue else InkPrimary
                                )
                            }
                        }
                    }
                }

                // Details Card
                Surface(
                    color = CleanSurface,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, CleanDivider)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { if (it.length <= 80) title = it },
                            label = { Text("Title") },
                            placeholder = {
                                Text(
                                    when (selectedType) {
                                        MediaType.GAME -> "e.g. Hyper Gate Gauntlet"
                                        MediaType.VIDEO -> "e.g. Zero-Damage Boss Clear"
                                        MediaType.IMAGE -> "e.g. Concept Arena Art"
                                    },
                                    color = InkMuted
                                )
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoogleBlue,
                                unfocusedBorderColor = CleanDivider,
                                focusedTextColor = InkPrimary,
                                unfocusedTextColor = InkPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_title_input")
                        )

                        OutlinedTextField(
                            value = caption,
                            onValueChange = { if (it.length <= 400) caption = it },
                            label = { Text("Caption / Challenge Prompt") },
                            placeholder = { Text("Share tips, rules, or story behind this post...", color = InkMuted) },
                            minLines = 2,
                            maxLines = 4,
                            shape = MaterialTheme.shapes.medium,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoogleBlue,
                                unfocusedBorderColor = CleanDivider,
                                focusedTextColor = InkPrimary,
                                unfocusedTextColor = InkPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_caption_input")
                        )
                    }
                }

                // Type-specific Studio Controls
                when (selectedType) {
                    MediaType.GAME -> {
                        Surface(
                            color = CleanSurface,
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(1.dp, CleanDivider)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Game Engine",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = InkPrimary
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GameType.entries.forEach { engine ->
                                        val selected = selectedGameType == engine
                                        Surface(
                                            onClick = { selectedGameType = engine },
                                            shape = MaterialTheme.shapes.medium,
                                            color = if (selected) GoogleBlueSoft else CleanBackground,
                                            border = BorderStroke(1.dp, if (selected) GoogleBlue else CleanDivider),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("engine_${engine.name.lowercase()}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = engine.displayName,
                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                        color = if (selected) GoogleBlue else InkPrimary
                                                    )
                                                    Text(
                                                        text = engine.tagline,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = InkSecondary
                                                    )
                                                }
                                                if (selected) {
                                                    Icon(Icons.Filled.Check, contentDescription = null, tint = GoogleBlue)
                                                }
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = "Difficulty",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = InkPrimary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    listOf(1 to "Chill", 2 to "Standard", 3 to "Hyper").forEach { (lvl, label) ->
                                        val selected = difficulty == lvl
                                        Surface(
                                            onClick = { difficulty = lvl },
                                            shape = CircleShape,
                                            color = if (selected) GoogleBlueSoft else CleanBackground,
                                            border = BorderStroke(1.dp, if (selected) GoogleBlue else CleanDivider),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(vertical = 10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (selected) GoogleBlue else InkSecondary
                                                )
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = "Stage Accent Theme",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = InkPrimary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
                            }
                        }
                    }

                    MediaType.VIDEO -> {
                        Surface(
                            color = CleanSurface,
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(1.dp, CleanDivider)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        videoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, GoogleBlue),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoogleBlue),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("pick_video_button")
                                ) {
                                    Icon(Icons.Filled.VideoLibrary, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(pickedVideoName ?: "Pick Video from Device")
                                }

                                OutlinedTextField(
                                    value = videoUrl,
                                    onValueChange = { if (it.length <= 1000) videoUrl = it },
                                    label = { Text("Or Paste MP4 / Stream URL") },
                                    placeholder = { Text("https://...", color = InkMuted) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = GoogleBlue,
                                        unfocusedBorderColor = CleanDivider,
                                        focusedTextColor = InkPrimary,
                                        unfocusedTextColor = InkPrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("video_url_input")
                                )
                            }
                        }
                    }

                    MediaType.IMAGE -> {
                        Surface(
                            color = CleanSurface,
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(1.dp, CleanDivider)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (imageData != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(220.dp)
                                            .clip(MaterialTheme.shapes.medium)
                                    ) {
                                        ImagePostRenderer(imageData = imageData, title = title)
                                    }
                                }

                                Button(
                                    onClick = {
                                        imagePicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GoogleBlueSoft,
                                        contentColor = GoogleBlue
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("pick_image_button")
                                ) {
                                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (imageData == null) "Select Photo from Gallery" else "Change Photo")
                                }

                                Text(
                                    text = "Or pick a showcase art preset:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = { imageData = "drawable://img_showcase_cyber" },
                                        border = BorderStroke(1.dp, CleanDivider),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = InkPrimary),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Cyber Rooftop")
                                    }
                                    OutlinedButton(
                                        onClick = { imageData = "drawable://img_showcase_pixel" },
                                        border = BorderStroke(1.dp, CleanDivider),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = InkPrimary),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Pixel Island")
                                    }
                                }
                            }
                        }
                    }
                }

                // Community Channel Tagging
                if (channels.isNotEmpty()) {
                    Text(
                        text = "Post to Community Channel",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = InkPrimary
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(channels, key = { it.id }) { ch ->
                            val selected = selectedChannel?.id == ch.id
                            Surface(
                                onClick = { selectedChannelId = ch.id },
                                shape = CircleShape,
                                color = if (selected) GoogleBlueSoft else CleanSurface,
                                border = BorderStroke(1.dp, if (selected) GoogleBlue else CleanDivider)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Tag,
                                        contentDescription = null,
                                        tint = if (selected) GoogleBlue else InkSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = ch.slug,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) GoogleBlue else InkPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                val canPublish = title.trim().isNotEmpty() && selectedChannel != null && when (selectedType) {
                    MediaType.GAME -> true
                    MediaType.VIDEO -> videoUrl.isNotBlank()
                    MediaType.IMAGE -> !imageData.isNullOrBlank()
                }

                Button(
                    onClick = {
                        val ch = selectedChannel ?: return@Button
                        onPublishPost(
                            ch,
                            selectedType,
                            title,
                            caption,
                            if (selectedType == MediaType.GAME) selectedGameType else null,
                            difficulty,
                            accentIndex,
                            if (selectedType == MediaType.VIDEO) videoUrl.trim() else null,
                            if (selectedType == MediaType.IMAGE) imageData else null
                        )
                        title = ""
                        caption = ""
                    },
                    enabled = canPublish,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoogleBlue,
                        contentColor = Color.White,
                        disabledContainerColor = CleanSurfaceAlt,
                        disabledContentColor = InkMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("publish_post_button")
                ) {
                    Icon(Icons.Filled.Publish, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_publish_feed),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
