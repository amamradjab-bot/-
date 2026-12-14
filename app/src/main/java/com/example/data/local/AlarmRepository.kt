package com.example.data.local

import kotlinx.coroutines.flow.Flow

class AlarmRepository(
    private val alarmDao: AlarmDao
) {
    val alarms: Flow<List<AlarmEntity>> = alarmDao.observeAllAlarms()

    suspend fun getAlarmById(id: Long): AlarmEntity? = alarmDao.getAlarmById(id)

    suspend fun getEnabledAlarms(): List<AlarmEntity> = alarmDao.getEnabledAlarms()

    suspend fun saveAlarm(alarm: AlarmEntity): AlarmEntity {
        return if (alarm.id == 0L) {
            val insertedId = alarmDao.insertAlarm(alarm)
            alarm.copy(id = insertedId)
        } else {
            alarmDao.updateAlarm(alarm)
            alarm
        }
    }

    suspend fun setEnabled(id: Long, enabled: Boolean) {
        alarmDao.setAlarmEnabled(id, enabled)
    }

    suspend fun deleteAlarm(id: Long) {
        alarmDao.deleteAlarmById(id)
    }
}
