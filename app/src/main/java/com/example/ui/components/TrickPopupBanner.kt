package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LandedTrickEvent
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AsphaltNight
import com.example.ui.theme.BlazeTangerine
import com.example.ui.theme.ConcreteSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GoldTrophy

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrickPopupBanner(
    event: LandedTrickEvent?,
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible && event != null,
        enter = scaleIn(
            initialScale = 0.72f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        ) + slideInVertically(initialOffsetY = { -it / 2 }) + fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        event?.let { landed ->
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ConcreteSurface.copy(alpha = 0.94f),
                border = BorderStroke(
                    width = 2.dp,
                    color = if (landed.isNewRecord) GoldTrophy else AcidLime
                ),
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = landed.trick.name.uppercase(),
                        style = MaterialTheme.typography.headlineLarge,
                        color = if (landed.isNewRecord) GoldTrophy else AcidLime,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.pts_earned, landed.totalPoints),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (landed.streakMultiplier > 1) {
                            BonusPill(
                                text = stringResource(R.string.streak_multiplier, landed.streakMultiplier),
                                bg = BlazeTangerine,
                                fg = AsphaltNight
                            )
                        }
                        if (landed.isPerfect) {
                            BonusPill(
                                text = stringResource(R.string.bonus_perfect, 25),
                                bg = ElectricCyan,
                                fg = AsphaltNight
                            )
                        }
                        if (landed.isVarietyBonus) {
                            BonusPill(
                                text = stringResource(R.string.bonus_variety, 15),
                                bg = AcidLime,
                                fg = AsphaltNight
                            )
                        }
                        if (landed.isNewTrick) {
                            BonusPill(
                                text = stringResource(R.string.bonus_new_trick),
                                bg = GoldTrophy,
                                fg = AsphaltNight
                            )
                        }
                        if (landed.isNewRecord) {
                            BonusPill(
                                text = stringResource(R.string.bonus_new_record),
                                bg = GoldTrophy,
                                fg = AsphaltNight
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BonusPill(
    text: String,
    bg: Color,
    fg: Color
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
