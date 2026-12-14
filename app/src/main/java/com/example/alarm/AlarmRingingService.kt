package com.example.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.AlarmRingingActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val TAG = "AlarmRingingService"
private const val CHANNEL_ID = "awakeiq_alarm_ringing_channel"
private const val NOTIFICATION_ID = 4201

class AlarmRingingService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var volumeRampJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_ALARM -> {
                stopRingingAndSelf()
                return START_NOT_STICKY
            }
            else -> {
                val alarmId = intent?.getLongExtra(EXTRA_ALARM_ID, -1L) ?: -1L
                val label = intent?.getStringExtra(EXTRA_ALARM_LABEL).orEmpty()
                val vibrate = intent?.getBooleanExtra(EXTRA_VIBRATE, true) ?: true
                val gradualVolume = intent?.getBooleanExtra(EXTRA_GRADUAL_VOLUME, true) ?: true
                val isTestMode = intent?.getBooleanExtra(EXTRA_TEST_MODE, false) ?: false

                _activeAlarmId.value = alarmId
                createNotificationChannel()
                val notification = buildAlarmNotification(alarmId, label, isTestMode)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ServiceCompat.startForeground(
                        this,
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }

                startAlarmAudio(gradualVolume)
                if (vibrate) {
                    startAlarmVibration()
                }
                launchRingingActivity(alarmId, isTestMode)
            }
        }
        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "AwakeIQ Active Alarm",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Locked challenge alarm ringing notifications"
                    setBypassDnd(true)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                    setSound(null, null) // Audio is managed directly on USAGE_ALARM MediaPlayer
                    enableVibration(false)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    private fun buildAlarmNotification(
        alarmId: Long,
        label: String,
        isTestMode: Boolean
    ): Notification {
        val fullScreenIntent = Intent(this, AlarmRingingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_TEST_MODE, isTestMode)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            NOTIFICATION_ID,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val displayTitle = label.ifBlank { getString(R.string.app_name) }
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(displayTitle)
            .setContentText("Complete the challenge to silence the alarm")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(fullScreenPendingIntent)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .build()
    }

    private fun launchRingingActivity(alarmId: Long, isTestMode: Boolean) {
        try {
            val activityIntent = Intent(this, AlarmRingingActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_ALARM_ID, alarmId)
                putExtra(EXTRA_TEST_MODE, isTestMode)
            }
            startActivity(activityIntent)
        } catch (e: Exception) {
            Log.w(TAG, "Direct activity launch restricted; relying on full-screen notification", e)
        }
    }

    private fun startAlarmAudio(gradualVolume: Boolean) {
        stopAlarmAudio()
        val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: return

        try {
            val player = MediaPlayer().apply {
                setDataSource(applicationContext, alarmUri)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                isLooping = true
                prepare()
                val initialVol = if (gradualVolume) 0.25f else 1.0f
                setVolume(initialVol, initialVol)
                start()
            }
            mediaPlayer = player

            if (gradualVolume) {
                volumeRampJob = serviceScope.launch {
                    val steps = 20
                    for (step in 1..steps) {
                        if (!isActive) break
                        delay(1_000L)
                        val vol = (0.25f + 0.75f * (step.toFloat() / steps)).coerceAtMost(1.0f)
                        try {
                            mediaPlayer?.setVolume(vol, vol)
                        } catch (_: IllegalStateException) {
                            break
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Unable to start alarm MediaPlayer", e)
        }
    }

    private fun startAlarmVibration() {
        try {
            val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            vibrator = vib
            val timings = longArrayOf(0L, 650L, 450L, 650L, 900L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createWaveform(timings, 0))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(timings, 0)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Unable to start vibration", e)
        }
    }

    private fun stopAlarmAudio() {
        volumeRampJob?.cancel()
        volumeRampJob = null
        mediaPlayer?.let { player ->
            try {
                if (player.isPlaying) player.stop()
                player.release()
            } catch (_: Exception) {
            }
        }
        mediaPlayer = null
    }

    private fun stopAlarmVibration() {
        try {
            vibrator?.cancel()
        } catch (_: Exception) {
        }
        vibrator = null
    }

    private fun stopRingingAndSelf() {
        stopAlarmAudio()
        stopAlarmVibration()
        _activeAlarmId.value = null
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        stopAlarmAudio()
        stopAlarmVibration()
        _activeAlarmId.value = null
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START_ALARM = "com.example.alarm.ACTION_START_ALARM"
        const val ACTION_STOP_ALARM = "com.example.alarm.ACTION_STOP_ALARM"
        const val EXTRA_ALARM_ID = "extra_alarm_id"
        const val EXTRA_ALARM_LABEL = "extra_alarm_label"
        const val EXTRA_VIBRATE = "extra_vibrate"
        const val EXTRA_GRADUAL_VOLUME = "extra_gradual_volume"
        const val EXTRA_TEST_MODE = "extra_test_mode"

        private val _activeAlarmId = MutableStateFlow<Long?>(null)
        val activeAlarmId: StateFlow<Long?> = _activeAlarmId.asStateFlow()

        fun startAlarm(
            context: Context,
            alarmId: Long,
            label: String,
            vibrate: Boolean,
            gradualVolume: Boolean,
            isTestMode: Boolean = false
        ) {
            val intent = Intent(context, AlarmRingingService::class.java).apply {
                action = ACTION_START_ALARM
                putExtra(EXTRA_ALARM_ID, alarmId)
                putExtra(EXTRA_ALARM_LABEL, label)
                putExtra(EXTRA_VIBRATE, vibrate)
                putExtra(EXTRA_GRADUAL_VOLUME, gradualVolume)
                putExtra(EXTRA_TEST_MODE, isTestMode)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopAlarm(context: Context) {
            val intent = Intent(context, AlarmRingingService::class.java).apply {
                action = ACTION_STOP_ALARM
            }
            try {
                context.startService(intent)
            } catch (_: Exception) {
                context.stopService(Intent(context, AlarmRingingService::class.java))
            }
        }
    }
}
