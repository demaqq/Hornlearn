package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.course.Course
import com.example.course.CourseLesson
import com.example.course.CourseUnit
import com.example.course.Fidel
import com.example.course.Spelling
import com.example.course.Fsrs
import com.example.course.GrammarBank
import com.example.course.LessonKind
import com.example.course.Reading
import com.example.course.Story
import com.example.course.reviewable
import com.example.course.WordBank
import com.example.data.local.AppDatabase
import com.example.data.local.entities.BadgeEntity
import com.example.data.local.entities.LessonProgressEntity
import com.example.data.models.*
import com.example.data.repository.*
import com.example.dictionary.Headword
import com.example.dictionary.WordBook
import com.example.util.FuzzyDictionarySearchEngine
import com.example.util.FuzzySearchResult
import com.example.util.ReminderWorker
import com.example.util.TextToSpeechHelper
import com.example.util.VoiceQuality
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class WordStats(val met: Int = 0, val strong: Int = 0, val due: Int = 0)

/** Grammar and culture questions written by hand, offered alongside the generated course. */
fun cultureLessons(repository: LanguageRepository, languageId: String): List<CourseLesson> =
    CurriculumPartitionRepository().getUnitsForLanguage(languageId, repository.getLessonsForLanguage(languageId))
        .filter { it.tier != ProficiencyTier.BEGINNER }
        .flatMap { it.lessons }.distinctBy { it.id }
        .mapIndexed { i, l ->
            CourseLesson(
                ProgressRepository.CULTURE_PREFIX + l.id, LessonKind.CULTURE, i + 1,
                l.title.replace(Regex("^\\d+\\.\\s*"), ""), questions = l.questions
            )
        }

private val dictionaryCategory = mapOf(
    "greet" to "Greetings", "family" to "Family", "food" to "Food & Drink", "numbers" to "Numbers",
    "nature" to "Nature", "home" to "Places", "city" to "Places", "actions" to "Verbs"
)

