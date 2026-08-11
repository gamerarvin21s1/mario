package com.example.ui

import android.graphics.Paint as NativePaint
import android.graphics.Rect as NativeRect
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ControlSize
import com.example.game.GameEngine
import com.example.model.CollectibleType
import com.example.model.Enemy
import com.example.model.EnemyType
import com.example.model.HazardType
import com.example.model.Platform
import com.example.model.PlatformType
import com.example.model.PlayerState
import com.example.model.PowerUpType
import kotlinx.coroutines.delay
import kotlin.math.sin

@Composable
fun GameCanvasScreen(
    gameEngine: GameEngine,
    controlSize: ControlSize,
    onPauseClicked: () -> Unit
) {
    var moveDir by remember { mutableFloatStateOf(0f) }
    var jumpPressed by remember { mutableStateOf(false) }
    var attackPressed by remember { mutableStateOf(false) }

    // Game loop 60 FPS
    LaunchedEffect(Unit) {
        var lastTime = System.nanoTime()
        while (true) {
            val now = System.nanoTime()
            val dt = ((now - lastTime) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastTime = now

            gameEngine.update(moveDir, jumpPressed, attackPressed, dt)

            // Reset one-shot presses
            jumpPressed = false
            attackPressed = false

            delay(16) // ~60fps
        }
    }

    val scale = controlSize.scale

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusable()
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.DirectionLeft, Key.A -> { moveDir = -1f; true }
                        Key.DirectionRight, Key.D -> { moveDir = 1f; true }
                        Key.DirectionUp, Key.Spacebar, Key.W -> { jumpPressed = true; true }
                        Key.J, Key.Enter, Key.C -> { attackPressed = true; true }
                        Key.P, Key.Escape -> { onPauseClicked(); true }
                        else -> false
                    }
                } else if (event.type == KeyEventType.KeyUp) {
                    when (event.key) {
                        Key.DirectionLeft, Key.A, Key.DirectionRight, Key.D -> { moveDir = 0f; true }
                        else -> false
                    }
                } else {
                    false
                }
            }
    ) {
        val level = gameEngine.levelData
        val mainPlayer = gameEngine.mainPlayer

        // Sky background gradient
        val skyGradient = Brush.verticalGradient(
            colors = listOf(
                Color(level.theme.skyTopHex),
                Color(level.theme.skyBottomHex)
            )
        )

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(skyGradient)
        ) {
            val canvasW = size.width
            val canvasH = size.height

            // Camera offset follows player center
            val cameraX = (mainPlayer.x + mainPlayer.width / 2 - canvasW / 2).coerceIn(0f, (level.worldWidth - canvasW).coerceAtLeast(0f))
            val cameraY = 0f // Fixed horizon for clean side-scroller feel

            // Draw Background Parallax Stars/Clouds
            drawParallaxDecorations(cameraX, canvasW, canvasH, level.theme.displayNameEn)

            // Draw Platforms
            for (p in level.platforms) {
                if (p.isBroken) continue
                drawPlatform(p, cameraX, cameraY, level.theme.platformTopHex, level.theme.platformBodyHex)
            }

            // Draw Hazards
            for (h in level.hazards) {
                drawHazard(h.x - cameraX, h.y - cameraY, h.width, h.height, h.type)
            }

            // Draw Checkpoints & Finish
            for (cp in level.checkpoints) {
                drawCheckpoint(cp.x - cameraX, cp.y - cameraY, cp.isActivated)
            }
            drawFinishFlag(level.finishPoint.x - cameraX, level.finishPoint.y - cameraY)

            // Draw Collectibles
            for (c in level.collectibles) {
                if (!c.isCollected) {
                    drawCollectible(c.x - cameraX, c.y - cameraY + sin(c.animOffset) * 6f, c.type)
                }
            }

            // Draw Enemies
            for (e in level.enemies) {
                if (!e.isDead) {
                    drawEnemy(e, cameraX, cameraY)
                }
            }

            // Draw Projectiles
            for (proj in gameEngine.projectiles) {
                drawCircle(
                    color = Color(0xFFFF5252),
                    radius = proj.radius,
                    center = Offset(proj.x - cameraX, proj.y - cameraY)
                )
            }

            // Draw Remote Players
            for (other in gameEngine.otherPlayers) {
                if (!other.isDead) {
                    drawHeroPlayer(other, cameraX, cameraY)
                }
            }

            // Draw Main Local Player
            if (!mainPlayer.isDead) {
                drawHeroPlayer(mainPlayer, cameraX, cameraY)
            }

            // Draw Particles
            for (part in gameEngine.particles) {
                drawCircle(
                    color = Color(part.colorHex).copy(alpha = part.alpha.coerceIn(0f, 1f)),
                    radius = part.radius,
                    center = Offset(part.x - cameraX, part.y - cameraY)
                )
            }
        }

        // HUD Header Bar
        HudHeader(
            player = mainPlayer,
            levelName = level.nameEn,
            score = mainPlayer.score,
            coins = mainPlayer.coinsCollected,
            health = mainPlayer.health,
            maxHealth = mainPlayer.maxHealth,
            powerUp = mainPlayer.activePowerUp,
            powerUpTimer = mainPlayer.powerUpTimer,
            pvpMsg = gameEngine.pvpStatusMessage,
            onPauseClicked = onPauseClicked
        )

        // On-Screen Touch Controls
        TouchControlsOverlay(
            scale = scale,
            onLeftPressed = { moveDir = -1f },
            onRightPressed = { moveDir = 1f },
            onMoveReleased = { moveDir = 0f },
            onJumpPressed = { jumpPressed = true },
            onAttackPressed = { attackPressed = true }
        )
    }
}

