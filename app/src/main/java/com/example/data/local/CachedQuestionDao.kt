package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedQuestionDao {
    @Query("SELECT * FROM cached_questions WHERE languageCode = :languageCode ORDER BY createdAt DESC")
    fun observeByLanguage(languageCode: String): Flow<List<CachedQuestionEntity>>

    @Query(
        "SELECT * FROM cached_questions " +
            "WHERE challengeType = :type AND difficulty = :difficulty AND languageCode = :languageCode"
    )
    suspend fun getQuestions(
        type: String,
        difficulty: String,
        languageCode: String
    ): List<CachedQuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CachedQuestionEntity>)

    @Query("DELETE FROM cached_questions WHERE isPlaceholderSample = 1 AND languageCode = :languageCode")
    suspend fun clearSamplesForLanguage(languageCode: String)
}
