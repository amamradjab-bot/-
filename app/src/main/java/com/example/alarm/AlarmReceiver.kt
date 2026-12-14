package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private const val TAG = "AlarmReceiver"

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_TRIGGER_ALARM) return
        val alarmId = intent.getLongExtra(EXTRA_ALARM_ID, -1L)
        if (alarmId == -1L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getInstance(context)
                val alarm = db.alarmDao().getAlarmById(alarmId)
                if (alarm != null && alarm.isEnabled) {
                    AlarmRingingService.startAlarm(
                        context = context,
                        alarmId = alarm.id,
                        label = alarm.label,
                        vibrate = alarm.vibrate,
                        gradualVolume = alarm.gradualVolume,
                        isTestMode = false
                    )
                    // Reschedule next occurrence if repeating, otherwise disable one-time alarm
                    val scheduler = AlarmScheduler(context)
                    if (alarm.repeatDaysMask != 0) {
                        scheduler.schedule(alarm)
                    } else {
                        db.alarmDao().setAlarmEnabled(alarm.id, false)
                    }
                } else {
                    Log.d(TAG, "Ignoring trigger for disabled or deleted alarm $alarmId")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error handling alarm broadcast", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_TRIGGER_ALARM = "com.example.alarm.ACTION_TRIGGER_ALARM"
        const val EXTRA_ALARM_ID = "extra_alarm_id"
    }
}
