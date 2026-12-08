package com.vocabmaster.core.speech

import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Client goi dich vu Edge TTS (Microsoft) qua WebSocket de lay file MP3.
 * Khong phu thuoc Android nen co the chay/test tren JVM.
 */
internal object EdgeTtsClient {

    private const val BASE_URL =
        "wss://speech.platform.bing.com/consumer/speech/synthesize/readaloud/edge/v1"

    // Phien ban Edge ma dich vu dang chap nhan (xem edge-tts constants.py)
    private const val CHROMIUM_FULL_VERSION = "143.0.3650.75"
    private const val SEC_MS_GEC_VERSION = "2-$CHROMIUM_FULL_VERSION"
    private const val VOICE = "en-US-AriaNeural"
    private const val OUTPUT_FORMAT = "audio-24khz-48kbitrate-mono-mp3"

    private const val USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36 Edg/143.0.0.0"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.MILLISECONDS)
            .build()
    }

    private val dateFormat: DateTimeFormatter = DateTimeFormatter
        .ofPattern("EEE MMM dd yyyy HH:mm:ss 'GMT+0000 (Coordinated Universal Time)'", Locale.US)
        .withZone(ZoneOffset.UTC)

    /** Tong hop giong doc cho [text], tra ve noi dung file MP3. */
    suspend fun synthesize(text: String): ByteArray = suspendCancellableCoroutine { cont ->
        val noiDung = escapeXml(loaiBoKyTuKhongHopLe(text))
        if (noiDung.isBlank()) {
            cont.resumeWithException(IllegalArgumentException("Khong co noi dung de doc"))
            return@suspendCancellableCoroutine
        }

        val requestId = UUID.randomUUID().toString().replace("-", "")
        val url = buildString {
            append(BASE_URL)
            append("?TrustedClientToken=").append(EdgeTtsDrm.TRUSTED_CLIENT_TOKEN)
            append("&ConnectionId=").append(requestId)
            append("&Sec-MS-GEC=").append(EdgeTtsDrm.generateSecMsGec())
            append("&Sec-MS-GEC-Version=").append(SEC_MS_GEC_VERSION)
        }

        val request = Request.Builder()
            .url(url)
            .header("Pragma", "no-cache")
            .header("Cache-Control", "no-cache")
            .header("Origin", "chrome-extension://jdiccldimpdaibmpdkjnbmckianbfold")
            .header("User-Agent", USER_AGENT)
            .header("Accept-Encoding", "gzip, deflate, br, zstd")
            .header("Accept-Language", "en-US,en;q=0.9")
            .header("Cookie", "muid=${UUID.randomUUID().toString().replace("-", "").uppercase()};")
            .build()

        val audio = ByteArrayOutputStream()
        val daXong = AtomicBoolean(false)
        var socket: WebSocket? = null

        val listener = object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                webSocket.send(taoGoiCauHinh())
                webSocket.send(taoGoiSsml(requestId, noiDung))
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                if (text.contains("Path:turn.end")) {
                    val bytes = audio.toByteArray()
                    if (daXong.compareAndSet(false, true)) {
                        webSocket.close(1000, null)
                        if (bytes.isEmpty()) {
                            cont.resumeWithException(
                                IllegalStateException("Edge TTS khong tra ve du lieu am thanh")
                            )
                        } else {
                            cont.resume(bytes)
                        }
                    } else {
                        webSocket.close(1000, null)
                    }
                }
            }

            override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                val data = bytes.toByteArray()
                if (data.size < 2) return
                val headerLength =
                    ((data[0].toInt() and 0xFF) shl 8) or (data[1].toInt() and 0xFF)
                if (headerLength < 2 || headerLength + 2 > data.size) return

                val header = String(data, 2, headerLength - 2, Charsets.UTF_8)
                if (!header.contains("Path:audio")) return

                val batDau = headerLength + 2
                if (batDau < data.size) {
                    audio.write(data, batDau, data.size - batDau)
                }
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(1000, null)
                if (daXong.compareAndSet(false, true)) {
                    cont.resumeWithException(IOException("Edge TTS dong ket noi ($code): $reason"))
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (daXong.compareAndSet(false, true)) {
                    cont.resumeWithException(IOException("Edge TTS da ngat ket noi ($code): $reason"))
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (daXong.compareAndSet(false, true)) {
                    cont.resumeWithException(t)
                }
            }
        }

        socket = client.newWebSocket(request, listener)
        cont.invokeOnCancellation {
            daXong.set(true)
            socket?.cancel()
        }
    }

    private fun taoGoiCauHinh(): String =
        "X-Timestamp:${bayGio()}\r\n" +
            "Content-Type:application/json; charset=utf-8\r\n" +
            "Path:speech.config\r\n\r\n" +
            "{\"context\":{\"synthesis\":{\"audio\":{\"metadataoptions\":{" +
            "\"sentenceBoundaryEnabled\":\"false\",\"wordBoundaryEnabled\":\"false\"}," +
            "\"outputFormat\":\"$OUTPUT_FORMAT\"}}}}\r\n"

    private fun taoGoiSsml(requestId: String, noiDung: String): String {
        val ssml = "<speak version='1.0' xmlns='http://www.w3.org/2001/10/synthesis' xml:lang='en-US'>" +
            "<voice name='$VOICE'>" +
            "<prosody pitch='+0Hz' rate='+0%' volume='+0%'>$noiDung</prosody>" +
            "</voice></speak>"
        return "X-RequestId:$requestId\r\n" +
            "Content-Type:application/ssml+xml\r\n" +
            "X-Timestamp:${bayGio()}Z\r\n" +
            "Path:ssml\r\n\r\n" +
            ssml
    }

    private fun bayGio(): String = dateFormat.format(Instant.now())

    private fun escapeXml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")

    /** Dich vu tu choi cac ky tu dieu khien (giong edge-tts). */
    private fun loaiBoKyTuKhongHopLe(text: String): String {
        val chars = text.toCharArray()
        for (i in chars.indices) {
            val code = chars[i].code
            if (code in 0..8 || code == 11 || code == 12 || code in 14..31) {
                chars[i] = ' '
            }
        }
        return String(chars)
    }
}
