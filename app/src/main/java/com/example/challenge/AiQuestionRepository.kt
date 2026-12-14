package com.example.challenge

import com.example.data.local.CachedQuestionDao
import com.example.data.local.CachedQuestionEntity
import com.example.data.model.ChallengeType
import com.example.data.model.DifficultyLevel
import com.example.i18n.AppLanguage
import kotlinx.coroutines.delay

data class AiPackResult(
    val addedCount: Int,
    val isPlaceholderSample: Boolean
)

/**
 * Single AI question generation boundary.
 * Currently backed by PlaceholderAiQuestionRepository because Firebase AI Logic setup was declined.
 * Enabling Firebase AI Logic allows swapping in a live Gemini-backed implementation seamlessly.
 */
interface AiQuestionRepository {
    val isLiveAiEnabled: Boolean
    suspend fun generateFreshSamplePack(language: AppLanguage): AiPackResult
}

class PlaceholderAiQuestionRepository(
    private val cachedQuestionDao: CachedQuestionDao
) : AiQuestionRepository {

    override val isLiveAiEnabled: Boolean = false

    override suspend fun generateFreshSamplePack(language: AppLanguage): AiPackResult {
        delay(450L)
        val samples = if (language == AppLanguage.AR) arabicSamplePack() else englishSamplePack()
        cachedQuestionDao.clearSamplesForLanguage(language.code)
        cachedQuestionDao.insertAll(samples)
        return AiPackResult(addedCount = samples.size, isPlaceholderSample = true)
    }

    private fun arabicSamplePack(): List<CachedQuestionEntity> = listOf(
        CachedQuestionEntity(
            challengeType = ChallengeType.TRIVIA.name,
            difficulty = DifficultyLevel.EASY.name,
            languageCode = "ar",
            prompt = "[نموذج تجريبي] أي كوكب هو الأقرب إلى الشمس؟",
            optionA = "عطارد",
            optionB = "الزهرة",
            optionC = "الأرض",
            optionD = "المريخ",
            correctIndex = 0,
            isPlaceholderSample = true
        ),
        CachedQuestionEntity(
            challengeType = ChallengeType.TRIVIA.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            languageCode = "ar",
            prompt = "[نموذج تجريبي] ما هي اللغة الرسمية في البرازيل؟",
            optionA = "الإسبانية",
            optionB = "البرتغالية",
            optionC = "الفرنسية",
            optionD = "الإيطالية",
            correctIndex = 1,
            isPlaceholderSample = true
        ),
        CachedQuestionEntity(
            challengeType = ChallengeType.TRIVIA.name,
            difficulty = DifficultyLevel.HARD.name,
            languageCode = "ar",
            prompt = "[نموذج تجريبي] أي فيتامين يُنتجه الجلد طبيعياً عند التعرض لأشعة الشمس؟",
            optionA = "فيتامين A",
            optionB = "فيتامين B12",
            optionC = "فيتامين C",
            optionD = "فيتامين D",
            correctIndex = 3,
            isPlaceholderSample = true
        ),
        CachedQuestionEntity(
            challengeType = ChallengeType.TRIVIA.name,
            difficulty = DifficultyLevel.EXTREME.name,
            languageCode = "ar",
            prompt = "[نموذج تجريبي] ما هو اسم المجرة الحلزونية الأقرب لمجرة درب التبانة؟",
            optionA = "مجرة أندروميدا",
            optionB = "مجرة الدوامة",
            optionC = "مجرة السومبريرو",
            optionD = "مجرة القنطور",
            correctIndex = 0,
            isPlaceholderSample = true
        ),
        CachedQuestionEntity(
            challengeType = ChallengeType.LOGIC.name,
            difficulty = DifficultyLevel.EASY.name,
            languageCode = "ar",
            prompt = "[نموذج تجريبي] أكمل المتتالية: 10، 20، 40، 80، ...؟",
            optionA = "120",
            optionB = "140",
            optionC = "160",
            optionD = "200",
            correctIndex = 2,
            isPlaceholderSample = true
        ),
        CachedQuestionEntity(
            challengeType = ChallengeType.LOGIC.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            languageCode = "ar",
            prompt = "[نموذج تجريبي] إذا كان نصف ربع العدد 80 يساوي س، فما قيمة س؟",
            optionA = "5",
            optionB = "10",
            optionC = "15",
            optionD = "20",
            correctIndex = 1,
            isPlaceholderSample = true
        ),
        CachedQuestionEntity(
            challengeType = ChallengeType.LOGIC.name,
            difficulty = DifficultyLevel.HARD.name,
            languageCode = "ar",
            prompt = "[نموذج تجريبي] أكمل المتتالية: 4، 9، 19، 39، 79، ...؟",
            optionA = "149",
            optionB = "158",
            optionC = "159",
            optionD = "169",
            correctIndex = 2,
            isPlaceholderSample = true
        ),
        CachedQuestionEntity(
            challengeType = ChallengeType.LOGIC.name,
            difficulty = DifficultyLevel.EXTREME.name,
            languageCode = "ar",
            prompt = "[نموذج تجريبي] ثلاث قطط تصطاد ثلاث فئران في 3 دقائق. كم قطة تلزم لصيد 100 فأر في 100 دقيقة؟",
            optionA = "3 قطط",
            optionB = "10 قطط",
            optionC = "33 قطة",
            optionD = "100 قطة",
            correctIndex = 0,
            isPlaceholderSample = true
        )
    )

    private fun englishSamplePack(): List<CachedQuestionEntity> = listOf(
        CachedQuestionEntity(
            challengeType = ChallengeType.TRIVIA.name,
            difficulty = DifficultyLevel.EASY.name,
            languageCode = "en",
            prompt = "[Sample] Which planet is closest to the Sun?",
            optionA = "Mercury",
            optionB = "Venus",
            optionC = "Earth",
            optionD = "Mars",
            correctIndex = 0,
            isPlaceholderSample = true
        ),
        CachedQuestionEntity(
            challengeType = ChallengeType.TRIVIA.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            languageCode = "en",
            prompt = "[Sample] What is the official language of Brazil?",
            optionA = "Spanish",
            optionB = "Portuguese",
            optionC = "French",
            optionD = "Italian",
            correctIndex = 1,
            isPlaceholderSample = true
        ),
        CachedQuestionEntity(
            challengeType = ChallengeType.TRIVIA.name,
            difficulty = DifficultyLevel.HARD.name,
            languageCode = "en",
            prompt = "[Sample] Which vitamin is synthesized when human skin is exposed to sunlight?",
            optionA = "Vitamin A",
            optionB = "Vitamin B12",
            optionC = "Vitamin C",
            optionD = "Vitamin D",
            correctIndex = 3,
            isPlaceholderSample = true
        ),
        CachedQuestionEntity(
            challengeType = ChallengeType.TRIVIA.name,
            difficulty = DifficultyLevel.EXTREME.name,
            languageCode = "en",
            prompt = "[Sample] Which major spiral galaxy is nearest to the Milky Way?",
            optionA = "Andromeda Galaxy",
            optionB = "Whirlpool Galaxy",
            optionC = "Sombrero Galaxy",
            optionD = "Cartwheel Galaxy",
            correctIndex = 0,
            isPlaceholderSample = true
        ),
        CachedQuestionEntity(
            challengeType = ChallengeType.LOGIC.name,
            difficulty = DifficultyLevel.EASY.name,
            languageCode = "en",
            prompt = "[Sample] Complete the sequence: 10, 20, 40, 80, ...?",
            optionA = "120",
            optionB = "140",
            optionC = "160",
            optionD = "200",
            correctIndex = 2,
            isPlaceholderSample = true
        ),
        CachedQuestionEntity(
            challengeType = ChallengeType.LOGIC.name,
            difficulty = DifficultyLevel.MEDIUM.name,
            languageCode = "en",
            prompt = "[Sample] What is half of a quarter of 80?",
            optionA = "5",
            optionB = "10",
            optionC = "15",
            optionD = "20",
            correctIndex = 1,
            isPlaceholderSample = true
        ),
        CachedQuestionEntity(
            challengeType = ChallengeType.LOGIC.name,
            difficulty = DifficultyLevel.HARD.name,
            languageCode = "en",
            prompt = "[Sample] Complete the pattern: 4, 9, 19, 39, 79, ...?",
            optionA = "149",
            optionB = "158",
            optionC = "159",
            optionD = "169",
            correctIndex = 2,
            isPlaceholderSample = true
        ),
        CachedQuestionEntity(
            challengeType = ChallengeType.LOGIC.name,
            difficulty = DifficultyLevel.EXTREME.name,
            languageCode = "en",
            prompt = "[Sample] If 3 cats catch 3 mice in 3 minutes, how many cats are needed to catch 100 mice in 100 minutes?",
            optionA = "3 cats",
            optionB = "10 cats",
            optionC = "33 cats",
            optionD = "100 cats",
            correctIndex = 0,
            isPlaceholderSample = true
        )
    )
}