@Composable
private fun HudHeader(
    player: PlayerState,
    levelName: String,
    score: Int,
    coins: Int,
    health: Int,
    maxHealth: Int,
    powerUp: PowerUpType,
    powerUpTimer: Float,
    pvpMsg: String?,
    onPauseClicked: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Level Name & Health Hearts
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.Black.copy(alpha = 0.65f),
            modifier = Modifier.padding(end = 12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = levelName,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(text = "  |  ", color = Color.Gray)
                repeat(maxHealth) { i ->
                    val isFull = i < health
                    Text(
                        text = if (isFull) "❤️" else "🖤",
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                }
            }
        }

        // Coins & Score
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.Black.copy(alpha = 0.65f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "🪙 $coins", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = "  |  ", color = Color.Gray)
                Text(text = "⭐ $score", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        if (powerUp != PowerUpType.NONE) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF00E676).copy(alpha = 0.85f),
                modifier = Modifier.padding(start = 12.dp)
            ) {
                Text(
                    text = "⚡ ${powerUp.name} (${powerUpTimer.toInt()}s)",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        if (pvpMsg != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFF1744).copy(alpha = 0.85f),
                modifier = Modifier.padding(start = 12.dp)
            ) {
                Text(
                    text = pvpMsg,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Box(modifier = Modifier.weight(1f))

        // Pause Button
        IconButton(
            onClick = onPauseClicked,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.65f))
        ) {
            Icon(
                imageVector = Icons.Default.Pause,
                contentDescription = "Pause",
                tint = Color.White
            )
        }
    }
}