/** Every word taught in a lesson can also be looked up. */
fun courseWordsAsEntries(): List<DictionaryEntry> = WordBank.topics.flatMap { topic ->
    topic.words.map { word ->
        DictionaryEntry(
            id = "course_${word.id}", englishWord = word.text.getValue("english").replaceFirstChar { it.uppercase() },
            partOfSpeech = "", category = dictionaryCategory[topic.id] ?: "Basics",
            translations = word.text.filterKeys { it != "english" }.mapValues { (_, text) ->
                val ethiopic = Fidel.isEthiopic(text)
                DictionaryTranslation(text, if (ethiopic) Fidel.romanize(text) else "", if (ethiopic) ScriptType.ETHIOPIC else ScriptType.LATIN)
            }
        )
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = LanguageRepository(application)
    private val progressRepository = ProgressRepository(db)
    val leaderboardRepository = LeaderboardRepository(application)
    val altLearningRepository = AlternativeLearningRepository()
    val ageCorpusRepository = AgeParallelCorpusRepository()
    private val tts = TextToSpeechHelper.get(application)

    private fun <T> Flow<T>.state(initial: T): StateFlow<T> =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), initial)

    // --- Languages ---
    private val _selectedLanguage = MutableStateFlow(HornLanguage.AMHARIC)
    val selectedLanguage: StateFlow<HornLanguage> = _selectedLanguage.asStateFlow()
    private val _nativeLanguage = MutableStateFlow(repository.getNativeLanguage())
    val nativeLanguage: StateFlow<HornLanguage> = _nativeLanguage.asStateFlow()
    private val _setupDone = MutableStateFlow(repository.hasCompletedLanguageSetup())
    val hasCompletedLanguageSetup: StateFlow<Boolean> = _setupDone.asStateFlow()
    private val _themeMode = MutableStateFlow(repository.themeMode)
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    // --- Reading aid ---
    private val _showDoubling = MutableStateFlow(repository.showDoubling)
    val showDoubling: StateFlow<Boolean> = _showDoubling.asStateFlow()
    fun setShowDoubling(on: Boolean) { repository.showDoubling = on; Fidel.showDoubling = on; _showDoubling.value = on }
    private val _tigrinyaPha = MutableStateFlow(repository.tigrinyaPha)
    val tigrinyaPha: StateFlow<Boolean> = _tigrinyaPha.asStateFlow()
    fun setTigrinyaPha(on: Boolean) { repository.tigrinyaPha = on; Spelling.tigrinyaPha = on; _tigrinyaPha.value = on }

    // --- Progress ---
    val userProgress: StateFlow<UserProgress> = db.userProgressDao().getUserProgressFlow()
        .map { it?.let(progressRepository::view) ?: UserProgress() }.state(UserProgress())
    val badgesList: StateFlow<List<BadgeEntity>> = db.badgeDao().getAllBadges().state(emptyList())
    val lessonResults: StateFlow<Map<String, LessonProgressEntity>> = db.lessonProgressDao().getAllProgress()
        .map { list -> list.filter { it.isCompleted }.associateBy { it.lessonId } }.state(emptyMap())

    private val minuteTick = flow { while (true) { emit(System.currentTimeMillis()); delay(60_000) } }
    val wordStats: StateFlow<WordStats> = combine(
        _selectedLanguage.flatMapLatest { db.wordMemoryDao().observe(it.id) }, _nativeLanguage, minuteTick
    ) { words, native, _ ->
        val now = System.currentTimeMillis()
        WordStats(
            words.count { !GrammarBank.isForm(it.conceptId) }, words.count { !GrammarBank.isForm(it.conceptId) && Fsrs.isStrong(it.stability) },
            words.count { it.due <= now && reviewable(it.conceptId, _selectedLanguage.value.id, native.id) != null }
        )
    }.state(WordStats())

    val units: StateFlow<List<CourseUnit>> = combine(_selectedLanguage, _nativeLanguage, _tigrinyaPha) { target, native, _ ->
        Course.units(target.id, native.id)
    }.state(emptyList())
    val fidelLessons: StateFlow<List<CourseLesson>> = _selectedLanguage.map { Course.fidelLessons(it.id) }.state(emptyList())
    val culture: StateFlow<List<CourseLesson>> = combine(_selectedLanguage, _nativeLanguage) { target, native ->
        // Written in English only so far, and it says so.
        cultureLessons(repository, target.id).map { if (native.id == "english") it else it.copy(title = "${it.title} (English)") }
    }.state(emptyList())

    init {
        viewModelScope.launch {
            progressRepository.ensureCreated()
            db.userProgressDao().getUserProgress()?.let { saved ->
                HornLanguage.entries.firstOrNull { it.id == saved.selectedLanguageId }?.let { _selectedLanguage.value = it }
            }
            // Older versions allowed learning a language from itself.
            if (_nativeLanguage.value == _selectedLanguage.value) _setupDone.value = false
        }
    }

    fun selectLanguage(language: HornLanguage) {
        if (language == _nativeLanguage.value) return
        _selectedLanguage.value = language
        viewModelScope.launch {
            progressRepository.ensureCreated()
            db.userProgressDao().setSelectedLanguage(language.id)
        }
    }

    fun completeLanguageSetup(native: HornLanguage, target: HornLanguage, minutes: Int) {
        _nativeLanguage.value = native
        repository.saveNativeLanguage(native)
        repository.setCompletedLanguageSetup(true)
        _setupDone.value = true
        selectLanguage(target)
        setDailyGoalMinutes(minutes)
    }

    fun reopenLanguageSetup() { _setupDone.value = false }
    fun cancelLanguageSetup() { if (canCancelSetup) _setupDone.value = true }
    val canCancelSetup: Boolean get() = repository.hasCompletedLanguageSetup() && _nativeLanguage.value != _selectedLanguage.value

    fun setThemeMode(mode: String) { repository.themeMode = mode; _themeMode.value = mode }

    private val _reminderOn = MutableStateFlow(repository.reminderOn)
    val reminderOn: StateFlow<Boolean> = _reminderOn.asStateFlow()
    fun setReminder(on: Boolean) {
        repository.reminderOn = on
        _reminderOn.value = on
        ReminderWorker.set(getApplication(), on)
    }

    /** A restored backup keeps the setting but not the alarm. */
    init { if (repository.reminderOn) ReminderWorker.set(application, true, keep = true) }

    fun setDailyGoalMinutes(minutes: Int) {
        viewModelScope.launch {
            progressRepository.ensureCreated()
            db.userProgressDao().updateDailyGoalMinutes(minutes)
        }
    }

    fun buyFreeze() { viewModelScope.launch { progressRepository.buyFreeze() } }
    fun claimBadge(id: String) { viewModelScope.launch { progressRepository.claimBadge(id) } }

    fun recordGame(type: GameType, score: Int) {
        viewModelScope.launch {
            if (score > 0) progressRepository.recordActivity(xp = (score / 2).coerceIn(1, 15), gems = 1, seconds = 60)
            when (type) {
                GameType.FIDEL_BLITZ -> db.userProgressDao().updateFidelHighScore(score)
                GameType.WORD_BLITZ -> db.userProgressDao().updateBlitzHighScore(score)
            }
        }
    }

    fun completeAlternativeActivity(activityType: String, xpEarned: Int, gemsEarned: Int) {
        viewModelScope.launch { progressRepository.recordActivity(xpEarned, gemsEarned, seconds = when (activityType) { "cloze" -> 15; "idioms" -> 30; else -> 90 }) }
    }

    // --- Speech ---
    fun speakText(text: String, phonetic: String = "", languageId: String? = null, clipId: String? = null) {
        tts.speak(text, phonetic, languageId ?: _selectedLanguage.value.id, clipId)
    }
    fun canSpeak(languageId: String, clipId: String? = null) = tts.quality(languageId) != VoiceQuality.NONE || (clipId != null && tts.canHear(languageId, clipId))

    // --- Dictionary ---
    val wordBook: StateFlow<WordBook?> = flow<WordBook?> { emit(WordBook.get(application)) }
        .flowOn(kotlinx.coroutines.Dispatchers.IO).stateIn(viewModelScope, SharingStarted.Lazily, null)
    private val _wordQuery = MutableStateFlow("")
    val wordQuery: StateFlow<String> = _wordQuery.asStateFlow()
    /** Null while the dictionary is still loading. */
    val foundWords: StateFlow<List<Headword>?> = combine(wordBook, _wordQuery, _selectedLanguage) { book, query, target -> book?.search(query, target.id) }
        .flowOn(kotlinx.coroutines.Dispatchers.Default).state(null)
    val savedWords: StateFlow<Set<String>> get() = bookmarks
    fun setWordQuery(query: String) { _wordQuery.value = query }

    val stories: StateFlow<List<Story>> = flow {
        emit(Reading.parse(application.assets.open("reading/stories.tsv").bufferedReader().use { it.readText() }))
    }.flowOn(kotlinx.coroutines.Dispatchers.IO).state(emptyList())

    // --- Ge'ez library ---
    private val _dictionarySearchQuery = MutableStateFlow("")
    val dictionarySearchQuery: StateFlow<String> = _dictionarySearchQuery.asStateFlow()
    private val _selectedCategoryFilter = MutableStateFlow("All")
    val selectedCategoryFilter: StateFlow<String> = _selectedCategoryFilter.asStateFlow()
    private val bookmarks = MutableStateFlow(repository.upgradeBookmarks { saved ->
        saved.mapNotNull { id -> WordBank.concepts[id.removePrefix("course_")]?.text?.get("english")?.let(WordBook::key) }.toSet() +
            repository.getDictionaryEntries().filter { it.id in saved }.map { WordBook.key(it.englishWord.substringBefore(" /")) }
    })
    private val dictionary = repository.getDictionaryEntries().let { detailed ->
        fun key(s: String) = s.lowercase().substringBefore(" /").trim('?', '!', ' ', '.')
        val known = detailed.map { key(it.englishWord) }.toSet()
        detailed + courseWordsAsEntries().filter { key(it.englishWord) !in known }
    }
    /** Null while loading. */
    val fuzzyDictionaryResults: StateFlow<List<FuzzySearchResult>?> =
        combine(_dictionarySearchQuery, _selectedCategoryFilter, bookmarks) { query, category, saved ->
            FuzzyDictionarySearchEngine.search(query, dictionary.map { it.copy(isBookmarked = it.id in saved) }, category)
        }.flowOn(kotlinx.coroutines.Dispatchers.Default).state(null)
    val geezReferenceLibrary: List<GeezReferenceItem> = repository.getGeezReferenceLibrary()

    fun setDictionaryQuery(query: String) { _dictionarySearchQuery.value = query }
    fun setCategoryFilter(category: String) { _selectedCategoryFilter.value = category }
    fun toggleBookmark(wordId: String) { bookmarks.value = repository.toggleBookmarkWord(wordId) }

    // --- Rankings ---
    private val _leaderboardFilter = MutableStateFlow("all")
    val leaderboardFilter: StateFlow<String> = _leaderboardFilter.asStateFlow()
    val globalLeaderboard: StateFlow<List<LeaderboardEntry>> = _leaderboardFilter
        .flatMapLatest { leaderboardRepository.observeGlobalLeaderboard(it) }.state(emptyList())

    fun setLeaderboardFilter(filter: String) { _leaderboardFilter.value = filter }

    suspend fun publishScore() {
        val user = leaderboardRepository.getCurrentUser() ?: return
        val p = userProgress.value
        val lang = _selectedLanguage.value
        leaderboardRepository.publishUserScore(
            LeaderboardEntry(
                userId = user.uid, displayName = publicName(user.displayName), photoUrl = user.photoUrl?.toString(),
                selectedLanguageId = lang.id, languageName = lang.englishName, languageFlag = lang.flagEmoji,
                totalXp = p.totalXp, streakDays = p.streakDays, wordsMastered = p.wordsLearnedCount
            )
        )
    }
}

/**
 * The rankings can be read by anyone, so publish a first name and initial ("Abebe K."), not the full name
 * on the learner's Google account.
 */
internal fun publicName(full: String?): String {
    val parts = full.orEmpty().trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (parts.isEmpty()) return "Learner"
    val first = parts.first().takeCodePoints(30)
    return if (parts.size > 1) "$first ${parts.last().takeCodePoints(1).uppercase()}." else first
}

/** Cuts by whole characters, so an emoji or other two-unit letter is never split into an invalid half. */
private fun String.takeCodePoints(n: Int): String = substring(0, offsetByCodePoints(0, minOf(n, codePointCount(0, length))))
