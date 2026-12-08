package com.vocabmaster.core.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Mot TextToSpeech duy nhat dung chung cho ca ung dung.
 *
 * Truoc day moi Activity goi rememberTextToSpeech() -> tao engine -> onDispose shutdown(),
 * nen chuyen sang man hinh khac la phai khoi tao lai (khoi tao TTS kha nang).
 * Gio engine chi tao mot lan, cac man hinh chi lay lai de doc.
 */
object SpeechEngine {

    @Volatile
    private var engine: TextToSpeech? = null

    fun get(context: Context): TextToSpeech {
        engine?.let { return it }
        synchronized(this) {
            engine?.let { return it }

            // Holder de listener co the tham chieu engine sau khi khoi tao xong
            val holder = arrayOfNulls<TextToSpeech>(1)
            val created = TextToSpeech(context.applicationContext) { status ->
                val tts = holder[0]
                if (tts != null && status == TextToSpeech.SUCCESS) {
                    val result = tts.setLanguage(Locale.US)
                    if (result == TextToSpeech.LANG_MISSING_DATA ||
                        result == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        tts.setLanguage(Locale.ENGLISH)
                    }
                }
            }
            holder[0] = created
            engine = created
            return created
        }
    }

    /** Dung phat am dang doc (vd khi chuyen man hinh). */
    fun stop() {
        engine?.stop()
    }

    /** Giai phong engine - chi goi khi that su khong con dung TTS nua. */
    fun shutdown() {
        synchronized(this) {
            engine?.stop()
            engine?.shutdown()
            engine = null
        }
    }
}
