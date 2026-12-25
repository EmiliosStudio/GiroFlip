package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.model.GamePhase
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AsphaltNight
import com.example.ui.theme.BlazeTangerine
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.ConcreteElevated
import com.example.ui.theme.ConcreteHigh
import com.example.ui.theme.CrimsonBail
import com.example.ui.theme.ElectricCyan
import com.example.viewmodel.SimFlipAnimation
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class SparkParticle(
    val angleRad: Float,
    val distanceFactor: Float,
    val radiusDp: Float,
    val color: Color
)

@Composable
fun SkateboardArenaVisual(
    phase: GamePhase,
    tiltX: Float,
    tiltY: Float,
    livePitchDeg: Float,
    liveRollDeg: Float,
    liveYawDeg: Float,
    isFaceUp: Boolean,
    isSafetyMode: Boolean,
    streak: Int,
    simFlip: SimFlipAnimation,
    burstTriggerId: Long,
    modifier: Modifier = Modifier
) {
    val simPitch = remember { Animatable(0f) }
    val simRoll = remember { Animatable(0f) }
    val simYaw = remember { Animatable(0f) }
    val simLift = remember { Animatable(0f) }
    val burstProgress = remember { Animatable(1f) }

    val particles = remember(burstTriggerId) {
        val palette = listOf(AcidLime, ElectricCyan, BlazeTangerine, ChalkWhite)
        List(22) { idx ->
            val angle = (idx * (360f / 22f) + Random.nextFloat() * 12f) * (PI.toFloat() / 180f)
            SparkParticle(
                angleRad = angle,
                distanceFactor = 0.55f + Random.nextFloat() * 0.65f,
                radiusDp = 3f + Random.nextFloat() * 4.5f,
                color = palette[idx % palette.size]
            )
        }
    }

    LaunchedEffect(simFlip.id) {
        if (simFlip.id > 0L && isSafetyMode) {
            simPitch.snapTo(0f)
            simRoll.snapTo(0f)
            simYaw.snapTo(0f)
            simLift.snapTo(0f)

            val dur = if (simFlip.endsFaceDown) 640 else 720
            launch {
                simPitch.animateTo(
                    targetValue = simFlip.targetPitch,
                    animationSpec = tween(durationMillis = dur, easing = FastOutSlowInEasing)
                )
            }
            launch {
                simRoll.animateTo(
                    targetValue = simFlip.targetRoll,
                    animationSpec = tween(durationMillis = dur, easing = FastOutSlowInEasing)
                )
            }
            launch {
                simYaw.animateTo(
                    targetValue = simFlip.targetYaw,
                    animationSpec = tween(durationMillis = dur, easing = FastOutSlowInEasing)
                )
            }
            launch {
                simLift.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = dur / 2, easing = FastOutSlowInEasing)
                )
                simLift.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }
    }

    LaunchedEffect(burstTriggerId) {
        if (burstTriggerId > 0L) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
            )
        }
    }

    LaunchedEffect(phase) {
        if (phase == GamePhase.READY && !isSafetyMode) {
            simPitch.snapTo(0f)
            simRoll.snapTo(0f)
            simYaw.snapTo(0f)
            simLift.snapTo(0f)
        }
    }

    val targetRotX = when {
        isSafetyMode && phase == GamePhase.BAILED -> 180f
        isSafetyMode -> simPitch.value
        phase == GamePhase.SPINNING -> livePitchDeg
        phase == GamePhase.BAILED -> 180f
        else -> tiltX * 0.72f
    }

    val targetRotY = when {
        isSafetyMode -> simRoll.value
        phase == GamePhase.SPINNING -> liveRollDeg
        else -> tiltY * 0.72f
    }

    val targetRotZ = when {
        isSafetyMode -> simYaw.value
        phase == GamePhase.SPINNING -> liveYawDeg
        else -> 0f
    }

    val smoothRotX by animateFloatAsState(
        targetValue = targetRotX,
        animationSpec = if (isSafetyMode || phase == GamePhase.SPINNING) {
            tween(durationMillis = 16, easing = LinearEasing)
        } else {
            spring(stiffness = Spring.StiffnessMediumLow)
        },
        label = "boardRotX"
    )
    val smoothRotY by animateFloatAsState(
        targetValue = targetRotY,
        animationSpec = if (isSafetyMode || phase == GamePhase.SPINNING) {
            tween(durationMillis = 16, easing = LinearEasing)
        } else {
            spring(stiffness = Spring.StiffnessMediumLow)
        },
        label = "boardRotY"
    )
    val smoothRotZ by animateFloatAsState(
        targetValue = targetRotZ,
        animationSpec = if (isSafetyMode || phase == GamePhase.SPINNING) {
            tween(durationMillis = 16, easing = LinearEasing)
        } else {
            spring(stiffness = Spring.StiffnessMediumLow)
        },
        label = "boardRotZ"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "orbitPulse")
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringRot"
    )
    val hoverBob by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hoverBob"
    )

    val accentColor = when {
        phase == GamePhase.BAILED -> CrimsonBail
        phase == GamePhase.SPINNING -> ElectricCyan
        streak >= 5 -> BlazeTangerine
        else -> AcidLime
    }

    val density = LocalDensity.current.density
    val liftPx = (simLift.value * 48f + if (phase == GamePhase.SPINNING && !isSafetyMode) 22f else hoverBob) * density

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Ambient halo rings + ground shadow + burst particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val orbitRadius = size.minDimension * 0.42f

            // Ground glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (phase == GamePhase.SPINNING) 0.28f else 0.16f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = orbitRadius * 1.35f
                ),
                radius = orbitRadius * 1.35f,
                center = center
            )

            // Outer dashed telemetry arc
            drawArc(
                color = accentColor.copy(alpha = 0.28f),
                startAngle = ringRotation,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(center.x - orbitRadius, center.y - orbitRadius),
                size = Size(orbitRadius * 2f, orbitRadius * 2f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = accentColor.copy(alpha = 0.18f),
                startAngle = ringRotation + 180f,
                sweepAngle = 75f,
                useCenter = false,
                topLeft = Offset(center.x - orbitRadius, center.y - orbitRadius),
                size = Size(orbitRadius * 2f, orbitRadius * 2f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Dynamic shadow under deck
            val shadowScale = (1f - simLift.value * 0.35f).coerceIn(0.55f, 1.0f)
            drawOval(
                color = Color.Black.copy(alpha = 0.50f * shadowScale),
                topLeft = Offset(
                    center.x - 62.dp.toPx() * shadowScale,
                    center.y + 84.dp.toPx()
                ),
                size = Size(124.dp.toPx() * shadowScale, 26.dp.toPx() * shadowScale)
            )

            // Spark burst particles on landing
            val p = burstProgress.value
            if (p < 0.99f) {
                val maxDist = size.minDimension * 0.46f
                val alpha = (1f - p).coerceIn(0f, 1f)
                particles.forEach { sp ->
                    val dist = maxDist * sp.distanceFactor * p
                    val px = center.x + cos(sp.angleRad) * dist
                    val py = center.y + sin(sp.angleRad) * dist
                    drawCircle(
                        color = sp.color.copy(alpha = alpha),
                        radius = sp.radiusDp.dp.toPx() * (1f - p * 0.5f),
                        center = Offset(px, py)
                    )
                }
            }
        }

        // The 3D spinning skateboard deck (representing the user's phone!)
        val normalizedX = ((smoothRotX % 360f) + 540f) % 360f - 180f
        val normalizedY = ((smoothRotY % 360f) + 540f) % 360f - 180f
        val showingBottomGraphic = (kotlin.math.abs(normalizedX) > 90f) xor (kotlin.math.abs(normalizedY) > 90f) ||
            (!isSafetyMode && !isFaceUp && phase != GamePhase.SPINNING)

        Box(
            modifier = Modifier
                .size(width = 140.dp, height = 250.dp)
                .graphicsLayer {
                    cameraDistance = 14f * density
                    rotationX = smoothRotX
                    rotationY = smoothRotY
                    rotationZ = smoothRotZ
                    translationY = -liftPx
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val deckCorner = CornerRadius(w * 0.44f, w * 0.44f)

                // Maple ply outer bevel rim
                drawRoundRect(
                    color = if (showingBottomGraphic) BlazeTangerine else accentColor,
                    topLeft = Offset(w * 0.08f, h * 0.02f),
                    size = Size(w * 0.84f, h * 0.96f),
                    cornerRadius = deckCorner
                )

                // Main board body
                drawRoundRect(
                    brush = if (showingBottomGraphic) {
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF2B1B12), Color(0xFF472110), Color(0xFF1A1E29))
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(ConcreteHigh, AsphaltNight, ConcreteElevated)
                        )
                    },
                    topLeft = Offset(w * 0.11f, h * 0.032f),
                    size = Size(w * 0.78f, h * 0.936f),
                    cornerRadius = CornerRadius(w * 0.41f, w * 0.41f)
                )

                if (!showingBottomGraphic) {
                    // Grip tape top face with racing neon stripes & bolts
                    drawRoundRect(
                        color = accentColor.copy(alpha = 0.85f),
                        topLeft = Offset(w * 0.15f, h * 0.46f),
                        size = Size(w * 0.70f, h * 0.022f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    drawRoundRect(
                        color = ElectricCyan.copy(alpha = 0.75f),
                        topLeft = Offset(w * 0.22f, h * 0.50f),
                        size = Size(w * 0.56f, h * 0.015f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )

                    // Top & Bottom truck bolts (4 each)
                    val boltColor = AcidLime
                    val boltPositions = listOf(
                        Offset(w * 0.37f, h * 0.18f), Offset(w * 0.63f, h * 0.18f),
                        Offset(w * 0.37f, h * 0.23f), Offset(w * 0.63f, h * 0.23f),
                        Offset(w * 0.37f, h * 0.77f), Offset(w * 0.63f, h * 0.77f),
                        Offset(w * 0.37f, h * 0.82f), Offset(w * 0.63f, h * 0.82f)
                    )
                    boltPositions.forEach { pos ->
                        drawCircle(color = boltColor, radius = 3.2.dp.toPx(), center = pos)
                    }

                    // Nose chevron indicator
                    val chevron = Path().apply {
                        moveTo(w * 0.36f, h * 0.12f)
                        lineTo(w * 0.50f, h * 0.075f)
                        lineTo(w * 0.64f, h * 0.12f)
                    }
                    drawPath(
                        path = chevron,
                        color = accentColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                } else {
                    // Bottom face: Trucks + Wheels + Flame/Lightning graphic
                    val lightning = Path().apply {
                        moveTo(w * 0.56f, h * 0.29f)
                        lineTo(w * 0.34f, h * 0.52f)
                        lineTo(w * 0.52f, h * 0.52f)
                        lineTo(w * 0.42f, h * 0.71f)
                        lineTo(w * 0.68f, h * 0.46f)
                        lineTo(w * 0.50f, h * 0.46f)
                        close()
                    }
                    drawPath(path = lightning, color = AcidLime)

                    // Top truck & wheels
                    drawRoundRect(
                        color = Color(0xFFB8C2D6),
                        topLeft = Offset(w * 0.16f, h * 0.18f),
                        size = Size(w * 0.68f, h * 0.04f),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    drawRoundRect(
                        color = ElectricCyan,
                        topLeft = Offset(w * 0.04f, h * 0.16f),
                        size = Size(w * 0.14f, h * 0.08f),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    )
                    drawRoundRect(
                        color = ElectricCyan,
                        topLeft = Offset(w * 0.82f, h * 0.16f),
                        size = Size(w * 0.14f, h * 0.08f),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    )

                    // Bottom truck & wheels
                    drawRoundRect(
                        color = Color(0xFFB8C2D6),
                        topLeft = Offset(w * 0.16f, h * 0.78f),
                        size = Size(w * 0.68f, h * 0.04f),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    drawRoundRect(
                        color = AcidLime,
                        topLeft = Offset(w * 0.04f, h * 0.76f),
                        size = Size(w * 0.14f, h * 0.08f),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    )
                    drawRoundRect(
                        color = AcidLime,
                        topLeft = Offset(w * 0.82f, h * 0.76f),
                        size = Size(w * 0.14f, h * 0.08f),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    )
                }
            }
        }
    }
}
