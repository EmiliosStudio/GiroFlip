package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.GamePhase
import com.example.model.SkateTrick
import com.example.model.TrickCatalog
import com.example.ui.components.SkateboardArenaVisual
import com.example.ui.components.TrickPopupBanner
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AsphaltNight
import com.example.ui.theme.BlazeTangerine
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.ConcreteElevated
import com.example.ui.theme.ConcreteOutline
import com.example.ui.theme.ConcreteSurface
import com.example.ui.theme.CrimsonBail
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GoldTrophy
import com.example.ui.theme.SmokeMuted
import com.example.viewmodel.GameUiState
import kotlin.math.roundToInt

@Composable
fun PlayScreen(
    state: GameUiState,
    onToggleSound: () -> Unit,
    onToggleSafetyMode: () -> Unit,
    onCalibrate: () -> Unit,
    onRestartRun: () -> Unit,
    onSimulateTrick: (SkateTrick) -> Unit,
    onSimulateRandom: () -> Unit,
    onSimulateBail: () -> Unit,
    onDismissSafetyDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bailFlash = remember { Animatable(0f) }

    LaunchedEffect(state.bailFlashTrigger) {
        if (state.bailFlashTrigger > 0L) {
            bailFlash.snapTo(0.55f)
            bailFlash.animateTo(0f, animationSpec = tween(durationMillis = 520))
        }
    }

    val previewBg = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_skate_arena_bg)
    } else {
        null
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Atmospheric skatepark backdrop
        AsyncImage(
            model = R.drawable.img_skate_arena_bg,
            contentDescription = null,
            placeholder = previewBg,
            error = previewBg,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Deep contrast scrim so UI and skateboard pop cleanly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            AsphaltNight.copy(alpha = 0.86f),
                            AsphaltNight.copy(alpha = 0.62f),
                            AsphaltNight.copy(alpha = 0.88f),
                            AsphaltNight.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: brand + mode indicator + sound toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.app_name).uppercase(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = AcidLime
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        onClick = onToggleSafetyMode,
                        shape = RoundedCornerShape(999.dp),
                        color = if (state.isSafetyMode) BlazeTangerine else ConcreteElevated.copy(alpha = 0.9f),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (state.isSafetyMode) BlazeTangerine else ElectricCyan.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("mode_toggle_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (state.isSafetyMode) Icons.Filled.Shield else Icons.Filled.Sensors,
                                contentDescription = stringResource(R.string.toggle_safety_desc),
                                tint = if (state.isSafetyMode) AsphaltNight else ElectricCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(
                                    if (state.isSafetyMode) R.string.safety_mode_badge else R.string.real_sensor_badge
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.isSafetyMode) AsphaltNight else ElectricCyan
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("sound_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (state.stats.soundEnabled) {
                                Icons.AutoMirrored.Filled.VolumeUp
                            } else {
                                Icons.AutoMirrored.Filled.VolumeOff
                            },
                            contentDescription = stringResource(R.string.toggle_sound_desc),
                            tint = if (state.stats.soundEnabled) ChalkWhite else SmokeMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Score / Record / Streak HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HudStatCard(
                    label = stringResource(R.string.score_label),
                    value = state.currentScore.toString(),
                    accent = AcidLime,
                    modifier = Modifier.weight(1.15f)
                )
                HudStatCard(
                    label = stringResource(R.string.best_label),
                    value = maxOf(state.stats.highScore, state.currentScore).toString(),
                    accent = GoldTrophy,
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = GoldTrophy,
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                HudStatCard(
                    label = stringResource(R.string.streak_label),
                    value = stringResource(
                        R.string.streak_multiplier,
                        if (state.currentStreak > 0) state.currentStreak.coerceIn(1, 10) else 1
                    ),
                    accent = if (state.currentStreak >= 2) BlazeTangerine else SmokeMuted,
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (state.currentStreak >= 2) BlazeTangerine else SmokeMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.weight(0.95f)
                )
            }

            // Combo decay progress bar
            val animatedCombo by animateFloatAsState(
                targetValue = state.comboProgress,
                animationSpec = tween(durationMillis = 80),
                label = "comboProgress"
            )
            if (state.currentStreak > 0 && state.phase != GamePhase.BAILED) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.combo_timer_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = BlazeTangerine
                    )
                    LinearProgressIndicator(
                        progress = { animatedCombo },
                        color = if (animatedCombo > 0.35f) AcidLime else BlazeTangerine,
                        trackColor = ConcreteElevated,
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                }
            }

            // Safety simulation notice banner
            AnimatedVisibility(visible = state.isSafetyMode) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BlazeTangerine.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, BlazeTangerine.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = BlazeTangerine,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (!state.telemetry.hasGyroscope) {
                                stringResource(R.string.state_sensor_missing)
                            } else {
                                stringResource(R.string.safety_mode_banner_short)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ChalkWhite
                        )
                    }
                }
            }

            // Central interactive skateboard arena
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                SkateboardArenaVisual(
                    phase = state.phase,
                    tiltX = state.telemetry.boardTiltX,
                    tiltY = state.telemetry.boardTiltY,
                    livePitchDeg = state.telemetry.pitchDeg,
                    liveRollDeg = state.telemetry.rollDeg,
                    liveYawDeg = state.telemetry.yawDeg,
                    isFaceUp = state.telemetry.isFaceUp,
                    isSafetyMode = state.isSafetyMode,
                    streak = state.currentStreak,
                    simFlip = state.simFlip,
                    burstTriggerId = state.lastLanded?.id ?: 0L,
                    modifier = Modifier.fillMaxSize()
                )

                // Explosive trick popup floating in upper center
                TrickPopupBanner(
                    event = state.lastLanded,
                    visible = state.popupVisible,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                )
            }

            // Live rotation telemetry pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val pDeg = if (state.isSafetyMode) state.simFlip.targetPitch.roundToInt() else state.telemetry.pitchDeg.roundToInt()
                val rDeg = if (state.isSafetyMode) state.simFlip.targetRoll.roundToInt() else state.telemetry.rollDeg.roundToInt()
                val yDeg = if (state.isSafetyMode) state.simFlip.targetYaw.roundToInt() else state.telemetry.yawDeg.roundToInt()
                AxisBadge(stringResource(R.string.axis_pitch), pDeg, AcidLime, Modifier.weight(1f))
                AxisBadge(stringResource(R.string.axis_roll), rDeg, ElectricCyan, Modifier.weight(1f))
                AxisBadge(stringResource(R.string.axis_yaw), yDeg, BlazeTangerine, Modifier.weight(1f))
                OrientationBadge(isFaceUp = state.telemetry.isFaceUp || state.isSafetyMode && state.phase != GamePhase.BAILED)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom control area depending on mode
            if (state.isSafetyMode) {
                SafetySimControls(
                    phase = state.phase,
                    onSimulateTrick = onSimulateTrick,
                    onSimulateRandom = onSimulateRandom,
                    onSimulateBail = onSimulateBail
                )
            } else {
                RealSensorControls(
                    phase = state.phase,
                    lastTrickName = state.lastLanded?.trick?.name,
                    onCalibrate = onCalibrate,
                    onSwitchToSafety = onToggleSafetyMode
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Red bail flash overlay
        if (bailFlash.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CrimsonBail.copy(alpha = bailFlash.value))
            )
        }

        // Dramatic Bail / Game Over overlay
        AnimatedVisibility(
            visible = state.phase == GamePhase.BAILED,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            BailGameOverOverlay(
                score = state.currentScore,
                bestStreak = state.bestStreakThisRun,
                tricksLanded = state.tricksThisRun,
                isNewRecord = state.isNewRecordThisRun && state.currentScore > 0,
                onPlayAgain = onRestartRun
            )
        }

        // Friendly first-launch safety reminder
        if (state.showSafetyDialog) {
            AlertDialog(
                onDismissRequest = onDismissSafetyDialog,
                containerColor = ConcreteSurface,
                icon = {
                    Surface(
                        shape = CircleShape,
                        color = BlazeTangerine.copy(alpha = 0.18f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = BlazeTangerine
                            )
                        }
                    }
                },
                title = {
                    Text(
                        text = stringResource(R.string.safety_dialog_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChalkWhite,
                        textAlign = TextAlign.Center
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.safety_dialog_body),
                        style = MaterialTheme.typography.bodyLarge,
                        color = SmokeMuted,
                        textAlign = TextAlign.Center
                    )
                },
                confirmButton = {
                    Button(
                        onClick = onDismissSafetyDialog,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AcidLime,
                            contentColor = AsphaltNight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("safety_dialog_confirm")
                    ) {
                        Text(
                            text = stringResource(R.string.safety_dialog_confirm),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun HudStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ConcreteSurface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, ConcreteOutline.copy(alpha = 0.8f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SmokeMuted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                icon?.invoke()
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    color = accent
                )
            }
        }
    }
}

