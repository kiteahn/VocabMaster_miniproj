package com.vocabmaster.ui.main

import com.vocabmaster.data.vocab.Word

data class WordListUiState(
    val words: List<Word> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val hasMore: Boolean = true,
    val error: String? = null
)
