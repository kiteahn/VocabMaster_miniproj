package com.vocabmaster.ui.main

import androidx.lifecycle.viewModelScope
import com.vocabmaster.core.base.BaseViewModel
import com.vocabmaster.data.challenge.Challenge
import com.vocabmaster.data.challenge.ChallengeRepository
import com.vocabmaster.data.challenge.ChallengeType
import com.vocabmaster.data.quiz.QuizRepository
import com.vocabmaster.data.quiz.QuizStats
import com.vocabmaster.data.vocab.LevelStat
import com.vocabmaster.data.vocab.Word
import com.vocabmaster.data.vocab.WordFilter
import com.vocabmaster.data.vocab.WordPaging
import com.vocabmaster.data.vocab.WordQuery
import com.vocabmaster.data.vocab.WordRepository
import com.vocabmaster.data.vocab.WordSort
import com.vocabmaster.data.vocab.WordStats
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class VocabViewModel(
    private val repository: WordRepository,
    private val quizRepository: QuizRepository,
    private val challengeRepository: ChallengeRepository,
    private val userId: Long
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(WordListUiState(isLoading = true))
    val uiState: StateFlow<WordListUiState> = _uiState.asStateFlow()

    private val _query = MutableStateFlow(WordQuery())
    val query: StateFlow<WordQuery> = _query.asStateFlow()

    val stats: StateFlow<WordStats> = repository.stats.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WordStats()
    )

    val levelStats: StateFlow<List<LevelStat>> = repository.levelStats.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val quizStats: StateFlow<QuizStats> = quizRepository.observeStats(userId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = QuizStats()
    )

    val challenges: StateFlow<List<Challenge>> = challengeRepository.observeChallenges(userId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val challengePoints: StateFlow<Int> = challengeRepository.observeTotalPoints(userId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = 0
    )

    private var firstPageJob: Job? = null
    private var nextPageJob: Job? = null
    private var generation = 0

    init {
        safeLaunch(
            onError = { e ->
                emitMessage("Không nạp được dữ liệu mẫu: ${e.describeError()}")
                loadFirstPage(clear = true)
            }
        ) {
            repository.seedIfEmpty()
            challengeRepository.seedIfEmpty(userId)
            loadFirstPage(clear = true)
        }
    }

    fun onKeywordChange(keyword: String) {
        if (_query.value.keyword == keyword) return
        _query.value = _query.value.copy(keyword = keyword)
        loadFirstPage(clear = true, debounceMs = SEARCH_DEBOUNCE_MS)
    }

    fun onFilterChange(filter: WordFilter) {
        if (_query.value.filter == filter) return
        _query.value = _query.value.copy(filter = filter)
        loadFirstPage(clear = true)
    }

    fun onSortChange(sort: WordSort) {
        if (_query.value.sort == sort) return
        _query.value = _query.value.copy(sort = sort)
        loadFirstPage(clear = true)
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || state.isRefreshing || state.isLoadingMore || !state.hasMore) return
        if (state.error != null) return

        val request = _query.value
        val requestGeneration = generation
        val offset = state.words.size

        _uiState.update { it.copy(isLoadingMore = true) }

        nextPageJob = safeLaunch(
            onError = { e ->
                if (requestGeneration != generation) return@safeLaunch
                _uiState.update {
                    it.copy(
                        isLoadingMore = false,
                        error = "Không tải thêm được từ vựng. ${e.describeError()}"
                    )
                }
            }
        ) {
            val result = repository.getPage(request, limit = WordPaging.PAGE_SIZE, offset = offset)
            if (requestGeneration != generation) return@safeLaunch

            _uiState.update { current ->
                val merged = WordPaging.mergeLoaded(current.words, result.items)
                current.copy(
                    words = merged,
                    isLoadingMore = false,
                    hasMore = result.hasMore && merged.size > offset,
                    error = null
                )
            }
        }
    }

    fun retry() {
        _uiState.update { it.copy(error = null) }
        if (_uiState.value.words.isEmpty()) {
            loadFirstPage(clear = true)
        } else {
            loadMore()
        }
    }

    fun addWord(english: String, phonetic: String, vietnamese: String, example: String, level: String) {
        ghiDuLieu {
            repository.addWord(english, phonetic, vietnamese, example, level)
        }
    }

    fun addWord(word: Word) {
        ghiDuLieu { repository.insert(word) }
    }

    fun updateWord(word: Word) {
        ghiDuLieu { repository.update(word) }
    }

    fun saveWordIfNotDuplicate(
        word: Word,
        isEdit: Boolean,
        onDuplicate: () -> Unit,
        onSaved: () -> Unit
    ) {
        safeLaunch(errorPrefix = "Không lưu được thay đổi") {
            val duplicate = repository.findDuplicateWord(
                english = word.english,
                vietnamese = word.vietnamese,
                excludeId = if (isEdit) word.id else null
            )
            if (duplicate != null) {
                onDuplicate()
                return@safeLaunch
            }
            if (isEdit) {
                repository.update(word)
            } else {
                repository.insert(word)
            }
            reloadLoadedWindow()
            onSaved()
        }
    }

    fun toggleLearned(word: Word) {
        val nextLearned = !word.learned
        ghiDuLieu {
            repository.update(word.copy(learned = nextLearned))
            if (nextLearned) {
                val completed = challengeRepository.recordProgress(userId, ChallengeType.LEARN_WORDS)
                completed.forEach { emitMessage("Hoàn thành thử thách: ${it.title} (+${it.rewardPoints}đ)") }
            }
        }
    }

    fun toggleFavorite(word: Word) {
        val nextFavorite = !word.favorite
        ghiDuLieu {
            repository.update(word.copy(favorite = nextFavorite))
            if (nextFavorite) {
                val completed = challengeRepository.recordProgress(userId, ChallengeType.FAVORITE_WORDS)
                completed.forEach { emitMessage("Hoàn thành thử thách: ${it.title} (+${it.rewardPoints}đ)") }
            }
        }
    }

    fun deleteWord(word: Word) {
        ghiDuLieu { repository.delete(word) }
    }

    fun deleteAllWords() {
        ghiDuLieuVaTaiLaiDanhSach { repository.deleteAllWords() }
    }

    fun khoiPhucDuLieuMau() {
        ghiDuLieuVaTaiLaiDanhSach { repository.restoreSampleData() }
    }

    private fun ghiDuLieu(block: suspend () -> Unit) {
        safeLaunch(errorPrefix = "Không lưu được thay đổi") {
            block()
            reloadLoadedWindow()
        }
    }

    private fun ghiDuLieuVaTaiLaiDanhSach(block: suspend () -> Unit) {
        safeLaunch(errorPrefix = "Không cập nhật được dữ liệu") {
            block()
            loadFirstPage(clear = false)
        }
    }

    private fun loadFirstPage(clear: Boolean, debounceMs: Long = 0) {
        generation++
        val requestGeneration = generation
        val request = _query.value

        nextPageJob?.cancel()
        firstPageJob?.cancel()

        _uiState.update {
            it.copy(
                words = if (clear) emptyList() else it.words,
                isLoading = clear,
                isRefreshing = !clear,
                isLoadingMore = false,
                hasMore = if (clear) true else it.hasMore,
                error = null
            )
        }

        firstPageJob = safeLaunch(
            onError = { e ->
                if (requestGeneration != generation) return@safeLaunch
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        hasMore = false,
                        error = "Không tải được danh sách từ vựng. ${e.describeError()}"
                    )
                }
            }
        ) {
            if (debounceMs > 0) delay(debounceMs)
            val result = repository.getPage(request, limit = WordPaging.PAGE_SIZE, offset = 0)
            if (requestGeneration != generation) return@safeLaunch

            _uiState.update {
                it.copy(
                    words = result.items,
                    isLoading = false,
                    isRefreshing = false,
                    isLoadingMore = false,
                    hasMore = result.hasMore,
                    error = null
                )
            }
        }
    }

    private suspend fun reloadLoadedWindow() {
        val requestGeneration = generation
        val request = _query.value
        val loaded = _uiState.value.words.size.coerceAtLeast(WordPaging.PAGE_SIZE)

        nextPageJob?.cancel()
        val result = repository.getPage(request, limit = loaded, offset = 0)
        if (requestGeneration != generation) return

        _uiState.update {
            it.copy(
                words = result.items,
                isLoading = false,
                isRefreshing = false,
                isLoadingMore = false,
                hasMore = result.hasMore,
                error = null
            )
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 200L
    }
}