@Composable
private fun AxisBadge(
    label: String,
    degrees: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ConcreteSurface.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SmokeMuted
            )
            Text(
                text = stringResource(R.string.deg_format, degrees),
                style = MaterialTheme.typography.labelLarge,
                color = accent
            )
        }
    }
}

@Composable
private fun OrientationBadge(isFaceUp: Boolean) {
    val bg = if (isFaceUp) AcidLime.copy(alpha = 0.16f) else CrimsonBail.copy(alpha = 0.25f)
    val fg = if (isFaceUp) AcidLime else CrimsonBail
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "POS",
                style = MaterialTheme.typography.labelSmall,
                color = fg.copy(alpha = 0.8f)
            )
            Text(
                text = if (isFaceUp) "▲" else "▼",
                style = MaterialTheme.typography.labelLarge,
                color = fg
            )
        }
    }
}

@Composable
private fun RealSensorControls(
    phase: GamePhase,
    lastTrickName: String?,
    onCalibrate: () -> Unit,
    onSwitchToSafety: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ConcreteSurface.copy(alpha = 0.92f),
        border = BorderStroke(
            width = 1.dp,
            color = if (phase == GamePhase.SPINNING) ElectricCyan else ConcreteOutline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            if (phase == GamePhase.SPINNING) R.string.state_spinning_title else R.string.state_ready_title
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (phase == GamePhase.SPINNING) ElectricCyan else AcidLime
                    )
                    Text(
                        text = stringResource(
                            if (phase == GamePhase.SPINNING) R.string.state_spinning_hint else R.string.state_ready_hint
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SmokeMuted
                    )
                }
                if (lastTrickName != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ConcreteElevated
                    ) {
                        Text(
                            text = lastTrickName,
                            style = MaterialTheme.typography.labelSmall,
                            color = AcidLime,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCalibrate,
                    border = BorderStroke(1.dp, ConcreteOutline),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("calibrate_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.GpsFixed,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.action_calibrate),
                        color = ChalkWhite,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Button(
                    onClick = onSwitchToSafety,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ConcreteElevated,
                        contentColor = BlazeTangerine
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_safety_mode_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.action_safety_mode),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun SafetySimControls(
    phase: GamePhase,
    onSimulateTrick: (SkateTrick) -> Unit,
    onSimulateRandom: () -> Unit,
    onSimulateBail: () -> Unit
) {
    val quickTricks = remember {
        listOfNotNull(
            TrickCatalog.findById("frontflip_360"),
            TrickCatalog.findById("backflip_360"),
            TrickCatalog.findById("kickflip"),
            TrickCatalog.findById("heelflip"),
            TrickCatalog.findById("shuvit_360"),
            TrickCatalog.findById("tre_flip"),
            TrickCatalog.findById("hardflip"),
            TrickCatalog.findById("impossible"),
            TrickCatalog.findById("cosmic_900")
        )
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ConcreteSurface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, BlazeTangerine.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.safe_sim_section_title),
                style = MaterialTheme.typography.labelSmall,
                color = BlazeTangerine
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickTricks.forEach { trick ->
                    FilterChip(
                        selected = false,
                        onClick = { onSimulateTrick(trick) },
                        enabled = phase == GamePhase.READY,
                        label = {
                            Text(
                                text = trick.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ConcreteElevated,
                            labelColor = ChalkWhite
                        ),
                        modifier = Modifier.testTag("sim_trick_${trick.id}")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onSimulateRandom,
                    enabled = phase == GamePhase.READY,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AcidLime,
                        contentColor = AsphaltNight
                    ),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .weight(1.35f)
                        .testTag("sim_random_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Casino,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.action_trigger_flip),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                OutlinedButton(
                    onClick = onSimulateBail,
                    enabled = phase == GamePhase.READY,
                    border = BorderStroke(1.dp, CrimsonBail.copy(alpha = 0.7f)),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sim_bail_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = CrimsonBail,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = stringResource(R.string.safe_sim_bail_button),
                        color = CrimsonBail,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun BailGameOverOverlay(
    score: Int,
    bestStreak: Int,
    tricksLanded: Int,
    isNewRecord: Boolean,
    onPlayAgain: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AsphaltNight.copy(alpha = 0.84f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ConcreteSurface,
            border = BorderStroke(2.dp, CrimsonBail),
            tonalElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = CrimsonBail.copy(alpha = 0.18f),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = CrimsonBail,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.bail_title),
                        style = MaterialTheme.typography.displayMedium,
                        color = CrimsonBail,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.bail_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = SmokeMuted,
                        textAlign = TextAlign.Center
                    )
                }

                if (isNewRecord) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = GoldTrophy
                    ) {
                        Text(
                            text = stringResource(R.string.bail_new_record_banner),
                            style = MaterialTheme.typography.labelSmall,
                            color = AsphaltNight,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryMiniTile(
                        label = stringResource(R.string.score_label),
                        value = score.toString(),
                        color = AcidLime,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMiniTile(
                        label = stringResource(R.string.bail_tricks_landed),
                        value = tricksLanded.toString(),
                        color = ElectricCyan,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMiniTile(
                        label = stringResource(R.string.bail_best_streak),
                        value = "x$bestStreak",
                        color = BlazeTangerine,
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = onPlayAgain,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AcidLime,
                        contentColor = AsphaltNight
                    ),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("play_again_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = stringResource(R.string.action_play_again),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryMiniTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ConcreteElevated,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SmokeMuted,
                maxLines = 1
            )
        }
    }
}
