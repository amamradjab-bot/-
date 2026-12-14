package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AlarmOn
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.alarm.AlarmScheduler
import com.example.data.local.AlarmEntity
import com.example.data.local.EmergencyQuotaState
import com.example.i18n.LocalAppStrings
import com.example.ui.components.ChallengeBadgePill
import com.example.ui.components.DifficultyBadgePill
import com.example.ui.components.MidnightCard
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.CelestialBlue
import com.example.ui.theme.IndigoMutedText
import com.example.ui.theme.LunarText
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.MidnightSurfaceVariant
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnSunrise
import com.example.ui.theme.SolvedEmerald
import com.example.ui.theme.SunriseAmber
import com.example.ui.theme.SunriseGlow
import com.example.ui.theme.SunriseSoft
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun AlarmHubScreen(
    alarms: List<AlarmEntity>,
    emergencyQuota: EmergencyQuotaState,
    canScheduleExactAlarms: Boolean,
    onToggleLanguage: () -> Unit,
    onRequestExactAlarmPermission: () -> Unit,
    onCreateAlarm: () -> Unit,
    onEditAlarm: (AlarmEntity) -> Unit,
    onToggleAlarm: (AlarmEntity, Boolean) -> Unit,
    onTestRingAlarm: (AlarmEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val nextTriggerPair = remember(alarms, nowMillis) {
        alarms.filter { it.isEnabled }
            .map { it to AlarmScheduler.computeNextTriggerMillis(it, nowMillis) }
            .minByOrNull { it.second }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = 110.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Brand & Language Bar
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    Brush.linearGradient(listOf(SunriseAmber, SunriseGlow))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AlarmOn,
                                contentDescription = strings.appBrandTitle,
                                tint = OnSunrise,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = strings.appBrandTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = LunarText
                            )
                            Text(
                                text = strings.appBrandSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = IndigoMutedText
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Emergency quota badge
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (emergencyQuota.isAvailable) {
                                MidnightSurfaceVariant
                            } else {
                                AlertCrimson.copy(alpha = 0.16f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (emergencyQuota.isAvailable) MidnightOutline else AlertCrimson.copy(alpha = 0.45f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.HealthAndSafety,
                                    contentDescription = strings.emergencyBadgeLabel,
                                    tint = if (emergencyQuota.isAvailable) SunriseSoft else AlertCrimson,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = strings.emergencyRemainingShort(
                                        emergencyQuota.remaining,
                                        emergencyQuota.maxPerMonth
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (emergencyQuota.isAvailable) LunarText else AlertCrimson
                                )
                            }
                        }

                        // Instant Bilingual Toggle
                        Surface(
                            onClick = onToggleLanguage,
                            modifier = Modifier.testTag("language_toggle_button"),
                            shape = RoundedCornerShape(12.dp),
                            color = MidnightSurfaceVariant,
                            border = BorderStroke(1.dp, CelestialBlue.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Language,
                                    contentDescription = strings.languageSettingTitle,
                                    tint = CelestialBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.languageToggleLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CelestialBlue
                                )
                            }
                        }
                    }
                }
            }

            // Atmospheric Midnight-Dawn Hero Clock Card
            item(key = "hero_clock") {
                DawnHeroClockCard(
                    nowMillis = nowMillis,
                    nextTriggerPair = nextTriggerPair
                )
            }

            // Exact alarm permission guidance (only shown if restricted on Android 12+)
            if (!canScheduleExactAlarms) {
                item(key = "exact_alarm_banner") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SunriseAmber.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, SunriseAmber.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WarningAmber,
                                contentDescription = null,
                                tint = SunriseAmber,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = strings.exactAlarmWarning,
                                style = MaterialTheme.typography.bodySmall,
                                color = SunriseSoft,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = onRequestExactAlarmPermission,
                                modifier = Modifier.testTag("grant_exact_alarm_button"),
                                border = BorderStroke(1.dp, SunriseAmber),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = strings.grantPermissionAction,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SunriseAmber
                                )
                            }
                        }
                    }
                }
            }

            // Alarms list or Empty State
            if (alarms.isEmpty()) {
                item(key = "empty_state") {
                    AnimatedVisibility(visible = true, enter = fadeIn()) {
                        EmptyAlarmsCard(onCreateAlarm = onCreateAlarm)
                    }
                }
            } else {
                items(items = alarms, key = { it.id }) { alarm ->
                    AlarmCardItem(
                        alarm = alarm,
                        nowMillis = nowMillis,
                        onClick = { onEditAlarm(alarm) },
                        onToggle = { enabled -> onToggleAlarm(alarm, enabled) },
                        onTestRing = { onTestRingAlarm(alarm) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DawnHeroClockCard(
    nowMillis: Long,
    nextTriggerPair: Pair<AlarmEntity, Long>?
) {
    val strings = LocalAppStrings.current
    val cal = remember(nowMillis) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
    val (clockText, periodText) = AlarmScheduler.formatTime12h(
        cal.get(Calendar.HOUR_OF_DAY),
        cal.get(Calendar.MINUTE),
        strings
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(198.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(MidnightSurface)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_dawn_horizon_1797196206993),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MidnightBg.copy(alpha = 0.58f),
                            MidnightBg.copy(alpha = 0.35f),
                            MidnightBg.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Next Alarm Status Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (nextTriggerPair != null) {
                        SunriseAmber.copy(alpha = 0.22f)
                    } else {
                        MidnightSurfaceVariant.copy(alpha = 0.85f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (nextTriggerPair != null) SunriseAmber.copy(alpha = 0.55f) else MidnightOutline
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = if (nextTriggerPair != null) SunriseAmber else IndigoMutedText,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (nextTriggerPair != null) {
                                AlarmScheduler.formatCountdown(nextTriggerPair.second, strings, nowMillis)
                            } else {
                                strings.noActiveAlarmTitle
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (nextTriggerPair != null) SunriseSoft else IndigoMutedText
                        )
                    }
                }
            }

            // Big Crisp Current Time
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = clockText,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 52.sp,
                    lineHeight = 56.sp,
                    color = LunarText,
                    letterSpacing = (-1.5).sp
                )
                Text(
                    text = periodText,
                    style = MaterialTheme.typography.titleLarge,
                    color = SunriseSoft,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            // Bottom Next Alarm Meta
            if (nextTriggerPair != null) {
                val (nextAlarm, _) = nextTriggerPair
                val (nTime, nPeriod) = AlarmScheduler.formatTime12h(
                    nextAlarm.hour,
                    nextAlarm.minute,
                    strings
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.nextAlarmLabel}: $nTime $nPeriod • ${nextAlarm.label.ifBlank { strings.defaultAlarmLabel }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = LunarText.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Text(
                    text = strings.noActiveAlarmSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = IndigoMutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AlarmCardItem(
    alarm: AlarmEntity,
    nowMillis: Long,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onTestRing: () -> Unit
) {
    val strings = LocalAppStrings.current
    val (timeText, periodText) = AlarmScheduler.formatTime12h(alarm.hour, alarm.minute, strings)
    val repeatSummary = AlarmScheduler.formatRepeatSummary(alarm, strings)
    val activeAlpha = if (alarm.isEnabled) 1f else 0.56f
    val borderColor = if (alarm.isEnabled) {
        SunriseAmber.copy(alpha = 0.35f)
    } else {
        MidnightOutline.copy(alpha = 0.45f)
    }

    MidnightCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("alarm_card_${alarm.id}")
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        borderColor = borderColor,
        containerColor = if (alarm.isEnabled) MidnightSurface else MidnightSurface.copy(alpha = 0.72f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = timeText,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 34.sp,
                            color = LunarText.copy(alpha = activeAlpha)
                        )
                        Text(
                            text = periodText,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (alarm.isEnabled) SunriseAmber else IndigoMutedText,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = alarm.label.ifBlank { strings.defaultAlarmLabel },
                        style = MaterialTheme.typography.titleMedium,
                        color = LunarText.copy(alpha = activeAlpha),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (alarm.isEnabled) {
                            val nextMs = AlarmScheduler.computeNextTriggerMillis(alarm, nowMillis)
                            "$repeatSummary  •  ${AlarmScheduler.formatCountdown(nextMs, strings, nowMillis)}"
                        } else {
                            repeatSummary
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = IndigoMutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Switch(
                    checked = alarm.isEnabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.testTag("alarm_toggle_${alarm.id}"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OnSunrise,
                        checkedTrackColor = SunriseAmber,
                        uncheckedThumbColor = IndigoMutedText,
                        uncheckedTrackColor = MidnightSurfaceHigh,
                        uncheckedBorderColor = MidnightOutline
                    )
                )
            }

            // Challenge metadata & instant test-ring pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChallengeBadgePill(type = alarm.challengeTypeEnum)
                    DifficultyBadgePill(difficulty = alarm.difficultyEnum)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MidnightSurfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = SunriseSoft,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = strings.questionsCountLabel(alarm.questionCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = LunarText
                            )
                        }
                    }
                }

                Surface(
                    onClick = onTestRing,
                    modifier = Modifier.testTag("test_ring_${alarm.id}"),
                    shape = RoundedCornerShape(12.dp),
                    color = SunriseAmber.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, SunriseAmber.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = strings.testRingButton,
                            tint = SunriseAmber,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = strings.testRingButton,
                            style = MaterialTheme.typography.labelMedium,
                            color = SunriseAmber
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyAlarmsCard(onCreateAlarm: () -> Unit) {
    val strings = LocalAppStrings.current
    MidnightCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = SunriseAmber.copy(alpha = 0.25f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(SunriseAmber.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Alarm,
                    contentDescription = null,
                    tint = SunriseAmber,
                    modifier = Modifier.size(34.dp)
                )
            }
            Text(
                text = strings.emptyAlarmsTitle,
                style = MaterialTheme.typography.titleLarge,
                color = LunarText
            )
            Text(
                text = strings.emptyAlarmsBody,
                style = MaterialTheme.typography.bodyMedium,
                color = IndigoMutedText,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onCreateAlarm,
                modifier = Modifier
                    .height(50.dp)
                    .testTag("empty_create_alarm_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SunriseAmber,
                    contentColor = OnSunrise
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.addAlarmButton,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
