package com.example.ai

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.models.HornLanguage
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.Chat
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TutorMessage(val fromLearner: Boolean, val text: String)
data class TutorState(val messages: List<TutorMessage> = emptyList(), val thinking: Boolean = false, val failed: Boolean = false)

/**
 * Talks to Gemini through Firebase AI Logic. The key stays on Google's side and App Check turns away
 * requests that don't come from this app. An earlier version packed the key inside the APK, where
 * anyone could read it. The model name is in res/values/ai.xml.
 */
class TutorViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(TutorState())
    val state: StateFlow<TutorState> = _state.asStateFlow()
    private var chat: Chat? = null
    private var pair: Pair<HornLanguage, HornLanguage>? = null

    fun setLanguages(target: HornLanguage, native: HornLanguage) {
        if (pair == target to native) return
        pair = target to native
        chat = null
        _state.value = TutorState()
    }

    fun ask(question: String) {
        val text = question.trim()
        val (target, native) = pair ?: return
        if (text.isEmpty() || _state.value.thinking) return
        _state.update { it.copy(messages = it.messages + TutorMessage(true, text), thinking = true, failed = false) }
        viewModelScope.launch {
            try {
                val c = chat ?: Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                    modelName = getApplication<Application>().getString(R.string.tutor_model),
                    systemInstruction = content { text(instructions(target, native)) }
                ).startChat().also { chat = it }
                val reply = c.sendMessage(text).text?.trim().orEmpty()
                _state.update {
                    if (reply.isEmpty()) it.copy(thinking = false, failed = true)
                    else it.copy(messages = it.messages + TutorMessage(false, reply), thinking = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("Tutor", "Request failed", e)
                _state.update { it.copy(thinking = false, failed = true) }
            }
        }
    }

    companion object {
        fun isSetUp(context: Context) = FirebaseApp.getApps(context).isNotEmpty()

        internal fun instructions(target: HornLanguage, native: HornLanguage) = """
            You are a friendly language tutor in the HornLearn app. The learner speaks ${native.englishName} and is a beginner in ${target.englishName}.
            Explain in ${native.englishName}. Keep replies under 120 words, in plain text without markdown, for a phone screen.
            When you write ${target.englishName}, use its own script and give the meaning right after it.
            For Amharic, Tigrinya and Ge'ez words, add a simple Latin reading as well.
            If the learner asks to practise a conversation, play the other person one short line at a time and gently correct mistakes.
            If you are not sure a word or form is right, say so plainly instead of guessing.
            Stay on language, culture and learning.
        """.trimIndent()
    }
}
