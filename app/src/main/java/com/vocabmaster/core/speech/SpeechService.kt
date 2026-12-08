package com.vocabmaster.core.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.widget.Toast
import java.util.Locale

/**
 * Interface OOP truu tuong cho dich vu phat am tu vung.
 * Cac man hinh (Main, Flashcard, Quiz) dung chung interface nay thay vi tu goi EdgeTts / SpeechEngine.
 */
interface SpeechService {
    fun speak(text: String)
    fun stop()
}

/**
 * Trien khai SpeechService: uu tien Edge TTS (giong doc tu nhien),
 * neu loi mang/timeout thi tu dong fallback ve TextToSpeech he thong.
 * Luon dung applicationContext de khong leak Activity khi tac vu bat dong bo cho lau.
 */
class VocabSpeechManager(context: Context) : SpeechService {

    private val appContext: Context = context.applicationContext

    override fun speak(text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return

        val tts = SpeechEngine.get(appContext)
        EdgeTts.phatAm(appContext, cleaned) {
            if (!speakWithSystemTts(tts, cleaned)) {
                Toast.makeText(
                    appContext,
                    "Không phát được âm thanh: không có mạng và máy chưa có giọng tiếng Anh cho Text-to-Speech.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun stop() {
        EdgeTts.stop()
        SpeechEngine.stop()
    }

    private fun speakWithSystemTts(textToSpeech: TextToSpeech?, text: String): Boolean {
        if (textToSpeech == null) return false
        var res = textToSpeech.setLanguage(Locale.US)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            res = textToSpeech.setLanguage(Locale.ENGLISH)
        }
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            return false
        }
        val result = textToSpeech.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "tts_${text.hashCode()}"
        )
        return result == TextToSpeech.SUCCESS
    }
}
