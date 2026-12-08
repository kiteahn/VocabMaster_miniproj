package com.vocabmaster.data.challenge

import com.vocabmaster.core.base.BaseCrudRepository
import kotlinx.coroutines.flow.Flow

/**
 * Repository quan ly Challenge, ke thua BaseCrudRepository<Challenge, ChallengeDao>.
 */
class ChallengeRepository(
    database: ChallengeDatabase
) : BaseCrudRepository<Challenge, ChallengeDao>(database, database.challengeDao()) {

    fun observeChallenges(userId: Long): Flow<List<Challenge>> =
        dao.observeChallenges(userId)

    fun observeTotalPoints(userId: Long): Flow<Int> =
        dao.observeTotalPoints(userId)

    suspend fun seedIfEmpty(userId: Long) {
        if (userId <= 0L) return
        if (dao.countForUser(userId) == 0) {
            runInTransaction {
                dao.insertAll(defaultChallengesFor(userId))
            }
        }
    }

    /**
     * Cap nhat tien do cho tat ca thu thach chua hoan thanh thuoc [type].
     * Tra ve danh sach cac thu thach vua moi dat muc tieu trong lan cap nhat nay.
     */
    suspend fun recordProgress(
        userId: Long,
        type: ChallengeType,
        delta: Int = 1
    ): List<Challenge> {
        if (userId <= 0L || delta <= 0) return emptyList()
        seedIfEmpty(userId)

        val newlyCompleted = mutableListOf<Challenge>()
        runInTransaction {
            val pending = dao.getPendingByType(userId, type.name)
            val now = System.currentTimeMillis()
            for (challenge in pending) {
                val nextCount = (challenge.currentCount + delta).coerceAtMost(challenge.targetCount)
                val completed = nextCount >= challenge.targetCount
                val updated = challenge.copy(
                    currentCount = nextCount,
                    isCompleted = completed,
                    updatedAt = now
                )
                dao.update(updated)
                if (completed) {
                    newlyCompleted.add(updated)
                }
            }
        }
        return newlyCompleted
    }

    suspend fun resetChallenges(userId: Long) {
        if (userId <= 0L) return
        runInTransaction {
            dao.deleteForUser(userId)
            dao.insertAll(defaultChallengesFor(userId))
        }
    }
}