@Composable
private fun TouchControlsOverlay(
    scale: Float,
    onLeftPressed: () -> Unit,
    onRightPressed: () -> Unit,
    onMoveReleased: () -> Unit,
    onJumpPressed: () -> Unit,
    onAttackPressed: () -> Unit
) {
    val buttonSize = (64.dp * scale)
    val gap = (12.dp * scale)

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // D-PAD Left/Right (Bottom Left)
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 24.dp, start = 24.dp)
        ) {
            // Left Button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(buttonSize)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                onLeftPressed()
                                tryAwaitRelease()
                                onMoveReleased()
                            }
                        )
                    }
            ) {
                Text("◀", color = Color.White, fontSize = (24 * scale).sp, fontWeight = FontWeight.Bold)
            }

            Box(modifier = Modifier.size(gap))

            // Right Button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(buttonSize)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                onRightPressed()
                                tryAwaitRelease()
                                onMoveReleased()
                            }
                        )
                    }
            ) {
                Text("▶", color = Color.White, fontSize = (24 * scale).sp, fontWeight = FontWeight.Bold)
            }
        }

        // Action Buttons: Jump & Attack (Bottom Right)
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 24.dp, end = 24.dp)
        ) {
            // Attack Button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(buttonSize)
                    .clip(CircleShape)
                    .background(Color(0xFFFF3D00).copy(alpha = 0.75f))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { onAttackPressed() }
                        )
                    }
            ) {
                Text("⚔️", fontSize = (22 * scale).sp)
            }

            Box(modifier = Modifier.size(gap))

            // Jump Button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(buttonSize * 1.15f)
                    .clip(CircleShape)
                    .background(Color(0xFF29B6F6).copy(alpha = 0.85f))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { onJumpPressed() }
                        )
                    }
            ) {
                Text("⬆ JUMP", color = Color.White, fontSize = (14 * scale).sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun DrawScope.drawParallaxDecorations(cameraX: Float, width: Float, height: Float, themeName: String) {
    // Parallax clouds or cavern rocks
    val count = 8
    for (i in 0 until count) {
        val cloudX = ((i * 400f - cameraX * 0.3f) % (width + 600f)) - 200f
        val cloudY = 80f + (i % 3) * 40f
        drawCircle(
            color = Color.White.copy(alpha = 0.25f),
            radius = 50f,
            center = Offset(cloudX, cloudY)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.25f),
            radius = 40f,
            center = Offset(cloudX + 40f, cloudY - 10f)
        )
    }
}

private fun DrawScope.drawPlatform(p: Platform, cameraX: Float, cameraY: Float, topColorHex: Long, bodyColorHex: Long) {
    val px = p.x - cameraX
    val py = p.y - cameraY

    // Platform Body
    drawRect(
        color = Color(bodyColorHex),
        topLeft = Offset(px, py),
        size = Size(p.width, p.height)
    )

    // Top Surface Rim
    val topCol = when (p.type) {
        PlatformType.ICE -> Color(0xFFE0F7FA)
        PlatformType.LAVA -> Color(0xFFFF3D00)
        PlatformType.BOUNCY -> Color(0xFFFFD600)
        PlatformType.CRUMBLING -> Color(0xFFB0BEC5)
        else -> Color(topColorHex)
    }
    drawRect(
        color = topCol,
        topLeft = Offset(px, py),
        size = Size(p.width, 10f)
    )

    // Border
    drawRect(
        color = Color.Black.copy(alpha = 0.3f),
        topLeft = Offset(px, py),
        size = Size(p.width, p.height),
        style = Stroke(width = 2f)
    )
}

private fun DrawScope.drawHazard(x: Float, y: Float, width: Float, height: Float, type: HazardType) {
    when (type) {
        HazardType.SPIKES -> {
            val spikeCount = (width / 20f).toInt().coerceAtLeast(1)
            val spikeW = width / spikeCount
            for (i in 0 until spikeCount) {
                val sx = x + i * spikeW
                val path = Path().apply {
                    moveTo(sx, y + height)
                    lineTo(sx + spikeW / 2, y)
                    lineTo(sx + spikeW, y + height)
                    close()
                }
                drawPath(path, color = Color(0xFFCFD8DC))
                drawPath(path, color = Color.DarkGray, style = Stroke(width = 1.5f))
            }
        }
        HazardType.LAVA_POOL -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFF3D00), Color(0xFFDD2C00))),
                topLeft = Offset(x, y),
                size = Size(width, height)
            )
        }
        HazardType.LASER_BEAM -> {
            drawRect(
                color = Color(0xFFFF1744).copy(alpha = 0.85f),
                topLeft = Offset(x, y),
                size = Size(width, height)
            )
        }
        HazardType.FALLING_ROCK -> {
            drawCircle(
                color = Color(0xFF5D4037),
                radius = width / 2,
                center = Offset(x + width / 2, y + height / 2)
            )
        }
    }
}

