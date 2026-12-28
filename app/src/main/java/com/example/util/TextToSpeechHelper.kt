package com.example.util

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/** Whether the phone can really speak a language. APPROXIMATE borrows a related voice. */
enum class VoiceQuality { NATIVE, APPROXIMATE, NONE }

class TextToSpeechHelper private constructor(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isInitialized = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _currentlySpokenText = MutableStateFlow("")
    val currentlySpokenText: StateFlow<String> = _currentlySpokenText.asStateFlow()

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            tts?.apply {
                // Set default language and natural speech rate for learners
                setSpeechRate(0.85f) // Slightly slower for clear language articulation
                setPitch(1.0f)
                
                setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                        _currentlySpokenText.value = ""
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                        _currentlySpokenText.value = ""
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _isSpeaking.value = false
                        _currentlySpokenText.value = ""
                        Log.w("TTSHelper", "TTS error code $errorCode for utterance $utteranceId")
                    }
                })
            }
            Log.d("TTSHelper", "TextToSpeech successfully initialized")
        } else {
            Log.e("TTSHelper", "TextToSpeech initialization failed with status $status")
        }
    }

    private fun available(tag: String): Boolean =
        isInitialized && (tts?.isLanguageAvailable(Locale.forLanguageTag(tag)) ?: -1) >= TextToSpeech.LANG_AVAILABLE

    private fun voiceFor(languageId: String): Pair<String?, VoiceQuality> {
        val own = OWN_VOICES[languageId].orEmpty().firstOrNull(::available)
        if (own != null) return own to VoiceQuality.NATIVE
        val related = RELATED_VOICES[languageId].orEmpty().firstOrNull(::available)
        return related to if (related != null) VoiceQuality.APPROXIMATE else VoiceQuality.NONE
    }

    val clips = VoiceClips(context.applicationContext)
    private var player: android.media.MediaPlayer? = null

    fun canHear(languageId: String, clipId: String) = clips.has(languageId, clipId) || quality(languageId) == VoiceQuality.NATIVE

    private fun playClip(languageId: String, id: String): Boolean {
        stop()
        val p = android.media.MediaPlayer()
        if (!clips.load(p, languageId, id)) { p.release(); return false }
        return play(p)
    }

    /** Plays any recording, such as the learner's own voice. */
    fun playFile(file: java.io.File): Boolean {
        stop()
        val p = android.media.MediaPlayer()
        if (runCatching { p.setDataSource(file.path) }.isFailure) { p.release(); return false }
        return play(p)
    }

    private fun play(p: android.media.MediaPlayer): Boolean = runCatching {
        p.setOnCompletionListener { it.release(); if (player === it) player = null }
        p.prepare(); p.start()
        player = p
    }.onFailure { p.release() }.isSuccess

    fun quality(languageId: String): VoiceQuality = voiceFor(languageId).second

    /**
     * Speaks the original text in its own script. Earlier versions sent Latin transliteration to the
     * Amharic voice and read Oromo and Somali with an English one. With no suitable voice this stays
     * silent rather than teach the wrong sounds.
     */
    fun speak(text: String, phonetic: String = "", languageId: String = "", clipId: String? = null): VoiceQuality {
        if (clipId != null && playClip(languageId, clipId)) return VoiceQuality.NATIVE
        val (tag, quality) = voiceFor(languageId)
        val spoken = text.substringBefore(" / ").substringBefore(" (").trim()
        if (tag == null || spoken.isEmpty()) return quality
        tts?.language = Locale.forLanguageTag(tag)
        _currentlySpokenText.value = text
        _isSpeaking.value = true
        tts?.speak(spoken, TextToSpeech.QUEUE_FLUSH, Bundle(), "horn_${System.nanoTime()}")
        return quality
    }

    fun stop() {
        player?.let { runCatching { it.stop() }; it.release() }
        player = null
        tts?.stop()
        _isSpeaking.value = false
        _currentlySpokenText.value = ""
    }

    companion object {
        private val OWN_VOICES = mapOf(
            "amharic" to listOf("am-ET", "am"), "tigrinya" to listOf("ti-ET", "ti-ER", "ti"),
            "oromifa" to listOf("om-ET", "om"), "somali" to listOf("so-SO", "so"), "english" to listOf("en-US", "en-GB", "en")
        )
        /** An Amharic voice can read Fidel; Swahili has the plain vowels that Oromo needs. */
        private val RELATED_VOICES = mapOf(
            "tigrinya" to listOf("am-ET", "am"), "geez" to listOf("am-ET", "am"), "oromifa" to listOf("sw-KE", "sw-TZ", "sw")
        )

        @Volatile private var instance: TextToSpeechHelper? = null
        fun get(context: Context): TextToSpeechHelper = instance ?: synchronized(this) {
            instance ?: TextToSpeechHelper(context.applicationContext).also { instance = it }
        }
    }
}
