package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.alarm.AlarmScheduler
import com.example.challenge.ChallengeEngine
import com.example.data.model.ChallengeQuestion
import com.example.data.model.QuestionSource
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.AnswerFeedback
import com.example.ui.RingingUiState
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

/** Disables context-menu Copy/Paste toolbar during Phrase Typing challenges. */
private object DisabledTextToolbar : TextToolbar {
    override val status: TextToolbarStatus = TextToolbarStatus.Hidden
    override fun hide() = Unit
    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?
    ) = Unit
}

@Composable
fun AlarmRingingScreen(
    state: RingingUiState,
    onAppendMathDigit: (String) -> Unit,
    onToggleMathSign: () -> Unit,
    onBackspaceMath: () -> Unit,
    onClearMath: () -> Unit,
    onSubmitMath: () -> Unit,
    onSubmitChoice: (Int) -> Unit,
    onTypingChanged: (String) -> Unit,
    onSubmitTyping: () -> Unit,
    onOpenEmergency: () -> Unit,
    onCloseEmergency: () -> Unit,
    onEmergencyPressStart: () -> Unit,
    onEmergencyPressRelease: () -> Unit,
    onFinishSolved: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Strictly block back press while alarm is ringing and unsolved
    BackHandler(enabled = !state.isSolved) {
        // Intentionally consumed — cannot dismiss or snooze without solving
    }

    val strings = LocalAppStrings.current
    val haptic = LocalHapticFeedback.current

    // Haptic tick each second during continuous 30s emergency hold
    LaunchedEffect(state.emergencySecondsLeft, state.isHoldingEmergency) {
        if (state.isHoldingEmergency && state.emergencySecondsLeft > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    // Auto-close briefly after solved celebration
    LaunchedEffect(state.isSolved) {
        if (state.isSolved) {
            delay(1_800L)
            onFinishSolved()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "alarm_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.48f,
        animationSpec = infiniteRepeatable(
            animation = tween(1_100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val (timeText, periodText) = AlarmScheduler.formatTime12h(
        state.alarmHour,
        state.alarmMinute,
        strings
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        if (state.isSolved) SolvedEmerald.copy(alpha = 0.28f) else SunriseAmber.copy(alpha = pulseAlpha * 0.55f),
                        MidnightBg,
                        MidnightBg
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = SunriseAmber)
            }
        } else if (state.isSolved) {
            SolvedCelebrationView(
                solvedByEmergency = state.solvedByEmergency,
                onDone = onFinishSolved
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 620.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Locked Ringing Header Pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AlertCrimson.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = AlertCrimson,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.ringingBannerLocked,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFFCA5A5)
                        )
                    }
                }

                // 2. Time & Label + No-Snooze Note
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = SunriseAmber,
                            modifier = Modifier
                                .padding(bottom = 10.dp)
                                .size(26.dp)
                        )
                        Text(
                            text = timeText,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 44.sp,
                            color = LunarText
                        )
                        Text(
                            text = periodText,
                            style = MaterialTheme.typography.titleMedium,
                            color = SunriseSoft,
                            modifier = Modifier.padding(bottom = 7.dp)
                        )
                    }
                    if (state.alarmLabel.isNotBlank()) {
                        Text(
                            text = state.alarmLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = LunarText
                        )
                    }
                    Text(
                        text = strings.ringingNoSnoozeNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = IndigoMutedText,
                        textAlign = TextAlign.Center
                    )
                }

                // 3. Challenge Progress Bar & Badges
                MidnightCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = SunriseAmber.copy(alpha = 0.35f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.questionProgress(
                                    (state.currentIndex + 1).coerceAtMost(state.totalQuestions),
                                    state.totalQuestions
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                color = SunriseAmber,
                                modifier = Modifier.testTag("ringing_question_progress")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ChallengeBadgePill(type = state.challengeType)
                                DifficultyBadgePill(difficulty = state.difficulty)
                            }
                        }

                        LinearProgressIndicator(
                            progress = {
                                (state.currentIndex.toFloat() / state.totalQuestions.toFloat()).coerceIn(0f, 1f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = SunriseAmber,
                            trackColor = MidnightSurfaceHigh
                        )
                    }
                }

                // 4. Instant Feedback Banner
                AnimatedVisibility(
                    visible = state.feedback != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    val fb = state.feedback
                    if (fb != null) {
                        val isCorrect = fb == AnswerFeedback.CORRECT
                        val fbColor = if (isCorrect) SolvedEmerald else AlertCrimson
                        val fbText = when (fb) {
                            AnswerFeedback.CORRECT -> strings.correctFeedback
                            AnswerFeedback.WRONG -> strings.wrongFeedback
                            AnswerFeedback.WRONG_REPLACED -> strings.wrongReplacedFeedback
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = fbColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, fbColor.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = fbColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = fbText,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = fbColor
                                )
                            }
                        }
                    }
                }

                // 5. Active Challenge Card
                AnimatedContent(
                    targetState = state.currentQuestion,
                    label = "challenge_question_transition"
                ) { question ->
                    when (question) {
                        is ChallengeQuestion.MathQuestion -> MathChallengePane(
                            question = question,
                            input = state.mathInput,
                            onDigit = onAppendMathDigit,
                            onToggleSign = onToggleMathSign,
                            onBackspace = onBackspaceMath,
                            onClear = onClearMath,
                            onSubmit = onSubmitMath
                        )
                        is ChallengeQuestion.ChoiceQuestion -> ChoiceChallengePane(
                            question = question,
                            language = state.language,
                            onSelectOption = onSubmitChoice
                        )
                        is ChallengeQuestion.TypingQuestion -> TypingChallengePane(
                            question = question,
                            input = state.typingInput,
                            pasteBlocked = state.pasteBlockedFlag,
                            onInputChanged = onTypingChanged,
                            onSubmit = onSubmitTyping
                        )
                        null -> Unit
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 6. Limited Emergency Bypass Trigger (No Snooze, Strictly Capped)
                val quota = state.emergencyQuota
                OutlinedButton(
                    onClick = onOpenEmergency,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_emergency_bypass_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (quota.isAvailable) MidnightOutline else AlertCrimson.copy(alpha = 0.45f)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.HealthAndSafety,
                        contentDescription = null,
                        tint = if (quota.isAvailable) IndigoMutedText else AlertCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (quota.isAvailable) {
                            strings.emergencyButtonLabel(quota.remaining, quota.maxPerMonth)
                        } else {
                            strings.emergencyExhaustedLabel
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (quota.isAvailable) IndigoMutedText else AlertCrimson
                    )
                }
            }
        }
    }

    if (state.isEmergencyDialogOpen && !state.isSolved) {
        EmergencyBypassDialog(
            state = state,
            onDismiss = onCloseEmergency,
            onPressStart = onEmergencyPressStart,
            onPressRelease = onEmergencyPressRelease
        )
    }
}

