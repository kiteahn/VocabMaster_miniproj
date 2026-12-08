package com.vocabmaster.core.speech

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.IOException
import java.security.MessageDigest

/**
 * Phat am bang Edge TTS (chat luong cao hon TTS cua may).
 * Audio duoc cache lai theo tung tu, nen chi tai lan dau.
 * Neu khong co mang / dich vu loi thi goi [onLoi] de quay ve TTS he thong.
 */
object EdgeTts {

    private const val TAG = "EdgeTts"
    private const val TIMEOUT_MS = 15_000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var mediaPlayer: MediaPlayer? = null

    private var jobHienTai: Job? = null

    @Synchronized
    fun stop() {
        jobHienTai?.cancel()
        jobHienTai = null
        scope.launch(Dispatchers.Main) {
            releasePlayer()
        }
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
        }
    }

    @Synchronized
    fun phatAm(context: Context, text: String, onLoi: () -> Unit) {
        val noiDung = text.trim()
        if (noiDung.isEmpty()) return

        val appContext = context.applicationContext
        val thuMucCache = File(appContext.cacheDir, "edge_tts")
        val tepAmThanh = File(thuMucCache, tenTepCache(noiDung))

        jobHienTai?.cancel()
        jobHienTai = scope.launch {
            // Dung audio dang phat (neu co) truoc khi phat tu moi
            withContext(Dispatchers.Main) {
                releasePlayer()
            }
            try {
                if (!tepAmThanh.exists() || tepAmThanh.length() == 0L) {
                    Log.d(TAG, "Dang tai Edge TTS: \"$noiDung\"")
                    val duLieu = withTimeoutOrNull(TIMEOUT_MS) {
                        EdgeTtsClient.synthesize(noiDung)
                    } ?: throw IOException("Het thoi gian cho Edge TTS")
                    Log.d(TAG, "Da tai ${duLieu.size} byte MP3 cho \"$noiDung\"")
                    thuMucCache.mkdirs()
                    val tepTam = File(thuMucCache, tepAmThanh.name + ".tmp")
                    tepTam.writeBytes(duLieu)
                    if (!tepTam.renameTo(tepAmThanh)) {
                        tepTam.copyTo(tepAmThanh, overwrite = true)
                        tepTam.delete()
                    }
                } else {
                    Log.d(TAG, "Dung audio cache cho \"$noiDung\"")
                }
                phatTep(tepAmThanh, onLoi)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Edge TTS that bai, dung TTS he thong", e)
                withContext(Dispatchers.Main) { onLoi() }
            }
        }
    }

    private suspend fun phatTep(tep: File, onLoi: () -> Unit) = withContext(Dispatchers.Main) {
        try {
            releasePlayer()

            val player = MediaPlayer()
            mediaPlayer = player
            player.setDataSource(tep.absolutePath)
            player.setOnPreparedListener {
                Log.d(TAG, "Bat dau phat ${tep.name}")
                it.start()
            }
            player.setOnCompletionListener {
                Log.d(TAG, "Phat xong ${tep.name}")
                it.release()
                if (mediaPlayer === it) mediaPlayer = null
            }
            player.setOnErrorListener { p, what, extra ->
                Log.w(TAG, "MediaPlayer loi what=$what extra=$extra")
                p.release()
                if (mediaPlayer === p) mediaPlayer = null
                onLoi()
                true
            }
            player.prepareAsync()
        } catch (e: Exception) {
            Log.w(TAG, "Khong phat duoc audio Edge TTS", e)
            releasePlayer()
            onLoi()
        }
    }

    private fun tenTepCache(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        val sb = StringBuilder(digest.size * 2)
        for (b in digest) {
            val v = b.toInt() and 0xFF
            sb.append("0123456789abcdef"[v ushr 4]).append("0123456789abcdef"[v and 0x0F])
        }
        return "$sb.mp3"
    }
}
