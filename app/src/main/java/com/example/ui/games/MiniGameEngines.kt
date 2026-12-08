package com.example.ui.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GameType
import com.example.ui.components.accentAt
import com.example.ui.theme.CleanDivider
import com.example.ui.theme.CleanSurface
import com.example.ui.theme.GoogleAmber
import com.example.ui.theme.GoogleAmberSoft
import com.example.ui.theme.GoogleGreen
import com.example.ui.theme.GoogleRed
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.StageDark
import com.example.ui.theme.StageSurface
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private enum class GameRunState {
    ATTRACT,
    PLAYING,
    GAME_OVER
}

@Composable
fun PlayableGameCard(
    postId: String,
    title: String,
    gameType: GameType,
    difficulty: Int,
    accentIndex: Int,
    highScore: Long,
    topScorerName: String?,
    isPageActive: Boolean,
    onPlayModeChanged: (Boolean) -> Unit,
    onGameCompleted: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = accentAt(accentIndex)
    var runState by remember(postId) { mutableStateOf(GameRunState.ATTRACT) }
    var currentScore by remember(postId) { mutableIntStateOf(0) }
    var sessionSeed by remember(postId) { mutableIntStateOf(0) }

    LaunchedEffect(isPageActive) {
        if (!isPageActive && runState == GameRunState.PLAYING) {
            runState = GameRunState.ATTRACT
            onPlayModeChanged(false)
        }
    }

    LaunchedEffect(runState) {
        onPlayModeChanged(runState == GameRunState.PLAYING)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        StageSurface,
                        StageDark,
                        Color(0xFF0A0C10)
                    )
                )
            )
    ) {
        // Active Mini-Game Engine Canvas
        when (gameType) {
            GameType.PULSE_DASH -> PulseDashCanvas(
                isPlaying = runState == GameRunState.PLAYING,
                difficulty = difficulty,
                primary = accent.primary,
                secondary = accent.secondary,
                sessionKey = sessionSeed,
                onScoreChanged = { currentScore = it },
                onGameOver = { finalScore ->
                    currentScore = finalScore
                    runState = GameRunState.GAME_OVER
                    onGameCompleted(finalScore)
                }
            )
            GameType.BRICK_BLITZ -> BrickBlitzCanvas(
                isPlaying = runState == GameRunState.PLAYING,
                difficulty = difficulty,
                primary = accent.primary,
                secondary = accent.secondary,
                sessionKey = sessionSeed,
                onScoreChanged = { currentScore = it },
                onGameOver = { finalScore ->
                    currentScore = finalScore
                    runState = GameRunState.GAME_OVER
                    onGameCompleted(finalScore)
                }
            )
            GameType.REFLEX_GRID -> ReflexGridCanvas(
                isPlaying = runState == GameRunState.PLAYING,
                difficulty = difficulty,
                primary = accent.primary,
                secondary = accent.secondary,
                sessionKey = sessionSeed,
                onScoreChanged = { currentScore = it },
                onGameOver = { finalScore ->
                    currentScore = finalScore
                    runState = GameRunState.GAME_OVER
                    onGameCompleted(finalScore)
                }
            )
            GameType.ORBIT_HOP -> OrbitHopCanvas(
                isPlaying = runState == GameRunState.PLAYING,
                difficulty = difficulty,
                primary = accent.primary,
                secondary = accent.secondary,
                sessionKey = sessionSeed,
                onScoreChanged = { currentScore = it },
                onGameOver = { finalScore ->
                    currentScore = finalScore
                    runState = GameRunState.GAME_OVER
                    onGameCompleted(finalScore)
                }
            )
        }

        // Top HUD during Active Play
        if (runState == GameRunState.PLAYING) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 74.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = CleanSurface,
                    shape = CircleShape,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "SCORE",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                        Text(
                            text = currentScore.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            color = accent.primary
                        )
                    }
                }

                IconButton(
                    onClick = { runState = GameRunState.ATTRACT },
                    modifier = Modifier
                        .size(48.dp)
                        .background(CleanSurface, CircleShape)
                        .testTag("exit_game_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_exit_game),
                        tint = InkPrimary
                    )
                }
            }
        }

        // Clean Google Play Instant style Attract Card
        if (runState == GameRunState.ATTRACT) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StageDark.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = CleanSurface,
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 8.dp,
                    modifier = Modifier.padding(horizontal = 32.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = accent.primary.copy(alpha = 0.12f),
                            shape = CircleShape
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SportsEsports,
                                    contentDescription = null,
                                    tint = accent.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = gameType.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent.primary
                                )
                            }
                        }

                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary
                        )

                        Text(
                            text = gameType.controlsHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )

                        if (highScore > 0L) {
                            Surface(
                                color = GoogleAmberSoft,
                                shape = CircleShape
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.EmojiEvents,
                                        contentDescription = null,
                                        tint = GoogleAmber,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Record $highScore" + (if (!topScorerName.isNullOrBlank()) " · $topScorerName" else ""),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkPrimary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                currentScore = 0
                                sessionSeed++
                                runState = GameRunState.PLAYING
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent.primary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("play_game_button_$postId")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_play_now),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }
            }
        }

        // Clean Game Over Card
        if (runState == GameRunState.GAME_OVER) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StageDark.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = CleanSurface,
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 10.dp,
                    modifier = Modifier.padding(horizontal = 36.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (currentScore > highScore) "NEW RECORD" else "RUN COMPLETE",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (currentScore > highScore) GoogleGreen else accent.primary
                        )
                        Text(
                            text = currentScore.toString(),
                            style = MaterialTheme.typography.displaySmall,
                            color = InkPrimary
                        )
                        Text(
                            text = "Channel Best: ${maxOf(highScore, currentScore.toLong())}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    currentScore = 0
                                    sessionSeed++
                                    runState = GameRunState.PLAYING
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent.primary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Play Again")
                            }
                            Button(
                                onClick = { runState = GameRunState.ATTRACT },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CleanDivider,
                                    contentColor = InkPrimary
                                ),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Close")
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// ENGINE 1: PULSE DASH (Neon Gravity Gate Dodger)
// =========================================================================
private data class GateObstacle(var x: Float, val gapY: Float, val gapHeight: Float, var passed: Boolean = false)

