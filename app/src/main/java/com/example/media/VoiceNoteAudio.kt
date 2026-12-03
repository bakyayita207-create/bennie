package com.example.media

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Base64
import android.util.Log
import java.io.File
import kotlin.math.min

data class RecordedVoiceNote(
    val base64Audio: String,
    val durationMs: Long,
    val waveformPeaks: List<Long>
)

class VoiceNoteRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startTimeMs: Long = 0L
    private val collectedPeaks = mutableListOf<Long>()

    fun startRecording(): Boolean {
        stopSilently()
        return try {
            val file = File(context.cacheDir, "voice_${System.currentTimeMillis()}.m4a")
            outputFile = file
            collectedPeaks.clear()
            startTimeMs = System.currentTimeMillis()

            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(24_000)
                setAudioSamplingRate(16_000)
                setMaxDuration(60_000)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = mr
            true
        } catch (e: Exception) {
            Log.e("VoiceRecorder", "Failed to start recording", e)
            stopSilently()
            false
        }
    }

    fun sampleAmplitude(): Long {
        val raw = try {
            recorder?.maxAmplitude ?: 0
        } catch (_: Exception) {
            0
        }
        val normalized = min(100L, ((raw / 327.67f).toLong()).coerceAtLeast(10L))
        if (collectedPeaks.size < 48) {
            collectedPeaks.add(normalized)
        } else {
            val idx = collectedPeaks.size % 48
            collectedPeaks[idx] = normalized
        }
        return normalized
    }

    fun stopAndEncode(): RecordedVoiceNote? {
        val file = outputFile ?: return null
        val durationMs = (System.currentTimeMillis() - startTimeMs).coerceAtLeast(500L)
        return try {
            recorder?.stop()
            recorder?.release()
            recorder = null

            if (!file.exists() || file.length() == 0L) return null
            val bytes = file.readBytes()
            file.delete()
            if (bytes.size > 320_000) {
                Log.w("VoiceRecorder", "Voice note exceeds compact payload cap: ${bytes.size} bytes")
                return null
            }
            val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            val peaks = if (collectedPeaks.isEmpty()) {
                listOf(24L, 52L, 76L, 44L, 88L, 62L, 38L, 70L, 48L, 30L)
            } else {
                collectedPeaks.toList()
            }
            RecordedVoiceNote(
                base64Audio = encoded,
                durationMs = durationMs,
                waveformPeaks = peaks
            )
        } catch (e: Exception) {
            Log.e("VoiceRecorder", "Failed to stop/encode recording", e)
            stopSilently()
            null
        }
    }

    fun cancel() {
        stopSilently()
    }

    private fun stopSilently() {
        try {
            recorder?.stop()
        } catch (_: Exception) {
        }
        try {
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
        outputFile?.delete()
        outputFile = null
    }
}

class VoiceNotePlayer(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private var tempFile: File? = null
    private var playingId: String? = null

    fun play(
        messageId: String,
        base64Audio: String,
        onCompletion: () -> Unit,
        onError: (String) -> Unit
    ): Boolean {
        stop()
        return try {
            val bytes = Base64.decode(base64Audio, Base64.DEFAULT)
            val file = File(context.cacheDir, "play_${messageId.take(16)}.m4a")
            file.writeBytes(bytes)
            tempFile = file
            playingId = messageId

            val mp = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                setOnCompletionListener {
                    stop()
                    onCompletion()
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    onError("Unable to play voice note.")
                    true
                }
                start()
            }
            mediaPlayer = mp
            true
        } catch (e: Exception) {
            Log.e("VoicePlayer", "Playback failed", e)
            stop()
            onError(e.localizedMessage ?: "Audio playback failed.")
            false
        }
    }

    fun currentPlayingId(): String? = playingId

    fun stop() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        playingId = null
        tempFile?.delete()
        tempFile = null
    }
}
