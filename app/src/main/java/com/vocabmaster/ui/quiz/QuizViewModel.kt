package com.vocabmaster.ui.quiz

import com.vocabmaster.core.base.BaseViewModel
import com.vocabmaster.data.challenge.ChallengeRepository
import com.vocabmaster.data.challenge.ChallengeType
import com.vocabmaster.data.quiz.QuizLogic
import com.vocabmaster.data.quiz.QuizRepository
import com.vocabmaster.data.vocab.Word
import com.vocabmaster.data.vocab.WordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class QuizAnswerReview(
    val questionText: String,
    val selected: String,
    val correctAnswer: String,
    val isCorrect: Boolean
)

data class QuizUiState(
    val isLoading: Boolean = true,
    val questionWords: List<Word> = emptyList(),
    val currentIndex: Int = 0,
    val currentChoices: List<String> = emptyList(),
    val score: Int = 0,
    val hasAnswered: Boolean = false,
    val selectedChoice: String? = null,
    val isCompleted: Boolean = false,
    val completedChallengeTitles: List<String> = emptyList(),
    val answerHistory: List<QuizAnswerReview> = emptyList()
) {
    val currentWord: Word?
        get() = questionWords.getOrNull(currentIndex)

    val isReverseDirection: Boolean
        get() = currentIndex % 2 == 1

    val correctAnswer: String
        get() {
            val word = currentWord ?: return ""
            return if (isReverseDirection) word.english else word.vietnamese
        }
}

/**
 * ViewModel quan ly Quiz:
 * - Giu nguyen tien trinh khi xoay man hinh (khong mat diem/cau hoi).
 * - Sinh dap an nhieu tu TOAN BO kho tu vung (WordRepository).
 * - Luu lich su diem vao QuizDatabase va cap nhat tien do vao ChallengeDatabase.
 */
class QuizViewModel(
    private val wordRepository: WordRepository,
    private val quizRepository: QuizRepository,
    private val challengeRepository: ChallengeRepository,
    private val userId: Long,
    private val questionCount: Int
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var allWordsCache: List<Word> = emptyList()

    init {
        startNewQuiz()
    }

    fun startNewQuiz() {
        _uiState.update { QuizUiState(isLoading = true) }
        safeLaunch(errorPrefix = "Không tải được bài kiểm tra") {
            wordRepository.seedIfEmpty()
            allWordsCache = wordRepository.getAllWordsOnce()
            val selected = allWordsCache.shuffled().take(questionCount)
            if (selected.isEmpty()) {
                _uiState.update { QuizUiState(isLoading = false, questionWords = emptyList()) }
                return@safeLaunch
            }

            val firstWord = selected.first()
            val choices = QuizLogic.generateChoices(
                allWords = allWordsCache,
                currentWord = firstWord,
                reverseDirection = false
            )
            _uiState.update {
                QuizUiState(
                    isLoading = false,
                    questionWords = selected,
                    currentIndex = 0,
                    currentChoices = choices
                )
            }
        }
    }

    fun submitAnswer(choice: String): Boolean {
        val state = _uiState.value
        if (state.hasAnswered || state.isCompleted) return true

        val isCorrect = choice == state.correctAnswer
        val word = state.currentWord
        val prompt = if (word == null) "" else if (state.isReverseDirection) {
            "\"${word.vietnamese}\" là nghĩa của từ nào?"
        } else {
            "Từ \"${word.english}\" có nghĩa là gì?"
        }
        val review = QuizAnswerReview(
            questionText = prompt,
            selected = choice,
            correctAnswer = state.correctAnswer,
            isCorrect = isCorrect
        )
        _uiState.update {
            it.copy(
                hasAnswered = true,
                selectedChoice = choice,
                score = if (isCorrect) it.score + 1 else it.score,
                answerHistory = it.answerHistory + review
            )
        }
        return isCorrect
    }

    fun nextQuestion() {
        val state = _uiState.value
        val nextIndex = state.currentIndex + 1

        if (nextIndex >= state.questionWords.size) {
            finishQuiz(state.score, state.questionWords.size)
            return
        }

        val nextWord = state.questionWords[nextIndex]
        val reverse = nextIndex % 2 == 1
        val nextChoices = QuizLogic.generateChoices(
            allWords = allWordsCache,
            currentWord = nextWord,
            reverseDirection = reverse
        )

        _uiState.update {
            it.copy(
                currentIndex = nextIndex,
                currentChoices = nextChoices,
                hasAnswered = false,
                selectedChoice = null
            )
        }
    }

    private fun finishQuiz(score: Int, total: Int) {
        _uiState.update { it.copy(isCompleted = true) }
        safeLaunch(errorPrefix = "Không lưu được kết quả Quiz") {
            quizRepository.saveResult(userId, score, total)
            val completed = mutableListOf<String>()
            challengeRepository.recordProgress(userId, ChallengeType.COMPLETE_QUIZ).forEach {
                completed.add(it.title)
            }
            if (total > 0 && score == total) {
                challengeRepository.recordProgress(userId, ChallengeType.PERFECT_QUIZ).forEach {
                    completed.add(it.title)
                }
            }
            if (completed.isNotEmpty()) {
                _uiState.update { it.copy(completedChallengeTitles = completed) }
            }
        }
    }
}
