package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiTutorService
import com.example.ai.TutorSpecialtyMode
import com.example.data.local.AppDatabase
import com.example.data.local.entities.VocabularyItemEntity
import com.example.util.TextToSpeechHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val thinkingSteps: String? = null,
    val specialtyMode: TutorSpecialtyMode = TutorSpecialtyMode.ALL_AROUND,
    val timestamp: Long = System.currentTimeMillis()
)

data class AITutorUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            isUser = false,
            text = "Selam! I am your Horn of Africa Master AI Language Tutor. Powered by Gemini 3.1 Pro Preview with deep reasoning, I specialize in the 5 great Horn languages: Amharic (አማርኛ), Classical Ge'ez (ግዕዝ), Afaan Oromoo, Tigrinya (ትግርኛ), and Somali (Af-Soomaali).\n\nSelect a specialized mode above (Grammar, Roots, Proofreading, Roleplay, or Manuscripts) or ask any question to begin our scholarly masterclass!"
        )
    ),
    val isGenerating: Boolean = false,
    val selectedLanguage: String = "Amharic",
    val specialtyMode: TutorSpecialtyMode = TutorSpecialtyMode.ALL_AROUND,
    val promptInput: String = "",
    val activeThinkingSteps: String? = null,
    val savedVocabularyNotification: String? = null
)

class AITutorViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val ttsHelper = TextToSpeechHelper(application)

    private val _uiState = MutableStateFlow(AITutorUiState())
    val uiState: StateFlow<AITutorUiState> = _uiState.asStateFlow()

    fun setLanguage(languageName: String) {
        _uiState.update { it.copy(selectedLanguage = languageName) }
    }

    fun setSpecialtyMode(mode: TutorSpecialtyMode) {
        _uiState.update { it.copy(specialtyMode = mode) }
    }

    fun onPromptChange(newPrompt: String) {
        _uiState.update { it.copy(promptInput = newPrompt) }
    }

    fun sendQuery(customPrompt: String? = null) {
        val query = (customPrompt ?: _uiState.value.promptInput).trim()
        if (query.isEmpty() || _uiState.value.isGenerating) return

        val currentMode = _uiState.value.specialtyMode
        val userMessage = ChatMessage(isUser = true, text = query, specialtyMode = currentMode)
        
        _uiState.update {
            it.copy(
                messages = it.messages + userMessage,
                promptInput = "",
                isGenerating = true,
                activeThinkingSteps = "Gemini 3.1 Pro Preview is reasoning through comparative Afroasiatic morphology and syntax..."
            )
        }

        viewModelScope.launch {
            val response = GeminiTutorService.queryHornTutor(
                userPrompt = query,
                selectedLanguageName = _uiState.value.selectedLanguage,
                specialtyMode = currentMode,
                conversationHistory = _uiState.value.messages
            )

            val tutorMessage = ChatMessage(
                isUser = false,
                text = response.responseText,
                thinkingSteps = response.reasoningSteps,
                specialtyMode = currentMode
            )

            _uiState.update {
                it.copy(
                    messages = it.messages + tutorMessage,
                    isGenerating = false,
                    activeThinkingSteps = null
                )
            }
        }
    }

    fun savePhraseToVocabulary(
        nativeText: String,
        phonetic: String,
        english: String,
        languageId: String = "amharic",
        partOfSpeech: String = "Phrase"
    ) {
        viewModelScope.launch {
            val entity = VocabularyItemEntity(
                id = "ai_saved_${System.currentTimeMillis()}",
                languageId = languageId,
                nativeText = nativeText,
                phonetic = phonetic,
                englishMeaning = english,
                partOfSpeech = partOfSpeech,
                category = "AI Tutor Notes",
                exampleNative = nativeText,
                exampleEnglish = english,
                isFavorite = true
            )
            db.vocabularyDao().insert(entity)
            _uiState.update {
                it.copy(savedVocabularyNotification = "Saved '$nativeText' to your local Vocabulary list!")
            }
        }
    }

    fun clearNotification() {
        _uiState.update { it.copy(savedVocabularyNotification = null) }
    }

    fun speak(text: String, phonetic: String = "", languageId: String? = null) {
        val targetLang = languageId ?: when (_uiState.value.selectedLanguage.lowercase()) {
            "amharic" -> "amharic"
            "ge'ez", "geez" -> "geez"
            "afaan oromoo", "oromo", "oromifa" -> "oromifa"
            "tigrinya" -> "tigrinya"
            "somali" -> "somali"
            else -> "amharic"
        }
        ttsHelper.speak(text, phonetic, targetLang)
    }

    fun clearChat() {
        _uiState.update {
            it.copy(
                messages = listOf(
                    ChatMessage(
                        isUser = false,
                        text = "Chat cleared. Ask me any question about Amharic, Ge'ez, Afaan Oromoo, Tigrinya, or Somali linguistics!",
                        specialtyMode = _uiState.value.specialtyMode
                    )
                )
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsHelper.shutdown()
    }
}
