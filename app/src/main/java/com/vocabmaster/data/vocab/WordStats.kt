package com.vocabmaster.data.vocab

import kotlin.math.roundToInt

data class WordStats(
    val total: Int = 0,
    val learned: Int = 0,
    val favorite: Int = 0
) {
    val unlearned: Int
        get() = (total - learned).coerceAtLeast(0)

    val learnedPercent: Int
        get() = if (total == 0) 0 else (learned * 100f / total).roundToInt()
}

data class LevelStat(
    val level: String,
    val total: Int,
    val learned: Int
) {
    val percent: Int
        get() = if (total == 0) 0 else (learned * 100f / total).roundToInt()
}
