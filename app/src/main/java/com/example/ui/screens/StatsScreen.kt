package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Skateboarding
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PlayerStats
import com.example.model.SensitivityLevel
import com.example.model.TrickCatalog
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen(
    stats: PlayerStats,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onChangeSensitivity: (SensitivityLevel) -> Unit,
    onResetRecords: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showResetConfirm by remember { mutableStateOf(false) }
    val dateFormatter = remember { SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault()) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AsphaltNight)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.stats_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = AcidLime,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            // Personal Records Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BigRecordTile(
                            label = stringResource(R.string.stats_best_score),
                            value = stats.highScore.toString(),
                            icon = Icons.Filled.EmojiEvents,
                            accent = GoldTrophy,
                            modifier = Modifier.weight(1f)
                        )
                        BigRecordTile(
                            label = stringResource(R.string.stats_best_streak),
                            value = "x${stats.bestStreak}",
                            icon = Icons.Filled.LocalFireDepartment,
                            accent = BlazeTangerine,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BigRecordTile(
                            label = stringResource(R.string.stats_total_tricks),
                            value = stats.totalTricks.toString(),
                            icon = Icons.Filled.Skateboarding,
                            accent = AcidLime,
                            modifier = Modifier.weight(1f)
                        )
                        BigRecordTile(
                            label = stringResource(R.string.stats_total_bails),
                            value = stats.totalBails.toString(),
                            icon = Icons.Filled.Bolt,
                            accent = CrimsonBail,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BigRecordTile(
                            label = stringResource(R.string.stats_unlocked_tricks),
                            value = "${stats.unlockedCount}/${TrickCatalog.all.size}",
                            icon = Icons.Filled.Star,
                            accent = ElectricCyan,
                            modifier = Modifier.weight(1f)
                        )
                        val fav = stats.favoriteTrick
                        BigRecordTile(
                            label = stringResource(R.string.stats_favorite_trick),
                            value = fav?.first?.name ?: stringResource(R.string.stats_no_favorite),
                            icon = Icons.Filled.Skateboarding,
                            accent = AcidLime,
                            compactValue = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Settings Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ConcreteSurface,
                    border = BorderStroke(1.dp, ConcreteOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = ChalkWhite
                        )

                        SettingToggleRow(
                            icon = Icons.AutoMirrored.Filled.VolumeUp,
                            label = stringResource(R.string.setting_sound),
                            checked = stats.soundEnabled,
                            onCheckedChange = { onToggleSound() },
                            testTag = "setting_sound_switch"
                        )

                        SettingToggleRow(
                            icon = Icons.Filled.Vibration,
                            label = stringResource(R.string.setting_haptics),
                            checked = stats.hapticsEnabled,
                            onCheckedChange = { onToggleHaptics() },
                            testTag = "setting_haptics_switch"
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.setting_sensitivity),
                                style = MaterialTheme.typography.titleMedium,
                                color = ChalkWhite
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SensitivityLevel.entries.forEach { level ->
                                    val label = stringResource(
                                        when (level) {
                                            SensitivityLevel.LOW -> R.string.sensitivity_low
                                            SensitivityLevel.MEDIUM -> R.string.sensitivity_medium
                                            SensitivityLevel.HIGH -> R.string.sensitivity_high
                                        }
                                    )
                                    FilterChip(
                                        selected = stats.sensitivity == level,
                                        onClick = { onChangeSensitivity(level) },
                                        label = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ElectricCyan,
                                            selectedLabelColor = AsphaltNight,
                                            containerColor = ConcreteElevated,
                                            labelColor = ChalkWhite
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("sensitivity_${level.name.lowercase()}")
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            border = BorderStroke(1.dp, CrimsonBail.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reset_records_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = null,
                                tint = CrimsonBail,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = stringResource(R.string.setting_reset),
                                color = CrimsonBail,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Recent Runs History
            item {
                Text(
                    text = stringResource(R.string.stats_recent_runs),
                    style = MaterialTheme.typography.titleLarge,
                    color = ChalkWhite,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (stats.recentRuns.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ConcreteSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.stats_empty_runs),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SmokeMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(22.dp)
                        )
                    }
                }
            } else {
                items(stats.recentRuns, key = { it.timestampMs }) { run ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ConcreteSurface,
                        border = BorderStroke(1.dp, ConcreteOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = stringResource(
                                        R.string.stats_run_line,
                                        run.tricksLanded,
                                        run.bestStreak
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChalkWhite
                                )
                                Text(
                                    text = dateFormatter.format(Date(run.timestampMs)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SmokeMuted
                                )
                            }
                            Text(
                                text = "${run.score} pts",
                                style = MaterialTheme.typography.headlineMedium,
                                color = AcidLime
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }

        if (showResetConfirm) {
            AlertDialog(
                onDismissRequest = { showResetConfirm = false },
                containerColor = ConcreteSurface,
                title = {
                    Text(
                        text = stringResource(R.string.reset_dialog_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChalkWhite
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.reset_dialog_body),
                        style = MaterialTheme.typography.bodyLarge,
                        color = SmokeMuted
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showResetConfirm = false
                            onResetRecords()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonBail,
                            contentColor = ChalkWhite
                        ),
                        modifier = Modifier.testTag("confirm_reset_button")
                    ) {
                        Text(stringResource(R.string.reset_dialog_confirm))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetConfirm = false }) {
                        Text(
                            text = stringResource(R.string.reset_dialog_cancel),
                            color = ChalkWhite
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun BigRecordTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    compactValue: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ConcreteSurface,
        border = BorderStroke(1.dp, ConcreteOutline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = SmokeMuted,
                    maxLines = 1
                )
            }
            Text(
                text = value,
                style = if (compactValue) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.displayMedium
                },
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) AcidLime else SmokeMuted,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = ChalkWhite
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AsphaltNight,
                checkedTrackColor = AcidLime,
                uncheckedThumbColor = SmokeMuted,
                uncheckedTrackColor = ConcreteElevated
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
