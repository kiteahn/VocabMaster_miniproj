package com.vocabmaster.data.vocab

enum class WordFilter {
    ALL,
    LEARNED,
    UNLEARNED,
    FAVORITE,
    LEVEL_A1,
    LEVEL_A2
}

enum class WordSort {
    NEWEST,
    A_TO_Z,
    Z_TO_A
}

data class WordQuery(
    val keyword: String = "",
    val filter: WordFilter = WordFilter.ALL,
    val sort: WordSort = WordSort.NEWEST
)
