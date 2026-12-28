package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.course.*
import com.example.data.local.AppDatabase
import com.example.data.repository.*
import com.example.i18n.AppStrings
import com.example.i18n.stringsFor
import com.example.util.TextToSpeechHelper
import com.example.util.VoiceQuality
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LessonUiState(
    val loading: Boolean = true,
    val exercise: Exercise? = null,
    /** Changes with every new exercise, so the screen can reset its own selection. */
    val step: Int = 0,
    val progress: Float = 0f,
    val isRetry: Boolean = false,
    /** Null while the learner is still answering. */
    val wasCorrect: Boolean? = null,
    val summary: LessonSummary? = null,
    val voice: VoiceQuality = VoiceQuality.NONE
)

data class LessonSummary(val accuracy: Int, val words: Int, val seconds: Int, val reward: Reward)

fun promptsFrom(s: AppStrings) = Prompts(s.meaning, s.word, s.listen, s.sound, s.letter, s.spell, s.build)

class LessonViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val progress = ProgressRepository(db)
    private val languages = LanguageRepository(application)
    private val tts = TextToSpeechHelper.get(application)

    private val _state = MutableStateFlow(LessonUiState())
    val state: StateFlow<LessonUiState> = _state.asStateFlow()

    private var session: LessonSession? = null
    private var lessonId: String? = null
    private var languageId = "amharic"
    private var startedAt = 0L
    private var saving = false

    /** Pass null to review words that are due. Safe to call again after rotation. */
    fun load(id: String?) {
        if (session != null) return
        viewModelScope.launch {
            progress.ensureCreated()
            languageId = db.userProgressDao().getUserProgress()?.selectedLanguageId ?: "amharic"
            val nativeId = languages.getNativeLanguage().id
            val voice = tts.quality(languageId)
            val factory = ExerciseFactory(languageId, nativeId, promptsFrom(stringsFor(nativeId)), voice == VoiceQuality.NATIVE)
            val exercises = if (id == null) {
                val now = System.currentTimeMillis()
                factory.forReview(
                    db.wordMemoryDao().getAll(languageId).filter { it.due <= now }.sortedBy { it.due }
                        .mapNotNull { m -> WordBank.concepts[m.conceptId]?.takeIf { it.inLanguage(nativeId) != null }?.let { it to m.toMemory() } }
                        .take(REVIEW_SIZE)
                )
            } else {
                val all = Course.units(languageId, nativeId).flatMap { it.lessons } + Course.fidelLessons(languageId) +
                    cultureLessons(languages, languageId)
                all.firstOrNull { it.id == id }?.let(factory::forLesson).orEmpty()
            }
            lessonId = id
            startedAt = System.currentTimeMillis()
            session = LessonSession(exercises)
            _state.value = LessonUiState(loading = false, voice = voice)
            show()
        }
    }

    private fun show() {
        val s = session ?: return
        _state.value = _state.value.copy(
            exercise = s.current, step = _state.value.step + 1, progress = s.progress, isRetry = s.isRetry, wasCorrect = null
        )
        when (val e = s.current) {
            is Exercise.Intro -> autoSpeak(e.word)
            is Exercise.Choose -> if (e.kind == ChooseKind.LISTEN) e.audio?.let(::autoSpeak)
            else -> Unit
        }
    }

    /** Plays by itself only in the language's own voice. A borrowed voice waits for a tap. */
    private fun autoSpeak(s: Spoken) { if (_state.value.voice == VoiceQuality.NATIVE) speak(s) }
    fun speak(s: Spoken) { tts.speak(s.text, languageId = s.languageId) }

    fun answer(correct: Boolean) {
        if (_state.value.wasCorrect != null) return
        _state.value = _state.value.copy(wasCorrect = correct)
        when (val e = _state.value.exercise) {
            is Exercise.Choose -> e.audio?.let(::autoSpeak)
            is Exercise.Arrange -> autoSpeak(e.audio)
            else -> Unit
        }
    }

    fun next() {
        val s = session ?: return
        if (s.isFinished || saving) return
        s.answer(_state.value.wasCorrect ?: true)
        if (!s.isFinished) return show()
        saving = true
        viewModelScope.launch {
            val seconds = ((System.currentTimeMillis() - startedAt) / 1000).toInt()
            val reward = progress.recordSession(SessionResult(languageId, lessonId, s.accuracy, seconds, s.wordResults))
            _state.value = _state.value.copy(
                progress = 1f, summary = LessonSummary(s.accuracy, s.wordResults.size, seconds, reward)
            )
        }
    }

    override fun onCleared() { tts.stop() }

    companion object { const val REVIEW_SIZE = 20 }
}
