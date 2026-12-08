package com.vocabmaster.data.quiz

import androidx.room.Dao
import androidx.room.Query
import com.vocabmaster.core.base.BaseDao
import kotlinx.coroutines.flow.Flow

/**
 * DAO rieng cho module Quiz, ke thua BaseDao<QuizResult>.
 */
@Dao
interface QuizDao : BaseDao<QuizResult> {

    @Query("SELECT * FROM quiz_results WHERE userId = :userId ORDER BY completedAt DESC LIMIT :limit")
    fun observeHistory(userId: Long, limit: Int = 20): Flow<List<QuizResult>>

    @Query(
        """
        SELECT COUNT(*) AS totalQuizzes,
               COALESCE(MAX(score), 0) AS bestScore,
               COALESCE(SUM(score), 0) AS totalCorrect,
               COALESCE(SUM(totalQuestions), 0) AS totalQuestions
        FROM quiz_results
        WHERE userId = :userId
        """
    )
    fun observeStats(userId: Long): Flow<QuizStats>

    @Query("DELETE FROM quiz_results WHERE userId = :userId")
    suspend fun deleteByUser(userId: Long)
}
