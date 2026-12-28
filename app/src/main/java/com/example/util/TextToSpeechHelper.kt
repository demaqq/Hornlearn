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

class TextToSpeechHelper(context: Context) : TextToSpeech.OnInitListener {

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
                language = Locale.US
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

    /**
     * Speaks text with phonetic guidance. If the native text is Ethiopic script,
     * it pronounces the phonetic transliteration clearly using Android's speech synthesizer.
     */
    fun speak(text: String, phonetic: String = "", languageId: String = "") {
        if (!isInitialized || tts == null) {
            Log.w("TTSHelper", "TTS not ready or speaking requested before init")
            return
        }

        // Try setting language locale if available in system TTS engine
        val targetLocale = when (languageId) {
            "amharic" -> Locale.forLanguageTag("am-ET")
            "tigrinya" -> Locale.forLanguageTag("ti-ET")
            "oromifa" -> Locale.forLanguageTag("om-ET")
            "somali" -> Locale.forLanguageTag("so-SO")
            else -> null
        }

        val textToSpeak = when {
            // For Latin scripts like Afaan Oromoo / Somali, if native text is readable, use it or phonetic
            languageId == "oromifa" || languageId == "somali" -> {
                text.ifEmpty { phonetic }
            }
            // For Ethiopic Fidel scripts (Amharic, Ge'ez, Tigrinya), the phonetic pronunciation
            // guarantees clear, intelligible audio on all standard Android devices
            phonetic.isNotEmpty() -> cleanPhoneticsForSpeech(phonetic)
            hasEthiopicScript(text) -> transliterateEthiopicToSpeech(text)
            else -> text
        }

        if (textToSpeak.isBlank()) return

        _currentlySpokenText.value = text
        _isSpeaking.value = true

        val utteranceId = "HornLearn_TTS_${System.currentTimeMillis()}"
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }

        if (targetLocale != null && tts?.isLanguageAvailable(targetLocale) ?: -1 >= TextToSpeech.LANG_AVAILABLE) {
            tts?.language = targetLocale
        } else {
            tts?.language = Locale.US
        }

