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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Rotate90DegreesCcw
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.model.PlayerStats
import com.example.model.SkateTrick
import com.example.model.TrickAxisTag
import com.example.model.TrickCatalog
import com.example.model.TrickDifficulty
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AsphaltNight
import com.example.ui.theme.BlazeTangerine
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.ConcreteElevated
import com.example.ui.theme.ConcreteOutline
import com.example.ui.theme.ConcreteSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GoldTrophy
import com.example.ui.theme.SmokeMuted

private enum class TrickFilter {
    ALL,
    UNLOCKED,
    LOCKED
}

@Composable
fun TricksScreen(
    stats: PlayerStats,
    isSafetyMode: Boolean,
    onTryTrickInSafety: (SkateTrick) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(TrickFilter.ALL) }

    val filteredTricks = remember(stats.trickCounts, selectedFilter) {
        TrickCatalog.all.filter { trick ->
            val unlocked = (stats.trickCounts[trick.id] ?: 0) > 0
            when (selectedFilter) {
                TrickFilter.ALL -> true
                TrickFilter.UNLOCKED -> unlocked
                TrickFilter.LOCKED -> !unlocked
            }
        }
    }

    val unlockedTotal = stats.unlockedCount
    val allCount = TrickCatalog.all.size
    val progress = if (allCount > 0) unlockedTotal.toFloat() / allCount else 0f

    val previewHero = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_deck_hero)
    } else {
        null
    }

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
                // Hero deck graphic banner
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = ConcreteSurface,
                    border = BorderStroke(1.dp, ConcreteOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_deck_hero,
                            contentDescription = stringResource(R.string.tricks_title),
                            placeholder = previewHero,
                            error = previewHero,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            AsphaltNight.copy(alpha = 0.25f),
                                            AsphaltNight.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.tricks_title),
                                style = MaterialTheme.typography.headlineLarge,
                                color = AcidLime
                            )
                            Text(
                                text = stringResource(R.string.tricks_unlocked_progress, unlockedTotal, allCount),
                                style = MaterialTheme.typography.titleMedium,
                                color = ChalkWhite
                            )
                            LinearProgressIndicator(
                                progress = { progress },
                                color = AcidLime,
                                trackColor = ConcreteElevated,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == TrickFilter.ALL,
                        onClick = { selectedFilter = TrickFilter.ALL },
                        label = { Text(stringResource(R.string.trick_filter_all)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AcidLime,
                            selectedLabelColor = AsphaltNight,
                            containerColor = ConcreteSurface,
                            labelColor = ChalkWhite
                        ),
                        modifier = Modifier.testTag("filter_all")
                    )
                    FilterChip(
                        selected = selectedFilter == TrickFilter.UNLOCKED,
                        onClick = { selectedFilter = TrickFilter.UNLOCKED },
                        label = { Text(stringResource(R.string.trick_filter_unlocked)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan,
                            selectedLabelColor = AsphaltNight,
                            containerColor = ConcreteSurface,
                            labelColor = ChalkWhite
                        ),
                        modifier = Modifier.testTag("filter_unlocked")
                    )
                    FilterChip(
                        selected = selectedFilter == TrickFilter.LOCKED,
                        onClick = { selectedFilter = TrickFilter.LOCKED },
                        label = { Text(stringResource(R.string.trick_filter_locked)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BlazeTangerine,
                            selectedLabelColor = AsphaltNight,
                            containerColor = ConcreteSurface,
                            labelColor = ChalkWhite
                        ),
                        modifier = Modifier.testTag("filter_locked")
                    )
                }
            }

            if (filteredTricks.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ConcreteSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = AcidLime,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = stringResource(
                                    if (selectedFilter == TrickFilter.UNLOCKED) {
                                        R.string.trick_empty_unlocked
                                    } else {
                                        R.string.trick_empty_locked
                                    }
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                color = SmokeMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(filteredTricks, key = { it.id }) { trick ->
                    val landedCount = stats.trickCounts[trick.id] ?: 0
                    TrickCatalogCard(
                        trick = trick,
                        landedCount = landedCount,
                        canTapToTry = isSafetyMode,
                        onClick = {
                            if (isSafetyMode) onTryTrickInSafety(trick)
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun TrickCatalogCard(
    trick: SkateTrick,
    landedCount: Int,
    canTapToTry: Boolean,
    onClick: () -> Unit
) {
    val unlocked = landedCount > 0
    val diffColor = when (trick.difficulty) {
        TrickDifficulty.BASIC -> AcidLime
        TrickDifficulty.INTER -> ElectricCyan
        TrickDifficulty.HARD -> BlazeTangerine
        TrickDifficulty.LEGEND -> GoldTrophy
    }
    val diffLabel = stringResource(
        when (trick.difficulty) {
            TrickDifficulty.BASIC -> R.string.diff_basic
            TrickDifficulty.INTER -> R.string.diff_inter
            TrickDifficulty.HARD -> R.string.diff_hard
            TrickDifficulty.LEGEND -> R.string.diff_legend
        }
    )
    val axisIcon: ImageVector = when (trick.axisTag) {
        TrickAxisTag.VERTICAL -> Icons.Filled.SwapVert
        TrickAxisTag.LATERAL -> Icons.Filled.ScreenRotation
        TrickAxisTag.PLANO -> Icons.Filled.Rotate90DegreesCcw
        TrickAxisTag.COMBO -> Icons.Filled.AutoAwesome
    }

    Surface(
        onClick = onClick,
        enabled = canTapToTry,
        shape = RoundedCornerShape(18.dp),
        color = if (unlocked) ConcreteSurface else ConcreteSurface.copy(alpha = 0.72f),
        border = BorderStroke(
            width = 1.dp,
            color = if (unlocked) diffColor.copy(alpha = 0.55f) else ConcreteOutline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trick_card_${trick.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (unlocked) diffColor.copy(alpha = 0.16f) else ConcreteElevated,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = axisIcon,
                        contentDescription = null,
                        tint = if (unlocked) diffColor else SmokeMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = trick.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (unlocked) ChalkWhite else ChalkWhite.copy(alpha = 0.75f)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = diffColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = diffLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = diffColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = trick.descriptionEs,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SmokeMuted
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = trick.hintDegrees,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                    Text(
                        text = stringResource(R.string.trick_pts_base, trick.basePoints),
                        style = MaterialTheme.typography.labelSmall,
                        color = AcidLime,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (unlocked) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = AcidLime,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(R.string.trick_landed_count, landedCount),
                        style = MaterialTheme.typography.labelLarge,
                        color = AcidLime
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = SmokeMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
