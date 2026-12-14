package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AlarmEntity
import com.example.data.model.ChallengeType
import com.example.data.model.DifficultyLevel
import com.example.i18n.LocalAppStrings
import com.example.ui.components.MidnightCard
import com.example.ui.components.accentColor
import com.example.ui.components.icon
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.IndigoMutedText
import com.example.ui.theme.LunarText
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.MidnightSurfaceVariant
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnSunrise
import com.example.ui.theme.SunriseAmber
import com.example.ui.theme.SunriseSoft
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun AlarmEditorScreen(
    existingAlarm: AlarmEntity?,
    defaultGradualVolume: Boolean,
    previewProvider: (ChallengeType, DifficultyLevel) -> String,
    onSave: (AlarmEntity) -> Unit,
    onDelete: ((Long) -> Unit)?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val strings = LocalAppStrings.current
    var hour24 by remember(existingAlarm) { mutableIntStateOf(existingAlarm?.hour ?: 6) }
    var minute by remember(existingAlarm) { mutableIntStateOf(existingAlarm?.minute ?: 30) }
    var label by remember(existingAlarm) { mutableStateOf(existingAlarm?.label ?: "") }
    var repeatMask by remember(existingAlarm) { mutableIntStateOf(existingAlarm?.repeatDaysMask ?: 0) }
    var challengeType by remember(existingAlarm) {
        mutableStateOf(existingAlarm?.challengeTypeEnum ?: ChallengeType.MATH)
    }
    var difficulty by remember(existingAlarm) {
        mutableStateOf(existingAlarm?.difficultyEnum ?: DifficultyLevel.MEDIUM)
    }
    var questionCount by remember(existingAlarm) {
        mutableIntStateOf((existingAlarm?.questionCount ?: 3).coerceIn(1, 10))
    }
    var vibrate by remember(existingAlarm) { mutableStateOf(existingAlarm?.vibrate ?: true) }
    var gradualVolume by remember(existingAlarm) {
        mutableStateOf(existingAlarm?.gradualVolume ?: defaultGradualVolume)
    }

    val livePreview = remember(challengeType, difficulty, strings.language) {
        previewProvider(challengeType, difficulty)
    }

    val isPm = hour24 >= 12
    val displayHour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("editor_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.cancelAction,
                        tint = LunarText
                    )
                }
                Text(
                    text = if (existingAlarm == null) strings.newAlarmTitle else strings.editAlarmTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = LunarText
                )
            }

            if (existingAlarm != null && onDelete != null) {
                IconButton(
                    onClick = { onDelete(existingAlarm.id) },
                    modifier = Modifier.testTag("delete_alarm_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = strings.deleteAction,
                        tint = AlertCrimson
                    )
                }
            }
        }

        // Scrollable Body
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Tactile Time Picker Card
            MidnightCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = SunriseAmber.copy(alpha = 0.35f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Hour stepper
                    TimeUnitStepper(
                        valueText = String.format(Locale.US, "%02d", displayHour12),
                        onIncrement = { hour24 = (hour24 + 1) % 24 },
                        onDecrement = { hour24 = (hour24 + 23) % 24 },
                        upTag = "hour_up_button",
                        downTag = "hour_down_button"
                    )

                    Text(
                        text = ":",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 44.sp,
                        color = SunriseAmber,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    // Minute stepper
                    TimeUnitStepper(
                        valueText = String.format(Locale.US, "%02d", minute),
                        onIncrement = { minute = (minute + 1) % 60 },
                        onDecrement = { minute = (minute + 59) % 60 },
                        upTag = "minute_up_button",
                        downTag = "minute_down_button"
                    )

                    Spacer(modifier = Modifier.width(18.dp))

                    // AM / PM vertical toggle
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PeriodChip(
                            text = strings.amLabel,
                            selected = !isPm,
                            onClick = { if (hour24 >= 12) hour24 -= 12 },
                            tag = "period_am_button"
                        )
                        PeriodChip(
                            text = strings.pmLabel,
                            selected = isPm,
                            onClick = { if (hour24 < 12) hour24 += 12 },
                            tag = "period_pm_button"
                        )
                    }
                }
            }

            // 2. Label Input
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("alarm_label_input"),
                placeholder = {
                    Text(
                        text = strings.alarmLabelHint,
                        color = IndigoMutedText
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SunriseAmber,
                    unfocusedBorderColor = MidnightOutline,
                    focusedContainerColor = MidnightSurface,
                    unfocusedContainerColor = MidnightSurface,
                    focusedTextColor = LunarText,
                    unfocusedTextColor = LunarText,
                    cursorColor = SunriseAmber
                )
            )

            // 3. Repeat Days Selector
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.repeatDaysTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = LunarText
                    )
                    Text(
                        text = if (repeatMask == 0) strings.onceOnly else if (repeatMask == 0b1111111) strings.everyDay else "",
                        style = MaterialTheme.typography.labelMedium,
                        color = SunriseSoft
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    strings.dayLetters.forEachIndexed { idx, letter ->
                        val selected = (repeatMask and (1 shl idx)) != 0
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) SunriseAmber else MidnightSurfaceVariant
                                )
                                .clickable {
                                    repeatMask = repeatMask xor (1 shl idx)
                                }
                                .testTag("repeat_day_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) OnSunrise else IndigoMutedText
                            )
                        }
                    }
                }
            }

            // 4. Challenge Type 2x2 Selector
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.challengeTypeTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = LunarText
                )

                val types = ChallengeType.entries
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (rowIdx in 0 until 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (colIdx in 0 until 2) {
                                val item = types[rowIdx * 2 + colIdx]
                                val isSelected = challengeType == item
                                val accent = item.accentColor()
                                Surface(
                                    onClick = { challengeType = item },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("challenge_type_${item.name.lowercase()}"),
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (isSelected) accent.copy(alpha = 0.16f) else MidnightSurface,
                                    border = BorderStroke(
                                        width = if (isSelected) 1.6.dp else 1.dp,
                                        color = if (isSelected) accent else MidnightOutline
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = item.icon(),
                                                contentDescription = item.localizedTitle(strings),
                                                tint = accent,
                                                modifier = Modifier.size(24.dp)
                                            )
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = null,
                                                    tint = accent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = item.localizedTitle(strings),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = LunarText
                                        )
                                        Text(
                                            text = item.localizedDesc(strings),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = IndigoMutedText,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Difficulty Level 4-Tier Control
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.difficultyTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = LunarText
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DifficultyLevel.entries.forEach { level ->
                        val selected = difficulty == level
                        val accent = level.accentColor()
                        Surface(
                            onClick = { difficulty = level },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("difficulty_${level.name.lowercase()}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) accent.copy(alpha = 0.2f) else MidnightSurface,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) accent else MidnightOutline
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = level.localizedLabel(strings),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) accent else IndigoMutedText,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // 6. Live Difficulty Example Preview Card
            MidnightCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MidnightSurfaceVariant,
                borderColor = challengeType.accentColor().copy(alpha = 0.35f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = challengeType.accentColor(),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.livePreviewTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = challengeType.accentColor()
                        )
                    }
                    Text(
                        text = livePreview,
                        style = if (challengeType == ChallengeType.MATH) {
                            MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily)
                        } else {
                            MaterialTheme.typography.bodyMedium
                        },
                        color = LunarText
                    )
                }
            }

            // 7. Question Count Slider (1..10)
            MidnightCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.questionCountTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = LunarText
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SunriseAmber.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = strings.questionsCountLabel(questionCount),
                                style = MaterialTheme.typography.labelLarge,
                                color = SunriseAmber,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { if (questionCount > 1) questionCount-- },
                            modifier = Modifier.testTag("question_count_minus")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Remove,
                                contentDescription = null,
                                tint = LunarText
                            )
                        }
                        Slider(
                            value = questionCount.toFloat(),
                            onValueChange = { questionCount = it.roundToInt().coerceIn(1, 10) },
                            valueRange = 1f..10f,
                            steps = 8,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("question_count_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = SunriseAmber,
                                activeTrackColor = SunriseAmber,
                                inactiveTrackColor = MidnightSurfaceHigh
                            )
                        )
                        IconButton(
                            onClick = { if (questionCount < 10) questionCount++ },
                            modifier = Modifier.testTag("question_count_plus")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                tint = LunarText
                            )
                        }
                    }
                }
            }

            // 8. Sound & Vibration Toggles
            MidnightCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Vibration,
                                contentDescription = null,
                                tint = SunriseSoft
                            )
                            Text(
                                text = strings.vibrateLabel,
                                style = MaterialTheme.typography.bodyLarge,
                                color = LunarText
                            )
                        }
                        Switch(
                            checked = vibrate,
                            onCheckedChange = { vibrate = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = OnSunrise,
                                checkedTrackColor = SunriseAmber
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = SunriseSoft
                            )
                            Column {
                                Text(
                                    text = strings.gradualVolumeLabel,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = LunarText
                                )
                                Text(
                                    text = strings.gradualVolumeSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IndigoMutedText
                                )
                            }
                        }
                        Switch(
                            checked = gradualVolume,
                            onCheckedChange = { gradualVolume = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = OnSunrise,
                                checkedTrackColor = SunriseAmber
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Bottom Save Action Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MidnightSurface,
            border = BorderStroke(1.dp, MidnightOutline.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier
                        .weight(0.4f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MidnightOutline)
                ) {
                    Text(
                        text = strings.cancelAction,
                        color = IndigoMutedText,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Button(
                    onClick = {
                        val entity = AlarmEntity(
                            id = existingAlarm?.id ?: 0L,
                            hour = hour24,
                            minute = minute,
                            label = label.trim(),
                            isEnabled = true,
                            repeatDaysMask = repeatMask,
                            challengeType = challengeType.name,
                            difficulty = difficulty.name,
                            questionCount = questionCount,
                            vibrate = vibrate,
                            gradualVolume = gradualVolume,
                            createdAt = existingAlarm?.createdAt ?: System.currentTimeMillis()
                        )
                        onSave(entity)
                    },
                    modifier = Modifier
                        .weight(0.6f)
                        .height(52.dp)
                        .testTag("save_alarm_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SunriseAmber,
                        contentColor = OnSunrise
                    )
                ) {
                    Text(
                        text = strings.saveAction,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeUnitStepper(
    valueText: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    upTag: String,
    downTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            onClick = onIncrement,
            modifier = Modifier
                .size(48.dp)
                .testTag(upTag),
            shape = CircleShape,
            color = MidnightSurfaceVariant
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowUp,
                    contentDescription = "Increase",
                    tint = SunriseSoft
                )
            }
        }
        Text(
            text = valueText,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 46.sp,
            color = LunarText
        )
        Surface(
            onClick = onDecrement,
            modifier = Modifier
                .size(48.dp)
                .testTag(downTag),
            shape = CircleShape,
            color = MidnightSurfaceVariant
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "Decrease",
                    tint = SunriseSoft
                )
            }
        }
    }
}

@Composable
private fun PeriodChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(width = 56.dp, height = 48.dp)
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) SunriseAmber else MidnightSurfaceVariant,
        border = BorderStroke(1.dp, if (selected) SunriseAmber else MidnightOutline)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) OnSunrise else IndigoMutedText
            )
        }
    }
}
