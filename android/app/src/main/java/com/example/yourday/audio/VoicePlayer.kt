package com.example.yourday.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.audiofx.LoudnessEnhancer
import android.util.Base64
import java.io.File

class VoicePlayer(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null

    fun playBase64Mp3(base64Audio: String, onComplete: () -> Unit = {}, onError: (String) -> Unit = {}) {
        try {
            stop()
            val bytes = Base64.decode(base64Audio, Base64.DEFAULT)
            val tempFile = File(context.cacheDir, "sarvam_tts_audio.mp3")
            tempFile.writeBytes(bytes)

            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setVolume(1.0f, 1.0f)
                setDataSource(tempFile.absolutePath)
                setOnCompletionListener {
                    onComplete()
                }
                setOnErrorListener { _, what, _ ->
                    onError("Audio playback error ($what)")
                    true
                }
                prepare()
            }

            try {
                loudnessEnhancer = LoudnessEnhancer(player.audioSessionId).apply {
                    setTargetGain(700) // +7 dB speech boost
                    enabled = true
                }
            } catch (_: Exception) {
                loudnessEnhancer = null
            }

            mediaPlayer = player
            player.start()
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Failed to play Sarvam voice")
        }
    }

    fun stop() {
        try {
            loudnessEnhancer?.release()
        } catch (_: Exception) {
        } finally {
            loudnessEnhancer = null
        }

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
