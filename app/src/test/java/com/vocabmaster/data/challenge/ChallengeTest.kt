package com.vocabmaster.data.challenge

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChallengeTest {

    @Test
    fun `default challenges duoc tao du cho user`() {
        val list = defaultChallengesFor(userId = 7L)
        assertEquals(6, list.size)
        assertTrue(list.all { it.userId == 7L && !it.isCompleted && it.currentCount == 0 })
    }

    @Test
    fun `progress fraction gioi han trong 0 den 1`() {
        val c1 = Challenge(
            userId = 1L,
            code = "test",
            title = "Test",
            description = "Desc",
            type = ChallengeType.LEARN_WORDS.name,
            targetCount = 5,
            currentCount = 2
        )
        assertEquals(0.4f, c1.progressFraction, 0.001f)

        val c2 = c1.copy(currentCount = 10)
        assertEquals(1.0f, c2.progressFraction, 0.001f)
    }
}
