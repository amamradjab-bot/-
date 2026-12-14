package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AlarmRingingActivity
import com.example.alarm.AlarmRingingService
import com.example.alarm.AlarmScheduler
import com.example.challenge.AiQuestionRepository
import com.example.challenge.ChallengeEngine
import com.example.challenge.PlaceholderAiQuestionRepository
import com.example.data.local.AlarmEntity
import com.example.data.local.AlarmRepository
import com.example.data.local.AppDatabase
import com.example.data.local.CachedQuestionEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.UserPreferences
import com.example.data.model.ChallengeType
import com.example.data.model.DifficultyLevel
import com.example.i18n.AppLanguage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AlarmViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val alarmRepository = AlarmRepository(db.alarmDao())
    private val cachedQuestionDao = db.cachedQuestionDao()
    private val preferencesManager = PreferencesManager(application)
    private val alarmScheduler = AlarmScheduler(application)
    private val challengeEngine = ChallengeEngine(cachedQuestionDao)
    private val aiRepository: AiQuestionRepository = PlaceholderAiQuestionRepository(cachedQuestionDao)

    val preferences: StateFlow<UserPreferences> = preferencesManager.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserPreferences()
    )

    val alarms: StateFlow<List<AlarmEntity>> = alarmRepository.alarms.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val cachedQuestions: StateFlow<List<CachedQuestionEntity>> = preferences
        .map { it.language.code }
        .flatMapLatest { langCode -> cachedQuestionDao.observeByLanguage(langCode) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _isGeneratingPack = MutableStateFlow(false)
    val isGeneratingPack: StateFlow<Boolean> = _isGeneratingPack.asStateFlow()

    private val _canScheduleExactAlarms = MutableStateFlow(alarmScheduler.canScheduleExactAlarms())
    val canScheduleExactAlarms: StateFlow<Boolean> = _canScheduleExactAlarms.asStateFlow()

    private val _toastEvent = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    val isLiveAiEnabled: Boolean = aiRepository.isLiveAiEnabled

    fun refreshExactAlarmPermission() {
        _canScheduleExactAlarms.value = alarmScheduler.canScheduleExactAlarms()
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = preferences.value.language.toggle()
            preferencesManager.setLanguage(next)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesManager.setLanguage(language)
        }
    }

    fun setGradualVolumeDefault(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setGradualVolumeDefault(enabled)
        }
    }

    fun saveAlarm(alarm: AlarmEntity, savedToast: String) {
        viewModelScope.launch {
            val saved = alarmRepository.saveAlarm(alarm)
            if (saved.isEnabled) {
                alarmScheduler.schedule(saved)
            } else {
                alarmScheduler.cancel(saved.id)
            }
            _toastEvent.tryEmit(savedToast)
        }
    }

    fun toggleAlarmEnabled(alarm: AlarmEntity, enabled: Boolean) {
        viewModelScope.launch {
            alarmRepository.setEnabled(alarm.id, enabled)
            val updated = alarm.copy(isEnabled = enabled)
            if (enabled) {
                alarmScheduler.schedule(updated)
            } else {
                alarmScheduler.cancel(alarm.id)
            }
        }
    }

    fun deleteAlarm(alarmId: Long, deletedToast: String) {
        viewModelScope.launch {
            alarmScheduler.cancel(alarmId)
            alarmRepository.deleteAlarm(alarmId)
            _toastEvent.tryEmit(deletedToast)
        }
    }

    fun triggerTestRing(alarm: AlarmEntity) {
        val ctx = getApplication<Application>()
        AlarmRingingService.startAlarm(
            context = ctx,
            alarmId = alarm.id,
            label = alarm.label,
            vibrate = alarm.vibrate,
            gradualVolume = alarm.gradualVolume,
            isTestMode = true
        )
        // Also bring ringing screen directly to front in foreground interactive sessions
        val intent = Intent(ctx, AlarmRingingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(AlarmRingingService.EXTRA_ALARM_ID, alarm.id)
            putExtra(AlarmRingingService.EXTRA_TEST_MODE, true)
        }
        ctx.startActivity(intent)
    }

    fun triggerAdHocTestRing(
        type: ChallengeType,
        difficulty: DifficultyLevel,
        questionCount: Int,
        label: String
    ) {
        val ctx = getApplication<Application>()
        val gradual = preferences.value.gradualVolumeDefault
        AlarmRingingService.startAlarm(
            context = ctx,
            alarmId = -1L,
            label = label,
            vibrate = true,
            gradualVolume = gradual,
            isTestMode = true
        )
        val intent = Intent(ctx, AlarmRingingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(AlarmRingingService.EXTRA_ALARM_ID, -1L)
            putExtra(AlarmRingingService.EXTRA_TEST_MODE, true)
            putExtra(AlarmRingingActivity.EXTRA_ADHOC_TYPE, type.name)
            putExtra(AlarmRingingActivity.EXTRA_ADHOC_DIFFICULTY, difficulty.name)
            putExtra(AlarmRingingActivity.EXTRA_ADHOC_COUNT, questionCount)
            putExtra(AlarmRingingActivity.EXTRA_ADHOC_LABEL, label)
        }
        ctx.startActivity(intent)
    }

    fun generateSampleAiPack(onSuccessMessage: (Int) -> String) {
        if (_isGeneratingPack.value) return
        viewModelScope.launch {
            _isGeneratingPack.value = true
            try {
                val result = aiRepository.generateFreshSamplePack(preferences.value.language)
                _toastEvent.tryEmit(onSuccessMessage(result.addedCount))
            } finally {
                _isGeneratingPack.value = false
            }
        }
    }

    fun previewExample(type: ChallengeType, difficulty: DifficultyLevel): String {
        return challengeEngine.previewExample(type, difficulty, preferences.value.language)
    }
}
