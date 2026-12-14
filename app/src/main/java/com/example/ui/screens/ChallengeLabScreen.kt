package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.challenge.OfflineQuestionBank
import com.example.data.local.CachedQuestionEntity
import com.example.data.local.UserPreferences
import com.example.data.model.ChallengeType
import com.example.data.model.DifficultyLevel
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.MidnightCard
import com.example.ui.components.accentColor
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.CelestialBlue
import com.example.ui.theme.ExtremeViolet
import com.example.ui.theme.IndigoMutedText
import com.example.ui.theme.LunarText
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceVariant
import com.example.ui.theme.OnSunrise
import com.example.ui.theme.SolvedEmerald
import com.example.ui.theme.SunriseAmber
import com.example.ui.theme.SunriseSoft

@Composable
fun ChallengeLabScreen(
    preferences: UserPreferences,
    cachedQuestions: List<CachedQuestionEntity>,
    isGeneratingPack: Boolean,
    onGenerateSamplePack: () -> Unit,
    onLaunchPracticeRing: (ChallengeType, DifficultyLevel, Int) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetGradualVolume: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var practiceType by remember { mutableStateOf(ChallengeType.MATH) }
    var practiceDifficulty by remember { mutableStateOf(DifficultyLevel.MEDIUM) }
    var practiceCount by remember { mutableIntStateOf(2) }

    val cachedTriviaCount = cachedQuestions.count { it.challengeType == ChallengeType.TRIVIA.name }
    val cachedLogicCount = cachedQuestions.count { it.challengeType == ChallengeType.LOGIC.name }
    val totalTrivia = OfflineQuestionBank.totalTriviaCount(preferences.language) + cachedTriviaCount
    val totalLogic = OfflineQuestionBank.totalLogicCount(preferences.language) + cachedLogicCount
    val totalTyping = OfflineQuestionBank.totalTypingCount(preferences.language)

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
                top = 16.dp,
                bottom = 110.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "lab_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = strings.labTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = LunarText
                    )
                    Text(
                        text = strings.labSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = IndigoMutedText
                    )
                }
            }

            // 1. Live Locked-Ringing Simulator Card
            item(key = "practice_card") {
                MidnightCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = SunriseAmber.copy(alpha = 0.4f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = strings.practiceTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = LunarText
                            )
                            Text(
                                text = strings.practiceSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = IndigoMutedText
                            )
                        }

                        // Type Chips Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ChallengeType.entries.forEach { type ->
                                val selected = practiceType == type
                                val accent = type.accentColor()
                                Surface(
                                    onClick = { practiceType = type },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) accent.copy(alpha = 0.2f) else MidnightSurfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) accent else MidnightOutline
                                    )
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = type.localizedTitle(strings),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) accent else IndigoMutedText,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Difficulty Chips Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DifficultyLevel.entries.forEach { level ->
                                val selected = practiceDifficulty == level
                                val accent = level.accentColor()
                                Surface(
                                    onClick = { practiceDifficulty = level },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) accent.copy(alpha = 0.2f) else MidnightSurfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) accent else MidnightOutline
                                    )
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = level.localizedLabel(strings),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) accent else IndigoMutedText,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Question count quick selector (1, 2, 3, 5)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(1, 2, 3, 5).forEach { cnt ->
                                val selected = practiceCount == cnt
                                Surface(
                                    onClick = { practiceCount = cnt },
                                    modifier = Modifier.height(36.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) SunriseAmber.copy(alpha = 0.22f) else MidnightSurfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) SunriseAmber else MidnightOutline
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = strings.questionsCountLabel(cnt),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) SunriseAmber else IndigoMutedText
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                onLaunchPracticeRing(practiceType, practiceDifficulty, practiceCount)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("launch_lab_test_ring"),
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SunriseAmber,
                                contentColor = OnSunrise
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.startPracticeButton,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 2. AI Question Generation Notice & Placeholder Sample Pack Loader
            item(key = "ai_notice_card") {
                MidnightCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = CelestialBlue.copy(alpha = 0.4f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = CelestialBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = strings.aiNoticeTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = CelestialBlue
                            )
                        }
                        Text(
                            text = strings.aiNoticeBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = IndigoMutedText
                        )

                        OutlinedButton(
                            onClick = onGenerateSamplePack,
                            enabled = !isGeneratingPack,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("generate_sample_ai_pack_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CelestialBlue.copy(alpha = 0.6f))
                        ) {
                            if (isGeneratingPack) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = CelestialBlue
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.generatingPackLabel,
                                    color = CelestialBlue
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = CelestialBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.generateSamplePackButton,
                                    color = CelestialBlue,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            // 3. Offline Bank Readiness Summary
            item(key = "bank_stats") {
                MidnightCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = strings.bankStatsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = LunarText
                        )
                        BankStatRow(Icons.Filled.Calculate, SunriseAmber, strings.mathUnlimitedLabel)
                        BankStatRow(Icons.Filled.Public, CelestialBlue, strings.triviaStoredLabel(totalTrivia))
                        BankStatRow(Icons.Filled.Extension, ExtremeViolet, strings.logicStoredLabel(totalLogic))
                        BankStatRow(Icons.Filled.Keyboard, SolvedEmerald, strings.typingPhrasesLabel(totalTyping))
                    }
                }
            }

            // 4. Cached Placeholder Sample Previews (if loaded)
            if (cachedQuestions.isNotEmpty()) {
                item(key = "samples_title") {
                    Text(
                        text = strings.recentSamplePreviewTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = CelestialBlue
                    )
                }
                items(items = cachedQuestions.take(4), key = { it.id }) { q ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MidnightSurface,
                        border = BorderStroke(1.dp, MidnightOutline.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = strings.sampleAiTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = CelestialBlue
                            )
                            Text(
                                text = q.prompt,
                                style = MaterialTheme.typography.bodyMedium,
                                color = LunarText
                            )
                        }
                    }
                }
            }

            // 5. Emergency Monthly Quota Card
            item(key = "emergency_quota_card") {
                val quota = preferences.emergencyQuota
                MidnightCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (quota.isAvailable) SunriseAmber.copy(alpha = 0.35f) else AlertCrimson.copy(alpha = 0.5f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.HealthAndSafety,
                                    contentDescription = null,
                                    tint = if (quota.isAvailable) SunriseAmber else AlertCrimson
                                )
                                Text(
                                    text = strings.emergencyQuotaCardTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = LunarText
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                repeat(quota.maxPerMonth) { idx ->
                                    val available = idx < quota.remaining
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (available) SolvedEmerald else AlertCrimson.copy(alpha = 0.35f)
                                            )
                                    )
                                }
                            }
                        }

                        Text(
                            text = strings.emergencyQuotaCardBody(
                                quota.remaining,
                                quota.maxPerMonth,
                                quota.monthKey
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = IndigoMutedText
                        )
                    }
                }
            }

            // 6. Settings Card (Language + Gradual Volume)
            item(key = "settings_card") {
                MidnightCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = strings.settingsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = LunarText
                        )

                        // Language Switcher
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Language,
                                    contentDescription = null,
                                    tint = CelestialBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = strings.languageSettingTitle,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = LunarText
                                    )
                                    Text(
                                        text = strings.languageSettingDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = IndigoMutedText
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LanguageOptionPill(
                                    label = "العربية (RTL)",
                                    selected = preferences.language == AppLanguage.AR,
                                    onClick = { onSetLanguage(AppLanguage.AR) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("select_lang_ar")
                                )
                                LanguageOptionPill(
                                    label = "English (LTR)",
                                    selected = preferences.language == AppLanguage.EN,
                                    onClick = { onSetLanguage(AppLanguage.EN) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("select_lang_en")
                                )
                            }
                        }

                        // Gradual Volume Default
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
                                checked = preferences.gradualVolumeDefault,
                                onCheckedChange = onSetGradualVolume,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = OnSunrise,
                                    checkedTrackColor = SunriseAmber
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BankStatRow(icon: ImageVector, color: Color, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(color.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(17.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = LunarText
        )
    }
}

@Composable
private fun LanguageOptionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) SunriseAmber.copy(alpha = 0.2f) else MidnightSurfaceVariant,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) SunriseAmber else MidnightOutline
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) SunriseAmber else IndigoMutedText
            )
        }
    }
}
