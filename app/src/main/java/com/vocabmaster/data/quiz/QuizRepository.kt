package com.vocabmaster.data.quiz

import com.vocabmaster.core.base.BaseCrudRepository
import kotlinx.coroutines.flow.Flow

/**
 * Repository quan ly Quiz, ke thua BaseCrudRepository<QuizResult, QuizDao>.
 */
class QuizRepository(
    database: QuizDatabase
) : BaseCrudRepository<QuizResult, QuizDao>(database, database.quizDao()) {

    fun observeHistory(userId: Long, limit: Int = 20): Flow<List<QuizResult>> =
        dao.observeHistory(userId, limit)

    fun observeStats(userId: Long): Flow<QuizStats> =
        dao.observeStats(userId)

    suspend fun saveResult(userId: Long, score: Int, totalQuestions: Int): QuizResult {
        val rank = QuizLogic.rankScore(score, totalQuestions)
        val result = QuizResult(
            userId = userId,
            score = score,
            totalQuestions = totalQuestions,
            rank = rank
        )
        val id = insert(result)
        return result.copy(id = id)
    }

    suspend fun clearHistory(userId: Long) {
        dao.deleteByUser(userId)
    }
}
