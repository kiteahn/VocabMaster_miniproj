package com.vocabmaster.core.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.vocabmaster.data.vocab.Word
import com.vocabmaster.ui.challenge.ChallengeActivity
import com.vocabmaster.ui.flashcard.FlashcardActivity
import com.vocabmaster.ui.quiz.QuizActivity

/**
 * Tap trung toan bo Explicit Intent va Implicit Intent dung chung cho cac man hinh.
 */
object AppNavigator {

    fun openQuiz(context: Context, questionCount: Int = 5) {
        val intent = Intent(context, QuizActivity::class.java)
        intent.putExtra("SO_CAU_HOI", questionCount)
        context.startActivity(intent)
    }

    fun openFlashcard(context: Context) {
        context.startActivity(Intent(context, FlashcardActivity::class.java))
    }

    fun openChallenges(context: Context) {
        context.startActivity(Intent(context, ChallengeActivity::class.java))
    }

    fun shareWord(context: Context, word: Word) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "${word.english} ${word.phonetic}: ${word.vietnamese} - Ví dụ: ${word.example}"
            )
        }
        context.startActivity(Intent.createChooser(intent, "Chia sẻ từ vựng qua"))
    }

    fun openDictionary(context: Context, english: String) {
        val slug = english.trim().lowercase().replace(" ", "-")
        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://dictionary.cambridge.org/dictionary/english/$slug")
        )
        context.startActivity(intent)
    }
}
