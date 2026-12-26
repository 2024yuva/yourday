package com.example.yourday.audio

import android.content.Context
import android.media.MediaPlayer
import android.util.Base64
import java.io.File

class VoicePlayer(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null

    fun playBase64Mp3(base64Audio: String, onComplete: () -> Unit = {}, onError: (String) -> Unit = {}) {
        try {
            stop()
            val bytes = Base64.decode(base64Audio, Base64.DEFAULT)
            val tempFile = File(context.cacheDir, "sarvam_tts_audio.mp3")
            tempFile.writeBytes(bytes)

            mediaPlayer = MediaPlayer().apply {
                setDataSource(tempFile.absolutePath)
                setOnCompletionListener {
                    onComplete()
                }
                setOnErrorListener { _, what, _ ->
                    onError("Audio playback error ($what)")
                    true
                }
                prepare()
                start()
            }
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Failed to play Sarvam voice")
        }
    }

    fun stop() {
        try {
            mediaPlayer?.apply {
                if (isPlaying) stop()
                release()
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
        }
    }
}
