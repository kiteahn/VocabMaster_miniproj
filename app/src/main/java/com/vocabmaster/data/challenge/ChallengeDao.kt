package com.vocabmaster.data.challenge

import androidx.room.Dao
import androidx.room.Query
import com.vocabmaster.core.base.BaseDao
import kotlinx.coroutines.flow.Flow

/**
 * DAO rieng cho module Challenge, ke thua BaseDao<Challenge>.
 */
@Dao
interface ChallengeDao : BaseDao<Challenge> {

    @Query("SELECT * FROM challenges WHERE userId = :userId ORDER BY isCompleted ASC, id ASC")
    fun observeChallenges(userId: Long): Flow<List<Challenge>>

    @Query("SELECT * FROM challenges WHERE userId = :userId AND type = :type AND isCompleted = 0")
    suspend fun getPendingByType(userId: Long, type: String): List<Challenge>

    @Query("SELECT COUNT(*) FROM challenges WHERE userId = :userId")
    suspend fun countForUser(userId: Long): Int

    @Query("SELECT COALESCE(SUM(CASE WHEN isCompleted = 1 THEN rewardPoints ELSE 0 END), 0) FROM challenges WHERE userId = :userId")
    fun observeTotalPoints(userId: Long): Flow<Int>

    @Query("DELETE FROM challenges WHERE userId = :userId")
    suspend fun deleteForUser(userId: Long)
}
