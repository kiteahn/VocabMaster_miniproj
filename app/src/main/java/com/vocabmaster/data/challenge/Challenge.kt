package com.vocabmaster.data.challenge

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class ChallengeType {
    LEARN_WORDS,
    FAVORITE_WORDS,
    COMPLETE_QUIZ,
    PERFECT_QUIZ,
    REVIEW_FLASHCARD
}

/**
 * Thu thach / nhiem vu hoc tap luu trong ChallengeDatabase rieng biet.
 */
@Entity(
    tableName = "challenges",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["userId", "code"], unique = true)
    ]
)
data class Challenge(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val code: String,
    val title: String,
    val description: String,
    val type: String,
    val targetCount: Int,
    val currentCount: Int = 0,
    val rewardPoints: Int = 10,
    val isCompleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val progressFraction: Float
        get() = if (targetCount <= 0) 0f else (currentCount.toFloat() / targetCount).coerceIn(0f, 1f)
}

fun defaultChallengesFor(userId: Long): List<Challenge> = listOf(
    Challenge(
        userId = userId,
        code = "learn_5",
        title = "Khởi động từ vựng",
        description = "Đánh dấu đã học 5 từ vựng",
        type = ChallengeType.LEARN_WORDS.name,
        targetCount = 5,
        rewardPoints = 20
    ),
    Challenge(
        userId = userId,
        code = "learn_15",
        title = "Chinh phục từ mới",
        description = "Đánh dấu đã học 15 từ vựng",
        type = ChallengeType.LEARN_WORDS.name,
        targetCount = 15,
        rewardPoints = 50
    ),
    Challenge(
        userId = userId,
        code = "favorite_3",
        title = "Bộ sưu tập yêu thích",
        description = "Gắn sao yêu thích 3 từ vựng",
        type = ChallengeType.FAVORITE_WORDS.name,
        targetCount = 3,
        rewardPoints = 15
    ),
    Challenge(
        userId = userId,
        code = "flashcard_10",
        title = "Phản xạ nhanh",
        description = "Lật ôn tập 10 thẻ Flashcard",
        type = ChallengeType.REVIEW_FLASHCARD.name,
        targetCount = 10,
        rewardPoints = 30
    ),
    Challenge(
        userId = userId,
        code = "quiz_1",
        title = "Thử sức trắc nghiệm",
        description = "Hoàn thành 1 bài kiểm tra Quiz",
        type = ChallengeType.COMPLETE_QUIZ.name,
        targetCount = 1,
        rewardPoints = 25
    ),
    Challenge(
        userId = userId,
        code = "quiz_perfect",
        title = "Điểm số tuyệt đối",
        description = "Đạt 100% số câu đúng trong một bài Quiz",
        type = ChallengeType.PERFECT_QUIZ.name,
        targetCount = 1,
        rewardPoints = 40
    )
)
