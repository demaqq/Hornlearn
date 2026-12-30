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
    val summary: LessonSummary? = null
)

data class LessonSummary(val accuracy: Int, val words: Int, val seconds: Int, val reward: Reward)

fun promptsFrom(s: AppStrings) = Prompts(s.meaning, s.word, s.listen, s.sound, s.letter, s.spell, s.build, s.fillForm, s.hear, s.theForm, s.stressed, s.objectForm)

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
    /** Seconds on each exercise, at most a minute, so a phone left on the table does not count as practice. */
    private var practised = 0L
    private var shownAt = 0L
    private var saving = false
    private var loading = false

    /** Pass null to review words that are due. Safe to call again after rotation. */
    fun load(id: String?) {
        // The session is built in the background, so a second call before it is ready must not build another.
        if (loading || session != null) return
        loading = true
        viewModelScope.launch {
            progress.ensureCreated()
            languageId = db.userProgressDao().getUserProgress()?.selectedLanguageId ?: "amharic"
            val nativeId = languages.getNativeLanguage().id
            val factory = ExerciseFactory(languageId, nativeId, promptsFrom(stringsFor(nativeId)), { tts.canHear(languageId, it) }, hasClip = { tts.clips.has(languageId, it) })
            val now = System.currentTimeMillis()
            val due = db.wordMemoryDao().getAll(languageId).filter { it.due <= now }.sortedBy { it.due }
                .mapNotNull { m -> reviewable(m.conceptId, languageId, nativeId)?.let { it to m.toMemory() } }
            val exercises = if (id == null) factory.forReview(due.take(REVIEW_SIZE)) else {
                val all = Course.units(languageId, nativeId).flatMap { it.lessons } + Course.fidelLessons(languageId) +
                    cultureLessons(languages, languageId)
                val lesson = all.firstOrNull { it.id == id }
                // New word lessons open with a couple of words that are about to fade, so review happens by itself.
                val warmUp = if (lesson?.kind != LessonKind.WORDS && lesson?.kind != LessonKind.GRAMMAR) emptyList()
                else factory.forReview(due.filter { it.first.id !in lesson.conceptIds && GrammarBank.tableOf(it.first.id) !in lesson.tables }.take(2))
                warmUp + lesson?.let(factory::forLesson).orEmpty()
            }
            lessonId = id
            session = LessonSession(exercises)
            _state.value = LessonUiState(loading = false)
            show()
        }
    }

    private fun show() {
        val s = session ?: return
        shownAt = android.os.SystemClock.elapsedRealtime()
        _state.value = _state.value.copy(
            exercise = s.current, step = _state.value.step + 1, progress = s.progress, isRetry = s.isRetry, wasCorrect = null
        )
        when (val e = s.current) {
            is Exercise.Intro -> autoSpeak(e.word)
            is Exercise.Speak -> autoSpeak(e.word)
            is Exercise.Trace -> autoSpeak(e.letter)
            is Exercise.Choose -> if (e.kind == ChooseKind.LISTEN || e.kind == ChooseKind.HEAR) e.audio?.let(::autoSpeak)
            else -> Unit
        }
    }

    /** Plays by itself only in the language's own voice. A borrowed voice waits for a tap. */
    private fun autoSpeak(s: Spoken) { if (voiceOf(s) == VoiceQuality.NATIVE) speak(s) }
    fun speak(s: Spoken) { if (voiceOf(s) != VoiceQuality.NONE) tts.speak(s.text, languageId = s.languageId, clipId = s.clipId) }
    fun voiceOf(s: Spoken): VoiceQuality =
        if (s.clipId != null && tts.canHear(s.languageId, s.clipId)) VoiceQuality.NATIVE
        // A synthetic voice would pick one of the two readings, and it may be the wrong one.
        else if (s.exact) VoiceQuality.NONE else tts.quality(s.languageId)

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
        // A quick second tap must not answer the next card for the learner.
        if (s.current?.graded == true && _state.value.wasCorrect == null) return
        practised += (android.os.SystemClock.elapsedRealtime() - shownAt).coerceIn(0, 60_000)
        s.answer(_state.value.wasCorrect ?: true)
        if (!s.isFinished) return show()
        saving = true
        viewModelScope.launch {
            val seconds = (practised / 1000).toInt()
            val reward = progress.recordSession(SessionResult(languageId, lessonId, s.accuracy, seconds, s.wordResults))
            _state.value = _state.value.copy(
                progress = 1f, summary = LessonSummary(s.accuracy, s.wordResults.size, seconds, reward)
            )
        }
    }

    override fun onCleared() { tts.stop() }

    companion object { const val REVIEW_SIZE = 20 }
}
