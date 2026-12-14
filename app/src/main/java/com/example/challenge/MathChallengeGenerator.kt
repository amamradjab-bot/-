package com.example.challenge

import com.example.data.model.ChallengeQuestion
import com.example.data.model.DifficultyLevel
import com.example.i18n.AppLanguage
import java.util.UUID
import kotlin.random.Random

object MathChallengeGenerator {

    fun generate(
        difficulty: DifficultyLevel,
        language: AppLanguage,
        random: Random = Random.Default
    ): ChallengeQuestion.MathQuestion {
        val id = UUID.randomUUID().toString()
        return when (difficulty) {
            DifficultyLevel.EASY -> generateEasy(id, random)
            DifficultyLevel.MEDIUM -> generateMedium(id, random)
            DifficultyLevel.HARD -> generateHard(id, random)
            DifficultyLevel.EXTREME -> generateExtreme(id, language, random)
        }
    }

    fun samplePreview(difficulty: DifficultyLevel, language: AppLanguage): String = when (difficulty) {
        DifficultyLevel.EASY -> "14 + 9 = ?"
        DifficultyLevel.MEDIUM -> "12 × 6 − 15 = ?"
        DifficultyLevel.HARD -> "(17 + 8) × 4 − 29 = ?"
        DifficultyLevel.EXTREME -> if (language == AppLanguage.AR) {
            "9² + (14 × 7) − 46 = ?"
        } else {
            "9² + (14 × 7) − 46 = ?"
        }
    }

    private fun generateEasy(id: String, r: Random): ChallengeQuestion.MathQuestion {
        val isAdd = r.nextBoolean()
        return if (isAdd) {
            val a = r.nextInt(6, 35)
            val b = r.nextInt(4, 29)
            ChallengeQuestion.MathQuestion(
                id = id,
                difficulty = DifficultyLevel.EASY,
                expression = "$a + $b = ?",
                expectedAnswer = a + b
            )
        } else {
            val a = r.nextInt(15, 55)
            val b = r.nextInt(4, a - 2)
            ChallengeQuestion.MathQuestion(
                id = id,
                difficulty = DifficultyLevel.EASY,
                expression = "$a − $b = ?",
                expectedAnswer = a - b
            )
        }
    }

    private fun generateMedium(id: String, r: Random): ChallengeQuestion.MathQuestion {
        return when (r.nextInt(3)) {
            0 -> {
                val a = r.nextInt(6, 15)
                val b = r.nextInt(4, 12)
                val c = r.nextInt(7, 30)
                ChallengeQuestion.MathQuestion(
                    id = id,
                    difficulty = DifficultyLevel.MEDIUM,
                    expression = "$a × $b + $c = ?",
                    expectedAnswer = a * b + c
                )
            }
            1 -> {
                val a = r.nextInt(7, 16)
                val b = r.nextInt(4, 11)
                val c = r.nextInt(5, (a * b) - 4)
                ChallengeQuestion.MathQuestion(
                    id = id,
                    difficulty = DifficultyLevel.MEDIUM,
                    expression = "$a × $b − $c = ?",
                    expectedAnswer = a * b - c
                )
            }
            else -> {
                val divisor = r.nextInt(3, 12)
                val quotient = r.nextInt(5, 16)
                val dividend = divisor * quotient
                val add = r.nextInt(8, 35)
                ChallengeQuestion.MathQuestion(
                    id = id,
                    difficulty = DifficultyLevel.MEDIUM,
                    expression = "$dividend ÷ $divisor + $add = ?",
                    expectedAnswer = quotient + add
                )
            }
        }
    }

    private fun generateHard(id: String, r: Random): ChallengeQuestion.MathQuestion {
        return when (r.nextInt(2)) {
            0 -> {
                val a = r.nextInt(11, 26)
                val b = r.nextInt(6, 19)
                val c = r.nextInt(3, 9)
                val d = r.nextInt(12, 45)
                val answer = (a + b) * c - d
                ChallengeQuestion.MathQuestion(
                    id = id,
                    difficulty = DifficultyLevel.HARD,
                    expression = "($a + $b) × $c − $d = ?",
                    expectedAnswer = answer
                )
            }
            else -> {
                val base = r.nextInt(5, 13)
                val m1 = r.nextInt(6, 14)
                val m2 = r.nextInt(3, 9)
                val answer = (base * base) + (m1 * m2)
                ChallengeQuestion.MathQuestion(
                    id = id,
                    difficulty = DifficultyLevel.HARD,
                    expression = "${base}² + ($m1 × $m2) = ?",
                    expectedAnswer = answer
                )
            }
        }
    }

    private fun generateExtreme(
        id: String,
        language: AppLanguage,
        r: Random
    ): ChallengeQuestion.MathQuestion {
        return when (r.nextInt(2)) {
            0 -> {
                val base = r.nextInt(7, 15)
                val m1 = r.nextInt(11, 19)
                val m2 = r.nextInt(6, 12)
                val sub = r.nextInt(25, 89)
                val answer = (base * base) + (m1 * m2) - sub
                ChallengeQuestion.MathQuestion(
                    id = id,
                    difficulty = DifficultyLevel.EXTREME,
                    expression = "${base}² + ($m1 × $m2) − $sub = ?",
                    expectedAnswer = answer
                )
            }
            else -> {
                // Solve linear equation: a·x + b = c  =>  x = answer
                val x = r.nextInt(7, 29)
                val a = r.nextInt(4, 13)
                val b = r.nextInt(11, 49)
                val c = a * x + b
                val hint = if (language == AppLanguage.AR) {
                    "أوجد قيمة x"
                } else {
                    "Solve for x"
                }
                ChallengeQuestion.MathQuestion(
                    id = id,
                    difficulty = DifficultyLevel.EXTREME,
                    expression = "${a}x + $b = $c",
                    expectedAnswer = x,
                    hint = hint
                )
            }
        }
    }
}