@Composable
private fun PulseDashCanvas(
    isPlaying: Boolean,
    difficulty: Int,
    primary: Color,
    secondary: Color,
    sessionKey: Int,
    onScoreChanged: (Int) -> Unit,
    onGameOver: (Int) -> Unit
) {
    var playerY by remember(sessionKey) { mutableFloatStateOf(0.48f) }
    var velocityY by remember(sessionKey) { mutableFloatStateOf(0f) }
    var score by remember(sessionKey) { mutableIntStateOf(0) }
    val gates = remember(sessionKey) {
        mutableStateListOf(
            GateObstacle(0.85f, 0.45f, 0.28f),
            GateObstacle(1.38f, 0.35f, 0.27f),
            GateObstacle(1.90f, 0.58f, 0.27f)
        )
    }
    var attractPhase by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying, sessionKey) {
        if (!isPlaying) {
            var last = 0L
            while (true) {
                withFrameNanos { now ->
                    val dt = if (last == 0L) 0.016f else ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                    last = now
                    attractPhase += dt * 2.2f
                    playerY = 0.48f + sin(attractPhase) * 0.06f
                }
            }
        } else {
            playerY = 0.48f
            velocityY = -0.35f
            score = 0
            gates.clear()
            val gap = when (difficulty) {
                1 -> 0.31f
                3 -> 0.22f
                else -> 0.26f
            }
            val speed = when (difficulty) {
                1 -> 0.34f
                3 -> 0.50f
                else -> 0.42f
            }
            gates.add(GateObstacle(0.95f, 0.46f, gap))
            gates.add(GateObstacle(1.48f, 0.36f, gap))
            gates.add(GateObstacle(2.01f, 0.60f, gap))

            var last = 0L
            while (true) {
                var crashed = false
                withFrameNanos { now ->
                    val dt = if (last == 0L) 0.016f else ((now - last) / 1_000_000_000f).coerceAtMost(0.04f)
                    last = now
                    velocityY += 1.55f * dt
                    playerY += velocityY * dt

                    if (playerY < 0.06f || playerY > 0.92f) {
                        crashed = true
                    }

                    val playerX = 0.26f
                    val radius = 0.025f
                    for (i in gates.indices) {
                        val g = gates[i]
                        g.x -= speed * dt
                        if (!g.passed && g.x < playerX) {
                            g.passed = true
                            score += if (difficulty == 3) 2 else 1
                            onScoreChanged(score)
                        }
                        if (abs(g.x - playerX) < 0.048f) {
                            val topLimit = g.gapY - g.gapHeight / 2f + radius
                            val bottomLimit = g.gapY + g.gapHeight / 2f - radius
                            if (playerY < topLimit || playerY > bottomLimit) {
                                crashed = true
                            }
                        }
                        if (g.x < -0.15f) {
                            val maxGateX = gates.maxOf { it.x }
                            gates[i] = GateObstacle(
                                x = maxOf(1.1f, maxGateX + 0.53f),
                                gapY = Random.nextFloat() * 0.44f + 0.26f,
                                gapHeight = gap
                            )
                        }
                    }
                }
                if (crashed) {
                    onGameOver(score)
                    break
                }
            }
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(isPlaying, sessionKey) {
                if (isPlaying) {
                    detectTapGestures(
                        onPress = {
                            velocityY = -0.56f
                        }
                    )
                }
            }
    ) {
        // Subtle cyber grid lines
        val step = size.width / 8f
        for (i in 1..7) {
            drawLine(
                color = primary.copy(alpha = 0.07f),
                start = Offset(step * i, 0f),
                end = Offset(step * i, size.height),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Gates
        gates.forEach { gate ->
            val gx = gate.x * size.width
            val gateWidth = 34.dp.toPx()
            val topHeight = ((gate.gapY - gate.gapHeight / 2f) * size.height).coerceAtLeast(0f)
            val bottomY = ((gate.gapY + gate.gapHeight / 2f) * size.height).coerceAtMost(size.height)

            drawRoundRect(
                brush = Brush.verticalGradient(listOf(secondary.copy(alpha = 0.35f), primary)),
                topLeft = Offset(gx - gateWidth / 2f, 0f),
                size = Size(gateWidth, topHeight),
                cornerRadius = CornerRadius(12.dp.toPx())
            )
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(primary, secondary.copy(alpha = 0.35f))),
                topLeft = Offset(gx - gateWidth / 2f, bottomY),
                size = Size(gateWidth, (size.height - bottomY).coerceAtLeast(0f)),
                cornerRadius = CornerRadius(12.dp.toPx())
            )
        }

        // Player Orb + Glow
        val px = 0.26f * size.width
        val py = playerY * size.height
        drawCircle(
            color = primary.copy(alpha = 0.25f),
            radius = 28.dp.toPx(),
            center = Offset(px, py)
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White, primary), center = Offset(px, py), radius = 16.dp.toPx()),
            radius = 15.dp.toPx(),
            center = Offset(px, py)
        )
    }
}

