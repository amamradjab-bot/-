package com.example

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.alarm.AlarmRingingService
import com.example.ui.RingingViewModel
import com.example.ui.screens.AlarmRingingScreen
import com.example.ui.theme.AwakeIQTheme

class AlarmRingingActivity : ComponentActivity() {

    private val viewModel: RingingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureLockScreenDisplay()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val alarmId = intent.getLongExtra(AlarmRingingService.EXTRA_ALARM_ID, -1L)
        val adhocType = intent.getStringExtra(EXTRA_ADHOC_TYPE)
        val adhocDifficulty = intent.getStringExtra(EXTRA_ADHOC_DIFFICULTY)
        val adhocCount = intent.getIntExtra(EXTRA_ADHOC_COUNT, 3)
        val adhocLabel = intent.getStringExtra(EXTRA_ADHOC_LABEL)

        viewModel.initializeSession(
            alarmId = alarmId,
            adhocTypeName = adhocType,
            adhocDifficultyName = adhocDifficulty,
            adhocCount = adhocCount,
            adhocLabel = adhocLabel
        )

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            AwakeIQTheme(language = state.language) {
                AlarmRingingScreen(
                    state = state,
                    onAppendMathDigit = viewModel::appendMathDigit,
                    onToggleMathSign = viewModel::toggleMathSign,
                    onBackspaceMath = viewModel::backspaceMath,
                    onClearMath = viewModel::clearMath,
                    onSubmitMath = viewModel::submitMathAnswer,
                    onSubmitChoice = viewModel::submitChoiceAnswer,
                    onTypingChanged = viewModel::onTypingInputChanged,
                    onSubmitTyping = viewModel::submitTypingAnswer,
                    onOpenEmergency = viewModel::openEmergencyDialog,
                    onCloseEmergency = viewModel::closeEmergencyDialog,
                    onEmergencyPressStart = viewModel::startEmergencyHold,
                    onEmergencyPressRelease = viewModel::cancelEmergencyHoldEarly,
                    onFinishSolved = { finish() }
                )
            }
        }
    }

    private fun configureLockScreenDisplay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    companion object {
        const val EXTRA_ADHOC_TYPE = "extra_adhoc_type"
        const val EXTRA_ADHOC_DIFFICULTY = "extra_adhoc_difficulty"
        const val EXTRA_ADHOC_COUNT = "extra_adhoc_count"
        const val EXTRA_ADHOC_LABEL = "extra_adhoc_label"
    }
}
