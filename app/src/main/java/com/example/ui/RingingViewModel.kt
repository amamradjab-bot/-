package com.example.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.alarm.AlarmRingingService
import com.example.challenge.ChallengeEngine
import com.example.data.local.AppDatabase
import com.example.data.local.EmergencyQuotaState
import com.example.data.local.PreferencesManager
import com.example.data.local.currentYearMonthKey
import com.example.data.model.ChallengeQuestion
import com.example.data.model.ChallengeType
import com.example.data.model.DifficultyLevel
import com.example.i18n.AppLanguage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.ceil

enum class AnswerFeedback {
    CORRECT,
    WRONG,
    WRONG_REPLACED
}

data class RingingUiState(
    val isLoading: Boolean = true,
    val language: AppLanguage = AppLanguage.AR,
    val alarmLabel: String = "",
    val alarmHour: Int = 7,
    val alarmMinute: Int = 0,
    val challengeType: ChallengeType = ChallengeType.MATH,
    val difficulty: DifficultyLevel = DifficultyLevel.MEDIUM,
    val questions: List<ChallengeQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val mathInput: String = "",
    val typingInput: String = "",
    val pasteBlockedFlag: Boolean = false,
    val feedback: AnswerFeedback? = null,
    val isSolved: Boolean = false,
    val solvedByEmergency: Boolean = false,
    val emergencyQuota: EmergencyQuotaState = EmergencyQuotaState(0, monthKey = currentYearMonthKey()),
    val isEmergencyDialogOpen: Boolean = false,
    val isHoldingEmergency: Boolean = false,
    val emergencyHoldProgress: Float = 0f,
    val emergencySecondsLeft: Int = EMERGENCY_HOLD_SECONDS,
    val emergencyResetWarning: Boolean = false
) {
    val currentQuestion: ChallengeQuestion?
        get() = questions.getOrNull(currentIndex)

    val totalQuestions: Int
        get() = questions.size.coerceAtLeast(1)

    companion object {
        const val EMERGENCY_HOLD_SECONDS = 30
        const val EMERGENCY_HOLD_DURATION_MS = 30_000L
    }
}

class RingingViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val preferencesManager = PreferencesManager(application)
    private val challengeEngine = ChallengeEngine(db.cachedQuestionDao())

    private val _uiState = MutableStateFlow(RingingUiState())
    val uiState: StateFlow<RingingUiState> = _uiState.asStateFlow()

    private var emergencyHoldJob: Job? = null
    private var feedbackJob: Job? = null
    private var initialized = false

    init {
        viewModelScope.launch {
            preferencesManager.preferencesFlow.collect { prefs ->
                _uiState.update { state ->
                    state.copy(
                        language = prefs.language,
                        emergencyQuota = prefs.emergencyQuota
                    )
                }
            }
        }
    }

    fun initializeSession(
        alarmId: Long,
        adhocTypeName: String? = null,
        adhocDifficultyName: String? = null,
        adhocCount: Int = 3,
        adhocLabel: String? = null
    ) {
        if (initialized) return
        initialized = true

        viewModelScope.launch {
            val prefs = preferencesManager.getCurrentPreferences()
            val alarm = if (alarmId > 0L) db.alarmDao().getAlarmById(alarmId) else null
            val now = Calendar.getInstance()

            val type = alarm?.challengeTypeEnum
                ?: ChallengeType.entries.firstOrNull { it.name == adhocTypeName }
                ?: ChallengeType.MATH
            val diff = alarm?.difficultyEnum
                ?: DifficultyLevel.entries.firstOrNull { it.name == adhocDifficultyName }
                ?: DifficultyLevel.MEDIUM
            val count = (alarm?.questionCount ?: adhocCount).coerceIn(1, 10)
            val label = alarm?.label?.ifBlank { adhocLabel.orEmpty() } ?: adhocLabel.orEmpty()
            val hour = alarm?.hour ?: now.get(Calendar.HOUR_OF_DAY)
            val minute = alarm?.minute ?: now.get(Calendar.MINUTE)

            val sessionQuestions = challengeEngine.buildSession(
                type = type,
                difficulty = diff,
                count = count,
                language = prefs.language
            )

            _uiState.update {
                it.copy(
                    isLoading = false,
                    language = prefs.language,
                    alarmLabel = label,
                    alarmHour = hour,
                    alarmMinute = minute,
                    challengeType = type,
                    difficulty = diff,
                    questions = sessionQuestions,
                    currentIndex = 0,
                    emergencyQuota = prefs.emergencyQuota
                )
            }
        }
    }

    // ==================== MATH INPUT ====================

    fun appendMathDigit(digit: String) {
        _uiState.update { state ->
            if (state.mathInput.length >= 6) return@update state
            state.copy(mathInput = state.mathInput + digit, feedback = null)
        }
    }

    fun toggleMathSign() {
        _uiState.update { state ->
            val updated = if (state.mathInput.startsWith("-")) {
                state.mathInput.removePrefix("-")
            } else {
                "-${state.mathInput}"
            }
            state.copy(mathInput = updated, feedback = null)
        }
    }

    fun backspaceMath() {
        _uiState.update { state ->
            state.copy(mathInput = state.mathInput.dropLast(1), feedback = null)
        }
    }

    fun clearMath() {
        _uiState.update { it.copy(mathInput = "", feedback = null) }
    }

    fun submitMathAnswer() {
        val state = _uiState.value
        val question = state.currentQuestion as? ChallengeQuestion.MathQuestion ?: return
        val parsed = state.mathInput.trim().toIntOrNull()
        if (parsed == question.expectedAnswer) {
            advanceOrComplete()
        } else {
            _uiState.update { it.copy(mathInput = "") }
            flashFeedback(AnswerFeedback.WRONG)
        }
    }

    // ==================== CHOICE (TRIVIA & LOGIC) ====================

    fun submitChoiceAnswer(selectedIndex: Int) {
        val state = _uiState.value
        val question = state.currentQuestion as? ChallengeQuestion.ChoiceQuestion ?: return
        if (selectedIndex == question.correctIndex) {
            advanceOrComplete()
        } else {
            // Replace current choice question with a fresh one so blind guessing doesn't work
            viewModelScope.launch {
                val replacement = challengeEngine.replacementQuestion(
                    type = state.challengeType,
                    difficulty = state.difficulty,
                    language = state.language,
                    excludePrompt = question.prompt
                )
                _uiState.update { s ->
                    val mutable = s.questions.toMutableList()
                    if (s.currentIndex in mutable.indices) {
                        mutable[s.currentIndex] = replacement
                    }
                    s.copy(questions = mutable)
                }
                flashFeedback(AnswerFeedback.WRONG_REPLACED)
            }
        }
    }

    // ==================== TYPING INPUT ====================

    fun onTypingInputChanged(newValue: String) {
        val current = _uiState.value.typingInput
        // Block paste bursts (> 3 chars inserted in a single input event)
        if (newValue.length - current.length > 3) {
            _uiState.update { it.copy(pasteBlockedFlag = true) }
            return
        }
        _uiState.update {
            it.copy(
                typingInput = newValue,
                pasteBlockedFlag = false,
                feedback = null
            )
        }
    }

    fun submitTypingAnswer() {
        val state = _uiState.value
        val question = state.currentQuestion as? ChallengeQuestion.TypingQuestion ?: return
        val expected = ChallengeEngine.normalizeTyping(question.targetPhrase)
        val actual = ChallengeEngine.normalizeTyping(state.typingInput)
        if (expected == actual) {
            advanceOrComplete()
        } else {
            flashFeedback(AnswerFeedback.WRONG)
        }
    }

    // ==================== PROGRESSION ====================

    private fun advanceOrComplete() {
        val state = _uiState.value
        val nextIndex = state.currentIndex + 1
        if (nextIndex >= state.questions.size) {
            silenceAndComplete(byEmergency = false)
        } else {
            _uiState.update {
                it.copy(
                    currentIndex = nextIndex,
                    mathInput = "",
                    typingInput = "",
                    pasteBlockedFlag = false
                )
            }
            flashFeedback(AnswerFeedback.CORRECT)
        }
    }

    private fun flashFeedback(feedback: AnswerFeedback) {
        feedbackJob?.cancel()
        _uiState.update { it.copy(feedback = feedback) }
        feedbackJob = viewModelScope.launch {
            delay(1_400L)
            _uiState.update { it.copy(feedback = null) }
        }
    }

    // ==================== EMERGENCY 30-SECOND HOLD ====================

    fun openEmergencyDialog() {
        _uiState.update {
            it.copy(
                isEmergencyDialogOpen = true,
                isHoldingEmergency = false,
                emergencyHoldProgress = 0f,
                emergencySecondsLeft = RingingUiState.EMERGENCY_HOLD_SECONDS,
                emergencyResetWarning = false
            )
        }
    }

    fun closeEmergencyDialog() {
        emergencyHoldJob?.cancel()
        emergencyHoldJob = null
        _uiState.update {
            it.copy(
                isEmergencyDialogOpen = false,
                isHoldingEmergency = false,
                emergencyHoldProgress = 0f,
                emergencySecondsLeft = RingingUiState.EMERGENCY_HOLD_SECONDS,
                emergencyResetWarning = false
            )
        }
    }

    fun startEmergencyHold() {
        if (!_uiState.value.emergencyQuota.isAvailable || _uiState.value.isSolved) return
        emergencyHoldJob?.cancel()

        val startTime = SystemClock.elapsedRealtime()
        _uiState.update {
            it.copy(
                isHoldingEmergency = true,
                emergencyHoldProgress = 0f,
                emergencySecondsLeft = RingingUiState.EMERGENCY_HOLD_SECONDS,
                emergencyResetWarning = false
            )
        }

        emergencyHoldJob = viewModelScope.launch {
            while (isActive) {
                val elapsed = SystemClock.elapsedRealtime() - startTime
                val progress = (elapsed.toFloat() / RingingUiState.EMERGENCY_HOLD_DURATION_MS).coerceIn(0f, 1f)
                val remainingMs = (RingingUiState.EMERGENCY_HOLD_DURATION_MS - elapsed).coerceAtLeast(0L)
                val secondsLeft = ceil(remainingMs / 1000.0).toInt().coerceIn(0, RingingUiState.EMERGENCY_HOLD_SECONDS)

                _uiState.update {
                    it.copy(
                        emergencyHoldProgress = progress,
                        emergencySecondsLeft = secondsLeft
                    )
                }

                if (elapsed >= RingingUiState.EMERGENCY_HOLD_DURATION_MS) {
                    val consumed = preferencesManager.consumeEmergencyBypass()
                    if (consumed) {
                        silenceAndComplete(byEmergency = true)
                    } else {
                        _uiState.update {
                            it.copy(
                                isHoldingEmergency = false,
                                emergencyHoldProgress = 0f,
                                emergencySecondsLeft = RingingUiState.EMERGENCY_HOLD_SECONDS
                            )
                        }
                    }
                    break
                }
                delay(50L)
            }
        }
    }

    fun cancelEmergencyHoldEarly() {
        val wasHolding = _uiState.value.isHoldingEmergency
        val alreadySolved = _uiState.value.isSolved
        emergencyHoldJob?.cancel()
        emergencyHoldJob = null
        if (wasHolding && !alreadySolved) {
            _uiState.update {
                it.copy(
                    isHoldingEmergency = false,
                    emergencyHoldProgress = 0f,
                    emergencySecondsLeft = RingingUiState.EMERGENCY_HOLD_SECONDS,
                    emergencyResetWarning = true
                )
            }
        }
    }

    private fun silenceAndComplete(byEmergency: Boolean) {
        emergencyHoldJob?.cancel()
        AlarmRingingService.stopAlarm(getApplication())
        _uiState.update {
            it.copy(
                isSolved = true,
                solvedByEmergency = byEmergency,
                isEmergencyDialogOpen = false,
                isHoldingEmergency = false,
                emergencyHoldProgress = if (byEmergency) 1f else 0f
            )
        }
    }

    override fun onCleared() {
        emergencyHoldJob?.cancel()
        feedbackJob?.cancel()
        super.onCleared()
    }
}
