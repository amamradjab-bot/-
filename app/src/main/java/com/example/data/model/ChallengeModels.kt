package com.example.data.model

import com.example.i18n.AppStrings

enum class ChallengeType {
    MATH,
    TRIVIA,
    LOGIC,
    TYPING;

    fun localizedTitle(s: AppStrings): String = when (this) {
        MATH -> s.challengeMath
        TRIVIA -> s.challengeTrivia
        LOGIC -> s.challengeLogic
        TYPING -> s.challengeTyping
    }

    fun localizedDesc(s: AppStrings): String = when (this) {
        MATH -> s.challengeMathDesc
        TRIVIA -> s.challengeTriviaDesc
        LOGIC -> s.challengeLogicDesc
        TYPING -> s.challengeTypingDesc
    }
}

enum class DifficultyLevel {
    EASY,
    MEDIUM,
    HARD,
    EXTREME;

    fun localizedLabel(s: AppStrings): String = when (this) {
        EASY -> s.diffEasy
        MEDIUM -> s.diffMedium
        HARD -> s.diffHard
        EXTREME -> s.diffExtreme
    }
}

enum class QuestionSource {
    OFFLINE_BANK,
    AI_PLACEHOLDER_SAMPLE
}

sealed interface ChallengeQuestion {
    val id: String
    val difficulty: DifficultyLevel
    val source: QuestionSource

    data class MathQuestion(
        override val id: String,
        override val difficulty: DifficultyLevel,
        val expression: String,
        val expectedAnswer: Int,
        val hint: String? = null,
        override val source: QuestionSource = QuestionSource.OFFLINE_BANK
    ) : ChallengeQuestion

    data class ChoiceQuestion(
        override val id: String,
        override val difficulty: DifficultyLevel,
        val type: ChallengeType,
        val prompt: String,
        val options: List<String>,
        val correctIndex: Int,
        override val source: QuestionSource = QuestionSource.OFFLINE_BANK
    ) : ChallengeQuestion

    data class TypingQuestion(
        override val id: String,
        override val difficulty: DifficultyLevel,
        val targetPhrase: String,
        override val source: QuestionSource = QuestionSource.OFFLINE_BANK
    ) : ChallengeQuestion
}