// =========================================================================
// ENGINE 2: BRICK BLITZ (Neon Paddle & Brick Breaker)
// =========================================================================
private data class NeonBrick(val row: Int, val col: Int, var alive: Boolean = true)

@Composable
private fun BrickBlitzCanvas(
    isPlaying: Boolean,
    difficulty: Int,
    primary: Color,
    secondary: Color,
    sessionKey: Int,
    onScoreChanged: (Int) -> Unit,
    onGameOver: (Int) -> Unit
) {
    var paddleX by remember(sessionKey) { mutableFloatStateOf(0.5f) }
    var ballX by remember(sessionKey) { mutableFloatStateOf(0.5f) }
    var ballY by remember(sessionKey) { mutableFloatStateOf(0.70f) }
    var ballVx by remember(sessionKey) { mutableFloatStateOf(0.38f) }
    var ballVy by remember(sessionKey) { mutableFloatStateOf(-0.52f) }
    var score by remember(sessionKey) { mutableIntStateOf(0) }
    val bricks = remember(sessionKey) {
        mutableStateListOf<NeonBrick>().apply {
            for (r in 0 until 4) for (c in 0 until 6) add(NeonBrick(r, c, true))
        }
    }

    LaunchedEffect(isPlaying, sessionKey) {
        if (isPlaying) {
            paddleX = 0.5f
            ballX = 0.5f
            ballY = 0.72f
            val baseSpeed = when (difficulty) {
                1 -> 0.42f
                3 -> 0.62f
                else -> 0.52f
            }
            ballVx = baseSpeed * 0.78f
            ballVy = -baseSpeed
            score = 0
            bricks.clear()
            for (r in 0 until 4) for (c in 0 until 6) bricks.add(NeonBrick(r, c, true))

            var last = 0L
            while (true) {
                var lost = false
                withFrameNanos { now ->
                    val dt = if (last == 0L) 0.016f else ((now - last) / 1_000_000_000f).coerceAtMost(0.035f)
                    last = now
                    ballX += ballVx * dt
                    ballY += ballVy * dt

                    if (ballX < 0.04f) {
                        ballX = 0.04f
                        ballVx = abs(ballVx)
                    } else if (ballX > 0.96f) {
                        ballX = 0.96f
                        ballVx = -abs(ballVx)
                    }
                    if (ballY < 0.14f) {
                        ballY = 0.14f
                        ballVy = abs(ballVy)
                    }

                    // Paddle collision
                    val paddleTop = 0.78f
                    val paddleHalfW = 0.14f
                    if (ballVy > 0f && ballY in (paddleTop - 0.02f)..(paddleTop + 0.03f) &&
                        abs(ballX - paddleX) <= paddleHalfW
                    ) {
                        val hitOffset = ((ballX - paddleX) / paddleHalfW).coerceIn(-1f, 1f)
                        ballVy = -abs(ballVy)
                        ballVx = hitOffset * baseSpeed * 1.15f
                        ballY = paddleTop - 0.021f
                    }

                    // Brick collision
                    val leftMargin = 0.06f
                    val brickW = (1f - leftMargin * 2f) / 6f
                    val brickH = 0.045f
                    val topStart = 0.18f
                    for (i in bricks.indices) {
                        val b = bricks[i]
                        if (!b.alive) continue
                        val bx1 = leftMargin + b.col * brickW + 0.008f
                        val bx2 = bx1 + brickW - 0.016f
                        val by1 = topStart + b.row * (brickH + 0.012f)
                        val by2 = by1 + brickH
                        if (ballX in bx1..bx2 && ballY in (by1 - 0.015f)..(by2 + 0.015f)) {
                            bricks[i] = b.copy(alive = false)
                            ballVy = -ballVy
                            score += 10 * difficulty
                            onScoreChanged(score)
                            break
                        }
                    }

                    if (bricks.none { it.alive }) {
                        for (i in bricks.indices) {
                            bricks[i] = bricks[i].copy(alive = true)
                        }
                        ballVy *= 1.08f
                    }

                    if (ballY > 0.90f) {
                        lost = true
                    }
                }
                if (lost) {
                    onGameOver(score)
                    break
                }
            }
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(isPlaying, sessionKey) {
                if (isPlaying) {
                    detectHorizontalDragGestures { change, dragAmount ->
                        change.consume()
                        paddleX = (paddleX + dragAmount / size.width).coerceIn(0.14f, 0.86f)
                    }
                }
            }
    ) {
        val leftMargin = 0.06f * size.width
        val brickW = (size.width - leftMargin * 2f) / 6f
        val brickH = 0.045f * size.height
        val topStart = 0.18f * size.height

        bricks.forEach { b ->
            if (!b.alive) return@forEach
            val bx = leftMargin + b.col * brickW + 4.dp.toPx()
            val by = topStart + b.row * (brickH + 0.012f * size.height)
            val color = if (b.row % 2 == 0) primary else secondary
            drawRoundRect(
                color = color.copy(alpha = 0.85f),
                topLeft = Offset(bx, by),
                size = Size(brickW - 8.dp.toPx(), brickH),
                cornerRadius = CornerRadius(6.dp.toPx())
            )
        }

        // Paddle
        val pw = 0.28f * size.width
        val ph = 14.dp.toPx()
        val px = paddleX * size.width - pw / 2f
        val py = 0.78f * size.height
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(primary, secondary)),
            topLeft = Offset(px, py),
            size = Size(pw, ph),
            cornerRadius = CornerRadius(8.dp.toPx())
        )

        // Ball
        val bCenter = Offset(ballX * size.width, ballY * size.height)
        drawCircle(color = GoogleAmber.copy(alpha = 0.28f), radius = 18.dp.toPx(), center = bCenter)
        drawCircle(color = Color.White, radius = 9.dp.toPx(), center = bCenter)
    }
}

