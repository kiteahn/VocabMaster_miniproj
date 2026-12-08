package com.vocabmaster.data.quiz

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Ket qua moi lan lam bai kiem tra (Quiz), luu trong QuizDatabase rieng biet.
 */
@Entity(
    tableName = "quiz_results",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["completedAt"])
    ]
)
data class QuizResult(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val score: Int,
    val totalQuestions: Int,
    val rank: String,
    val completedAt: Long = System.currentTimeMillis()
)

data class QuizStats(
    val totalQuizzes: Int = 0,
    val bestScore: Int = 0,
    val totalCorrect: Int = 0,
    val totalQuestions: Int = 0
) {
    val averagePercent: Int
        get() = if (totalQuestions == 0) 0 else ((totalCorrect * 100f) / totalQuestions).toInt()
}
