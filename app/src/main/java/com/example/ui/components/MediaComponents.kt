package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.annotation.OptIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.GoogleAmber
import com.example.ui.theme.GoogleBlue
import com.example.ui.theme.GoogleGreen
import com.example.ui.theme.GoogleRed
import com.example.ui.theme.StageDark
import com.example.ui.theme.StageSurface
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

data class AccentStyle(
    val primary: Color,
    val secondary: Color,
    val label: String
)

val PlayPulseAccents = listOf(
    AccentStyle(GoogleBlue, Color(0xFF4285F4), "Google Blue"),
    AccentStyle(Color(0xFF5E35B1), Color(0xFF7E57C2), "Deep Indigo"),
    AccentStyle(GoogleGreen, Color(0xFF34A853), "Emerald"),
    AccentStyle(GoogleAmber, Color(0xFFFB8C00), "Amber"),
    AccentStyle(Color(0xFF00897B), Color(0xFF26A69A), "Teal"),
    AccentStyle(GoogleRed, Color(0xFFE53935), "Crimson")
)

fun accentAt(index: Int): AccentStyle =
    PlayPulseAccents[index.coerceIn(0, PlayPulseAccents.lastIndex)]

fun formatCompactCount(count: Long): String = when {
    count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000f)
    count >= 1_000 -> String.format("%.1fK", count / 1_000f)
    else -> count.toString()
}

@Composable
fun CreatorAvatar(
    displayName: String,
    colorIndex: Int,
    sizeDp: Int = 40,
    modifier: Modifier = Modifier
) {
    val style = accentAt(colorIndex)
    val initial = displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(style.primary, style.secondary))),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = if (sizeDp >= 56) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleSmall,
            color = Color.White
        )
    }
}

@Composable
fun ImagePostRenderer(
    imageData: String?,
    title: String,
    modifier: Modifier = Modifier
) {
    when {
        imageData == "drawable://img_showcase_cyber" -> {
            Image(
                painter = painterResource(id = R.drawable.img_showcase_cyber_1796686511339),
                contentDescription = title,
                modifier = modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        imageData == "drawable://img_showcase_pixel" -> {
            Image(
                painter = painterResource(id = R.drawable.img_showcase_pixel_1796686512013),
                contentDescription = title,
                modifier = modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        !imageData.isNullOrBlank() && imageData.startsWith("data:image") -> {
            val bitmap = remember(imageData) {
                try {
                    val base64Part = imageData.substringAfter("base64,", "")
                    val bytes = Base64.decode(base64Part, Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                } catch (_: Exception) {
                    null
                }
            }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = title,
                    modifier = modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                MediaFallbackCard(title = title, subtitle = "Image preview unavailable", modifier = modifier)
            }
        }
        !imageData.isNullOrBlank() -> {
            AsyncImage(
                model = imageData,
                contentDescription = title,
                modifier = modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        else -> {
            MediaFallbackCard(title = title, subtitle = "No image attached", modifier = modifier)
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun VideoPostPlayer(
    mediaUrl: String?,
    title: String,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isMuted by remember { mutableStateOf(false) }
    var isManuallyPaused by remember { mutableStateOf(false) }
    var hasError by remember(mediaUrl) { mutableStateOf(mediaUrl.isNullOrBlank()) }

    if (mediaUrl.isNullOrBlank() || hasError) {
        MediaFallbackCard(
            title = title,
            subtitle = if (mediaUrl.isNullOrBlank()) "Video source not set" else "Unable to play this video clip",
            modifier = modifier
        )
        return
    }

    val exoPlayer = remember(mediaUrl) {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
            setMediaItem(MediaItem.fromUri(mediaUrl))
            prepare()
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                hasError = true
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(isActive, isManuallyPaused, isMuted) {
        exoPlayer.volume = if (isMuted) 0f else 1f
        if (isActive && !isManuallyPaused) {
            exoPlayer.playWhenReady = true
            exoPlayer.play()
        } else {
            exoPlayer.playWhenReady = false
            exoPlayer.pause()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StageDark)
            .clickable { isManuallyPaused = !isManuallyPaused }
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                }
            },
            update = { view ->
                view.player = exoPlayer
            },
            modifier = Modifier.fillMaxSize()
        )

        if (isManuallyPaused) {
            Surface(
                color = StageDark.copy(alpha = 0.72f),
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = stringResource(R.string.cd_resume_video),
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }

        IconButton(
            onClick = { isMuted = !isMuted },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 84.dp, end = 16.dp)
                .size(48.dp)
                .clip(CircleShape)
                .background(StageDark.copy(alpha = 0.6f))
                .testTag("video_mute_button")
        ) {
            Icon(
                imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = if (isMuted) "Unmute video" else "Mute video",
                tint = Color.White
            )
        }
    }
}

@Composable
private fun MediaFallbackCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(listOf(StageSurface, StageDark))
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.BrokenImage,
                contentDescription = null,
                tint = GoogleBlue,
                modifier = Modifier.size(48.dp)
            )
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

fun compressImageUriToDataUri(context: Context, uri: Uri): String? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val original = BitmapFactory.decodeStream(stream) ?: return null
            val maxDim = 720f
            val scale = minOf(1f, maxDim / maxOf(original.width, original.height))
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    original,
                    (original.width * scale).toInt().coerceAtLeast(1),
                    (original.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                original
            }
            val out = ByteArrayOutputStream()
            var quality = 78
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            while (out.size() > 210_000 && quality > 35) {
                out.reset()
                quality -= 12
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            }
            val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            "data:image/jpeg;base64,$encoded"
        }
    } catch (_: Exception) {
        null
    }
}

fun copyVideoUriToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val dir = File(context.filesDir, "clips").apply { mkdirs() }
        val target = File(dir, "clip_${System.currentTimeMillis()}.mp4")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(target).use { output ->
                input.copyTo(output)
            }
        } ?: return null
        Uri.fromFile(target).toString()
    } catch (_: Exception) {
        null
    }
}
