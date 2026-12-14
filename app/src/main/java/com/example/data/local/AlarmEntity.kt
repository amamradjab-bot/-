package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.ChallengeType
import com.example.data.model.DifficultyLevel

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val hour: Int, // 0..23
    val minute: Int, // 0..59
    val label: String,
    val isEnabled: Boolean = true,
    /** Bitmask for days of week: bit 0 = Sun, bit 1 = Mon, ..., bit 6 = Sat. 0 = one-time */
    val repeatDaysMask: Int = 0,
    val challengeType: String = ChallengeType.MATH.name,
    val difficulty: String = DifficultyLevel.MEDIUM.name,
    val questionCount: Int = 3,
    val vibrate: Boolean = true,
    val gradualVolume: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    val challengeTypeEnum: ChallengeType
        get() = ChallengeType.entries.firstOrNull { it.name == challengeType } ?: ChallengeType.MATH

    val difficultyEnum: DifficultyLevel
        get() = DifficultyLevel.entries.firstOrNull { it.name == difficulty } ?: DifficultyLevel.MEDIUM

    fun isDaySelected(dayIndex: Int): Boolean = (repeatDaysMask and (1 shl dayIndex)) != 0
}
