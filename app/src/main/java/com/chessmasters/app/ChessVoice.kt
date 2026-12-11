package com.chessmasters.app

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * ElevenLabs-backed speech for bot dialogue. Audio is cached on-device so a
 * previously heard line can play again without another API request.
 * If the player is offline or not signed in, Android TTS is used as fallback.
 */
internal object ChessVoice {
    private const val FUNCTION_URL = "https://rbaapbxwsejffmomiqgl.supabase.co/functions/v1/chessmasters-voice"
    private const val PUBLIC_KEY = "sb_publishable_xAfwG92-iPeYEUONl4Zskw_xnaDo5Zv"
    private val http = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .callTimeout(55, TimeUnit.SECONDS)
        .build()
    private val jsonType = "application/json; charset=utf-8".toMediaType()
    @Volatile private var player: MediaPlayer? = null
    @Volatile private var fallback: TextToSpeech? = null
    @Volatile private var fallbackReady = false

    fun voiceFor(bot: Bot): String {
        val name = bot.name
        return when {
            name == "Mittens" || name == "Mia" || name == "Nora" || name == "Ava" || name == "Luna" || name == "Sofia" || name == "Elena" || name == "Iris" ->
                "cgSgspJ2msm6clMCkdW9" // Jessica: playful, bright and warm
            name == "The Trickster" || name == "Wildcard" || name == "Dante" ->
                "N2lVS1w4EtoT3dr4eOWO" // Callum: characterful trickster
            name == "The Storm" || name == "The Sprinter" || name == "The Speed Specialist" || name == "Rex" ->
                "IKne3meq5aSn9XLyUdCD" // Charlie: energetic
            name == "Coach Nova" || name == "The Professor" || name == "The Analyst" || name == "The Stream Coach" || name == "Blindfold" || name == "Pattern Pro" ->
                "SAz9YHcvj6GT2YYXdXww" // River: calm and informative
            name == "The Wall" || name == "Viktor" || name == "The World Champion" || name == "The Captain" ->
                "CwhRBWXzGAHq8TQ4Fs17" // Roger: resonant and composed
            name == "Theo" || name == "Oliver" || name == "Zach" || name == "Kai" || name == "Arjun" || name == "Mirror" ->
                "bIHbv24MWmeRgasZH58o" // Will: relaxed and optimistic
            else -> "iP95p4xoKVk53GoZ742B" // Chris: natural conversational voice
        }
    }

    suspend fun speak(context: Context, text: String, voiceId: String, session: ChessSession?) {
        val clean = text.trim().take(1200)
        if (clean.isBlank()) return
        val app = context.applicationContext
        if (session == null) {
            speakFallback(app, clean)
            return
        }
        val audioFile = withContext(Dispatchers.IO) {
            val cache = File(app.cacheDir, "chess_voice").apply { mkdirs() }
            val digest = MessageDigest.getInstance("SHA-256")
                .digest((voiceId + "|" + clean).toByteArray())
                .joinToString("") { "%02x".format(it) }
            val file = File(cache, "$digest.mp3")
            if (file.exists() && file.length() > 0) return@withContext file
            val body = JSONObject().put("text", clean).put("voice_id", voiceId)
                .toString().toRequestBody(jsonType)
            val request = Request.Builder().url(FUNCTION_URL)
                .header("apikey", PUBLIC_KEY)
                .header("Authorization", "Bearer ${session.accessToken}")
                .header("Accept", "audio/mpeg")
                .post(body).build()
            try {
                http.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) throw IllegalStateException("Voice service returned ${response.code}")
                    val bytes = response.body?.bytes() ?: throw IllegalStateException("Empty voice response")
                    if (bytes.isEmpty()) throw IllegalStateException("Empty voice response")
                    file.writeBytes(bytes)
                }
                file
            } catch (_: Exception) {
                null
            }
        }
        if (audioFile == null) {
            speakFallback(app, clean)
        } else {
            withContext(Dispatchers.Main) {
                try {
                    player?.release()
                    player = MediaPlayer().apply {
                        setDataSource(audioFile.absolutePath)
                        setOnPreparedListener { it.start() }
                        setOnCompletionListener { it.release(); if (player === it) player = null }
                        setOnErrorListener { mp, _, _ -> mp.release(); if (player === mp) player = null; true }
                        prepareAsync()
                    }
                } catch (_: Exception) {
                    speakFallback(app, clean)
                }
            }
        }
    }

    private fun speakFallback(context: Context, text: String) {
        synchronized(this) {
            if (fallback == null) {
                fallback = TextToSpeech(context) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        fallback?.language = Locale.US
                        fallbackReady = true
                    }
                }
            }
            if (fallbackReady) fallback?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chessmasters-dialogue")
        }
    }
}
