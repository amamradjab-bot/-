package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_questions")
data class CachedQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val challengeType: String, // TRIVIA or LOGIC
    val difficulty: String, // EASY, MEDIUM, HARD, EXTREME
    val languageCode: String, // "ar" or "en"
    val prompt: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctIndex: Int,
    val isPlaceholderSample: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