private fun DrawScope.drawCheckpoint(x: Float, y: Float, isActivated: Boolean) {
    // Pole
    drawLine(
        color = Color.LightGray,
        start = Offset(x + 10f, y + 60f),
        end = Offset(x + 10f, y),
        strokeWidth = 6f
    )
    // Flag
    val flagColor = if (isActivated) Color(0xFF00E676) else Color(0xFFFF1744)
    val flagPath = Path().apply {
        moveTo(x + 10f, y)
        lineTo(x + 45f, y + 15f)
        lineTo(x + 10f, y + 30f)
        close()
    }
    drawPath(flagPath, color = flagColor)
}

private fun DrawScope.drawFinishFlag(x: Float, y: Float) {
    // Checkered finish banner
    drawLine(
        color = Color(0xFFFFD700),
        start = Offset(x + 10f, y + 80f),
        end = Offset(x + 10f, y),
        strokeWidth = 8f
    )
    val flagPath = Path().apply {
        moveTo(x + 10f, y)
        lineTo(x + 55f, y + 20f)
        lineTo(x + 10f, y + 40f)
        close()
    }
    drawPath(flagPath, color = Color(0xFFFFD700))
}

private fun DrawScope.drawCollectible(x: Float, y: Float, type: CollectibleType) {
    when (type) {
        CollectibleType.COIN -> {
            drawCircle(color = Color(0xFFFFD700), radius = 12f, center = Offset(x + 12f, y + 12f))
            drawCircle(color = Color(0xFFFFA000), radius = 8f, center = Offset(x + 12f, y + 12f))
        }
        CollectibleType.GEM -> {
            val gemPath = Path().apply {
                moveTo(x + 12f, y)
                lineTo(x + 24f, y + 8f)
                lineTo(x + 12f, y + 24f)
                lineTo(x, y + 8f)
                close()
            }
            drawPath(gemPath, color = Color(0xFF00E5FF))
        }
        else -> {
            drawCircle(color = Color(0xFF76FF03), radius = 14f, center = Offset(x + 14f, y + 14f))
        }
    }
}

private fun DrawScope.drawEnemy(e: Enemy, cameraX: Float, cameraY: Float) {
    val ex = e.x - cameraX
    val ey = e.y - cameraY

    when (e.type) {
        EnemyType.PATROL_BLOB -> {
            drawOval(color = Color(0xFFE91E63), topLeft = Offset(ex, ey), size = Size(e.width, e.height))
            drawCircle(color = Color.White, radius = 5f, center = Offset(ex + 12f, ey + 15f))
            drawCircle(color = Color.White, radius = 5f, center = Offset(ex + 28f, ey + 15f))
            drawCircle(color = Color.Black, radius = 2f, center = Offset(ex + 12f, ey + 15f))
            drawCircle(color = Color.Black, radius = 2f, center = Offset(ex + 28f, ey + 15f))
        }
        EnemyType.SPEEDY_BAT -> {
            val path = Path().apply {
                moveTo(ex + e.width / 2, ey)
                lineTo(ex + e.width, ey + e.height / 2)
                lineTo(ex + e.width / 2, ey + e.height)
                lineTo(ex, ey + e.height / 2)
                close()
            }
            drawPath(path, color = Color(0xFF7C4DFF))
        }
        EnemyType.FLOATING_DRONE -> {
            drawCircle(color = Color(0xFF00E676), radius = e.width / 2, center = Offset(ex + e.width / 2, ey + e.height / 2))
        }
        EnemyType.BOUNCY_HOPPER -> {
            drawRoundRect(color = Color(0xFFFF9100), topLeft = Offset(ex, ey), size = Size(e.width, e.height), cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f))
        }
        EnemyType.STALKER_CHASER -> {
            drawOval(color = Color(0xFFD500F9), topLeft = Offset(ex, ey), size = Size(e.width, e.height))
        }
        EnemyType.IRON_CRUSHER -> {
            drawRect(color = Color(0xFF455A64), topLeft = Offset(ex, ey), size = Size(e.width, e.height))
            drawRect(color = Color(0xFFFF1744), topLeft = Offset(ex + 8f, ey + 12f), size = Size(e.width - 16f, 10f))
        }
        EnemyType.SPITTER -> {
            drawRect(color = Color(0xFF26A69A), topLeft = Offset(ex, ey), size = Size(e.width, e.height))
        }
        EnemyType.TITAN_BOSS -> {
            drawRect(color = Color(0xFF311B92), topLeft = Offset(ex, ey), size = Size(e.width, e.height))
            drawCircle(color = Color.Red, radius = 8f, center = Offset(ex + 30f, ey + 30f))
            drawCircle(color = Color.Red, radius = 8f, center = Offset(ex + e.width - 30f, ey + 30f))
        }
    }
}

