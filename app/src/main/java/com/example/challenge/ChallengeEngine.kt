package com.example.challenge

import com.example.data.local.CachedQuestionDao
import com.example.data.local.CachedQuestionEntity
import com.example.data.model.ChallengeQuestion
import com.example.data.model.ChallengeType
import com.example.data.model.DifficultyLevel
import com.example.data.model.QuestionSource
import com.example.i18n.AppLanguage

class ChallengeEngine(
    private val cachedQuestionDao: CachedQuestionDao
) {
    suspend fun buildSession(
        type: ChallengeType,
        difficulty: DifficultyLevel,
        count: Int,
        language: AppLanguage
    ): List<ChallengeQuestion> {
        val safeCount = count.coerceIn(1, 10)
        return when (type) {
            ChallengeType.MATH -> List(safeCount) {
                MathChallengeGenerator.generate(difficulty, language)
            }
            ChallengeType.TRIVIA, ChallengeType.LOGIC -> {
                val pool = loadChoicePool(type, difficulty, language)
                val selected = mutableListOf<ChallengeQuestion.ChoiceQuestion>()
                var sourcePool = pool.shuffled()
                while (selected.size < safeCount) {
                    if (sourcePool.isEmpty()) {
                        sourcePool = pool.shuffled()
                    }
                    val next = sourcePool.first()
                    sourcePool = sourcePool.drop(1)
                    selected.add(next.copy(id = "${next.id}_${selected.size}"))
                }
                selected
            }
            ChallengeType.TYPING -> {
                val primary = OfflineQuestionBank.typingPhrases(difficulty, language)
                val fallbackAll = DifficultyLevel.entries.flatMap {
                    OfflineQuestionBank.typingPhrases(it, language)
                }
                val pool = (primary + fallbackAll).distinctBy { it.targetPhrase }
                val selected = mutableListOf<ChallengeQuestion.TypingQuestion>()
                var remaining = primary.shuffled()
                var overflow = pool.shuffled()
                while (selected.size < safeCount) {
                    val next = if (remaining.isNotEmpty()) {
                        val item = remaining.first()
                        remaining = remaining.drop(1)
                        item
                    } else {
                        if (overflow.isEmpty()) overflow = pool.shuffled()
                        val item = overflow.first()
                        overflow = overflow.drop(1)
                        item
                    }
                    selected.add(next.copy(id = "${next.id}_${selected.size}"))
                }
                selected
            }
        }
    }

    suspend fun replacementQuestion(
        type: ChallengeType,
        difficulty: DifficultyLevel,
        language: AppLanguage,
        excludePrompt: String
    ): ChallengeQuestion {
        return when (type) {
            ChallengeType.MATH -> MathChallengeGenerator.generate(difficulty, language)
            ChallengeType.TRIVIA, ChallengeType.LOGIC -> {
                val pool = loadChoicePool(type, difficulty, language)
                val candidates = pool.filterNot { it.prompt == excludePrompt }
                val picked = (candidates.ifEmpty { pool }).random()
                picked.copy(id = "${picked.id}_r_${System.nanoTime()}")
            }
            ChallengeType.TYPING -> {
                val pool = OfflineQuestionBank.typingPhrases(difficulty, language)
                val picked = (pool.filterNot { it.targetPhrase == excludePrompt }.ifEmpty { pool }).random()
                picked.copy(id = "${picked.id}_r_${System.nanoTime()}")
            }
        }
    }

    fun previewExample(
        type: ChallengeType,
        difficulty: DifficultyLevel,
        language: AppLanguage
    ): String {
        return when (type) {
            ChallengeType.MATH -> MathChallengeGenerator.samplePreview(difficulty, language)
            ChallengeType.TRIVIA -> OfflineQuestionBank.triviaQuestions(difficulty, language).first().prompt
            ChallengeType.LOGIC -> OfflineQuestionBank.logicQuestions(difficulty, language).first().prompt
            ChallengeType.TYPING -> OfflineQuestionBank.typingPhrases(difficulty, language).first().targetPhrase
        }
    }

    private suspend fun loadChoicePool(
        type: ChallengeType,
        difficulty: DifficultyLevel,
        language: AppLanguage
    ): List<ChallengeQuestion.ChoiceQuestion> {
        val cached = cachedQuestionDao.getQuestions(
            type = type.name,
            difficulty = difficulty.name,
            languageCode = language.code
        ).map { it.toDomain(type, difficulty) }

        val offline = if (type == ChallengeType.TRIVIA) {
            OfflineQuestionBank.triviaQuestions(difficulty, language)
        } else {
            OfflineQuestionBank.logicQuestions(difficulty, language)
        }

        val sameTier = (cached + offline).distinctBy { it.prompt }
        if (sameTier.size >= 6) return sameTier

        // Include adjacent difficulty offline items if user asks for up to 10 questions
        val extraOffline = DifficultyLevel.entries
            .filterNot { it == difficulty }
            .flatMap { level ->
                if (type == ChallengeType.TRIVIA) {
                    OfflineQuestionBank.triviaQuestions(level, language)
                } else {
                    OfflineQuestionBank.logicQuestions(level, language)
                }
            }
        return (sameTier + extraOffline).distinctBy { it.prompt }
    }

    private fun CachedQuestionEntity.toDomain(
        type: ChallengeType,
        diff: DifficultyLevel
    ): ChallengeQuestion.ChoiceQuestion = ChallengeQuestion.ChoiceQuestion(
        id = "cached_$id",
        difficulty = diff,
        type = type,
        prompt = prompt,
        options = listOf(optionA, optionB, optionC, optionD),
        correctIndex = correctIndex.coerceIn(0, 3),
        source = if (isPlaceholderSample) QuestionSource.AI_PLACEHOLDER_SAMPLE else QuestionSource.OFFLINE_BANK
    )

    companion object {
        fun normalizeTyping(text: String): String =
            text.trim().replace(Regex("\\s+"), " ")

        fun computeTypingAccuracyPercent(target: String, input: String): Int {
            val cleanTarget = normalizeTyping(target)
            if (cleanTarget.isEmpty()) return 100
            val cleanInput = input.trimStart()
            var matching = 0
            val limit = minOf(cleanTarget.length, cleanInput.length)
            for (i in 0 until limit) {
                if (cleanTarget[i] == cleanInput[i]) matching++
            }
            return ((matching.toFloat() / cleanTarget.length.toFloat()) * 100f).toInt().coerceIn(0, 100)
        }
    }
}
