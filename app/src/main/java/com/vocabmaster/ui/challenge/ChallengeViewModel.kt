package com.vocabmaster.ui.challenge

import androidx.lifecycle.viewModelScope
import com.vocabmaster.core.base.BaseViewModel
import com.vocabmaster.data.challenge.Challenge
import com.vocabmaster.data.challenge.ChallengeRepository
import com.vocabmaster.data.quiz.QuizRepository
import com.vocabmaster.data.quiz.QuizResult
import com.vocabmaster.data.quiz.QuizStats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/**
 * ViewModel quan ly man hinh Thu thach (ChallengeDatabase) va Lich su Quiz (QuizDatabase).
 */
class ChallengeViewModel(
    private val challengeRepository: ChallengeRepository,
    private val quizRepository: QuizRepository,
    private val userId: Long
) : BaseViewModel() {

    val challenges: StateFlow<List<Challenge>> = challengeRepository.observeChallenges(userId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val totalPoints: StateFlow<Int> = challengeRepository.observeTotalPoints(userId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = 0
    )

    val quizHistory: StateFlow<List<QuizResult>> = quizRepository.observeHistory(userId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val quizStats: StateFlow<QuizStats> = quizRepository.observeStats(userId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = QuizStats()
    )

    init {
        safeLaunch(errorPrefix = "Không nạp được thử thách") {
            challengeRepository.seedIfEmpty(userId)
        }
    }

    fun resetChallenges() {
        safeLaunch(errorPrefix = "Không đặt lại được thử thách") {
            challengeRepository.resetChallenges(userId)
            emitMessage("Đã đặt lại danh sách thử thách")
        }
    }

    fun clearQuizHistory() {
        safeLaunch(errorPrefix = "Không xóa được lịch sử Quiz") {
            quizRepository.clearHistory(userId)
            emitMessage("Đã xóa lịch sử bài kiểm tra")
        }
    }
}