private fun DrawScope.drawHeroPlayer(p: PlayerState, cameraX: Float, cameraY: Float) {
    val px = p.x - cameraX
    val py = p.y - cameraY

    // Shadow below
    drawOval(
        color = Color.Black.copy(alpha = 0.25f),
        topLeft = Offset(px + 4f, py + p.height - 4f),
        size = Size(p.width - 8f, 10f)
    )

    // Body (Tinted by selected HeroColor!)
    drawRoundRect(
        color = Color(p.color.bodyColorHex),
        topLeft = Offset(px + 6f, py + 22f),
        size = Size(p.width - 12f, p.height - 24f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
    )

    // Head / Face
    val headRadius = 18f
    val headCenterX = px + p.width / 2
    val headCenterY = py + 18f

    if (p.customHeadBitmap != null) {
        // Render Custom Photo Head masked cleanly over face!
        val imageBitmap = p.customHeadBitmap!!.asImageBitmap()
        val headSize = (headRadius * 2.2f).toInt()
        drawContext.canvas.nativeCanvas.drawBitmap(
            p.customHeadBitmap!!,
            null,
            NativeRect(
                (headCenterX - headRadius * 1.1f).toInt(),
                (headCenterY - headRadius * 1.1f).toInt(),
                (headCenterX + headRadius * 1.1f).toInt(),
                (headCenterY + headRadius * 1.1f).toInt()
            ),
            NativePaint()
        )
    } else {
        // Render Default Hero Face & Eyes
        drawCircle(
            color = Color(0xFFFFD180), // Peach face
            radius = headRadius,
            center = Offset(headCenterX, headCenterY)
        )
        // Eyes
        val eyeOffsetX = if (p.isFacingRight) 5f else -5f
        drawCircle(color = Color.Black, radius = 3f, center = Offset(headCenterX + eyeOffsetX - 4f, headCenterY - 2f))
        drawCircle(color = Color.Black, radius = 3f, center = Offset(headCenterX + eyeOffsetX + 4f, headCenterY - 2f))
    }

    // Hero Helmet/Cap (Tinted with hatColorHex)
    val capPath = Path().apply {
        moveTo(headCenterX - headRadius - 2f, headCenterY - 4f)
        quadraticTo(headCenterX, headCenterY - headRadius - 10f, headCenterX + headRadius + 2f, headCenterY - 4f)
        close()
    }
    drawPath(capPath, color = Color(p.color.hatColorHex))

    // Attack Slash FX
    if (p.isAttacking) {
        val slashX = if (p.isFacingRight) px + p.width + 10f else px - 20f
        drawArc(
            color = Color(0xFFFFD700),
            startAngle = if (p.isFacingRight) -45f else 135f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(slashX, py + 10f),
            size = Size(30f, 30f),
            style = Stroke(width = 5f)
        )
    }

    // Player Nickname Tag above head
    drawContext.canvas.nativeCanvas.drawText(
        p.nickname,
        px + p.width / 2,
        py - 8f,
        NativePaint().apply {
            color = android.graphics.Color.WHITE
            textSize = 28f
            isFakeBoldText = true
            textAlign = NativePaint.Align.CENTER
            setShadowLayer(4f, 0f, 0f, android.graphics.Color.BLACK)
        }
    )
}
