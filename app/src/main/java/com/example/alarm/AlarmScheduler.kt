package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.MainActivity
import com.example.data.local.AlarmEntity
import com.example.i18n.AppStrings
import java.util.Calendar
import java.util.Locale

private const val TAG = "AlarmScheduler"

class AlarmScheduler(private val context: Context) {
    private val alarmManager: AlarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun schedule(alarm: AlarmEntity): Long? {
        if (!alarm.isEnabled) {
            cancel(alarm.id)
            return null
        }
        val triggerAtMillis = computeNextTriggerMillis(alarm)
        val pendingIntent = createAlarmPendingIntent(alarm.id)
        val showIntent = PendingIntent.getActivity(
            context,
            alarm.id.toInt(),
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (canScheduleExactAlarms()) {
                val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)
                alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
            Log.d(TAG, "Scheduled alarm ${alarm.id} for $triggerAtMillis")
        } catch (e: SecurityException) {
            Log.w(TAG, "Exact alarm permission denied; falling back to inexact alarm", e)
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
        return triggerAtMillis
    }

    fun cancel(alarmId: Long) {
        val pendingIntent = createAlarmPendingIntent(alarmId)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    private fun createAlarmPendingIntent(alarmId: Long): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_TRIGGER_ALARM
            putExtra(AlarmReceiver.EXTRA_ALARM_ID, alarmId)
        }
        return PendingIntent.getBroadcast(
            context,
            alarmId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        /**
         * Computes the next future trigger epoch millis for an alarm.
         * repeatDaysMask bits: 0=Sun (Calendar.SUNDAY=1) .. 6=Sat (Calendar.SATURDAY=7).
         */
        fun computeNextTriggerMillis(alarm: AlarmEntity, nowMillis: Long = System.currentTimeMillis()): Long {
            val candidate = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, alarm.hour)
                set(Calendar.MINUTE, alarm.minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            if (alarm.repeatDaysMask == 0) {
                if (candidate.timeInMillis <= nowMillis) {
                    candidate.add(Calendar.DAY_OF_YEAR, 1)
                }
                return candidate.timeInMillis
            }

            for (offsetDays in 0..7) {
                val check = (candidate.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, offsetDays)
                }
                val dayIndex = check.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY // 0..6
                if (alarm.isDaySelected(dayIndex) && check.timeInMillis > nowMillis) {
                    return check.timeInMillis
                }
            }

            // Fallback (should not happen if repeatDaysMask != 0)
            candidate.add(Calendar.DAY_OF_YEAR, 1)
            return candidate.timeInMillis
        }

        fun formatTime12h(hour24: Int, minute: Int, strings: AppStrings): Pair<String, String> {
            val isPm = hour24 >= 12
            val hour12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            val timeStr = String.format(Locale.US, "%02d:%02d", hour12, minute)
            val period = if (isPm) strings.pmLabel else strings.amLabel
            return timeStr to period
        }

        fun formatCountdown(triggerAtMillis: Long, strings: AppStrings, nowMillis: Long = System.currentTimeMillis()): String {
            val diffMillis = (triggerAtMillis - nowMillis).coerceAtLeast(0L)
            val totalMinutes = (diffMillis + 30_000L) / 60_000L
            if (totalMinutes < 1L) {
                return "${strings.ringsInPrefix} ${strings.lessThanMinute}"
            }
            val hours = totalMinutes / 60L
            val mins = totalMinutes % 60L
            return when {
                hours > 0 && mins > 0 ->
                    "${strings.ringsInPrefix} ${hours}${strings.hoursShort} ${mins}${strings.minutesShort}"
                hours > 0 ->
                    "${strings.ringsInPrefix} ${hours}${strings.hoursShort}"
                else ->
                    "${strings.ringsInPrefix} ${mins}${strings.minutesShort}"
            }
        }

        fun formatRepeatSummary(alarm: AlarmEntity, strings: AppStrings): String {
            val mask = alarm.repeatDaysMask
            if (mask == 0) return strings.onceOnly
            if (mask == 0b1111111) return strings.everyDay
            // Sun..Thu (common Arabic workweek) or Mon..Fri
            val monFri = (1 shl 1) or (1 shl 2) or (1 shl 3) or (1 shl 4) or (1 shl 5)
            val sunThu = (1 shl 0) or (1 shl 1) or (1 shl 2) or (1 shl 3) or (1 shl 4)
            val satSun = (1 shl 6) or (1 shl 0)
            val friSat = (1 shl 5) or (1 shl 6)
            if (mask == monFri || mask == sunThu) return strings.weekdays
            if (mask == satSun || mask == friSat) return strings.weekends

            return (0..6)
                .filter { alarm.isDaySelected(it) }
                .joinToString(" · ") { strings.dayShortNames[it] }
        }
    }
}
