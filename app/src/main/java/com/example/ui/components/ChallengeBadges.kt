package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.data.model.ChallengeType
import com.example.data.model.DifficultyLevel
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.CelestialBlue
import com.example.ui.theme.ExtremeViolet
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.SolvedEmerald
import com.example.ui.theme.SunriseAmber

fun ChallengeType.icon(): ImageVector = when (this) {
    ChallengeType.MATH -> Icons.Filled.Calculate
    ChallengeType.TRIVIA -> Icons.Filled.Public
    ChallengeType.LOGIC -> Icons.Filled.Extension
    ChallengeType.TYPING -> Icons.Filled.Keyboard
}

fun ChallengeType.accentColor(): Color = when (this) {
    ChallengeType.MATH -> SunriseAmber
    ChallengeType.TRIVIA -> CelestialBlue
    ChallengeType.LOGIC -> ExtremeViolet
    ChallengeType.TYPING -> SolvedEmerald
}

fun DifficultyLevel.accentColor(): Color = when (this) {
    DifficultyLevel.EASY -> SolvedEmerald
    DifficultyLevel.MEDIUM -> CelestialBlue
    DifficultyLevel.HARD -> SunriseAmber
    DifficultyLevel.EXTREME -> AlertCrimson
}

@Composable
fun ChallengeBadgePill(
    type: ChallengeType,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val accent = type.accentColor()
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(accent.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = type.icon(),
            contentDescription = type.localizedTitle(strings),
            tint = accent,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = type.localizedTitle(strings),
            style = MaterialTheme.typography.labelMedium,
            color = accent
        )
    }
}

@Composable
fun DifficultyBadgePill(
    difficulty: DifficultyLevel,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val accent = difficulty.accentColor()
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(accent.copy(alpha = 0.15f))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = difficulty.localizedLabel(strings),
            style = MaterialTheme.typography.labelMedium,
            color = accent
        )
    }
}

@Composable
fun MidnightCard(
    modifier: Modifier = Modifier,
    borderColor: Color = MidnightOutline.copy(alpha = 0.65f),
    containerColor: Color = MidnightSurface,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        content()
    }
}
