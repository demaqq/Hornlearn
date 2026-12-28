package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entities.*
import com.example.data.models.*
import com.example.data.repository.AgeParallelCorpusRepository
import com.example.data.repository.AlternativeLearningRepository
import com.example.data.repository.CurriculumPartitionRepository
import com.example.data.repository.LanguageRepository
import com.example.data.repository.LeaderboardRepository
import com.example.util.FuzzyDictionarySearchEngine
import com.example.util.FuzzySearchResult
import com.example.util.TextToSpeechHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = LanguageRepository(application)
    val leaderboardRepository = LeaderboardRepository(application)
    val altLearningRepository = AlternativeLearningRepository()
    val ageCorpusRepository = AgeParallelCorpusRepository()
    val curriculumPartitionRepository = CurriculumPartitionRepository()
    val ttsHelper = TextToSpeechHelper(application)

    // --- TRIPARTITE PARALLEL CORPUS (AGE ALIGNMENT) STATE ---
    private val _corpusSearchQuery = MutableStateFlow("")
    val corpusSearchQuery: StateFlow<String> = _corpusSearchQuery.asStateFlow()

    private val _selectedCorpusDomain = MutableStateFlow<CorpusDomain?>(null)
    val selectedCorpusDomain: StateFlow<CorpusDomain?> = _selectedCorpusDomain.asStateFlow()

    private val _enableHomophoneNormalization = MutableStateFlow(true)
    val enableHomophoneNormalization: StateFlow<Boolean> = _enableHomophoneNormalization.asStateFlow()

    val tripartiteCorpusResults: StateFlow<List<AgeParallelSentence>> = combine(
        _corpusSearchQuery,
        _selectedCorpusDomain,
        _enableHomophoneNormalization
    ) { query, domain, norm ->
        ageCorpusRepository.searchTripartiteCorpus(query, domain, norm)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ageCorpusRepository.getAllSentences()
    )

    fun onCorpusQueryChange(query: String) {
        _corpusSearchQuery.value = query
    }

    fun setCorpusDomainFilter(domain: CorpusDomain?) {
        _selectedCorpusDomain.value = domain
    }

    fun toggleHomophoneNormalization() {
        _enableHomophoneNormalization.value = !_enableHomophoneNormalization.value
    }

    fun exportAgeDatasetJson(): String {
        return ageCorpusRepository.exportDatasetAsJson()
    }

    // --- LEADERBOARD STATE ---
    private val _leaderboardFilter = MutableStateFlow("all")
    val leaderboardFilter: StateFlow<String> = _leaderboardFilter.asStateFlow()

    private val _isPublishingScore = MutableStateFlow(false)
    val isPublishingScore: StateFlow<Boolean> = _isPublishingScore.asStateFlow()

    private val _publishScoreSuccess = MutableStateFlow<String?>(null)
    val publishScoreSuccess: StateFlow<String?> = _publishScoreSuccess.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val globalLeaderboard: StateFlow<List<LeaderboardEntry>> = _leaderboardFilter
        .flatMapLatest { filter ->
            leaderboardRepository.observeGlobalLeaderboard(if (filter == "all") null else filter)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            leaderboardRepository.getCuratedLeaderboard(null)
        )

    // --- SELECTED LANGUAGE & NATIVE TONGUE ---
    private val _selectedLanguage = MutableStateFlow(HornLanguage.AMHARIC)
    val selectedLanguage: StateFlow<HornLanguage> = _selectedLanguage.asStateFlow()

    private val _nativeLanguage = MutableStateFlow(repository.getNativeLanguage())
    val nativeLanguage: StateFlow<HornLanguage> = _nativeLanguage.asStateFlow()

    private val _hasCompletedLanguageSetup = MutableStateFlow(repository.hasCompletedLanguageSetup())
    val hasCompletedLanguageSetup: StateFlow<Boolean> = _hasCompletedLanguageSetup.asStateFlow()

    // --- USER PROGRESS REACTIVE FROM ROOM ---
    val userProgress: StateFlow<UserProgress> = db.userProgressDao().getUserProgressFlow()
        .map { entity ->
            if (entity != null) {
                UserProgress(
                    streakDays = entity.streakDays,
                    hearts = entity.hearts,
                    maxHearts = entity.maxHearts,
                    gems = entity.gems,
                    totalXp = entity.totalXp,
                    fidelMasterHighScore = entity.fidelMasterHighScore,
                    wordBlitzHighScore = entity.wordBlitzHighScore,
                    memoryPairsHighScore = entity.memoryPairsHighScore,
                    dailyGoalMinutes = entity.dailyGoalMinutes,
                    minutesPracticedToday = entity.minutesPracticedToday,
                    wordsLearnedCount = entity.wordsLearnedCount,
                    dailyGoalLessonsTarget = entity.dailyGoalLessonsTarget,
                    dailyLessonsCompletedToday = entity.dailyLessonsCompletedToday
                )
            } else {
                repository.getUserProgress()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.getUserProgress())

    // --- BADGES MODULE FROM ROOM ---
    val badgesList: StateFlow<List<BadgeEntity>> = db.badgeDao().getAllBadges()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- LESSON PROGRESS FROM ROOM ---
    val completedLessonIds: StateFlow<Set<String>> = db.lessonProgressDao().getAllProgress()
        .map { list -> list.filter { it.isCompleted }.map { it.lessonId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), setOf("amharic_1_1", "geez_1_1", "oromifa_1_1"))

    // --- PARTITIONED CURRICULUM UNITS (BEGINNER -> INTERMEDIATE -> ADVANCED) ---
    private val _selectedProficiencyTier = MutableStateFlow<ProficiencyTier?>(null)
    val selectedProficiencyTier: StateFlow<ProficiencyTier?> = _selectedProficiencyTier.asStateFlow()

    val curriculumUnits: StateFlow<List<CurriculumUnit>> = _selectedLanguage
        .map { lang ->
            val baseLessons = repository.getLessonsForLanguage(lang.id)
            curriculumPartitionRepository.getUnitsForLanguage(lang.id, baseLessons)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPartitionedLessons: StateFlow<List<Lesson>> = curriculumUnits
        .map { units -> units.flatMap { it.lessons }.distinctBy { it.id } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectProficiencyTier(tier: ProficiencyTier?) {
        _selectedProficiencyTier.value = tier
    }

    // --- VOCABULARY FROM ROOM ---
    @OptIn(ExperimentalCoroutinesApi::class)
    val vocabularyList: StateFlow<List<VocabularyItemEntity>> = _selectedLanguage
        .flatMapLatest { lang -> db.vocabularyDao().getVocabularyForLanguage(lang.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- DICTIONARY STATE & REAL-TIME FUZZY SEARCH ---
    private val _dictionarySearchQuery = MutableStateFlow("")
    val dictionarySearchQuery: StateFlow<String> = _dictionarySearchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow("All")
    val selectedCategoryFilter: StateFlow<String> = _selectedCategoryFilter.asStateFlow()

    val fuzzyDictionaryResults: StateFlow<List<FuzzySearchResult>> = combine(
        _dictionarySearchQuery,
        _selectedCategoryFilter
    ) { query, category ->
        val raw = repository.getDictionaryEntries()
        FuzzyDictionarySearchEngine.search(
            query = query,
            entries = raw,
            categoryFilter = category
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        FuzzyDictionarySearchEngine.search("", repository.getDictionaryEntries(), "All")
    )

    val dictionaryEntries: StateFlow<List<DictionaryEntry>> = fuzzyDictionaryResults
        .map { results -> results.map { it.entry } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.getDictionaryEntries())

    // --- LESSON QUIZ RUNNER STATE ---
    private val _activeLesson = MutableStateFlow<Lesson?>(null)
    val activeLesson: StateFlow<Lesson?> = _activeLesson.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _selectedAnswerIndex = MutableStateFlow<Int?>(null)
    val selectedAnswerIndex: StateFlow<Int?> = _selectedAnswerIndex.asStateFlow()

    private val _isAnswerChecked = MutableStateFlow(false)
    val isAnswerChecked: StateFlow<Boolean> = _isAnswerChecked.asStateFlow()

    private val _isAnswerCorrect = MutableStateFlow(false)
    val isAnswerCorrect: StateFlow<Boolean> = _isAnswerCorrect.asStateFlow()

    private val _lessonCompleted = MutableStateFlow(false)
    val lessonCompleted: StateFlow<Boolean> = _lessonCompleted.asStateFlow()

    // --- FIDEL MATRIX DATA & REFERENCE LIBRARY ---
    val fidelCharacters: List<FidelCharacter> = repository.getFidelCharacters()
    val geezReferenceLibrary: List<GeezReferenceItem> = repository.getGeezReferenceLibrary()

    init {
        // Pre-populate Room DB if empty, and ensure lessons & dictionary are cached for offline learning
        viewModelScope.launch {
            val savedProgress = db.userProgressDao().getUserProgress()
            if (savedProgress == null) {
                db.prepopulateDefaults()
            } else {
                HornLanguage.entries.firstOrNull { it.id == savedProgress.selectedLanguageId }?.let { savedLang ->
                    _selectedLanguage.value = savedLang
                }
            }
            if (db.cachedLessonDao().getCount() == 0 || db.dictionaryDao().getCount() == 0) {
                repository.cacheAllLessonsAndDictionaryInRoom()
            }
        }
    }

    fun setLeaderboardFilter(filter: String) {
        _leaderboardFilter.value = filter
    }

    fun publishScoreToLeaderboard(customDisplayName: String? = null) {
        viewModelScope.launch {
            val user = leaderboardRepository.getCurrentUser()
            if (user == null) {
                _publishScoreSuccess.value = "Please sign in with Google to publish your score!"
                return@launch
            }
            _isPublishingScore.value = true
            try {
                val currentProgress = userProgress.value
                val lang = _selectedLanguage.value
                val name = customDisplayName?.ifBlank { null }
                    ?: user.displayName
                    ?: "Horn Scholar"
                val entry = LeaderboardEntry(
                    userId = user.uid,
                    displayName = name,
                    photoUrl = user.photoUrl?.toString(),
                    selectedLanguageId = lang.id,
                    languageName = lang.englishName,
                    languageFlag = lang.flagEmoji,
                    totalXp = currentProgress.totalXp,
                    streakDays = currentProgress.streakDays,
                    wordsMastered = currentProgress.wordsLearnedCount
                )
                leaderboardRepository.publishUserScore(entry)
                _publishScoreSuccess.value = "Score successfully published to Global Leaderboard! 🏆"
            } catch (e: Exception) {
                _publishScoreSuccess.value = "Publish failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isPublishingScore.value = false
            }
        }
    }

    fun clearPublishStatus() {
        _publishScoreSuccess.value = null
    }

    fun selectLanguage(language: HornLanguage) {
        _selectedLanguage.value = language
        viewModelScope.launch {
            db.userProgressDao().setSelectedLanguage(language.id)
        }
    }

    fun selectNativeLanguage(language: HornLanguage) {
        _nativeLanguage.value = language
        repository.saveNativeLanguage(language)
    }

    fun completeLanguageSetup(nativeLang: HornLanguage, targetLang: HornLanguage, dailyGoalMinutes: Int) {
        _nativeLanguage.value = nativeLang
        _selectedLanguage.value = targetLang
        _hasCompletedLanguageSetup.value = true
        repository.saveNativeLanguage(nativeLang)
        repository.setCompletedLanguageSetup(true)
        repository.setDailyGoalMinutes(dailyGoalMinutes)
        viewModelScope.launch {
            db.userProgressDao().setSelectedLanguage(targetLang.id)
            db.userProgressDao().updateDailyGoalMinutes(dailyGoalMinutes)
        }
    }

    fun reopenLanguageSetup() {
        _hasCompletedLanguageSetup.value = false
    }

    fun setDictionaryQuery(query: String) {
        _dictionarySearchQuery.value = query
    }

    fun setCategoryFilter(category: String) {
        _selectedCategoryFilter.value = category
    }

    fun toggleBookmark(wordId: String) {
        repository.toggleBookmarkWord(wordId)
    }

    fun updateWordMastery(id: String, mastered: Boolean) {
        viewModelScope.launch {
            db.vocabularyDao().updateMastery(id, mastered)
            if (mastered) {
                db.userProgressDao().addRewards(15, 1)
                db.userProgressDao().addWordsLearned(1)
            }
        }
    }

    // --- LESSON EXECUTION ---

    fun startLesson(lesson: Lesson) {
        _activeLesson.value = lesson
        _currentQuestionIndex.value = 0
        _selectedAnswerIndex.value = null
        _isAnswerChecked.value = false
        _isAnswerCorrect.value = false
        _lessonCompleted.value = false
    }

    fun selectAnswer(index: Int) {
        if (!_isAnswerChecked.value) {
            _selectedAnswerIndex.value = index
        }
    }

    fun checkAnswer() {
        val lesson = _activeLesson.value ?: return
        val question = lesson.questions.getOrNull(_currentQuestionIndex.value) ?: return
        val selected = _selectedAnswerIndex.value ?: return

        val correct = (selected == question.correctAnswerIndex)
        _isAnswerCorrect.value = correct
        _isAnswerChecked.value = true

        if (!correct) {
            val currentHearts = userProgress.value.hearts
            if (currentHearts > 0) {
                viewModelScope.launch {
                    db.userProgressDao().updateHearts(currentHearts - 1)
                }
            }
        }
    }

    fun nextQuestion() {
        val lesson = _activeLesson.value ?: return
        val nextIdx = _currentQuestionIndex.value + 1

        if (nextIdx < lesson.questions.size) {
            _currentQuestionIndex.value = nextIdx
            _selectedAnswerIndex.value = null
            _isAnswerChecked.value = false
            _isAnswerCorrect.value = false
        } else {
            // Lesson Finished
            _lessonCompleted.value = true
            viewModelScope.launch {
                db.lessonProgressDao().markLessonCompleted(
                    LessonProgressEntity(
                        lessonId = lesson.id,
                        languageId = lesson.languageId,
                        isCompleted = true,
                        scorePercent = 100,
                        starsEarned = 3
                    )
                )
                db.userProgressDao().addRewards(lesson.xpReward, lesson.gemReward)
                db.userProgressDao().addMinutesPracticed(5)
                db.userProgressDao().addWordsLearned(5)
                repository.completeLesson(lesson.id, lesson.xpReward, lesson.gemReward)
                repository.addMinutesPracticed(5)
            }
        }
    }

    fun setDailyGoalMinutes(minutes: Int) {
        repository.setDailyGoalMinutes(minutes)
        viewModelScope.launch {
            db.userProgressDao().updateDailyGoalMinutes(minutes)
        }
    }

    fun addMinutesPracticed(minutes: Int) {
        repository.addMinutesPracticed(minutes)
        viewModelScope.launch {
            db.userProgressDao().addMinutesPracticed(minutes)
        }
    }

    fun claimBadgeReward(badgeId: String, xpReward: Int) {
        viewModelScope.launch {
            db.userProgressDao().addRewards(xpReward, 15)
            db.badgeDao().unlockBadge(badgeId, System.currentTimeMillis())
        }
    }

    fun refillHearts() {
        val current = userProgress.value
        if (current.gems >= 50 && current.hearts < current.maxHearts) {
            viewModelScope.launch {
                db.userProgressDao().refillHearts(50)
            }
        }
    }

    fun updateGameHighScore(gameType: GameType, score: Int) {
        viewModelScope.launch {
            when (gameType) {
                GameType.FIDEL_MATCHER -> db.userProgressDao().updateFidelHighScore(score)
                GameType.WORD_BLITZ -> db.userProgressDao().updateBlitzHighScore(score)
                GameType.MEMORY_PAIRS -> db.userProgressDao().updateMemoryHighScore(score)
                GameType.SENTENCE_BUILDER -> db.userProgressDao().addRewards(score, 2)
            }
        }
    }

    fun completeAlternativeActivity(activityType: String, xpEarned: Int, gemsEarned: Int) {
        viewModelScope.launch {
            db.userProgressDao().addRewards(xpEarned, gemsEarned)
        }
    }

    fun speakText(text: String, phonetic: String = "", languageId: String? = null) {
        val targetLang = languageId ?: _selectedLanguage.value.id
        ttsHelper.speak(text, phonetic, targetLang)
    }

    override fun onCleared() {
        super.onCleared()
        ttsHelper.shutdown()
    }
}