// =========================================================================
// ENGINE 3: REFLEX GRID (Shrinking Neon Targets)
// =========================================================================
private data class ReflexTarget(
    val id: Long,
    val nx: Float,
    val ny: Float,
    var life: Float,
    val maxLife: Float
)

@Composable
private fun ReflexGridCanvas(
    isPlaying: Boolean,
    difficulty: Int,
    primary: Color,
    secondary: Color,
    sessionKey: Int,
    onScoreChanged: (Int) -> Unit,
    onGameOver: (Int) -> Unit
) {
    val targets = remember(sessionKey) { mutableStateListOf<ReflexTarget>() }
    var score by remember(sessionKey) { mutableIntStateOf(0) }
    var combo by remember(sessionKey) { mutableIntStateOf(1) }
    var timeRemaining by remember(sessionKey) { mutableFloatStateOf(25f) }
    var nextId by remember(sessionKey) { mutableLongStateOf(1L) }

    LaunchedEffect(isPlaying, sessionKey) {
        if (!isPlaying) {
            targets.clear()
            targets.add(ReflexTarget(1L, 0.35f, 0.38f, 1.2f, 1.5f))
            targets.add(ReflexTarget(2L, 0.68f, 0.56f, 0.8f, 1.5f))
        } else {
            score = 0
            combo = 1
            timeRemaining = 25f
            targets.clear()
            val targetLife = when (difficulty) {
                1 -> 1.9f
                3 -> 1.15f
                else -> 1.5f
            }
            var spawnTimer = 0f
            var last = 0L
            while (timeRemaining > 0f) {
                withFrameNanos { now ->
                    val dt = if (last == 0L) 0.016f else ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                    last = now
                    timeRemaining = (timeRemaining - dt).coerceAtLeast(0f)
                    spawnTimer -= dt

                    val iter = targets.listIterator()
                    while (iter.hasNext()) {
                        val t = iter.next()
                        t.life -= dt
                        if (t.life <= 0f) {
                            iter.remove()
                            combo = 1
                        }
                    }

                    if (spawnTimer <= 0f && targets.size < 4) {
                        targets.add(
                            ReflexTarget(
                                id = nextId++,
                                nx = Random.nextFloat() * 0.68f + 0.16f,
                                ny = Random.nextFloat() * 0.48f + 0.22f,
                                life = targetLife,
                                maxLife = targetLife
                            )
                        )
                        spawnTimer = if (difficulty == 3) 0.42f else 0.58f
                    }
                }
            }
            onGameOver(score)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isPlaying, sessionKey) {
                    if (isPlaying) {
                        detectTapGestures { offset ->
                            val hitIdx = targets.indexOfLast { t ->
                                val tx = t.nx * size.width
                                val ty = t.ny * size.height
                                hypot(offset.x - tx, offset.y - ty) <= 44.dp.toPx()
                            }
                            if (hitIdx >= 0) {
                                val hit = targets.removeAt(hitIdx)
                                val bonus = ((hit.life / hit.maxLife) * 20).toInt() + 10
                                score += bonus * combo
                                combo = (combo + 1).coerceAtMost(5)
                                onScoreChanged(score)
                            } else {
                                combo = 1
                            }
                        }
                    }
                }
        ) {
            targets.forEach { t ->
                val center = Offset(t.nx * size.width, t.ny * size.height)
                val fraction = (t.life / t.maxLife).coerceIn(0f, 1f)
                val outerRadius = (26f + 22f * fraction).dp.toPx()

                drawCircle(
                    color = secondary.copy(alpha = 0.45f),
                    radius = outerRadius,
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, primary), center = center, radius = 22.dp.toPx()),
                    radius = 22.dp.toPx(),
                    center = center
                )
            }
        }

        if (isPlaying) {
            Surface(
                color = CleanSurface,
                shape = CircleShape,
                shadowElevation = 3.dp,
                border = BorderStroke(1.dp, CleanDivider),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 78.dp)
            ) {
                Text(
                    text = "${timeRemaining.toInt()}s · x$combo",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoogleGreen,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}

// =========================================================================
// ENGINE 4: ORBIT HOP (Concentric Ring Timing Game)
// =========================================================================
private data class OrbitNode(val angleRad: Float, val outerRing: Boolean, val isHazard: Boolean, var collected: Boolean = false)

@Composable
private fun OrbitHopCanvas(
    isPlaying: Boolean,
    difficulty: Int,
    primary: Color,
    secondary: Color,
    sessionKey: Int,
    onScoreChanged: (Int) -> Unit,
    onGameOver: (Int) -> Unit
) {
    var playerAngle by remember(sessionKey) { mutableFloatStateOf(0f) }
    var onOuterRing by remember(sessionKey) { mutableStateOf(true) }
    var score by remember(sessionKey) { mutableIntStateOf(0) }
    val nodes = remember(sessionKey) { mutableStateListOf<OrbitNode>() }

    LaunchedEffect(isPlaying, sessionKey) {
        val angularSpeed = when (difficulty) {
            1 -> 1.85f
            3 -> 2.75f
            else -> 2.25f
        }
        nodes.clear()
        nodes.addAll(
            listOf(
                OrbitNode(0.9f, outerRing = true, isHazard = false),
                OrbitNode(1.8f, outerRing = true, isHazard = true),
                OrbitNode(2.6f, outerRing = false, isHazard = false),
                OrbitNode(3.5f, outerRing = false, isHazard = true),
                OrbitNode(4.4f, outerRing = true, isHazard = false),
                OrbitNode(5.3f, outerRing = true, isHazard = true)
            )
        )

        if (!isPlaying) {
            var last = 0L
            while (true) {
                withFrameNanos { now ->
                    val dt = if (last == 0L) 0.016f else ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                    last = now
                    playerAngle = (playerAngle + dt * 1.4f) % (2f * PI.toFloat())
                }
            }
        } else {
            playerAngle = 0f
            onOuterRing = true
            score = 0
            var last = 0L
            while (true) {
                var hitHazard = false
                withFrameNanos { now ->
                    val dt = if (last == 0L) 0.016f else ((now - last) / 1_000_000_000f).coerceAtMost(0.04f)
                    last = now
                    val prevAngle = playerAngle
                    playerAngle = (playerAngle + angularSpeed * dt) % (2f * PI.toFloat())

                    // Respawn collected orbs when passing 0
                    if (playerAngle < prevAngle) {
                        for (i in nodes.indices) {
                            if (nodes[i].collected) {
                                nodes[i] = nodes[i].copy(collected = false)
                            }
                        }
                    }

                    for (i in nodes.indices) {
                        val n = nodes[i]
                        if (n.collected || n.outerRing != onOuterRing) continue
                        val diff = abs(playerAngle - n.angleRad)
                        val angularDist = minOf(diff, 2f * PI.toFloat() - diff)
                        if (angularDist < 0.16f) {
                            if (n.isHazard) {
                                hitHazard = true
                            } else {
                                nodes[i] = n.copy(collected = true)
                                score += 15 * difficulty
                                onScoreChanged(score)
                            }
                        }
                    }
                }
                if (hitHazard) {
                    onGameOver(score)
                    break
                }
            }
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(isPlaying, sessionKey) {
                if (isPlaying) {
                    detectTapGestures(onPress = { onOuterRing = !onOuterRing })
                }
            }
    ) {
        val center = Offset(size.width / 2f, size.height * 0.47f)
        val outerR = minOf(size.width, size.height) * 0.34f
        val innerR = outerR * 0.62f

        drawCircle(
            color = primary.copy(alpha = 0.25f),
            radius = outerR,
            center = center,
            style = Stroke(width = 3.dp.toPx())
        )
        drawCircle(
            color = secondary.copy(alpha = 0.25f),
            radius = innerR,
            center = center,
            style = Stroke(width = 3.dp.toPx())
        )

        nodes.forEach { n ->
            if (n.collected) return@forEach
            val r = if (n.outerRing) outerR else innerR
            val pos = Offset(center.x + cos(n.angleRad) * r, center.y + sin(n.angleRad) * r)
            if (n.isHazard) {
                drawCircle(color = GoogleRed.copy(alpha = 0.30f), radius = 18.dp.toPx(), center = pos)
                drawCircle(color = GoogleRed, radius = 10.dp.toPx(), center = pos)
            } else {
                drawCircle(color = GoogleGreen.copy(alpha = 0.30f), radius = 16.dp.toPx(), center = pos)
                drawCircle(color = GoogleGreen, radius = 9.dp.toPx(), center = pos)
            }
        }

        val playerR = if (onOuterRing) outerR else innerR
        val pPos = Offset(center.x + cos(playerAngle) * playerR, center.y + sin(playerAngle) * playerR)
        drawCircle(color = primary.copy(alpha = 0.35f), radius = 22.dp.toPx(), center = pPos)
        drawCircle(color = Color.White, radius = 12.dp.toPx(), center = pPos)
    }
}
