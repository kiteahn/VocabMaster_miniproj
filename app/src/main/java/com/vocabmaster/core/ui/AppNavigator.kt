package com.vocabmaster.core.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import com.vocabmaster.AppContainer
import com.vocabmaster.data.vocab.Word
import com.vocabmaster.ui.auth.AuthActivity
import com.vocabmaster.ui.challenge.ChallengeActivity
import com.vocabmaster.ui.flashcard.FlashcardActivity
import com.vocabmaster.ui.main.MainActivity
import com.vocabmaster.ui.quiz.QuizActivity

/**
 * Tap trung toan bo Explicit Intent va Implicit Intent dung chung cho cac man hinh.
 * Ho tro chuyen tab muot ma (khong giat hieu ung Activity) giua Main, Quiz va Flashcard.
 */
object AppNavigator {

    const val EXTRA_START_TAB = "START_TAB"

    @Suppress("DEPRECATION")
    private fun startNoAnim(context: Context, intent: Intent, finishCurrent: Boolean = false) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
        context.startActivity(intent)
        if (context is Activity) {
            if (finishCurrent) context.finish()
            context.overridePendingTransition(0, 0)
        }
    }

    fun openMainTab(context: Context, tabIndex: Int, finishCurrent: Boolean = true) {
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra(EXTRA_START_TAB, tabIndex)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startNoAnim(context, intent, finishCurrent = finishCurrent)
    }

    fun openQuiz(context: Context, questionCount: Int = 5, finishCurrent: Boolean = false) {
        val intent = Intent(context, QuizActivity::class.java).apply {
            putExtra("SO_CAU_HOI", questionCount)
        }
        startNoAnim(context, intent, finishCurrent = finishCurrent)
    }

    fun openFlashcard(context: Context, finishCurrent: Boolean = false) {
        startNoAnim(context, Intent(context, FlashcardActivity::class.java), finishCurrent = finishCurrent)
    }

    fun openChallenges(context: Context) {
        context.startActivity(Intent(context, ChallengeActivity::class.java))
    }

    @Suppress("DEPRECATION")
    fun logoutToAuth(context: Context) {
        AppContainer.sessionStore(context).clear()
        val intent = Intent(context, AuthActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        context.startActivity(intent)
        if (context is Activity) {
            context.overridePendingTransition(0, 0)
            context.finish()
        }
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

fun ComponentActivity.enableDarkEdgeToEdge() {
    enableEdgeToEdge(
        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
    )
}