        tts?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
    }

    /**
     * Strips bracket annotations and linguistic diacritics so the TTS voice sounds smooth and natural.
     */
    private fun cleanPhoneticsForSpeech(phonetic: String): String {
        return phonetic
            .replace("[", "")
            .replace("]", "")
            .replace("√", "")
            .replace("•", "")
            .replace("ä", "a")
            .replace("ə", "e")
            .replace("ś", "s")
            .replace("ṣ", "ts")
            .replace("ḥ", "h")
            .replace("‘", "")
            .replace("’", "")
            .trim()
    }

    private fun hasEthiopicScript(text: String): Boolean {
        return text.any { it in '\u1200'..'\u137F' }
    }

    private fun transliterateEthiopicToSpeech(text: String): String {
        val sb = StringBuilder()
        for (ch in text) {
            val sound = FIDEL_SPEECH_MAP[ch]
            if (sound != null) {
                sb.append(sound)
            } else {
                sb.append(ch)
            }
        }
        return sb.toString().trim()
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
        _currentlySpokenText.value = ""
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
    }

    companion object {
        private val FIDEL_SPEECH_MAP = mapOf(
            'ሀ' to "ha", 'ሁ' to "hu", 'ሂ' to "hi", 'ሃ' to "ha", 'ሄ' to "he", 'ህ' to "h", 'ሆ' to "ho",
            'ለ' to "le", 'ሉ' to "lu", 'ሊ' to "li", 'ላ' to "la", 'ሌ' to "le", 'ል' to "l", 'ሎ' to "lo",
            'ሐ' to "ha", 'ሑ' to "hu", 'ሒ' to "hi", 'ሓ' to "ha", 'ሔ' to "he", 'ሕ' to "h", 'ሖ' to "ho",
            'መ' to "me", 'ሙ' to "mu", 'ሚ' to "mi", 'ማ' to "ma", 'ሜ' to "me", 'ም' to "m", 'ሞ' to "mo",
            'ሠ' to "se", 'ሡ' to "su", 'ሢ' to "si", 'ሣ' to "sa", 'ሤ' to "se", 'ሥ' to "s", 'ሦ' to "so",
            'ረ' to "re", 'ሩ' to "ru", 'ሪ' to "ri", 'ራ' to "ra", 'ሬ' to "re", 'ር' to "r", 'ሮ' to "ro",
            'ሰ' to "se", 'ሱ' to "su", 'ሲ' to "si", 'ሳ' to "sa", 'ሴ' to "se", 'ስ' to "s", 'ሶ' to "so",
            'ሸ' to "she", 'ሹ' to "shu", 'ሺ' to "shi", 'ሻ' to "sha", 'ሼ' to "she", 'ሽ' to "sh", 'ሾ' to "sho",
            'ቀ' to "ke", 'ቁ' to "ku", 'ቂ' to "ki", 'ቃ' to "ka", 'ቄ' to "ke", 'ቅ' to "k", 'ቆ' to "ko",
            'በ' to "be", 'ቡ' to "bu", 'ቢ' to "bi", 'ባ' to "ba", 'ቤ' to "be", 'ብ' to "b", 'ቦ' to "bo",
            'ተ' to "te", 'ቱ' to "tu", 'ቲ' to "ti", 'ታ' to "ta", 'ቴ' to "te", 'ት' to "t", 'ቶ' to "to",
            'ቸ' to "che", 'ቹ' to "chu", 'ቺ' to "chi", 'ቻ' to "cha", 'ቼ' to "che", 'ች' to "ch", 'ቾ' to "cho",
            'ኀ' to "ha", 'ኁ' to "hu", 'ኂ' to "hi", 'ኃ' to "ha", 'ኄ' to "he", 'ኅ' to "h", 'ኆ' to "ho",
            'ነ' to "ne", 'ኑ' to "nu", 'ኒ' to "ni", 'ና' to "na", 'ኔ' to "ne", 'ን' to "n", 'ኖ' to "no",
            'ኘ' to "nye", 'ኙ' to "nyu", 'ኚ' to "nyi", 'ኛ' to "nya", 'ኜ' to "nye", 'ኝ' to "ny", 'ኞ' to "nyo",
            'አ' to "a", 'ኡ' to "u", 'ኢ' to "i", 'ኣ' to "aa", 'ኤ' to "e", 'እ' to "i", 'ኦ' to "o",
            'ከ' to "ke", 'ኩ' to "ku", 'ኪ' to "ki", 'ካ' to "ka", 'ኬ' to "ke", 'ክ' to "k", 'ኮ' to "ko",
            'ኸ' to "khe", 'ኹ' to "khu", 'ኺ' to "khi", 'ኻ' to "kha", 'ኼ' to "khe", 'ኽ' to "kh", 'ኾ' to "kho",
            'ወ' to "we", 'ዉ' to "wu", 'ዊ' to "wi", 'ዋ' to "wa", 'ዌ' to "we", 'ው' to "w", 'ዎ' to "wo",
            'ዐ' to "a", 'ዑ' to "u", 'ዒ' to "i", 'ዓ' to "aa", 'ዔ' to "e", 'ዕ' to "i", 'ዖ' to "o",
            'ዘ' to "ze", 'ዙ' to "zu", 'ዚ' to "zi", 'ዛ' to "za", 'ዜ' to "ze", 'ዝ' to "z", 'ዞ' to "zo",
            'ዠ' to "zhe", 'ዡ' to "zhu", 'ዢ' to "zhi", 'ዣ' to "zha", 'ዤ' to "zhe", 'ዥ' to "zh", 'ዦ' to "zho",
            'የ' to "ye", 'ዩ' to "yu", 'ዪ' to "yi", 'ያ' to "ya", 'ዬ' to "ye", 'ይ' to "y", 'ዮ' to "yo",
            'ደ' to "de", 'ዱ' to "du", 'ዲ' to "di", 'ዳ' to "da", 'ዴ' to "de", 'ድ' to "d", 'ዶ' to "do",
            'ጀ' to "je", 'ጁ' to "ju", 'ጂ' to "ji", 'ጃ' to "ja", 'ጄ' to "je", 'ጅ' to "j", 'ጆ' to "jo",
            'ገ' to "ge", 'ጉ' to "gu", 'ጊ' to "gi", 'ጋ' to "ga", 'ጌ' to "ge", 'ግ' to "g", 'ጎ' to "go",
            'ጠ' to "te", 'ጡ' to "tu", 'ጢ' to "ti", 'ጣ' to "ta", 'ጤ' to "te", 'ጥ' to "t", 'ጦ' to "to",
            'ጨ' to "che", 'ጩ' to "chu", 'ጪ' to "chi", 'ጫ' to "cha", 'ጬ' to "che", 'ጭ' to "ch", 'ጮ' to "cho",
            'ጰ' to "pe", 'ጱ' to "pu", 'ጲ' to "pi", 'ጳ' to "pa", 'ጴ' to "pe", 'ጵ' to "p", 'ጶ' to "po",
            'ጸ' to "tse", 'ጹ' to "tsu", 'ጺ' to "tsi", 'ጻ' to "tsa", 'ጼ' to "tse", 'ጽ' to "ts", 'ጾ' to "tso",
            'ፀ' to "tse", 'ፁ' to "tsu", 'ፂ' to "tsi", 'ፃ' to "tsa", 'ፄ' to "tse", 'ፅ' to "ts", 'ፆ' to "tso",
            'ፈ' to "fe", 'ፉ' to "fu", 'ፊ' to "fi", 'ፋ' to "fa", 'ፌ' to "fe", 'ፍ' to "f", 'ፎ' to "fo",
            'ፐ' to "pe", 'ፑ' to "pu", 'ፒ' to "pi", 'ፓ' to "pa", 'ፔ' to "pe", 'ፕ' to "p", 'ፖ' to "po"
        )
    }
}
