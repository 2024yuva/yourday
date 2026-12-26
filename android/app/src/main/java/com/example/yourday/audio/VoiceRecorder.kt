package com.example.yourday.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

class VoiceRecorder(@Suppress("UNUSED_PARAMETER") private val context: Context) {
    private var audioRecord: AudioRecord? = null
    private var recordingThread: Thread? = null
    @Volatile
    private var isRecording = false
    private var pcmBuffer: ByteArrayOutputStream? = null

    private val sampleRate = 16000
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT

    @SuppressLint("MissingPermission")
    fun startRecording() {
        stopSilently()
        val minBuf = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
            .coerceAtLeast(4096)

        val recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            channelConfig,
            audioFormat,
            minBuf * 2
        )
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            throw IllegalStateException("Microphone failed to initialize")
        }

        val buffer = ByteArrayOutputStream()
        pcmBuffer = buffer
        audioRecord = recorder
        isRecording = true
        recorder.startRecording()

        recordingThread = Thread {
            val chunk = ByteArray(minBuf)
            while (isRecording) {
                val read = recorder.read(chunk, 0, chunk.size)
                if (read > 0) {
                    synchronized(buffer) {
                        buffer.write(chunk, 0, read)
                    }
                }
            }
        }.apply { start() }
    }

    fun stopAndReadBase64(): String? {
        isRecording = false
        try {
            recordingThread?.join(500)
        } catch (_: InterruptedException) {
        }
        recordingThread = null

        try {
            audioRecord?.apply {
                if (recordingState == AudioRecord.RECORDSTATE_RECORDING) stop()
                release()
            }
        } catch (_: Exception) {
        }
        audioRecord = null

        val pcmBytes = pcmBuffer?.let {
            synchronized(it) { it.toByteArray() }
        } ?: return null
        pcmBuffer = null

        if (pcmBytes.isEmpty()) return null
        val wavBytes = wrapPcmAsWav(pcmBytes, sampleRate, 1, 16)
        return Base64.encodeToString(wavBytes, Base64.NO_WRAP)
    }

    fun stopSilently() {
        isRecording = false
        try {
            recordingThread?.join(300)
        } catch (_: InterruptedException) {
        }
        recordingThread = null
        try {
            audioRecord?.apply {
                try { stop() } catch (_: Exception) {}
                release()
            }
        } catch (_: Exception) {
        } finally {
            audioRecord = null
            pcmBuffer = null
        }
    }

    private fun wrapPcmAsWav(pcm: ByteArray, rate: Int, channels: Int, bitsPerSample: Int): ByteArray {
        val byteRate = rate * channels * bitsPerSample / 8
        val totalDataLen = pcm.size + 36
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(totalDataLen)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM chunk size
            putShort(1.toShort()) // PCM format
            putShort(channels.toShort())
            putInt(rate)
            putInt(byteRate)
            putShort((channels * bitsPerSample / 8).toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(pcm.size)
        }.array()

        return ByteArray(44 + pcm.size).apply {
            System.arraycopy(header, 0, this, 0, 44)
            System.arraycopy(pcm, 0, this, 44, pcm.size)
        }
    }
}
