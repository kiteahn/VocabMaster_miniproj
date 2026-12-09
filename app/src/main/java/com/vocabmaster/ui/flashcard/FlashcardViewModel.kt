package com.vocabmaster.ui.flashcard

import androidx.lifecycle.viewModelScope
import com.vocabmaster.core.base.BaseViewModel
import com.vocabmaster.data.challenge.ChallengeRepository
import com.vocabmaster.data.challenge.ChallengeType
import com.vocabmaster.data.vocab.Word
import com.vocabmaster.data.vocab.WordRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FlashcardUiState(
    val isLoading: Boolean = true,
    val words: List<Word> = emptyList(),
    val currentIndex: Int = 0,
    val isFlipped: Boolean = false
) {
    val currentWord: Word?
        get() = words.getOrNull(currentIndex)
}

/**
 * ViewModel quan ly Flashcard: giu trang thai qua xoay man hinh va ghi nhan tien do Challenge.
 */
class FlashcardViewModel(
    private val wordRepository: WordRepository,
    private val challengeRepository: ChallengeRepository,
    private val userId: Long
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(FlashcardUiState())
    val uiState: StateFlow<FlashcardUiState> = _uiState.asStateFlow()

    init {
        loadCards()
    }

    private fun loadCards() {
        safeLaunch(errorPrefix = "Không tải được danh sách Flashcard") {
            wordRepository.seedIfEmpty()
            val loaded = wordRepository.getAllWordsOnce().shuffled()
            _uiState.update {
                FlashcardUiState(
                    isLoading = false,
                    words = loaded,
                    currentIndex = 0,
                    isFlipped = false
                )
            }
        }
    }

    fun syncIfCountChanged(totalWords: Int) {
        val current = _uiState.value
        if (!current.isLoading && totalWords > 0 && current.words.size != totalWords) {
            loadCards()
        }
    }

    fun flipCard() {
        val wasFlipped = _uiState.value.isFlipped
        _uiState.update { it.copy(isFlipped = !it.isFlipped) }
        if (!wasFlipped) {
            safeLaunch(errorPrefix = "Không cập nhật được thử thách") {
                val completed = challengeRepository.recordProgress(userId, ChallengeType.REVIEW_FLASHCARD)
                completed.forEach { emitMessage("Hoàn thành thử thách: ${it.title} (+${it.rewardPoints}đ)") }
            }
        }
    }

    fun nextCard() {
        val current = _uiState.value
        if (current.words.isEmpty()) return
        if (current.isFlipped) {
            _uiState.update { it.copy(isFlipped = false) }
            viewModelScope.launch {
                delay(150)
                _uiState.update { state ->
                    if (state.words.isEmpty()) state
                    else state.copy(currentIndex = (state.currentIndex + 1) % state.words.size, isFlipped = false)
                }
            }
        } else {
            _uiState.update { state ->
                state.copy(currentIndex = (state.currentIndex + 1) % state.words.size, isFlipped = false)
            }
        }
    }

    fun previousCard() {
        val current = _uiState.value
        if (current.words.isEmpty()) return
        if (current.isFlipped) {
            _uiState.update { it.copy(isFlipped = false) }
            viewModelScope.launch {
                delay(150)
                _uiState.update { state ->
                    if (state.words.isEmpty()) state
                    else state.copy(
                        currentIndex = (state.currentIndex - 1 + state.words.size) % state.words.size,
                        isFlipped = false
                    )
                }
            }
        } else {
            _uiState.update { state ->
                state.copy(
                    currentIndex = (state.currentIndex - 1 + state.words.size) % state.words.size,
                    isFlipped = false
                )
            }
        }
    }

    fun toggleFavorite(word: Word) {
        val nextFavorite = !word.favorite
        safeLaunch(errorPrefix = "Không cập nhật được yêu thích") {
            val updatedWord = word.copy(favorite = nextFavorite)
            wordRepository.update(updatedWord)
            _uiState.update { state ->
                state.copy(
                    words = state.words.map { if (it.id == word.id) updatedWord else it }
                )
            }
            if (nextFavorite) {
                val completed = challengeRepository.recordProgress(userId, ChallengeType.FAVORITE_WORDS)
                completed.forEach { emitMessage("Hoàn thành thử thách: ${it.title} (+${it.rewardPoints}đ)") }
            }
        }
    }

    fun markLearned(word: Word) {
        if (word.learned) return
        safeLaunch(errorPrefix = "Không đánh dấu được từ đã thuộc") {
            val updatedWord = word.copy(learned = true)
            wordRepository.update(updatedWord)
            _uiState.update { state ->
                state.copy(
                    words = state.words.map { if (it.id == word.id) updatedWord else it }
                )
            }
            val completed = challengeRepository.recordProgress(userId, ChallengeType.LEARN_WORDS)
            completed.forEach { emitMessage("Hoàn thành thử thách: ${it.title} (+${it.rewardPoints}đ)") }
        }
    }
}