@Composable
private fun MathChallengePane(
    question: ChallengeQuestion.MathQuestion,
    input: String,
    onDigit: (String) -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit
) {
    val strings = LocalAppStrings.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MidnightCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MidnightSurfaceVariant
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!question.hint.isNullOrBlank()) {
                    Text(
                        text = question.hint,
                        style = MaterialTheme.typography.labelLarge,
                        color = SunriseSoft
                    )
                }
                Text(
                    text = question.expression,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = LunarText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("math_expression_text")
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MidnightBg,
                    border = BorderStroke(1.5.dp, SunriseAmber.copy(alpha = 0.6f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = input.ifEmpty { "—" },
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = if (input.isEmpty()) IndigoMutedText else SunriseAmber,
                            modifier = Modifier.testTag("math_answer_display")
                        )
                    }
                }
            }
        }

        // Ergonomic 3x4 Numeric Keypad
        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9")
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { digit ->
                        KeypadButton(
                            label = digit,
                            onClick = { onDigit(digit) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("math_key_$digit")
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KeypadButton(
                    label = strings.negativeKey,
                    onClick = onToggleSign,
                    isAccent = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("math_key_sign")
                )
                KeypadButton(
                    label = "0",
                    onClick = { onDigit("0") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("math_key_0")
                )
                Surface(
                    onClick = onBackspace,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .testTag("math_key_backspace"),
                    shape = RoundedCornerShape(16.dp),
                    color = MidnightSurfaceVariant,
                    border = BorderStroke(1.dp, MidnightOutline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = strings.clearKey,
                            tint = SunriseSoft
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onClear,
                modifier = Modifier
                    .weight(0.32f)
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MidnightOutline)
            ) {
                Text(text = strings.clearKey, color = IndigoMutedText)
            }
            Button(
                onClick = onSubmit,
                enabled = input.isNotBlank() && input != "-",
                modifier = Modifier
                    .weight(0.68f)
                    .height(54.dp)
                    .testTag("submit_math_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SunriseAmber,
                    contentColor = OnSunrise
                )
            ) {
                Text(
                    text = strings.submitAnswer,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun KeypadButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isAccent: Boolean = false
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(16.dp),
        color = if (isAccent) MidnightSurfaceVariant else MidnightSurface,
        border = BorderStroke(1.dp, MidnightOutline.copy(alpha = 0.7f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = if (isAccent) SunriseSoft else LunarText
            )
        }
    }
}

@Composable
private fun ChoiceChallengePane(
    question: ChallengeQuestion.ChoiceQuestion,
    language: AppLanguage,
    onSelectOption: (Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val letters = if (language == AppLanguage.AR) listOf("أ", "ب", "ج", "د") else listOf("A", "B", "C", "D")

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MidnightCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MidnightSurfaceVariant
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (question.source == QuestionSource.AI_PLACEHOLDER_SAMPLE) {
                    Text(
                        text = strings.sampleAiTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = CelestialBlue
                    )
                }
                Text(
                    text = question.prompt,
                    style = MaterialTheme.typography.titleLarge,
                    color = LunarText,
                    modifier = Modifier.testTag("choice_prompt_text")
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            question.options.forEachIndexed { index, option ->
                Surface(
                    onClick = { onSelectOption(index) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("choice_option_$index"),
                    shape = RoundedCornerShape(18.dp),
                    color = MidnightSurface,
                    border = BorderStroke(1.dp, MidnightOutline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(SunriseAmber.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letters.getOrElse(index) { "${index + 1}" },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = SunriseAmber
                            )
                        }
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge,
                            color = LunarText,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TypingChallengePane(
    question: ChallengeQuestion.TypingQuestion,
    input: String,
    pasteBlocked: Boolean,
    onInputChanged: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val strings = LocalAppStrings.current
    val target = question.targetPhrase
    val accuracy = ChallengeEngine.computeTypingAccuracyPercent(target, input)

    val highlightedTarget = buildAnnotatedString {
        target.forEachIndexed { idx, char ->
            val typed = input.getOrNull(idx)
            val color = when {
                typed == null -> LunarText
                typed == char -> SolvedEmerald
                else -> AlertCrimson
            }
            withStyle(SpanStyle(color = color, fontWeight = if (typed != null) FontWeight.Bold else FontWeight.Medium)) {
                append(char)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MidnightCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MidnightSurfaceVariant
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.typingPasteDisabled,
                        style = MaterialTheme.typography.labelSmall,
                        color = IndigoMutedText
                    )
                    Text(
                        text = strings.typingAccuracyLabel(accuracy),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (accuracy == 100) SolvedEmerald else SunriseAmber
                    )
                }
                Text(
                    text = highlightedTarget,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.testTag("typing_target_phrase")
                )
            }
        }

        // Disable context-menu Paste via custom LocalTextToolbar
        CompositionLocalProvider(LocalTextToolbar provides DisabledTextToolbar) {
            OutlinedTextField(
                value = input,
                onValueChange = onInputChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("typing_input_field"),
                placeholder = {
                    Text(text = strings.typingPlaceholder, color = IndigoMutedText)
                },
                minLines = 3,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (pasteBlocked) AlertCrimson else SunriseAmber,
                    unfocusedBorderColor = MidnightOutline,
                    focusedContainerColor = MidnightSurface,
                    unfocusedContainerColor = MidnightSurface,
                    focusedTextColor = LunarText,
                    unfocusedTextColor = LunarText,
                    cursorColor = SunriseAmber
                )
            )
        }

        if (pasteBlocked) {
            Text(
                text = strings.typingPasteDisabled,
                style = MaterialTheme.typography.labelMedium,
                color = AlertCrimson
            )
        }

        Button(
            onClick = onSubmit,
            enabled = input.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("submit_typing_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SunriseAmber,
                contentColor = OnSunrise
            )
        ) {
            Text(
                text = strings.submitAnswer,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun EmergencyBypassDialog(
    state: RingingUiState,
    onDismiss: () -> Unit,
    onPressStart: () -> Unit,
    onPressRelease: () -> Unit
) {
    val strings = LocalAppStrings.current
    val quota = state.emergencyQuota

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        MidnightCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MidnightSurface,
            borderColor = AlertCrimson.copy(alpha = 0.55f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.HealthAndSafety,
                    contentDescription = null,
                    tint = AlertCrimson,
                    modifier = Modifier.size(34.dp)
                )

                Text(
                    text = strings.emergencyDialogTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = LunarText,
                    textAlign = TextAlign.Center
                )

                if (!quota.isAvailable) {
                    Text(
                        text = strings.emergencyLockedBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = IndigoMutedText,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = strings.emergencyDialogBody(quota.remaining, quota.maxPerMonth),
                        style = MaterialTheme.typography.bodySmall,
                        color = IndigoMutedText,
                        textAlign = TextAlign.Center
                    )

                    // 30-second continuous hold circular ring
                    Box(
                        modifier = Modifier
                            .size(168.dp)
                            .clip(CircleShape)
                            .background(
                                if (state.isHoldingEmergency) {
                                    AlertCrimson.copy(alpha = 0.14f)
                                } else {
                                    MidnightSurfaceVariant
                                }
                            )
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    onPressStart()
                                    waitForUpOrCancellation()
                                    onPressRelease()
                                }
                            }
                            .testTag("emergency_hold_circle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                            val strokeWidth = 10.dp.toPx()
                            drawArc(
                                color = MidnightOutline,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokeWidth)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(SunriseAmber, SunriseGlow, AlertCrimson, SunriseAmber)
                                ),
                                startAngle = -90f,
                                sweepAngle = 360f * state.emergencyHoldProgress,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Fingerprint,
                                contentDescription = strings.emergencyHoldInstruction,
                                tint = if (state.isHoldingEmergency) AlertCrimson else SunriseAmber,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = "${state.emergencySecondsLeft}s",
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                color = LunarText
                            )
                        }
                    }

                    Text(
                        text = if (state.isHoldingEmergency) {
                            strings.emergencyHoldActive(state.emergencySecondsLeft)
                        } else {
                            strings.emergencyHoldInstruction
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (state.isHoldingEmergency) SunriseAmber else LunarText,
                        textAlign = TextAlign.Center
                    )

                    if (state.emergencyResetWarning) {
                        Text(
                            text = strings.emergencyHoldResetWarning,
                            style = MaterialTheme.typography.labelMedium,
                            color = AlertCrimson,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("emergency_back_button")
                ) {
                    Text(
                        text = strings.backToChallenge,
                        style = MaterialTheme.typography.labelLarge,
                        color = CelestialBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun SolvedCelebrationView(
    solvedByEmergency: Boolean,
    onDone: () -> Unit
) {
    val strings = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(SolvedEmerald.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = SolvedEmerald,
                modifier = Modifier.size(58.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = if (solvedByEmergency) strings.emergencyHoldComplete else strings.allChallengesSolvedTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = LunarText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = strings.allChallengesSolvedSubtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = IndigoMutedText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))
        Button(
            onClick = onDone,
            modifier = Modifier
                .height(50.dp)
                .testTag("solved_done_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SolvedEmerald,
                contentColor = OnSunrise
            )
        ) {
            Text(
                text = strings.navAlarms,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
