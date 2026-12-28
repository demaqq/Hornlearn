package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.local.AppDatabase
import com.example.data.local.entities.CachedLessonEntity
import com.example.data.local.entities.DictionaryEntryEntity
import com.example.data.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LanguageRepository(context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val prefs: SharedPreferences =
        context.getSharedPreferences("horn_learn_prefs", Context.MODE_PRIVATE)

    // --- USER PROGRESS MANAGED PERSISTENTLY ---

    fun getUserProgress(): UserProgress {
        val streak = prefs.getInt("streak_days", 3)
        val hearts = prefs.getInt("hearts", 5)
        val maxHearts = prefs.getInt("max_hearts", 5)
        val gems = prefs.getInt("gems", 150)
        val xp = prefs.getInt("total_xp", 280)
        val completedLessons = prefs.getStringSet("completed_lessons", setOf("amharic_1_1")) ?: emptySet()
        val bookmarkedWords = prefs.getStringSet("bookmarked_words", emptySet()) ?: emptySet()
        val fidelScore = prefs.getInt("fidel_high_score", 0)
        val blitzScore = prefs.getInt("blitz_high_score", 0)
        val memoryScore = prefs.getInt("memory_high_score", 0)
        val goalMinutes = prefs.getInt("daily_goal_minutes", 15)
        val minutesPracticed = prefs.getInt("minutes_practiced_today", 8)
        val wordsLearned = prefs.getInt("words_learned_count", 42)

        return UserProgress(
            streakDays = streak,
            hearts = hearts,
            maxHearts = maxHearts,
            gems = gems,
            totalXp = xp,
            completedLessonIds = completedLessons,
            bookmarkedWordIds = bookmarkedWords,
            fidelMasterHighScore = fidelScore,
            wordBlitzHighScore = blitzScore,
            memoryPairsHighScore = memoryScore,
            dailyGoalMinutes = goalMinutes,
            minutesPracticedToday = minutesPracticed,
            wordsLearnedCount = wordsLearned
        )
    }

    fun saveUserProgress(progress: UserProgress) {
        prefs.edit().apply {
            putInt("streak_days", progress.streakDays)
            putInt("hearts", progress.hearts)
            putInt("max_hearts", progress.maxHearts)
            putInt("gems", progress.gems)
            putInt("total_xp", progress.totalXp)
            putStringSet("completed_lessons", progress.completedLessonIds)
            putStringSet("bookmarked_words", progress.bookmarkedWordIds)
            putInt("fidel_high_score", progress.fidelMasterHighScore)
            putInt("blitz_high_score", progress.wordBlitzHighScore)
            putInt("memory_high_score", progress.memoryPairsHighScore)
            putInt("daily_goal_minutes", progress.dailyGoalMinutes)
            putInt("minutes_practiced_today", progress.minutesPracticedToday)
            putInt("words_learned_count", progress.wordsLearnedCount)
            apply()
        }
    }

    fun getNativeLanguage(): HornLanguage {
        val id = prefs.getString("native_language_id", "amharic") ?: "amharic"
        return HornLanguage.entries.firstOrNull { it.id == id } ?: HornLanguage.AMHARIC
    }

    fun saveNativeLanguage(language: HornLanguage) {
        prefs.edit().putString("native_language_id", language.id).apply()
    }

    fun hasCompletedLanguageSetup(): Boolean {
        return prefs.getBoolean("has_completed_language_setup", false)
    }

    fun setCompletedLanguageSetup(completed: Boolean) {
        prefs.edit().putBoolean("has_completed_language_setup", completed).apply()
    }

    fun setDailyGoalMinutes(minutes: Int) {
        val current = getUserProgress()
        saveUserProgress(current.copy(dailyGoalMinutes = minutes))
    }

    fun addMinutesPracticed(minutes: Int) {
        val current = getUserProgress()
        saveUserProgress(current.copy(minutesPracticedToday = current.minutesPracticedToday + minutes))
    }

    fun completeLesson(lessonId: String, xpEarned: Int, gemsEarned: Int) {
        val current = getUserProgress()
        val newCompleted = current.completedLessonIds + lessonId
        val updated = current.copy(
            totalXp = current.totalXp + xpEarned,
            gems = current.gems + gemsEarned,
            completedLessonIds = newCompleted
        )
        saveUserProgress(updated)
    }

    fun updateHearts(newHearts: Int) {
        val current = getUserProgress()
        saveUserProgress(current.copy(hearts = newHearts.coerceIn(0, current.maxHearts)))
    }

    fun refillHeartsWithGems(): Boolean {
        val current = getUserProgress()
        if (current.gems >= 50 && current.hearts < current.maxHearts) {
            saveUserProgress(current.copy(gems = current.gems - 50, hearts = current.maxHearts))
            return true
        }
        return false
    }

    fun toggleBookmarkWord(wordId: String) {
        val current = getUserProgress()
        val updatedBookmarks = if (current.bookmarkedWordIds.contains(wordId)) {
            current.bookmarkedWordIds - wordId
        } else {
            current.bookmarkedWordIds + wordId
        }
        saveUserProgress(current.copy(bookmarkedWordIds = updatedBookmarks))
    }

    fun updateGameHighScore(gameType: GameType, score: Int) {
        val current = getUserProgress()
        val updated = when (gameType) {
            GameType.FIDEL_MATCHER -> current.copy(fidelMasterHighScore = maxOf(current.fidelMasterHighScore, score))
            GameType.WORD_BLITZ -> current.copy(wordBlitzHighScore = maxOf(current.wordBlitzHighScore, score))
            GameType.MEMORY_PAIRS -> current.copy(memoryPairsHighScore = maxOf(current.memoryPairsHighScore, score))
            GameType.SENTENCE_BUILDER -> current.copy(totalXp = current.totalXp + score)
        }
        saveUserProgress(updated)
    }

    // --- FIDEL MATRIX DATA (Ge'ez, Amharic, Tigrinya) ---

    fun getFidelCharacters(): List<FidelCharacter> {
        return listOf(
            FidelCharacter("ሀ", listOf(
                FidelVowelOrder("ሀ", 1, "hä", "ሀገር", "Country"),
                FidelVowelOrder("ሁ", 2, "hu", "ሁለት", "Two"),
                FidelVowelOrder("ሂ", 3, "hi", "ሂሳብ", "Math"),
                FidelVowelOrder("ሃ", 4, "ha", "ሃብት", "Wealth"),
                FidelVowelOrder("ሄ", 5, "he", "ሄደ", "He went"),
                FidelVowelOrder("ህ", 6, "hə", "ሕግ", "Law"),
                FidelVowelOrder("ሆ", 7, "ho", "ሆቴል", "Hotel")
            )),
            FidelCharacter("ለ", listOf(
                FidelVowelOrder("ለ", 1, "lä", "ልብ", "Heart"),
                FidelVowelOrder("ሉ", 2, "lu", "ሉል", "Pearl"),
                FidelVowelOrder("ሊ", 3, "li", "ሊቅ", "Scholar"),
                FidelVowelOrder("ላ", 4, "la", "ላም", "Cow"),
                FidelVowelOrder("ሌ", 5, "le", "ሌሊት", "Night"),
                FidelVowelOrder("ል", 6, "lə", "ልጅ", "Child"),
                FidelVowelOrder("ሎ", 7, "lo", "ሎሚ", "Lemon")
            )),
            FidelCharacter("ሐ", listOf(
                FidelVowelOrder("ሐ", 1, "ḥä", "ሐኪም", "Doctor"),
                FidelVowelOrder("ሑ", 2, "ḥu", "ሑር", "Go (Ge'ez)"),
                FidelVowelOrder("ሒ", 3, "ḥi", "ሒሳብ", "Account"),
                FidelVowelOrder("ሓ", 4, "ḥa", "ሓጎስ", "Happiness (Tigrinya)"),
                FidelVowelOrder("ሔ", 5, "ḥe", "ሔዋን", "Eve"),
                FidelVowelOrder("ሕ", 6, "ḥə", "ሕይወት", "Life"),
                FidelVowelOrder("ሖ", 7, "ḥo", "ሖረ", "He walked (Ge'ez)")
            )),
            FidelCharacter("መ", listOf(
                FidelVowelOrder("መ", 1, "mä", "መጽሐፍ", "Book"),
                FidelVowelOrder("ሙ", 2, "mu", "ሙዚቃ", "Music"),
                FidelVowelOrder("ሚ", 3, "mi", "ሚዛን", "Balance"),
                FidelVowelOrder("ማ", 4, "ma", "ማይ", "Water (Tigrinya)"),
                FidelVowelOrder("ሜ", 5, "me", "ሜዳ", "Field"),
                FidelVowelOrder("ም", 6, "mə", "ምግብ", "Food"),
                FidelVowelOrder("ሞ", 7, "mo", "ሞት", "Death")
            )),
            FidelCharacter("ሠ", listOf(
                FidelVowelOrder("ሠ", 1, "śä", "ሠራዊት", "Army"),
                FidelVowelOrder("ሡ", 2, "śu", "ሦስት", "Three"),
                FidelVowelOrder("ሢ", 3, "śi", "ሢመት", "Appointment"),
                FidelVowelOrder("ሣ", 4, "śa", "ሣር", "Grass"),
                FidelVowelOrder("ሤ", 5, "śe", "ሤራ", "Plot"),
                FidelVowelOrder("ሥ", 6, "śə", "ሥራ", "Work"),
                FidelVowelOrder("ሦ", 7, "śo", "ሦስት", "Three (Ge'ez)")
            )),
            FidelCharacter("ረ", listOf(
                FidelVowelOrder("ረ", 1, "rä", "ረጅም", "Tall"),
                FidelVowelOrder("ሩ", 2, "ru", "ሩጫ", "Running"),
                FidelVowelOrder("ሪ", 3, "ri", "ሪፖርት", "Report"),
                FidelVowelOrder("ራ", 4, "ra", "ራዕይ", "Vision"),
                FidelVowelOrder("ሬ", 5, "re", "ሬዲዮ", "Radio"),
                FidelVowelOrder("ር", 6, "rə", "ርግብ", "Dove"),
                FidelVowelOrder("ሮ", 7, "ro", "ሮጠ", "He ran")
            )),
            FidelCharacter("ሰ", listOf(
                FidelVowelOrder("ሰ", 1, "sä", "ሰላም", "Peace / Hello"),
                FidelVowelOrder("ሱ", 2, "su", "ሱቅ", "Shop"),
                FidelVowelOrder("ሲ", 3, "si", "ሲኒማ", "Cinema"),
                FidelVowelOrder("ሳ", 4, "sa", "ሳቅ", "Laughter"),
                FidelVowelOrder("ሴ", 5, "se", "ሴት", "Woman"),
                FidelVowelOrder("ስ", 6, "sə", "ስም", "Name"),
                FidelVowelOrder("ሶ", 7, "so", "ሶስተኛ", "Third")
            )),
            FidelCharacter("ቀ", listOf(
                FidelVowelOrder("ቀ", 1, "qä", "ቀን", "Day"),
                FidelVowelOrder("ቁ", 2, "qu", "ቁጥር", "Number"),
                FidelVowelOrder("ቂ", 3, "qi", "ቂም", "Grudge"),
                FidelVowelOrder("ቃ", 4, "qa", "ቃል", "Word"),
                FidelVowelOrder("ቄ", 5, "qe", "ቄስ", "Priest"),
                FidelVowelOrder("ቅ", 6, "qə", "ቅዱስ", "Holy"),
                FidelVowelOrder("ቆ", 7, "qo", "ቆመ", "He stood")
            ))
        )
    }

    // --- LESSON DATA FOR ALL 5 LANGUAGES ---

    suspend fun cacheAllLessonsAndDictionaryInRoom() = withContext(Dispatchers.IO) {
        val allLangs = listOf("amharic", "geez", "oromifa", "tigrinya", "somali")
        val entities = mutableListOf<CachedLessonEntity>()
        for (lang in allLangs) {
            val lessons = getLessonsForLanguage(lang)
            for (l in lessons) {
                entities.add(
                    CachedLessonEntity(
                        id = l.id,
                        languageId = l.languageId,
                        levelNumber = l.levelNumber,
                        categoryName = l.categoryName,
                        title = l.title,
                        description = l.description,
                        grammarExplanation = "",
                        xpReward = l.xpReward,
                        gemReward = l.gemReward
                    )
                )
            }
        }
        db.cachedLessonDao().insertAll(entities)

        // Cache dictionary entries in Room
        val dictList = getDictionaryEntries().map { d ->
            DictionaryEntryEntity(
                id = d.id,
                englishWord = d.englishWord,
                partOfSpeech = d.partOfSpeech,
                category = d.category,
                geezRoot = d.geezRoot,
                comparativeNotes = d.comparativeNotes,
                referenceSource = d.referenceSource,
                amharicText = d.translations["amharic"]?.nativeText ?: "",
                amharicPhonetic = d.translations["amharic"]?.phonetic ?: "",
                geezText = d.translations["geez"]?.nativeText ?: "",
                geezPhonetic = d.translations["geez"]?.phonetic ?: "",
                oromifaText = d.translations["oromifa"]?.nativeText ?: "",
                oromifaPhonetic = d.translations["oromifa"]?.phonetic ?: "",
                tigrinyaText = d.translations["tigrinya"]?.nativeText ?: "",
                tigrinyaPhonetic = d.translations["tigrinya"]?.phonetic ?: "",
                somaliText = d.translations["somali"]?.nativeText ?: "",
                somaliPhonetic = d.translations["somali"]?.phonetic ?: "",
                isBookmarked = false
            )
        }
        db.dictionaryDao().insertAll(dictList)
    }

    suspend fun getLessonsWithOfflineCache(languageId: String): List<Lesson> = withContext(Dispatchers.IO) {
        val cached = db.cachedLessonDao().getLessonsForLanguage(languageId)
        if (cached.isEmpty()) {
            cacheAllLessonsAndDictionaryInRoom()
        }
        getLessonsForLanguage(languageId)
    }

    fun getLessonsForLanguage(languageId: String): List<Lesson> {
        return when (languageId) {
            "amharic" -> getAmharicLessons()
            "geez" -> getGeezLessons()
            "oromifa" -> getOromifaLessons()
            "tigrinya" -> getTigrinyaLessons()
            "somali" -> getSomaliLessons()
            "english" -> getEnglishLessons()
            else -> getAmharicLessons()
        }
    }

    private fun getAmharicLessons(): List<Lesson> {
        return listOf(
            Lesson(
                id = "amharic_1_1",
                languageId = "amharic",
                levelNumber = 1,
                categoryName = "Fidel Basics",
                title = "1. Introduction to Fidel (ሀ, ለ, መ)",
                description = "Learn the foundational Ethiopic alphabet characters and sound orders.",
                iconName = "font_download",
                questions = listOf(
                    Question(
                        id = "q_am_1",
                        type = QuestionType.FIDEL_RECOGNITION,
                        prompt = "Which character represents the sound 'hä' (ሀ)?",
                        targetWordOrPhrase = "ሀ",
                        phoneticTransliteration = "hä",
                        options = listOf("ሀ", "ለ", "መ", "ረ"),
                        correctAnswerIndex = 0,
                        culturalTip = "ሀ (hä) is the 1st letter of the Ge'ez Fidel script, symbol of beginnings."
                    ),
                    Question(
                        id = "q_am_2",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you write 'Book' in Amharic?",
                        targetWordOrPhrase = "መጽሐፍ",
                        phoneticTransliteration = "mätṣ'ḥäf",
                        options = listOf("መጽሐፍ", "ሰላም", "ቤት", "ውሃ"),
                        correctAnswerIndex = 0
                    ),
                    Question(
                        id = "q_am_3",
                        type = QuestionType.WORD_MATCH,
                        prompt = "Match the word 'ሰላም' (selam) to its correct English meaning:",
                        targetWordOrPhrase = "ሰላም",
                        phoneticTransliteration = "sälam",
                        options = listOf("Peace / Hello", "Thank you", "Goodbye", "Water"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "amharic_1_2",
                languageId = "amharic",
                levelNumber = 2,
                categoryName = "Greetings",
                title = "2. Essential Greetings (ሰላምታ)",
                description = "Master how to greet people politely in Amharic.",
                iconName = "handshake",
                questions = listOf(
                    Question(
                        id = "q_am_4",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you say 'How are you?' to a male in Amharic?",
                        targetWordOrPhrase = "እንዴት ነህ?",
                        phoneticTransliteration = "indet neh?",
                        options = listOf("እንዴት ነህ?", "እንዴት ነሽ?", "እንዴት ኖት?", "ደህና ነኝ"),
                        correctAnswerIndex = 0,
                        culturalTip = "In Amharic, greetings adapt based on gender (ነህ for male, ነሽ for female, ኖት for elders)."
                    ),
                    Question(
                        id = "q_am_5",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'Thank you' in Amharic?",
                        targetWordOrPhrase = "አመሰግናለሁ",
                        phoneticTransliteration = "ameseginalehu",
                        options = listOf("አመሰግናለሁ", "እባክህ", "ይቅርታ", "መልካም ቀን"),
                        correctAnswerIndex = 0
                    ),
                    Question(
                        id = "q_am_6",
                        type = QuestionType.SENTENCE_BUILD,
                        prompt = "Assemble the sentence for: 'I am fine, thank you.'",
                        sentenceParts = listOf("ደህና", "ነኝ፣", "አመሰግናለሁ"),
                        correctSentenceOrder = listOf(0, 1, 2),
                        options = emptyList(),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "amharic_1_3",
                languageId = "amharic",
                levelNumber = 3,
                categoryName = "Numbers",
                title = "3. Amharic Numbers (ቁጥሮች)",
                description = "Learn to count from 1 to 5 in Amharic with traditional numerals.",
                iconName = "pin",
                questions = listOf(
                    Question(
                        id = "q_am_7",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'One' in Amharic?",
                        targetWordOrPhrase = "አንድ (፩)",
                        phoneticTransliteration = "and",
                        options = listOf("አንድ", "ሁለት", "ሦስት", "አራት"),
                        correctAnswerIndex = 0
                    ),
                    Question(
                        id = "q_am_8",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'Three' in Amharic?",
                        targetWordOrPhrase = "ሦስት (፫)",
                        phoneticTransliteration = "sost",
                        options = listOf("ሁለት", "ሦስት", "አምስት", "ስድስት"),
                        correctAnswerIndex = 1
                    )
                )
            ),
            Lesson(
                id = "amharic_1_4",
                languageId = "amharic",
                levelNumber = 4,
                categoryName = "Market & Food",
                title = "4. Market & Dining (ገበያ እና ምግብ)",
                description = "Order coffee, injera, and negotiate at the market.",
                iconName = "restaurant",
                questions = listOf(
                    Question(
                        id = "q_am_9",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'Coffee' in Amharic?",
                        targetWordOrPhrase = "ቡና",
                        phoneticTransliteration = "buna",
                        options = listOf("ቡና", "ሻይ", "ውሃ", "ወተት"),
                        correctAnswerIndex = 0,
                        culturalTip = "Coffee (ቡና) originates from Ethiopia and is served in ceremonial 3 rounds: Abol, Tona, and Baraka."
                    ),
                    Question(
                        id = "q_am_10",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does 'ስንት ነው?' (sint new?) mean?",
                        targetWordOrPhrase = "ስንት ነው?",
                        phoneticTransliteration = "sint new?",
                        options = listOf("How much is it?", "Where is the room?", "What is your name?", "Good morning"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "amharic_1_5",
                languageId = "amharic",
                levelNumber = 5,
                categoryName = "Family & Home",
                title = "5. Family Members (ቤተሰብ)",
                description = "Learn how to talk about your father, mother, brother, and sister in Amharic.",
                iconName = "family_restroom",
                questions = listOf(
                    Question(
                        id = "q_am_11",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'Mother' in Amharic?",
                        targetWordOrPhrase = "እናት",
                        phoneticTransliteration = "ənnat",
                        options = listOf("እናት", "አባት", "እህት", "ወንድም"),
                        correctAnswerIndex = 0
                    ),
                    Question(
                        id = "q_am_12",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'Father' in Amharic?",
                        targetWordOrPhrase = "አባት",
                        phoneticTransliteration = "abbat",
                        options = listOf("አባት", "እናት", "አጎት", "ልጅ"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "amharic_1_6",
                languageId = "amharic",
                levelNumber = 6,
                categoryName = "Travel & Taxi",
                title = "6. Travel & Getting Around (ጉዞ እና ታክሲ)",
                description = "Master common commuting phrases in Addis Ababa and beyond.",
                iconName = "directions_car",
                questions = listOf(
                    Question(
                        id = "q_am_13",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you tell a taxi driver 'Stop here, please'?",
                        targetWordOrPhrase = "ወራጅ አለ!",
                        phoneticTransliteration = "wäraj allä!",
                        options = listOf("ወራጅ አለ!", "ሂድ!", "አቁም!", "ሰላም"),
                        correctAnswerIndex = 0,
                        culturalTip = "'ወራጅ አለ!' (lit. 'there is someone descending!') is the universal Ethiopian minibus taxi phrase."
                    ),
                    Question(
                        id = "q_am_14",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does 'የት ነው?' (yät new?) mean?",
                        targetWordOrPhrase = "የት ነው?",
                        phoneticTransliteration = "yät new?",
                        options = listOf("Where is it?", "Who is it?", "How much?", "When?"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "amharic_1_7",
                languageId = "amharic",
                levelNumber = 7,
                categoryName = "Grammar: Verbs",
                title = "7. Verb Conjugation & Stems (የግሥ እርባታ)",
                description = "Learn how to conjugate past and present verbs with copulas ነው/ናት/ናቸው.",
                iconName = "psychology",
                questions = listOf(
                    Question(
                        id = "q_am_15",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you say 'I broke' (past tense) from root 'ሰበረ'?",
                        targetWordOrPhrase = "ሰበርኩ",
                        phoneticTransliteration = "säbbärku",
                        options = listOf("ሰበርኩ", "እሰብራለሁ", "ሰበረች", "ሰበሩ"),
                        correctAnswerIndex = 0,
                        culturalTip = "First person past in Amharic takes the suffix '-ኩ' (ሰበርኩ, ሄድኩ, በላሁ)."
                    ),
                    Question(
                        id = "q_am_16",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "Which copula means 'She is' in Amharic?",
                        targetWordOrPhrase = "ናት (ነች)",
                        phoneticTransliteration = "nat / näč",
                        options = listOf("ናት", "ነው", "ናቸው", "ነኝ"),
                        correctAnswerIndex = 0
                    ),
                    Question(
                        id = "q_am_17",
                        type = QuestionType.SENTENCE_BUILD,
                        prompt = "Assemble: 'She is a student.' in Amharic",
                        sentenceParts = listOf("እሷ", "ተማሪ", "ናት"),
                        correctSentenceOrder = listOf(0, 1, 2),
                        options = emptyList(),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "amharic_1_8",
                languageId = "amharic",
                levelNumber = 8,
                categoryName = "Grammar: Suffixes",
                title = "8. Definite Articles & Object Pronouns (መስተዋድድ)",
                description = "Master definite markers (-u, -wa) and direct object suffixes (-ኝ, -ህ).",
                iconName = "menu_book",
                questions = listOf(
                    Question(
                        id = "q_am_18",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you say 'The house' (definite masculine) from 'ቤት'?",
                        targetWordOrPhrase = "ቤቱ",
                        phoneticTransliteration = "betu",
                        options = listOf("ቤቱ", "ቤቶች", "ቤቴ", "ቤቷ"),
                        correctAnswerIndex = 0,
                        culturalTip = "The suffix '-u' acts as the definite article 'the' for masculine nouns in Amharic."
                    ),
                    Question(
                        id = "q_am_19",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does 'ረዳኝ' (rädañ) mean?",
                        targetWordOrPhrase = "ረዳኝ",
                        phoneticTransliteration = "rädañ",
                        options = listOf("He helped me", "I helped him", "He went", "I saw you"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "amharic_1_9",
                languageId = "amharic",
                levelNumber = 9,
                categoryName = "Wisdom & Proverbs",
                title = "9. Amharic Proverbs & Idioms (ተረትና ምሳሌ)",
                description = "Master traditional proverbs and idiomatic expressions reflecting Ethiopian collective culture.",
                iconName = "psychology",
                questions = listOf(
                    Question(
                        id = "q_am_prov_1",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "Complete the famous proverb on collective unity: 'ድር ቢያብር _____ ያስራል።'",
                        targetWordOrPhrase = "አንበሳ",
                        phoneticTransliteration = "anbässa",
                        options = listOf("አንበሳ (Lion)", "ዝሆን (Elephant)", "ፈረስ (Horse)", "ነብር (Leopard)"),
                        correctAnswerIndex = 0,
                        culturalTip = "Literally 'When spiderwebs unite, they tie up a lion'—teaching that solidarity conquers the mightiest obstacles."
                    ),
                    Question(
                        id = "q_am_prov_2",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does the idiom 'ልብ አለው' (ləbb alläw) mean in daily conversation?",
                        targetWordOrPhrase = "ልብ አለው",
                        phoneticTransliteration = "ləbb alläw",
                        options = listOf("He is brave and thoughtful", "He is physically ill", "He runs very fast", "He speaks loudly"),
                        correctAnswerIndex = 0,
                        culturalTip = "In Ethiopian idiom, having a heart signifies courage, maturity, and thoughtful discernment."
                    )
                )
            ),
            Lesson(
                id = "amharic_1_10",
                languageId = "amharic",
                levelNumber = 10,
                categoryName = "Wax & Gold (ሰምና ወርቅ)",
                title = "10. The Poetic Art of Wax & Gold",
                description = "Explore the double-entendre layers: the surface Wax (ሰም) melting to reveal the hidden Gold (ወርቅ).",
                iconName = "auto_awesome",
                questions = listOf(
                    Question(
                        id = "q_am_wax_1",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "In the Wax & Gold poem 'ሞኝ ነው አሉ ገበሬው ዘሩን መሬት ጣለው', what is the hidden Gold (ወርቅ)?",
                        targetWordOrPhrase = "የመሥዋዕትነትና የትንሣኤ ምሥጢር",
                        phoneticTransliteration = "The mystery of sacrifice and rebirth",
                        options = listOf(
                            "The sacred mystery of sacrifice and rebirth producing fruit",
                            "The farmer forgot where his storage sack was",
                            "The soil was too dry for planting",
                            "The birds ate all the grains"
                        ),
                        correctAnswerIndex = 0,
                        culturalTip = "The surface Wax mocks the farmer for casting grain in the dirt; the Gold honors the mystery of sacrifice yielding life."
                    ),
                    Question(
                        id = "q_am_wax_2",
                        type = QuestionType.WORD_MATCH,
                        prompt = "Match 'ሰም' (Sem) and 'ወርቅ' (Werq) to their literary meanings:",
                        targetWordOrPhrase = "ሰምና ወርቅ",
                        phoneticTransliteration = "Sem nna Werq",
                        options = listOf("Surface meaning & Hidden esoteric meaning", "Silver & Copper", "Morning & Night", "Question & Answer"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "amharic_1_11",
                languageId = "amharic",
                levelNumber = 11,
                categoryName = "Grammar: Converb",
                title = "11. The Gerundive Converb Chaining (ሰብሮ / ነግሮ)",
                description = "Learn how to chain sequential actions seamlessly using the Amharic gerundive without repeating 'and'.",
                iconName = "link",
                questions = listOf(
                    Question(
                        id = "q_am_ger_1",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you say 'Having eaten breakfast, he went to work' in Amharic?",
                        targetWordOrPhrase = "ቁርስ በልቶ ወደ ሥራ ሄደ።",
                        phoneticTransliteration = "Qurs bälto wädä śəra hedä.",
                        options = listOf(
                            "ቁርስ በልቶ ወደ ሥራ ሄደ።",
                            "ቁርስ በላ እና ወደ ሥራ ሄደ።",
                            "ቁርስ እየበላ ወደ ሥራ ሄደ።",
                            "ቁርስ ሊበላ ወደ ሥራ ሄደ።"
                        ),
                        correctAnswerIndex = 0,
                        culturalTip = "The 3ms gerundive 'በልቶ' (bälto) seamlessly binds the prior action to the main verb 'ሄደ'."
                    ),
                    Question(
                        id = "q_am_ger_2",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does 'መጽሐፉን አንብቤ ጨረስኩት' mean?",
                        targetWordOrPhrase = "አንብቤ ጨረስኩት",
                        phoneticTransliteration = "anbbəbe ch'ärräskut",
                        options = listOf("Having read the book, I finished it", "I am starting the book", "I lost the book", "I gave the book away"),
                        correctAnswerIndex = 0
                    )
                )
            )
        )
    }

    private fun getGeezLessons(): List<Lesson> {
        return listOf(
            Lesson(
                id = "geez_1_1",
                languageId = "geez",
                levelNumber = 1,
                categoryName = "Classical Script",
                title = "1. Classical Ge'ez Foundations & Roots",
                description = "Explore foundational Semitic roots (ሥርወ ቃላት) and classical Ethiopic vocabulary from Leslau's Lexicon.",
                iconName = "auto_stories",
                questions = listOf(
                    Question(
                        id = "q_gz_1",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is the Ge'ez word for 'God' / 'Supreme Lord'?",
                        targetWordOrPhrase = "እግዚአብሔር",
                        phoneticTransliteration = "‘əgzī’abḥēr",
                        options = listOf("እግዚአብሔር", "ሰላም", "ንጉሥ", "ብርሃን"),
                        correctAnswerIndex = 0,
                        culturalTip = "From roots እግዚእ ('Lord') + ብሔር ('Land/Nation'). Cognate across all Ethio-Semitic traditions (Leslau p. 16)."
                    ),
                    Question(
                        id = "q_gz_2",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'King' in classical Ge'ez?",
                        targetWordOrPhrase = "ንጉሥ",
                        phoneticTransliteration = "nəguś",
                        options = listOf("ንጉሥ", "ሐኪም", "ቤት", "ወልድ"),
                        correctAnswerIndex = 0,
                        culturalTip = "Root √ ነ-ገ-ሠ (n-g-ś 'to reign'). Cognate with Tigrinya ንጉስ and Amharic ንጉሥ."
                    ),
                    Question(
                        id = "q_gz_3",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does 'ብርሃን' (bərhān) mean in Ge'ez?",
                        targetWordOrPhrase = "ብርሃን",
                        phoneticTransliteration = "bərhān",
                        options = listOf("Light", "Peace", "Water", "Sky"),
                        correctAnswerIndex = 0,
                        culturalTip = "Root √ በ-ረ-ሀ (b-r-h 'to shine/be bright'). Preserved in Amharic and Tigrinya (Leslau p. 104)."
                    ),
                    Question(
                        id = "q_gz_vice_1",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you translate 'Father' (አባት / Abbaa) into Ge'ez?",
                        promptTranslations = mapOf(
                            "amharic" to "የአማርኛውን ቃል 'አባት' (Father) ወደ ግዕዝ ይተርጉሙ፦",
                            "english" to "Translate 'Father' (አባት) into classical Ge'ez:",
                            "tigrinya" to "ን 'ኣቦ' (Father) ናብ ግእዚ እንታይ ይበሃል?",
                            "oromifa" to "Jecha 'Abbaa' gara afaan Ge'eztti hiikaa:"
                        ),
                        targetWordOrPhrase = "አባት",
                        targetTranslations = mapOf(
                            "geez" to "አብ",
                            "amharic" to "አባት",
                            "english" to "Father",
                            "tigrinya" to "ኣቦ",
                            "oromifa" to "Abbaa"
                        ),
                        phoneticTransliteration = "abbat",
                        options = listOf("አብ", "እም", "ወልድ", "ወለት"),
                        optionsTranslations = mapOf(
                            "amharic" to listOf("አባት (አብ)", "እናት (እም)", "ወንድ ልጅ (ወልድ)", "ሴት ልጅ (ወለት)"),
                            "english" to listOf("Father (አብ)", "Mother (እም)", "Son (ወልድ)", "Daughter (ወለት)"),
                            "tigrinya" to listOf("ኣቦ (አብ)", "ኣደ (እም)", "ወዲ (ወልድ)", "ጓል (ወለት)")
                        ),
                        correctAnswerIndex = 0,
                        culturalTip = "Ge'ez 'አብ' (ʾAb) is the classical Semitic root for Father, directly cognate with Amharic አባት and Tigrinya ኣቦ.",
                        isViceVersa = true
                    )
                )
            ),
            Lesson(
                id = "geez_1_2",
                languageId = "geez",
                levelNumber = 2,
                categoryName = "Ancient Greetings",
                title = "2. Classical Blessings & Salutations",
                description = "Learn liturgical and manuscript greetings documented in Mazgaba Qalat and Lambdin's study.",
                iconName = "volunteer_activism",
                questions = listOf(
                    Question(
                        id = "q_gz_4",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you say 'Peace be upon you (to a male)' in classical Ge'ez?",
                        targetWordOrPhrase = "ሰላም ለከ",
                        phoneticTransliteration = "sälam läkä",
                        options = listOf("ሰላም ለከ", "እፎ ኀደርከ", "አሜን", "ቡሩክ አንተ"),
                        correctAnswerIndex = 0,
                        culturalTip = "For female addressee: 'ሰላም ለኪ' (sälam läki); for plural: 'ሰላም ለክሙ' (sälam läkəmu)."
                    ),
                    Question(
                        id = "q_gz_5",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you say 'How did you spend the night / Good morning' in Ge'ez?",
                        targetWordOrPhrase = "እፎ ኀደርከ?",
                        phoneticTransliteration = "‘əfo ḫadärkä?",
                        options = listOf("እፎ ኀደርከ?", "ሰላም ለከ", "በስመ አብ", "አእኩቶት"),
                        correctAnswerIndex = 0,
                        culturalTip = "Root √ ኀ-ደ-ረ (ḫ-d-r 'to dwell/stay overnight'). Source of Amharic 'እንደምን አደርክ'."
                    )
                )
            ),
            Lesson(
                id = "geez_1_3",
                languageId = "geez",
                levelNumber = 3,
                categoryName = "Verbal Morphology",
                title = "3. Classical Verbs & Conjugation (ቀተለ)",
                description = "Master the core triliteral perfect verb paradigm (ግሥ - Type A basic stem).",
                iconName = "psychology",
                questions = listOf(
                    Question(
                        id = "q_gz_6",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What does the model Ge'ez verb 'ቀተለ' (qätälä) mean?",
                        targetWordOrPhrase = "ቀተለ",
                        phoneticTransliteration = "qätälä",
                        options = listOf("He killed / conquered", "He went", "He spoke", "He sat"),
                        correctAnswerIndex = 0,
                        culturalTip = "'ቀተለ' is the standard paradigm verb in classical Semitic grammars (Lambdin p. 19; Leslau p. 450)."
                    ),
                    Question(
                        id = "q_gz_7",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you say 'I killed / conquered' in Ge'ez (1st person singular)?",
                        targetWordOrPhrase = "ቀተልኩ",
                        phoneticTransliteration = "qätälku",
                        options = listOf("ቀተልኩ", "ቀተልከ", "ቀተለት", "ቀተሉ"),
                        correctAnswerIndex = 0,
                        culturalTip = "Suffix -ኩ (-ku) marks 1st person singular ('I') in Ge'ez and Tigrinya."
                    ),
                    Question(
                        id = "q_gz_8",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does the frequent Ge'ez verb 'ሖረ' (ḥorä) mean?",
                        targetWordOrPhrase = "ሖረ",
                        phoneticTransliteration = "ḥorä",
                        options = listOf("He went / journeyed", "He ate", "He wrote", "He prayed"),
                        correctAnswerIndex = 0,
                        culturalTip = "Root √ ሖ-ረ. Preserved in Tigrinya 'ከደ / ሖረ' and classical liturgical literature."
                    )
                )
            ),
            Lesson(
                id = "geez_1_4",
                languageId = "geez",
                levelNumber = 4,
                categoryName = "Ethiopic Numerals",
                title = "4. Ge'ez Traditional Numerals (፩ እስከ ፻)",
                description = "Learn to read traditional Ethiopic numerals derived from the Byzantine Greek alphabetic system.",
                iconName = "pin",
                questions = listOf(
                    Question(
                        id = "q_gz_9",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "Which numeral represents 'Ten' (10) in Ge'ez?",
                        targetWordOrPhrase = "፲",
                        phoneticTransliteration = "‘ašśartu",
                        options = listOf("፲", "፩", "፭", "፳"),
                        correctAnswerIndex = 0,
                        culturalTip = "Ge'ez numerals are written with upper and lower decorative bars (e.g. ፩=1, ፪=2, ፫=3, ፬=4, ፭=5, ፮=6, ፯=7, ፰=8, ፱=9, ፲=10)."
                    ),
                    Question(
                        id = "q_gz_10",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What does the numeral '፻' represent?",
                        targetWordOrPhrase = "፻",
                        phoneticTransliteration = "mə’ət",
                        options = listOf("100 (One Hundred)", "10 (Ten)", "50 (Fifty)", "10,000 (Myriad / ፼)"),
                        correctAnswerIndex = 0,
                        culturalTip = "፻ = 100 (ምዕት); ፼ = 10,000 (እልፍ / myriad) as documented in GeezOrg data."
                    )
                )
            ),
            Lesson(
                id = "geez_1_5",
                languageId = "geez",
                levelNumber = 5,
                categoryName = "Manuscript Lexicon",
                title = "5. Classical Manuscript Vocabulary",
                description = "Master ancient theological, philosophical, and chronicle terminology.",
                iconName = "menu_book",
                questions = listOf(
                    Question(
                        id = "q_gz_11",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is the Ge'ez word for 'Truth / Righteousness'?",
                        targetWordOrPhrase = "ጽድቅ",
                        phoneticTransliteration = "ṣədəq",
                        options = listOf("ጽድቅ", "ሰላም", "ኃጢአት", "ፍቅር"),
                        correctAnswerIndex = 0,
                        culturalTip = "Root √ ጸ-ደ-ቀ (to be righteous). Cognate with Arabic sidq and Hebrew tzedeq (Leslau p. 550)."
                    ),
                    Question(
                        id = "q_gz_12",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does 'ወልድ' (wäld) mean in Ge'ez?",
                        targetWordOrPhrase = "ወልድ",
                        phoneticTransliteration = "wäld",
                        options = listOf("Son / Child", "King", "Father", "Priest"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "geez_1_6",
                languageId = "geez",
                levelNumber = 6,
                categoryName = "Comparative Etymology",
                title = "6. Comparative Semitic Roots (Leslau)",
                description = "Examine how Ge'ez roots evolved into Amharic, Tigrinya, Arabic, and Hebrew.",
                iconName = "hub",
                questions = listOf(
                    Question(
                        id = "q_gz_13",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "Which Amharic word evolved from the Ge'ez root 'በልዐ' (he ate)?",
                        targetWordOrPhrase = "በልዐ -> በላ",
                        phoneticTransliteration = "bäl'a -> bälla",
                        options = listOf("በላ", "ጠጣ", "ሄደ", "ተኛ"),
                        correctAnswerIndex = 0,
                        culturalTip = "Notice how the guttural pharyngeal 'ዐ' ('ayn) softened in Amharic into vowel length (በላ)."
                    ),
                    Question(
                        id = "q_gz_14",
                        type = QuestionType.WORD_MATCH,
                        prompt = "Match the Ge'ez root 'ማይ' to its Hebrew and Arabic cognates:",
                        targetWordOrPhrase = "ማይ",
                        phoneticTransliteration = "may",
                        options = listOf("Hebrew mayim / Arabic mā'", "Hebrew bayit", "Arabic qalam", "Hebrew shalom"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "geez_1_7",
                languageId = "geez",
                levelNumber = 7,
                categoryName = "Verb Paradigms",
                title = "7. Ge'ez Verb Conjugations & Stems (ቀተለ)",
                description = "Master the three primary verb types (A, B, C) and aspectual moods: Perfect, Imperfect, and Jussive.",
                iconName = "psychology",
                questions = listOf(
                    Question(
                        id = "q_gz_v1",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is the 3ms Imperfect (Present/Future) of the Type A verb 'ቀተለ' (qätälä)?",
                        targetWordOrPhrase = "ይቀትል",
                        phoneticTransliteration = "yəqättəl",
                        options = listOf("ይቀትል (yəqättəl)", "ይቅትል (yəqtəl)", "ቀተለ (qätälä)", "ቀቲሎ (qätilo)"),
                        correctAnswerIndex = 0,
                        culturalTip = "In Type A imperfect, the second radical is geminated with ä: 'ይቀትል' (yəqättəl = he kills)."
                    ),
                    Question(
                        id = "q_gz_v2",
                        type = QuestionType.WORD_MATCH,
                        prompt = "Match the Ge'ez verbal moods to their functions:",
                        targetWordOrPhrase = "ኀለፈ vs ዕዝዝ",
                        phoneticTransliteration = "Past vs Jussive",
                        options = listOf("Perfect (Completed past) vs Jussive (Wish/Command)", "Noun vs Adjective", "Future vs Present", "Singular vs Plural"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "geez_1_8",
                languageId = "geez",
                levelNumber = 8,
                categoryName = "Construct State",
                title = "8. Construct State & Pronominal Suffixes (ንጉሠ)",
                description = "Master the ancient -ä construct vowel and possessive noun suffixes (-የ, -ከ, -ኪ, -ሁ, -ሃ, -ነ).",
                iconName = "hub",
                questions = listOf(
                    Question(
                        id = "q_gz_cs1",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "Why does 'ንጉሥ' become 'ንጉሠ' in 'ንጉሠ ሰላም' (King of Peace)?",
                        targetWordOrPhrase = "የሁኔታ ቅጽል ድምፅ (-ä)",
                        phoneticTransliteration = "Status Constructus -ä ending",
                        options = listOf(
                            "The -ä suffix marks the Construct State (possessor connection)",
                            "It makes the noun plural",
                            "It turns the noun into a verb",
                            "It indicates past tense"
                        ),
                        correctAnswerIndex = 0,
                        culturalTip = "In classical Ge'ez, the first noun of a possessive relationship obligatorily takes the -ä construct ending: ንጉሠ ሰላም, ቤተ ክርስቲያን."
                    ),
                    Question(
                        id = "q_gz_cs2",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does 'ቤተከ' (betäkä) mean in Ge'ez?",
                        targetWordOrPhrase = "ቤተከ",
                        phoneticTransliteration = "betäkä",
                        options = listOf("Your (masculine) house", "My house", "Her house", "Their house"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "geez_1_9",
                languageId = "geez",
                levelNumber = 9,
                categoryName = "Classical Maxims",
                title = "9. Classical Ge'ez Maxims & Wisdom (ምሳሌያት)",
                description = "Explore foundational philosophical and ethical maxims preserved across centuries of Ethiopic literature.",
                iconName = "auto_stories",
                questions = listOf(
                    Question(
                        id = "q_gz_mx1",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "Complete the classical maxim: 'ጥበብ ትሐንጽ _____ ወታቀውም አዕማዲሃ።' (Proverbs 9:1)",
                        targetWordOrPhrase = "ቤታ",
                        phoneticTransliteration = "beta",
                        options = listOf("ቤታ (her house)", "ሀገራ (her country)", "መንግሥታ (her kingdom)", "ከተማሃ (her city)"),
                        correctAnswerIndex = 0,
                        culturalTip = "Proverbs 9:1—'Wisdom builds her house and sets up her pillars.' Inscribed across historical Ethiopian traditional scriptoriums."
                    ),
                    Question(
                        id = "q_gz_mx2",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does 'ዘዘርአ ይዓጽድ' (Zä-zär'a yə'ats'əd) mean?",
                        targetWordOrPhrase = "ዘዘርአ ይዓጽድ",
                        phoneticTransliteration = "Zä-zär'a yə'ats'əd",
                        options = listOf("He who sows shall reap", "He who runs shall win", "Water flows to the river", "The sun sets at dusk"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "geez_1_10",
                languageId = "geez",
                levelNumber = 10,
                categoryName = "Classical Qene",
                title = "10. Classical Qene & Liturgical Wax and Gold (ቅኔ)",
                description = "Delve into the roots of Ethiopian poetic philosophy: Guba'e Qana meter and theological double-entendre.",
                iconName = "auto_awesome",
                questions = listOf(
                    Question(
                        id = "q_gz_qn1",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is the foundational two-line poetic meter in traditional Ge'ez Qene schools?",
                        targetWordOrPhrase = "ጉባኤ ቃና (Guba'e Qana)",
                        phoneticTransliteration = "Guba'e Qana",
                        options = listOf("ጉባኤ ቃና (Guba'e Qana)", "ሥላሴ (Śəllase)", "ዋዜማ (Wazema)", "ዘአምላኪየ (Zä'amlakiye)"),
                        correctAnswerIndex = 0,
                        culturalTip = "ጉባኤ ቃና (Guba'e Qana) is the introductory 2-line rhyming meter mastered by traditional Qene scholars."
                    ),
                    Question(
                        id = "q_gz_qn2",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What are the two layers of classical Sem-nna-Werq poetry?",
                        targetWordOrPhrase = "ሰም ወወርቅ",
                        phoneticTransliteration = "Sem wä-Wärq",
                        options = listOf("Surface literal wax vs Hidden mystical gold", "Sun and Moon", "Body and Soul", "Alpha and Omega"),
                        correctAnswerIndex = 0
                    )
                )
            )
        )
    }

    private fun getOromifaLessons(): List<Lesson> {
        return listOf(
            Lesson(
                id = "oromifa_1_1",
                languageId = "oromifa",
                levelNumber = 1,
                categoryName = "Afaan Oromoo Basics",
                title = "1. Introduction to Qubee & Greetings",
                description = "Learn basic Afaan Oromoo vocabulary and Qubee pronunciation.",
                iconName = "nature_people",
                questions = listOf(
                    Question(
                        id = "q_or_1",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you say 'Hello / Peace' in Afaan Oromoo?",
                        targetWordOrPhrase = "Nagaa",
                        phoneticTransliteration = "Na-gaa",
                        options = listOf("Nagaa", "Galatoomaa", "Akkam", "Baga dhuftan"),
                        correctAnswerIndex = 0,
                        culturalTip = "'Nagaa' (Peace) is the central philosophical greeting in Oromo Gadaa culture."
                    ),
                    Question(
                        id = "q_or_2",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you ask 'How are you?' in Afaan Oromoo?",
                        targetWordOrPhrase = "Akkam?",
                        phoneticTransliteration = "Ak-kam?",
                        options = listOf("Akkam?", "Nagaatti", "Maa'ee", "Jirtuu?"),
                        correctAnswerIndex = 0
                    ),
                    Question(
                        id = "q_or_3",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'Thank you' in Afaan Oromoo?",
                        targetWordOrPhrase = "Galatoomaa",
                        phoneticTransliteration = "Ga-la-too-maa",
                        options = listOf("Galatoomaa", "Nagaa", "Maaloo", "Hayyee"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "oromifa_1_2",
                languageId = "oromifa",
                levelNumber = 2,
                categoryName = "Family & People",
                title = "2. Family & Relationships (Maatii)",
                description = "Learn words for father, mother, brother, and sister in Afaan Oromoo.",
                iconName = "family_restroom",
                questions = listOf(
                    Question(
                        id = "q_or_4",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'Mother' in Afaan Oromoo?",
                        targetWordOrPhrase = "Haadha",
                        phoneticTransliteration = "Haa-dha",
                        options = listOf("Haadha", "Aabbaa", "Obboleessa", "Obboleettii"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "oromifa_1_3",
                languageId = "oromifa",
                levelNumber = 3,
                categoryName = "Numbers",
                title = "3. Numbers & Counting (Lakkoofsa)",
                description = "Learn how to count from 1 to 5 in Afaan Oromoo.",
                iconName = "pin",
                questions = listOf(
                    Question(
                        id = "q_or_5",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'One' in Afaan Oromoo?",
                        targetWordOrPhrase = "Tokko",
                        phoneticTransliteration = "Tok-ko",
                        options = listOf("Tokko", "Lama", "Sadii", "Afur"),
                        correctAnswerIndex = 0
                    ),
                    Question(
                        id = "q_or_6",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'Two' in Afaan Oromoo?",
                        targetWordOrPhrase = "Lama",
                        phoneticTransliteration = "La-ma",
                        options = listOf("Tokko", "Lama", "Shan", "Jaha"),
                        correctAnswerIndex = 1
                    )
                )
            ),
            Lesson(
                id = "oromifa_1_4",
                languageId = "oromifa",
                levelNumber = 4,
                categoryName = "Nature & Land",
                title = "4. Nature & Livestock (Uumama)",
                description = "Learn foundational terms for earth, water, sun, and cattle in Oromo culture.",
                iconName = "nature",
                questions = listOf(
                    Question(
                        id = "q_or_7",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'Water' in Afaan Oromoo?",
                        targetWordOrPhrase = "Bishaan",
                        phoneticTransliteration = "Bi-shaan",
                        options = listOf("Bishaan", "Lafa", "Aduu", "Mukti"),
                        correctAnswerIndex = 0
                    ),
                    Question(
                        id = "q_or_8",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does 'Aduu' mean in Afaan Oromoo?",
                        targetWordOrPhrase = "Aduu",
                        phoneticTransliteration = "A-duu",
                        options = listOf("Sun", "Moon", "Rain", "River"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "oromifa_1_5",
                languageId = "oromifa",
                levelNumber = 5,
                categoryName = "Food & Dining",
                title = "5. Traditional Food (Nyaata)",
                description = "Order traditional Oromo and Ethiopian cuisine with confidence.",
                iconName = "restaurant",
                questions = listOf(
                    Question(
                        id = "q_or_9",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'Coffee' in Afaan Oromoo?",
                        targetWordOrPhrase = "Buna",
                        phoneticTransliteration = "Bu-na",
                        options = listOf("Buna", "Shaayee", "Aannan", "Bishaan"),
                        correctAnswerIndex = 0,
                        culturalTip = "Coffee in Oromo culture is prepared with 'Buna Qalaa' (ceremonial butter coffee)."
                    ),
                    Question(
                        id = "q_or_10",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does 'Aannan' mean in Afaan Oromoo?",
                        targetWordOrPhrase = "Aannan",
                        phoneticTransliteration = "Aan-nan",
                        options = listOf("Milk", "Bread", "Honey", "Meat"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "oromifa_1_6",
                languageId = "oromifa",
                levelNumber = 6,
                categoryName = "Daily Expressions",
                title = "6. Courtesy & Politeness (Kabaja)",
                description = "Master common social expressions: please, yes, no, and pardon.",
                iconName = "sentiment_satisfied",
                questions = listOf(
                    Question(
                        id = "q_or_11",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you say 'Please' in Afaan Oromoo?",
                        targetWordOrPhrase = "Maaloo",
                        phoneticTransliteration = "Maa-loo",
                        options = listOf("Maaloo", "Hayyee", "Lakki", "Tole"),
                        correctAnswerIndex = 0
                    ),
                    Question(
                        id = "q_or_12",
                        type = QuestionType.WORD_MATCH,
                        prompt = "How do you say 'Yes' and 'No' in Afaan Oromoo?",
                        targetWordOrPhrase = "Eeyyee / Lakki",
                        phoneticTransliteration = "Eey-yee / Lak-ki",
                        options = listOf("Yes / No", "Please / Thanks", "Hello / Goodbye", "Here / There"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "oromifa_1_7",
                languageId = "oromifa",
                levelNumber = 7,
                categoryName = "Oromo Grammar",
                title = "7. Noun Cases & Nominative -ni (Mata duree)",
                description = "Learn how Afaan Oromoo marks grammatical subjects with the -ni suffix.",
                iconName = "psychology",
                questions = listOf(
                    Question(
                        id = "q_or_13",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How does 'Namicha' (the man) change when he is the subject who came?",
                        targetWordOrPhrase = "Namichi dhufe",
                        phoneticTransliteration = "Na-mi-chi dhu-fe",
                        options = listOf("Namichi dhufe", "Namicha dhufe", "Nama dhufe", "Namoota dhufe"),
                        correctAnswerIndex = 0,
                        culturalTip = "In Afaan Oromoo grammar, the nominative case changes ending '-a' into '-i' or adds '-ni'."
                    ),
                    Question(
                        id = "q_or_14",
                        type = QuestionType.SENTENCE_BUILD,
                        prompt = "Assemble: 'The book is on the table.'",
                        sentenceParts = listOf("Kitaabni", "minjaala", "irra", "jira"),
                        correctSentenceOrder = listOf(0, 1, 2, 3),
                        options = emptyList(),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "oromifa_1_8",
                languageId = "oromifa",
                levelNumber = 8,
                categoryName = "Verb Conjugations",
                title = "8. Verb Conjugation: Deemuu (To Go)",
                description = "Conjugate foundational verbs across singular and plural persons in Qubee.",
                iconName = "directions_walk",
                questions = listOf(
                    Question(
                        id = "q_or_15",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you say 'I am going' (present) with pronoun focus 'nan'?",
                        targetWordOrPhrase = "Nan deema",
                        phoneticTransliteration = "Nan dee-ma",
                        options = listOf("Nan deema", "Ati deemta", "Nuyi deemne", "Inni deeme"),
                        correctAnswerIndex = 0
                    ),
                    Question(
                        id = "q_or_16",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does 'Deemne' mean in Afaan Oromoo?",
                        targetWordOrPhrase = "Deemne",
                        phoneticTransliteration = "Deem-ne",
                        options = listOf("We went", "I went", "She went", "They went"),
                        correctAnswerIndex = 0
                    )
                )
            )
        )
    }

    private fun getTigrinyaLessons(): List<Lesson> {
        return listOf(
            Lesson(
                id = "tigrinya_1_1",
                languageId = "tigrinya",
                levelNumber = 1,
                categoryName = "Tigrinya Basics",
                title = "1. Tigrinya Greetings (ሰላምታ)",
                description = "Master essential polite greetings and phrases in Tigrinya.",
                iconName = "waving_hand",
                questions = listOf(
                    Question(
                        id = "q_ti_1",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you say 'How are you?' to a male in Tigrinya?",
                        targetWordOrPhrase = "ከመይ አለኻ?",
                        phoneticTransliteration = "Kämäy aläxa?",
                        options = listOf("ከመይ አለኻ?", "ከመይ አለኺ?", "ሰላም", "የቐንየለይ"),
                        correctAnswerIndex = 0,
                        culturalTip = "In Tigrinya, 'ከመይ አለኻ' uses the distinct ejectives and spirantized sound x (ኻ)."
                    ),
                    Question(
                        id = "q_ti_2",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'Thank you' in Tigrinya?",
                        targetWordOrPhrase = "የቐንየለይ",
                        phoneticTransliteration = "Yäqänyäläy",
                        options = listOf("የቐንየለይ", "በጃኻ", "መዓልቲ", "ማይ"),
                        correctAnswerIndex = 0
                    ),
                    Question(
                        id = "q_ti_3",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does 'ማይ' (May) mean in Tigrinya?",
                        targetWordOrPhrase = "ማይ",
                        phoneticTransliteration = "May",
                        options = listOf("Water", "Food", "House", "Sun"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "tigrinya_1_2",
                languageId = "tigrinya",
                levelNumber = 2,
                categoryName = "Numbers",
                title = "2. Tigrinya Numbers (ቁጽርታት)",
                description = "Learn to count from 1 to 5 in Tigrinya.",
                iconName = "pin",
                questions = listOf(
                    Question(
                        id = "q_ti_4",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'One' in Tigrinya?",
                        targetWordOrPhrase = "ሓደ (፩)",
                        phoneticTransliteration = "Ḥadä",
                        options = listOf("ሓደ", "ክልተ", "ሰለስተ", "ኣርባዕተ"),
                        correctAnswerIndex = 0
                    ),
                    Question(
                        id = "q_ti_5",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'Two' in Tigrinya?",
                        targetWordOrPhrase = "ክልተ (፪)",
                        phoneticTransliteration = "Kəltä",
                        options = listOf("ሓደ", "ክልተ", "ሓሙሽተ", "ሽዱሽተ"),
                        correctAnswerIndex = 1
                    )
                )
            ),
            Lesson(
                id = "tigrinya_1_3",
                languageId = "tigrinya",
                levelNumber = 3,
                categoryName = "Cuisine & Dining",
                title = "3. Food & Hospitality (ምግቢ)",
                description = "Learn essential words for traditional Eritrean & Tigray dining.",
                iconName = "restaurant",
                questions = listOf(
                    Question(
                        id = "q_ti_6",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is traditional sourdough flatbread called in Tigrinya?",
                        targetWordOrPhrase = "ጣይታ",
                        phoneticTransliteration = "T'ayta",
                        options = listOf("ጣይታ", "እንጀራ", "ዳቦ", "ቅጫ"),
                        correctAnswerIndex = 0,
                        culturalTip = "'ጣይታ' (t'ayta) is the Tigrinya name for fermented injera flatbread."
                    ),
                    Question(
                        id = "q_ti_7",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does 'ሻሂ' mean in Tigrinya?",
                        targetWordOrPhrase = "ሻሂ",
                        phoneticTransliteration = "Shahi",
                        options = listOf("Tea", "Coffee", "Water", "Juice"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "tigrinya_1_4",
                languageId = "tigrinya",
                levelNumber = 4,
                categoryName = "Family & Home",
                title = "4. Family & Kinship (ስድራቤት)",
                description = "Learn terms for father, mother, brother, and sister in Tigrinya.",
                iconName = "family_restroom",
                questions = listOf(
                    Question(
                        id = "q_ti_8",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'Father' in Tigrinya?",
                        targetWordOrPhrase = "ኣቦ",
                        phoneticTransliteration = "‘Abbo",
                        options = listOf("ኣቦ", "ኣደ", "ሓው", "ሓፍቲ"),
                        correctAnswerIndex = 0
                    ),
                    Question(
                        id = "q_ti_9",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'Mother' in Tigrinya?",
                        targetWordOrPhrase = "ኣደ",
                        phoneticTransliteration = "‘Addä",
                        options = listOf("ኣደ", "ኣቦ", "ሓፍቲ", "ጓል"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "tigrinya_1_5",
                languageId = "tigrinya",
                levelNumber = 5,
                categoryName = "Common Verbs",
                title = "5. Everyday Actions & Verbs",
                description = "Master core Tigrinya verbs for going, eating, drinking, and writing.",
                iconName = "directions_walk",
                questions = listOf(
                    Question(
                        id = "q_ti_10",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What does the verb 'ከደ' (Kädä) mean in Tigrinya?",
                        targetWordOrPhrase = "ከደ",
                        phoneticTransliteration = "Kädä",
                        options = listOf("He went", "He ate", "He wrote", "He slept"),
                        correctAnswerIndex = 0
                    ),
                    Question(
                        id = "q_ti_11",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does 'ጸሓፈ' (Ṣäḥafä) mean?",
                        targetWordOrPhrase = "ጸሓፈ",
                        phoneticTransliteration = "Ṣäḥafä",
                        options = listOf("He wrote", "He read", "He spoke", "He ran"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "tigrinya_1_6",
                languageId = "tigrinya",
                levelNumber = 6,
                categoryName = "Market & Asking",
                title = "6. Market & Price Negotiation",
                description = "Ask prices and navigate local shops in Tigrinya.",
                iconName = "storefront",
                questions = listOf(
                    Question(
                        id = "q_ti_12",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you ask 'How much is it?' in Tigrinya?",
                        targetWordOrPhrase = "ክንደይ እዩ?",
                        phoneticTransliteration = "Kəndäy ‘əyu?",
                        options = listOf("ክንደይ እዩ?", "ኣበይ ኣሎ?", "መን እዩ?", "ሰላም"),
                        correctAnswerIndex = 0
                    ),
                    Question(
                        id = "q_ti_13",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does 'ኣበይ ኣሎ?' (Abäy ‘allo?) mean?",
                        targetWordOrPhrase = "ኣበይ ኣሎ?",
                        phoneticTransliteration = "‘Abäy ‘allo?",
                        options = listOf("Where is it?", "How much?", "Who is there?", "When?"),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "tigrinya_1_7",
                languageId = "tigrinya",
                levelNumber = 7,
                categoryName = "Tigrinya Grammar",
                title = "7. Pronouns & Copula (ተውላጠ ስም እና እዩ/እያ)",
                description = "Master personal pronouns and the affirmative copulas እዩ, እያ, and እየ.",
                iconName = "psychology",
                questions = listOf(
                    Question(
                        id = "q_ti_14",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "Which copula means 'I am' in Tigrinya?",
                        targetWordOrPhrase = "እየ",
                        phoneticTransliteration = "‘əyyä",
                        options = listOf("እየ", "እዩ", "እያ", "እዮም"),
                        correctAnswerIndex = 0,
                        culturalTip = "In Tigrinya: ኣነ ... እየ (I am), ንሱ ... እዩ (he is), ንሳ ... እያ (she is)."
                    ),
                    Question(
                        id = "q_ti_15",
                        type = QuestionType.SENTENCE_BUILD,
                        prompt = "Assemble: 'He is a teacher.' in Tigrinya",
                        sentenceParts = listOf("ንሱ", "መምህር", "እዩ"),
                        correctSentenceOrder = listOf(0, 1, 2),
                        options = emptyList(),
                        correctAnswerIndex = 0
                    )
                )
            ),
            Lesson(
                id = "tigrinya_1_8",
                languageId = "tigrinya",
                levelNumber = 8,
                categoryName = "Negation & Rules",
                title = "8. Verb Negation & Spirantization (ኣይ...ን)",
                description = "Master the Tigrinya negation sandwich rule (ኣይ + Verb + ን) and spirantized phonemes.",
                iconName = "rule",
                questions = listOf(
                    Question(
                        id = "q_ti_16",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you negate 'ከድኩ' (I went) in Tigrinya?",
                        targetWordOrPhrase = "ኣይከድኩን",
                        phoneticTransliteration = "‘Ay-käd-kun",
                        options = listOf("ኣይከድኩን", "ከድኩ ኣይደልየን", "ኣይፈልጥን", "ከይዲ የለን"),
                        correctAnswerIndex = 0,
                        culturalTip = "Tigrinya verbal negation brackets the verb with 'ኣይ' prefix and '-ን' suffix."
                    ),
                    Question(
                        id = "q_ti_17",
                        type = QuestionType.WORD_MATCH,
                        prompt = "What does 'ኣይፈልጥን' (Ay-fäl-t'ən) mean?",
                        targetWordOrPhrase = "ኣይፈልጥን",
                        phoneticTransliteration = "‘Ay-fäl-t'ən",
                        options = listOf("I do not know", "I did not go", "I do not want", "I am not here"),
                        correctAnswerIndex = 0
                    )
                )
            )
        )
    }

    private fun getSomaliLessons(): List<Lesson> {
        return listOf(
            Lesson(
                id = "somali_1_1",
                languageId = "somali",
                levelNumber = 1,
                categoryName = "Somali Basics",
                title = "1. Somali Greetings & Courtesy",
                description = "Learn how to say hello, ask how someone is, and express gratitude in Somali.",
                iconName = "chat_bubble_outline",
                questions = listOf(
                    Question(
                        id = "q_so_1",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you say 'Hello' in Somali?",
                        targetWordOrPhrase = "Iska warran / Ascaalamucalaykum",
                        phoneticTransliteration = "Is-ka war-ran",
                        options = listOf("Iska warran", "Mahadsanid", "Nabad gelyo", "Soo dhawoow"),
                        correctAnswerIndex = 0,
                        culturalTip = "'Iska warran' literally translates to 'tell about yourself' - a friendly enquiry."
                    ),
                    Question(
                        id = "q_so_2",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'Thank you' in Somali?",
                        targetWordOrPhrase = "Mahadsanid",
                        phoneticTransliteration = "Ma-had-sa-nid",
                        options = listOf("Mahadsanid", "Adaa mahadsan", "Fadlan", "Hoo"),
                        correctAnswerIndex = 0
                    ),
                    Question(
                        id = "q_so_3",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you say 'Welcome' in Somali?",
                        targetWordOrPhrase = "Soo dhawoow",
                        phoneticTransliteration = "Soo dha-woow",
                        options = listOf("Soo dhawoow", "Nabad", "Biyo", "Aabo"),
                        correctAnswerIndex = 0
                    )
                )
            )
        )
    }

    // --- INTER-LANGUAGE & COMPARATIVE GE'EZ DICTIONARY DATABASE ---

    fun getDictionaryEntries(): List<DictionaryEntry> {
        return listOf(
            DictionaryEntry(
                id = "dict_hello",
                englishWord = "Hello / Peace",
                partOfSpeech = "Greeting",
                category = "Basics",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("ሰላም", "Selam", ScriptType.ETHIOPIC, "ሰላም! እንዴት ነህ?", "Hello! How are you?"),
                    "geez" to DictionaryTranslation("ሰላም", "Sälam", ScriptType.ETHIOPIC, "ሰላም ለከ", "Peace be upon you"),
                    "oromifa" to DictionaryTranslation("Nagaa / Akkam", "Na-gaa", ScriptType.LATIN, "Nagaa, akkam jirta?", "Hello, how are you?"),
                    "tigrinya" to DictionaryTranslation("ሰላም", "Sälam", ScriptType.ETHIOPIC, "ሰላም! ከመይ አለኻ?", "Hello! How are you?"),
                    "somali" to DictionaryTranslation("Iska warran / Nabad", "Iska warran", ScriptType.LATIN, "Nabad miyaa?", "Is there peace?")
                ),
                geezRoot = "√ ሰ-ለ-መ (s-l-m)",
                comparativeNotes = "Leslau (1987) p. 501: Ge'ez 'ሰላም' (sälam 'peace, safety, greeting'); Tigrinya 'ሰላም', Amharic 'ሰላም'. Semitic cognates: Arabic salām, Hebrew shālōm, Syriac šlāmā.",
                referenceSource = "Leslau Comparative Dictionary / Abyssinica"
            ),
            DictionaryEntry(
                id = "dict_thankyou",
                englishWord = "Thank you",
                partOfSpeech = "Phrase",
                category = "Basics",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("አመሰግናለሁ", "Ameseginalehu", ScriptType.ETHIOPIC, "በጣም አመሰግናለሁ!", "Thank you very much!"),
                    "geez" to DictionaryTranslation("አእኩቶት", "‘A'əkutot", ScriptType.ETHIOPIC, "አእኩቶት ለእግዚአብሔር", "Thanks be to God"),
                    "oromifa" to DictionaryTranslation("Galatoomaa", "Ga-la-too-maa", ScriptType.LATIN, "Guddaa galatoomaa!", "Thank you very much!"),
                    "tigrinya" to DictionaryTranslation("የቐንየለይ", "Yäqänyäläy", ScriptType.ETHIOPIC, "ብጣዕሚ የቐንየለይ!", "Thank you so much!"),
                    "somali" to DictionaryTranslation("Mahadsanid", "Ma-had-sa-nid", ScriptType.LATIN, "Waad mahadsan tahay!", "You are thanked!")
                ),
                geezRoot = "√ አ-ከ-ተ (‘-k-t)",
                comparativeNotes = "Leslau (1987) p. 11: Ge'ez 'አእኮተ' (to give thanks, praise) -> verbal noun 'አእኩቶት'. Amharic uses root √ መ-ሰ-ገ-ነ ('አመሰገነ'). Tigrinya uses root √ ቐ-ነ-የ ('የቐንየለይ').",
                referenceSource = "Leslau Comparative Dictionary / Abyssinica"
            ),
            DictionaryEntry(
                id = "dict_water",
                englishWord = "Water",
                partOfSpeech = "Noun",
                category = "Food & Drink",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("ውሃ", "Wuha", ScriptType.ETHIOPIC, "እባክህ ውሃ ስጠኝ", "Please give me water"),
                    "geez" to DictionaryTranslation("ማይ", "May", ScriptType.ETHIOPIC, "ማይ ሕይወት", "Water of life"),
                    "oromifa" to DictionaryTranslation("Bishaan", "Bi-shaan", ScriptType.LATIN, "Bishaan dhuguun gaariidha", "Drinking water is good"),
                    "tigrinya" to DictionaryTranslation("ማይ", "May", ScriptType.ETHIOPIC, "ማይ ክሰቲ ደልየ", "I want to drink water"),
                    "somali" to DictionaryTranslation("Biyo", "Bi-yo", ScriptType.LATIN, "Biyo ley sii fadlan", "Give me water please")
                ),
                geezRoot = "√ ማ-ይ (m-y)",
                comparativeNotes = "Leslau (1987) p. 375: Classical Semitic root preserved directly in Ge'ez (ማይ) and Tigrinya (ማይ). Cognate with Arabic mā', Hebrew mayim, Ugaritic my. Amharic 'ውሃ' derived with phonetic shift.",
                referenceSource = "Leslau / geezorg data"
            ),
            DictionaryEntry(
                id = "dict_book",
                englishWord = "Book",
                partOfSpeech = "Noun",
                category = "Education",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("መጽሐፍ", "Metṣ’ḥäf", ScriptType.ETHIOPIC, "መጽሐፍ እያነበብኩ ነው", "I am reading a book"),
                    "geez" to DictionaryTranslation("መጽሐፍ", "Mätṣ’ḥäf", ScriptType.ETHIOPIC, "መጽሐፈ ቅዱስ", "Holy Book"),
                    "oromifa" to DictionaryTranslation("Kitaaba", "Ki-taa-ba", ScriptType.LATIN, "Kitaaba kana dubbisi", "Read this book"),
                    "tigrinya" to DictionaryTranslation("መጽሐፍ", "Mätṣ’ḥäf", ScriptType.ETHIOPIC, "መጽሐፍ የንብብ አለኹ", "I am reading a book"),
                    "somali" to DictionaryTranslation("Buug", "Buug", ScriptType.LATIN, "Buuggan wuu wanaagsan yahay", "This book is good")
                ),
                geezRoot = "√ ጸ-ሐ-ፈ (ṣ-ḥ-f)",
                comparativeNotes = "Leslau (1987) p. 553: Noun of instrument 'መጽሐፍ' formed with prefix mä- from verb 'ጸሐፈ' (to write). Shared across Ge'ez, Tigrinya, and Amharic. Cognate with Arabic saḥīfah.",
                referenceSource = "Leslau Comparative Dictionary / Abyssinica"
            ),
            DictionaryEntry(
                id = "dict_god",
                englishWord = "God / Lord",
                partOfSpeech = "Noun",
                category = "Liturgical",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("እግዚአብሔር", "‘əgzī’abḥēr", ScriptType.ETHIOPIC, "እግዚአብሔር ይመስገን", "Praise be to God"),
                    "geez" to DictionaryTranslation("እግዚአብሔር", "‘əgzī’abḥēr", ScriptType.ETHIOPIC, "እግዚአብሔር ብርሃንየ", "The Lord is my light"),
                    "oromifa" to DictionaryTranslation("Waaqayyo", "Waa-qay-yo", ScriptType.LATIN, "Waaqayyo si haa eebbisu", "May God bless you"),
                    "tigrinya" to DictionaryTranslation("እግዚአብሔር", "‘əgzī’abḥēr", ScriptType.ETHIOPIC, "እግዚአብሔር ይመስገን", "Thanks be to God"),
                    "somali" to DictionaryTranslation("Ilaah / Eebbe", "I-laah", ScriptType.LATIN, "Ilaah baa mahad leh", "God is praised")
                ),
                geezRoot = "√ እ-ግ-ዚ-እ (‘-g-z-’) + ብ-ሔ-ር",
                comparativeNotes = "Leslau (1987) p. 16: Compound of 'እግዚእ' (ruler, sovereign) and 'ብሔር' (land, world). Central theological and philosophical term in Ethiopian & Eritrean literature.",
                referenceSource = "Leslau / Mazgaba Qalat"
            ),
            DictionaryEntry(
                id = "dict_king",
                englishWord = "King / Monarch",
                partOfSpeech = "Noun",
                category = "Basics",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("ንጉሥ", "Nəguś", ScriptType.ETHIOPIC, "ንጉሥ እና ንግሥት", "King and Queen"),
                    "geez" to DictionaryTranslation("ንጉሥ", "Nəguś", ScriptType.ETHIOPIC, "ንጉሠ ነገሥት", "King of Kings"),
                    "oromifa" to DictionaryTranslation("Mootii", "Moo-tii", ScriptType.LATIN, "Mootichi dhufeera", "The king has arrived"),
                    "tigrinya" to DictionaryTranslation("ንጉስ", "Nəgus", ScriptType.ETHIOPIC, "ንጉስ ሰሎሞን", "King Solomon"),
                    "somali" to DictionaryTranslation("Boqor", "Bo-qor", ScriptType.LATIN, "Boqorkii dalka", "The king of the country")
                ),
                geezRoot = "√ ነ-ገ-ሠ (n-g-ś)",
                comparativeNotes = "Leslau (1987) p. 391: Root √ ነ-ገ-ሠ 'to reign'. Epigraphic South Arabian ngśy (prince, ruler). Ge'ez 'ንጉሠ ነገሥት' (King of Kings).",
                referenceSource = "Leslau Comparative Dictionary / geezorg data"
            ),
            DictionaryEntry(
                id = "dict_light",
                englishWord = "Light",
                partOfSpeech = "Noun",
                category = "Nature",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("ብርሃን", "Bərhan", ScriptType.ETHIOPIC, "ብርሃኑ ደመቀ", "The light shined bright"),
                    "geez" to DictionaryTranslation("ብርሃን", "Bərhān", ScriptType.ETHIOPIC, "ብርሃን ዘበአማን", "True Light"),
                    "oromifa" to DictionaryTranslation("Ifa", "I-fa", ScriptType.LATIN, "Ifi ba'eera", "Light has appeared"),
                    "tigrinya" to DictionaryTranslation("ብርሃን", "Bərhan", ScriptType.ETHIOPIC, "ብርሃን ሰማይ", "Light of heaven"),
                    "somali" to DictionaryTranslation("Iftiin", "If-tiin", ScriptType.LATIN, "Iftiin weyn", "Great light")
                ),
                geezRoot = "√ በ-ረ-ሀ (b-r-h)",
                comparativeNotes = "Leslau (1987) p. 104: Root √ በ-ረ-ሀ 'to shine, be clear'. Semitic cognates: Arabic bariha, Hebrew bāhîr (bright).",
                referenceSource = "Leslau Comparative Dictionary / Abyssinica"
            ),
            DictionaryEntry(
                id = "dict_kill",
                englishWord = "He conquered / killed (Verb)",
                partOfSpeech = "Verb",
                category = "Verbs",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("ገደለ", "Gäddälä", ScriptType.ETHIOPIC, "ጠላትን ገደለ", "He defeated the enemy"),
                    "geez" to DictionaryTranslation("ቀተለ", "Qätälä", ScriptType.ETHIOPIC, "ቀተለ ፀሮ", "He conquered his adversary"),
                    "oromifa" to DictionaryTranslation("Ajjeese", "Aj-jee-se", ScriptType.LATIN, "Inni ajjeese", "He defeated"),
                    "tigrinya" to DictionaryTranslation("ቀተለ", "Qätälä", ScriptType.ETHIOPIC, "ቀተለ", "He killed"),
                    "somali" to DictionaryTranslation("Diley", "Di-ley", ScriptType.LATIN, "Wuu diley", "He defeated")
                ),
                geezRoot = "√ ቀ-ተ-ለ (q-t-l)",
                comparativeNotes = "Leslau (1987) p. 450; Lambdin p. 19: The classical paradigm verb in Semitic linguistics. Cognate with Arabic qatala, Hebrew qāṭal, Aramaic qəṭal.",
                referenceSource = "Leslau / Lambdin Ge'ez Study"
            ),
            DictionaryEntry(
                id = "dict_go",
                englishWord = "He went / walked (Verb)",
                partOfSpeech = "Verb",
                category = "Verbs",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("ሄደ", "Hedä", ScriptType.ETHIOPIC, "ወደ ገበያ ሄደ", "He went to market"),
                    "geez" to DictionaryTranslation("ሖረ", "Ḥorä", ScriptType.ETHIOPIC, "ሖረ ፍኖተ", "He went on the road"),
                    "oromifa" to DictionaryTranslation("Deeme", "Dee-me", ScriptType.LATIN, "Inni mana deeme", "He went home"),
                    "tigrinya" to DictionaryTranslation("ከደ / ሖረ", "Kädä / Ḥorä", ScriptType.ETHIOPIC, "ናብ ከተማ ከደ", "He went to town"),
                    "somali" to DictionaryTranslation("Tagey", "Ta-gey", ScriptType.LATIN, "Wuu tagey", "He went")
                ),
                geezRoot = "√ ሖ-ረ (ḥ-w-r)",
                comparativeNotes = "Leslau (1987) p. 248: Ge'ez 'ሖረ' (ḥorä). Semitic root √ ḥ-w-r. Arabic ḥāra (to turn, return). Preserved in Tigrinya and classical liturgical hymns.",
                referenceSource = "Leslau / geezorg data"
            ),
            DictionaryEntry(
                id = "dict_love",
                englishWord = "Love",
                partOfSpeech = "Noun",
                category = "Emotions",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("ፍቅር", "Fiqir", ScriptType.ETHIOPIC, "ፍቅር ያሸንፋል", "Love conquers all"),
                    "geez" to DictionaryTranslation("ፍቅር", "Fəqər", ScriptType.ETHIOPIC, "ፍቅር ወሰላም", "Love and peace"),
                    "oromifa" to DictionaryTranslation("Jaalala", "Jaa-la-la", ScriptType.LATIN, "Jaalalli hunda caala", "Love is above all"),
                    "tigrinya" to DictionaryTranslation("ፍቅሪ", "Fiqri", ScriptType.ETHIOPIC, "ዓቢ ፍቅሪ", "Great love"),
                    "somali" to DictionaryTranslation("Jooriyad / Jaceyl", "Ja-ceyl", ScriptType.LATIN, "Jaceylku wuxuu siiyaa xornimo", "Love gives freedom")
                ),
                geezRoot = "√ ፈ-ቀ-ረ (f-q-r)",
                comparativeNotes = "Leslau (1987) p. 165: Verb 'አፍቀረ' (to love) -> noun 'ፍቅር'. Shared across Ethio-Semitic (Ge'ez, Amharic, Tigrinya, Tigre).",
                referenceSource = "Leslau Comparative Dictionary / Abyssinica"
            ),
            DictionaryEntry(
                id = "dict_sun",
                englishWord = "Sun",
                partOfSpeech = "Noun",
                category = "Nature",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("ፀሐይ", "Tṣeḥay", ScriptType.ETHIOPIC, "ፀሐይ ወጥታለች", "The sun has risen"),
                    "geez" to DictionaryTranslation("ፀሐይ", "Tṣäḥay", ScriptType.ETHIOPIC, "ብርሃነ ፀሐይ", "Light of the sun"),
                    "oromifa" to DictionaryTranslation("Aduu", "A-duu", ScriptType.LATIN, "Aduun ba'eera", "The sun is shining"),
                    "tigrinya" to DictionaryTranslation("ጸሐይ", "Tṣäḥay", ScriptType.ETHIOPIC, "ጸሐይ ደሚቃ", "The sun is bright"),
                    "somali" to DictionaryTranslation("Qorrax", "Qor-rax", ScriptType.LATIN, "Qorraxdu waa kulul tahay", "The sun is hot")
                ),
                geezRoot = "√ ፀ-ሐ-የ (ṣ́-ḥ-y)",
                comparativeNotes = "Leslau (1987) p. 556: Proto-Semitic root √ ṣ-ḥ-y (to be sunny, dry). Arabic saḥā, Hebrew ṣaḥ. Note classical ፀ spelling in Ge'ez vs ጸ in Tigrinya.",
                referenceSource = "Leslau Comparative Dictionary / geezorg data"
            ),
            DictionaryEntry(
                id = "dict_house",
                englishWord = "House / Home",
                partOfSpeech = "Noun",
                category = "Places",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("ቤት", "Bet", ScriptType.ETHIOPIC, "ወደ ቤት እንሂድ", "Let's go home"),
                    "geez" to DictionaryTranslation("ቤት", "Bet", ScriptType.ETHIOPIC, "ቤተ ክርስቲያን", "House of Church"),
                    "oromifa" to DictionaryTranslation("Mana", "Ma-na", ScriptType.LATIN, "Mana koo galuun fedha", "I want to go home"),
                    "tigrinya" to DictionaryTranslation("ቤት", "Bet", ScriptType.ETHIOPIC, "ናብ ቤትየ ይኸይድ አለኹ", "I am going to my house"),
                    "somali" to DictionaryTranslation("Guri", "Gu-ri", ScriptType.LATIN, "Gurigu wuu weyn yahay", "The house is big")
                ),
                geezRoot = "√ በ-የ-ተ (b-y-t)",
                comparativeNotes = "Leslau (1987) p. 116: Universal Semitic noun. Ge'ez 'ቤት', Arabic bayt, Hebrew bayit, Ugaritic bt.",
                referenceSource = "Leslau Comparative Dictionary / Abyssinica"
            ),
            DictionaryEntry(
                id = "dict_one",
                englishWord = "One",
                partOfSpeech = "Number",
                category = "Numbers",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("አንድ (፩)", "And", ScriptType.ETHIOPIC, "አንድ ቡና እባክህ", "One coffee please"),
                    "geez" to DictionaryTranslation("አሐዱ (፩)", "‘Aḥädu", ScriptType.ETHIOPIC, "አሐዱ አምላክ", "One God"),
                    "oromifa" to DictionaryTranslation("Tokko (1)", "Tok-ko", ScriptType.LATIN, "Nama tokko", "One person"),
                    "tigrinya" to DictionaryTranslation("ሓደ (፩)", "Ḥadä", ScriptType.ETHIOPIC, "ሓደ ሰብአይ", "One man"),
                    "somali" to DictionaryTranslation("Kow (1)", "Kow", ScriptType.LATIN, "Mid kow ah", "Number one")
                ),
                geezRoot = "√ አ-ሐ-ደ (‘-ḥ-d)",
                comparativeNotes = "Leslau (1987) p. 12: Ge'ez 'አሐዱ' (masc.) / 'አሐቲ' (fem.). Cognate with Arabic aḥad, Hebrew eḥād, Tigrinya ሓደ, Amharic አንድ.",
                referenceSource = "Leslau Comparative Dictionary / geezorg data"
            ),
            DictionaryEntry(
                id = "dict_how_are_you",
                englishWord = "How are you?",
                partOfSpeech = "Greeting",
                category = "Greetings",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("እንዴት ነህ / ነሽ?", "Indet neh / nesh?", ScriptType.ETHIOPIC, "ሰላም፣ እንዴት ነህ?", "Hello, how are you?"),
                    "geez" to DictionaryTranslation("እፎ ሀሎከ / ሀሎኪ?", "‘əfo halokä / haloki?", ScriptType.ETHIOPIC, "እፎ ሀሎከ በሰላም?", "How are you in peace?"),
                    "oromifa" to DictionaryTranslation("Akkam jirta / jirtu?", "Ak-kam jir-ta / jir-tu?", ScriptType.LATIN, "Akkam jirta, nagaadhaa?", "How are you, is there peace?"),
                    "tigrinya" to DictionaryTranslation("ከመይ አለኻ / አለኺ?", "Kämäy aläḵa / aläḵi?", ScriptType.ETHIOPIC, "ሰላም፣ ከመይ አለኻ ሓወይ?", "Hello, how are you my brother?"),
                    "somali" to DictionaryTranslation("Sidee tahay?", "Si-dee ta-hay?", ScriptType.LATIN, "Sidee tahay saaxiib?", "How are you friend?")
                ),
                geezRoot = "√ እ-ፎ (‘-f-w)",
                comparativeNotes = "Essential daily greeting phrase prioritizing gender inflection in Amharic (ነህ/ነሽ), Ge'ez (ሀሎከ/ሀሎኪ), Tigrinya (አለኻ/አለኺ), and plural in Oromo (jirtu).",
                referenceSource = "Horn Everyday Phraseology"
            ),
            DictionaryEntry(
                id = "dict_good_morning",
                englishWord = "Good morning",
                partOfSpeech = "Greeting",
                category = "Greetings",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("እንደምን አደርክ / አደርሽ?", "Indemen aderk / adersh?", ScriptType.ETHIOPIC, "እንደምን አደራችሁ ቤተሰቦች?", "Good morning family!"),
                    "geez" to DictionaryTranslation("እንዘ ሰላም ኀደርከ", "‘ənzä sälam ḫadärkä", ScriptType.ETHIOPIC, "እንዘ ሰላም ኀደርከ በብርሃን", "May you have passed the night in peace"),
                    "oromifa" to DictionaryTranslation("Akkam bulte / bultan?", "Ak-kam bul-te / bul-tan?", ScriptType.LATIN, "Akkam bulte obboleesso?", "Good morning brother!"),
                    "tigrinya" to DictionaryTranslation("ከመይ ሓዲርካ / ሓዲርኪ?", "Kämäy ḥadīrka / ḥadīrki?", ScriptType.ETHIOPIC, "ደሓን ዶ ሓዲርኩም?", "Did you pass the night well?"),
                    "somali" to DictionaryTranslation("Subax wanaagsan", "Su-bax wa-naag-san", ScriptType.LATIN, "Subax wanaagsan dhamaantiin", "Good morning everyone")
                ),
                geezRoot = "√ ኀ-ደ-ረ (ḫ-d-r)",
                comparativeNotes = "Leslau (1987) p. 257: Root √ ḫ-d-r ('to spend the night, dwell'). Shared root in Amharic 'አደረ' (aderä), Ge'ez 'ኀደረ' (ḫadärä), Tigrinya 'ሓደረ' (ḥadärä).",
                referenceSource = "Comparative Ethiopic Lexicography"
            ),
            DictionaryEntry(
                id = "dict_good_evening",
                englishWord = "Good evening",
                partOfSpeech = "Greeting",
                category = "Greetings",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("እንደምን አመሸህ / አመሸሽ?", "Indemen amesheh / ameshesh?", ScriptType.ETHIOPIC, "መልካም ምሽት!", "Have a pleasant evening!"),
                    "geez" to DictionaryTranslation("እንዘ ሰላም መስየከ", "‘ənzä sälam mäsyäkä", ScriptType.ETHIOPIC, "ሰላመ እግዚአብሔር ምስሌክሙ", "Peace of God be with you this evening"),
                    "oromifa" to DictionaryTranslation("Akkam olte / oltan?", "Ak-kam ol-te / ol-tan?", ScriptType.LATIN, "Akkam olte galgala kana?", "Good evening this night!"),
                    "tigrinya" to DictionaryTranslation("ከመይ አምሲኻ / አምሲኺ?", "Kämäy amsīḵa / amsīḵi?", ScriptType.ETHIOPIC, "ብሩኽ ምሸት ይግበረልና!", "May we have a blessed evening!"),
                    "somali" to DictionaryTranslation("Galab wanaagsan / Fiid wanaagsan", "Fiid wa-naag-san", ScriptType.LATIN, "Fiid wanaagsan dhamaantiin", "Good evening all")
                ),
                geezRoot = "√ መ-ሰ-የ (m-s-y)",
                comparativeNotes = "Leslau (1987) p. 367: Root √ m-s-y ('to be evening'). Arabic masā' (evening), Amharic አመሸ (amäshä), Tigrinya አምሰየ (amsäyä).",
                referenceSource = "Leslau / Lambdin Ge'ez Study"
            ),
            DictionaryEntry(
                id = "dict_please",
                englishWord = "Please / Excuse me",
                partOfSpeech = "Phrase",
                category = "Basics",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("እባክህ / እባክሽ", "Ibakih (m) / Ibakish (f)", ScriptType.ETHIOPIC, "እባክህ እርዳኝ", "Please help me"),
                    "geez" to DictionaryTranslation("አስተበቍዐከ", "‘Astäbäqqʷ‘akä", ScriptType.ETHIOPIC, "አስተበቍዐከ ኦ እግዚእየ", "I implore you, O my lord"),
                    "oromifa" to DictionaryTranslation("Mee / Maaloo", "Mee / Maa-loo", ScriptType.LATIN, "Maaloo na gargaari", "Please assist me"),
                    "tigrinya" to DictionaryTranslation("በጃኻ / በጃኺ", "Bäjaḵa / Bäjaḵi", ScriptType.ETHIOPIC, "በጃኻ ሓግዘኒ", "Please help me"),
                    "somali" to DictionaryTranslation("Fadlan", "Fad-lan", ScriptType.LATIN, "Fadlan i caawi", "Please help me")
                ),
                geezRoot = "√ በ-ቈ-ዐ (b-qʷ-‘)",
                comparativeNotes = "Etiquette marker across languages: Amharic 'እባክህ', Tigrinya 'በጃኻ' (by your ransom), Somali 'Fadlan' (cognate Arabic faḍlan).",
                referenceSource = "Horn Linguistic Etiquette"
            ),
            DictionaryEntry(
                id = "dict_yes",
                englishWord = "Yes / Alright",
                partOfSpeech = "Phrase",
                category = "Basics",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("አዎ / እሺ", "Awo / Ishi", ScriptType.ETHIOPIC, "እሺ፣ ችግር የለም", "Alright, no problem"),
                    "geez" to DictionaryTranslation("እወ / አማን", "‘əwä / ‘Amān", ScriptType.ETHIOPIC, "እወ፣ አማን በአማን", "Yes, truly in truth"),
                    "oromifa" to DictionaryTranslation("Eeyyee / Tole", "Ee-yyee / To-le", ScriptType.LATIN, "Eeyyee, tole jedheera", "Yes, he said alright"),
                    "tigrinya" to DictionaryTranslation("እወ / ሕራይ", "‘əwä / Ḥəray", ScriptType.ETHIOPIC, "እወ፣ ሕራይ ይኹን", "Yes, let it be alright"),
                    "somali" to DictionaryTranslation("Haa / Waayahay", "Haa / Waa-ya-hay", ScriptType.LATIN, "Haa, waayahay saaxiib", "Yes, alright friend")
                ),
                geezRoot = "√ እ-ወ (‘-w)",
                comparativeNotes = "Universal affirmative particle: Ge'ez 'እወ', Tigrinya 'እወ', Amharic 'አዎ'. Colloquial agreement: Amharic 'እሺ' / Tigrinya 'ሕራይ' / Oromo 'Tole'.",
                referenceSource = "Horn Everyday Lexicon"
            ),
            DictionaryEntry(
                id = "dict_no",
                englishWord = "No",
                partOfSpeech = "Phrase",
                category = "Basics",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("አይ / አይደለም", "Ay / Aydellem", ScriptType.ETHIOPIC, "አይ፣ አልፈልግም", "No, I don't want"),
                    "geez" to DictionaryTranslation("አኮ / ኢኮነ", "‘Akko / ‘Ikonä", ScriptType.ETHIOPIC, "አኮ በከመ ይቤሉ", "No, not as they said"),
                    "oromifa" to DictionaryTranslation("Lakki / Miti", "Lak-ki / Mi-ti", ScriptType.LATIN, "Lakki, hin ta'u", "No, it will not happen"),
                    "tigrinya" to DictionaryTranslation("አይፋልን / አይኮነን", "‘Ayfalən / ‘Aykonän", ScriptType.ETHIOPIC, "አይፋልን፣ ኣይደልን", "No, I don't want it"),
                    "somali" to DictionaryTranslation("Maya", "Ma-ya", ScriptType.LATIN, "Maya, ma rabo", "No, I don't want")
                ),
                geezRoot = "√ አ-ኮ (‘-k-w)",
                comparativeNotes = "Negation particles: Ge'ez 'አኮ' (not so), Amharic 'አይደለም' (it is not), Tigrinya 'አይፋልን' / 'አይኮነን', Oromo 'Lakki'.",
                referenceSource = "Comparative Grammar"
            ),
            DictionaryEntry(
                id = "dict_coffee",
                englishWord = "Coffee / Buna",
                partOfSpeech = "Noun",
                category = "Food & Drink",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("ቡና", "Buna", ScriptType.ETHIOPIC, "ቡና እናፍላ", "Let's brew coffee"),
                    "geez" to DictionaryTranslation("ቡን", "Bun", ScriptType.ETHIOPIC, "ቡን ዘኢትዮጵያ", "Coffee of Ethiopia"),
                    "oromifa" to DictionaryTranslation("Buna", "Bu-na", ScriptType.LATIN, "Buna dhuguu feetaa?", "Do you want to drink coffee?"),
                    "tigrinya" to DictionaryTranslation("ቡን", "Bun", ScriptType.ETHIOPIC, "ቡን ንስተ", "Let's drink coffee"),
                    "somali" to DictionaryTranslation("Bun / Bunka", "Bun", ScriptType.LATIN, "Bun kulul i sii", "Give me hot coffee")
                ),
                geezRoot = "√ ቡ-ን (b-n)",
                comparativeNotes = "The cultural centerpiece of the Horn of Africa. Shared root 'Buna / Bun' across all 5 languages. Origin in Kaffa, Ethiopia.",
                referenceSource = "Horn Cultural Lexicon"
            ),
            DictionaryEntry(
                id = "dict_bread",
                englishWord = "Bread / Food / Injera",
                partOfSpeech = "Noun",
                category = "Food & Drink",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("እንጀራ / ዳቦ", "Injera / Dabo", ScriptType.ETHIOPIC, "እንጀራ በወጥ", "Injera with stew"),
                    "geez" to DictionaryTranslation("ሕብስት / ሲሳይ", "Ḥəbəst / Sisay", ScriptType.ETHIOPIC, "ሕብሰተ ሕይወት", "Bread of Life"),
                    "oromifa" to DictionaryTranslation("Buddeena / Daabboo", "Bud-dee-na / Daab-boo", ScriptType.LATIN, "Buddeena nyaadhu", "Eat injera / bread"),
                    "tigrinya" to DictionaryTranslation("ጣይታ / ባኒ", "Ṭayta / Bani", ScriptType.ETHIOPIC, "ጣይታ ክንበልዕ", "Let's eat injera"),
                    "somali" to DictionaryTranslation("Canjeero / Rooti", "Can-jee-ro / Roo-ti", ScriptType.LATIN, "Canjeero subax ah", "Morning injera")
                ),
                geezRoot = "√ ሐ-በ-ሰ (ḥ-b-s)",
                comparativeNotes = "Traditional sourdough flatbread: Amharic 'Injera', Tigrinya 'Ṭayta', Oromo 'Buddeena', Somali 'Canjeero'. Ge'ez 'ሕብስት' is the classical root.",
                referenceSource = "Leslau / Traditional Horn Lexicon"
            ),
            DictionaryEntry(
                id = "dict_welcome",
                englishWord = "Welcome",
                partOfSpeech = "Greeting",
                category = "Greetings",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("እንኳን ደህና መጣህ / መጣሽ", "Inkwan dehna metah / metash", ScriptType.ETHIOPIC, "እንኳን ደህና መጣችሁ!", "Welcome all of you!"),
                    "geez" to DictionaryTranslation("በሰላም መጻእከ", "Bäsälam mäṣa’kä", ScriptType.ETHIOPIC, "በሰላም መጻእከ ኀቤነ", "You have arrived to us in peace"),
                    "oromifa" to DictionaryTranslation("Baga nagaan dhuftan", "Ba-ga na-gaan dhuf-tan", ScriptType.LATIN, "Baga nagaan dhuftan hundi keessanuu", "Welcome in peace all of you"),
                    "tigrinya" to DictionaryTranslation("እንቋዕ ብደሓን መጻእካ / መጻእኪ", "‘ənqwa‘ bədäḥan mäṣa’ka", ScriptType.ETHIOPIC, "እንቋዕ ብደሓን መጻእኩም!", "Welcome in wellness!"),
                    "somali" to DictionaryTranslation("Ku soo dhowow / Soo dhowow", "Soo dho-wow", ScriptType.LATIN, "Ku soo dhowow gurigeenna", "Welcome to our home")
                ),
                geezRoot = "√ መ-ጽ-አ (m-ṣ-‘)",
                comparativeNotes = "Leslau (1987) p. 370: Root √ m-ṣ-‘ ('to come, arrive'). Ge'ez 'መጽአ', Tigrinya 'መጸ', Amharic 'መጣ' (phonetic shift ṣ -> ṭ).",
                referenceSource = "Comparative Ethiopic Lexicography"
            ),
            DictionaryEntry(
                id = "dict_where_is",
                englishWord = "Where is...?",
                partOfSpeech = "Phrase",
                category = "Basics",
                translations = mapOf(
                    "amharic" to DictionaryTranslation("የት ነው...?", "Yet new...?", ScriptType.ETHIOPIC, "ሆስፒታሉ የት ነው?", "Where is the hospital?"),
                    "geez" to DictionaryTranslation("አይቴ ሀሎ...?", "‘Aytē halo...?", ScriptType.ETHIOPIC, "አይቴ ሀሎ ቤተ መቅደስ?", "Where is the sanctuary?"),
                    "oromifa" to DictionaryTranslation("Eessa jira...?", "Ees-sa ji-ra...?", ScriptType.LATIN, "Manni kitaabaa eessa jira?", "Where is the library?"),
                    "tigrinya" to DictionaryTranslation("አበይ አሎ...?", "‘Abäy alo...?", ScriptType.ETHIOPIC, "እቲ ድኳን አበይ አሎ?", "Where is the shop?"),
                    "somali" to DictionaryTranslation("Halkee ku yaal...?", "Hal-kee ku yaal...?", ScriptType.LATIN, "Suuqu halkee ku yaal?", "Where is the market located?")
                ),
                geezRoot = "√ አ-ይ-ቴ (‘-y-t-e)",
                comparativeNotes = "Essential interrogative phrase for travel, navigation, and location across all five Horn languages.",
                referenceSource = "Horn Travel & Phrasebook"
            )
        )
    }

    // --- CURATED SCHOLARLY & WEB REFERENCE LIBRARY (Ge'ez Lexicography & Grammar) ---

    fun getGeezReferenceLibrary(): List<GeezReferenceItem> {
        return listOf(
            GeezReferenceItem(
                id = "ref_age_dataset",
                title = "AGE: Amharic, Ge'ez & English Parallel Dataset",
                amharicTitle = "የአማርኛ፣ ግዕዝ እና እንግሊዝኛ ትይዩ መረጃ ቋት (AGE)",
                authorOrPublisher = "Henok Biadglign Ademtew & Mikiyas Girma Birbo (Ethiopian AI Institute)",
                yearOrEdition = "ACL LoResMT 2024 / GitHub & HuggingFace",
                webUrl = "https://github.com/HenokB/AGE-Dataset",
                description = "The first open-source tripartite parallel dataset aligning Ge'ez, Amharic, and English. Features 17,584 Amharic-Ge'ez and 18,722 English-Ge'ez aligned pairs, plus 1,000 novel human-translated contemporary sentences for NMT and LLM training.",
                keyFeatures = listOf(
                    "17,584 Amharic-Ge'ez aligned parallel pairs",
                    "18,722 English-Ge'ez aligned parallel pairs",
                    "1,000 novel Ge'ez-centered contemporary sentences",
                    "Trained on NLLB-200 achieving up to 30.66 BLEU score"
                ),
                sampleEntryText = "amh: 'እግዚአብሔር ሰማይንና ምድርን ፈጠረ' ↔ gez: 'ቀዳሚ ገብረ እግዚአብሔር ሰማየ ወምድረ' ↔ eng: 'In the beginning God created the heaven and the earth.'",
                badgeLabel = "ACL 2024 Benchmark Dataset"
            ),
            GeezReferenceItem(
                id = "ref_beta_masaheft",
                title = "Beta maṣāḥəft: Manuscripts of Ethiopia & Eritrea",
                amharicTitle = "ቤተ መጻሕፍት፡ የኢትዮጵያና ኤርትራ ብራናዎች ማህደር",
                authorOrPublisher = "University of Hamburg (Hiob Ludolf Centre for Ethiopian Studies)",
                yearOrEdition = "Academic Digital Humanities Portal (betamasaheft.eu)",
                webUrl = "https://betamasaheft.eu/",
                description = "The largest global open-access repository for Ge'ez manuscripts and literature, containing extensive TEI-XML digital cataloging, full-text transcriptions, critical editions, and author prosopography.",
                keyFeatures = listOf(
                    "Exhaustive TEI-XML manuscript cataloging",
                    "Thousands of digitized Ge'ez works and hymns",
                    "Morphological and named entity tagging",
                    "Direct links to international manuscript archives"
                ),
                sampleEntryText = "Work Clavis CAe 1000+: Kebra Nagast, Gadla Samra, Mashafa Berhan, Anaphora of the Apostles.",
                badgeLabel = "Global Manuscript Archive"
            ),
            GeezReferenceItem(
                id = "ref_leslau_dict",
                title = "Comparative Dictionary of Ge'ez (Classical Ethiopic)",
                amharicTitle = "የግዕዝ ሥነ-ቃላት እና ንጽጽራዊ መዝገበ ቃላት",
                authorOrPublisher = "Wolf Leslau (Otto Harrassowitz, Wiesbaden)",
                yearOrEdition = "1987 (Monograph, 813 pages)",
                webUrl = "https://archive.org/details/leslau-comparative-dictionary-of-geez-1987/page/XVII/mode/1up",
                description = "The undisputed magnum opus of Ethiopic lexicography. Exhaustively records classical Ge'ez vocabulary arranged by triconsonantal roots, providing detailed cognates in Amharic, Tigrinya, Tigre, Harari, Gurage, Arabic, Hebrew, Ugaritic, Akkadian, and Cushitic languages.",
                keyFeatures = listOf(
                    "Triliteral root etymology (ሥርወ ቃል)",
                    "Cross-references across all Semitic languages",
                    "Cushitic substrate and loanword analysis",
                    "Complete English-Ge'ez and index sections"
                ),
                sampleEntryText = "√ ሰ-ለ-መ (s-l-m): Ge'ez sälam 'peace, well-being, greeting'. Cognates: Tigrinya sälam; Amharic sälam; Arabic salām; Hebrew shālōm; Syriac šlāmā.",
                badgeLabel = "Scholarly Gold Standard"
            ),
            GeezReferenceItem(
                id = "ref_abyssinica",
                title = "Abyssinica Online Multi-Language Dictionary",
                amharicTitle = "የአቢሲኒካ ባለብዙ ቋንቋ መዝገበ ቃላት",
                authorOrPublisher = "Abyssinica / Senamirmir Projects",
                yearOrEdition = "Digital Web & Mobile Platform",
                webUrl = "https://dictionary.abyssinica.com/",
                description = "The premier modern interactive digital lexicon for the Horn of Africa. Seamlessly translates across Ge'ez, Amharic, Tigrinya, Oromo, and English with intuitive phonetic input and cultural definitions.",
                keyFeatures = listOf(
                    "Multi-directional search across 5 Horn languages",
                    "Phonetic Latin-to-Ethiopic script typing",
                    "Grammatical categories and morphological variants",
                    "Extensive modern and classical definitions"
                ),
                sampleEntryText = "Search 'መጽሐፍ' -> Returns Ge'ez [mätṣ'ḥäf] noun: book, script; Amharic: መጽሐፍ; Tigrinya: መጽሐፍ; English: book.",
                badgeLabel = "Leading Digital Lexicon"
            ),
            GeezReferenceItem(
                id = "ref_mazgaba_qalat_app",
                title = "Ge'ez Mazgaba Qalat (መዝገበ ቃላት)",
                amharicTitle = "የግዕዝ መዝገበ ቃላት አንድሮይድ መተግበሪያ",
                authorOrPublisher = "Ethiopian Church Scholars & App Developers",
                yearOrEdition = "Android Mobile Application",
                webUrl = "https://ge-eze-mazegaba-qaalaate-geez-dictionary.en.softonic.com/android",
                description = "A beloved offline mobile dictionary in Ethiopia and Eritrea that provides fast Ge'ez-to-Amharic and Ge'ez-to-English translations for traditional literature, church liturgy, and students.",
                keyFeatures = listOf(
                    "Instant offline Fidel word search",
                    "Traditional ecclesiastical terminology",
                    "Ge'ez proverbs and traditional sayings",
                    "Verb paradigm conjugations (ግሥ ማዕረግ)"
                ),
                sampleEntryText = "እግዚአብሔር: እግዚእ (ገዢ፣ ጌታ) እና ብሔር (ሀገር፣ ዓለም) ተደምረው የተሠራ ታላቅ ስም፤ ፈጣሬ ዓለማት።",
                badgeLabel = "Popular Mobile App"
            ),
            GeezReferenceItem(
                id = "ref_geezorg_data",
                title = "GeezOrg Open Linguistic Datasets & Tools",
                amharicTitle = "የግዕዝ ክፍት ዲጂታል መረጃዎች እና ስልተ ቀመሮች",
                authorOrPublisher = "GeezOrg Open Source Community (GitHub)",
                yearOrEdition = "Open Source Repository (github.com/geezorg/data)",
                webUrl = "https://github.com/geezorg/data",
                description = "A vital open-source GitHub repository maintaining standardized digital datasets for Ge'ez: Fidel transliteration schemes, Ethiopic number conversion algorithms (፩ to ፼), calendar reckoning, and computational wordlists.",
                keyFeatures = listOf(
                    "Machine-readable JSON, CSV, and XML datasets",
                    "Accurate Ge'ez numeral algorithms (1 to 10,000+)",
                    "Standardized SERA & Unicode phonetic transliteration",
                    "Open data for natural language processing (NLP)"
                ),
                sampleEntryText = "Numeral Rule: ፲=10, ፳=20, ፴=30 ... ፻=100 (10^2), ፼=10,000 (10^4). ፲፱፻፹፯ = 1987.",
                badgeLabel = "Open-Source Data"
            ),
            GeezReferenceItem(
                id = "ref_lambdin_study",
                title = "Introduction to Classical Ethiopic (Ge'ez)",
                amharicTitle = "የግዕዝ ቋንቋ ሰዋስው መማሪያ (ሃርቫርድ ሴሚቲክ)",
                authorOrPublisher = "Thomas O. Lambdin (Harvard Semitic Studies)",
                yearOrEdition = "Academic Textbook & Study Guide",
                webUrl = "https://www.scribd.com/document/523451635/Geez-Study",
                description = "The gold-standard pedagogical textbook used in global universities to teach Ge'ez. Features structured lessons from Fidel phonetics, noun declensions, construct states, and verbal stems (Type A ቀተለ, Type B ቀደሰ, Type C ባረከ).",
                keyFeatures = listOf(
                    "Systematic verbal paradigms (Perfect, Imperfect, Subjunctive)",
                    "Pronoun suffixes and accusative case markers (-a)",
                    "Graduated reading texts from classical chronicles",
                    "Comprehensive Ge'ez-English glossary"
                ),
                sampleEntryText = "Paradigm Lesson 3: ቀተለ (3ms), ቀተለት (3fs), ቀተልከ (2ms), ቀተልኪ (2fs), ቀተልኩ (1cs), ቀተሉ (3mp), ቀተላ (3fp).",
                badgeLabel = "Premier Grammar Textbook"
            ),
            GeezReferenceItem(
                id = "ref_dillmann_lexicon",
                title = "Lexicon Linguae Aethiopicae",
                amharicTitle = "የነሐሴ ዲልማን የግዕዝ-ላቲን መዝገበ ቃላት",
                authorOrPublisher = "August Dillmann (Leipzig, T.O. Weigel)",
                yearOrEdition = "1865 (Historical Monumental Work, 1522 columns)",
                webUrl = "https://books.google.com.et/books?id=WqkbGRnoSncC",
                description = "The historical landmark of Ge'ez scholarship published in 1865. Indexes ancient Ethiopian manuscripts with Latin definitions, Greek Septuagint correlations, Hebrew cognates, and biblical chapter citations.",
                keyFeatures = listOf(
                    "Massive 1,522-column exhaustive classical vocabulary",
                    "Direct citations from Ge'ez Old/New Testament and Enoch",
                    "Greek and Hebrew textual parallels",
                    "Foundation of modern Ethiopic studies"
                ),
                sampleEntryText = "ቀተለ (qatala): occidit, interfecit. Septuaginta: ἀποκτείνειν, φονεύειν. Gen. 4:8, Exod. 2:14.",
                badgeLabel = "Historical Classic"
            ),
            GeezReferenceItem(
                id = "ref_geez_dict_blog",
                title = "Ge'ez Dictionary Online Blog",
                amharicTitle = "የግዕዝ መዝገበ ቃላት ድረ-ገጽ",
                authorOrPublisher = "Ge'ez Lexicography Project",
                yearOrEdition = "Web Lexicon (geezdictionary.blogspot.com)",
                webUrl = "https://geezdictionary.blogspot.com/2024/01/a.html?m=1",
                description = "An open-access online blog dictionary organizing Ge'ez vocabulary alphabetically by Fidel order with concise Amharic and English definitions for easy web browsing.",
                keyFeatures = listOf(
                    "Alphabetical indexing from ሀ to ፐ",
                    "Accessible online from any web browser",
                    "Simple student-friendly definitions",
                    "Contextual usage examples"
                ),
                sampleEntryText = "ሀ: ሀለወ (ነበረ፣ ኖረ)፤ ሀገር (አገር፣ ከተማ)፤ ሀበለ (አሰበ፣ ወደደ)።",
                badgeLabel = "Online Web Guide"
            ),
            GeezReferenceItem(
                id = "ref_leslau_scribd",
                title = "Leslau's Comparative Dictionary (Scribd PDF)",
                amharicTitle = "የግዕዝ ንጽጽራዊ መዝገበ ቃላት (ስክሪብድ ሙሉ ሠነድ)",
                authorOrPublisher = "Wolf Leslau / Scribd Document Repository",
                yearOrEdition = "Complete 813-Page Monograph PDF",
                webUrl = "https://www.scribd.com/doc/183799264/22-Comparative-Dictionary-of-Ge-ez-pdf",
                description = "Full digitized PDF document of Wolf Leslau's Comparative Dictionary of Ge'ez available on Scribd for mobile and tablet reading, research, and offline reference.",
                keyFeatures = listOf(
                    "Complete 813-page academic document",
                    "Searchable OCR text and index numbers",
                    "Full introduction on Semitic phonology and morphology",
                    "Direct Scribd reader support"
                ),
                sampleEntryText = "Document 183799264: Complete Ge'ez lexical roots with comparative Semitic indexes.",
                badgeLabel = "Digital PDF Library"
            ),
            GeezReferenceItem(
                id = "ref_leslau_googlebooks",
                title = "Leslau's Comparative Dictionary (Google Books)",
                amharicTitle = "የግዕዝ ንጽጽራዊ መዝገበ ቃላት (ጉግል ቡክስ ቅድመ-ዕይታ)",
                authorOrPublisher = "Wolf Leslau (Otto Harrassowitz Verlag)",
                yearOrEdition = "Google Books Online Preview Edition",
                webUrl = "https://books.google.com.et/books?id=C_MsNIptl_UC&pg=PR5&source=gbs_selected_pages&cad=1#v=onepage&q&f=false",
                description = "Official Google Books digitized edition of the Comparative Dictionary of Ge'ez with selected pages, table of contents, preface, and phonetic tables.",
                keyFeatures = listOf(
                    "Official publisher digital scan",
                    "Keyword and root search inside book preview",
                    "Transliteration and phonological charts in front matter",
                    "Cross-linked bibliography and citations"
                ),
                sampleEntryText = "Google Books ID: C_MsNIptl_UC. Includes preliminary front matter, abbreviations of Semitic dialects.",
                badgeLabel = "Google Books Preview"
            )
        )
    }

    // --- BADGES DEFINITION MODULE ---
    fun getBadges(): List<BadgeItem> {
        return listOf(
            BadgeItem(
                id = "badge_streak_7",
                title = "7-Day Streak",
                titleNative = "የ7 ቀን ጽናት",
                description = "Maintain a 7-day daily learning streak without missing a day",
                iconEmoji = "🔥",
                category = "STREAK",
                requiredCount = 7,
                currentProgress = 3,
                isUnlocked = false,
                tier = "Silver",
                xpReward = 100
            ),
            BadgeItem(
                id = "badge_words_100",
                title = "First 100 Words Learned",
                titleNative = "የመጀመሪያዎቹ 100 ቃላት",
                description = "Learn, practice, and master 100 Horn language vocabulary words",
                iconEmoji = "📚",
                category = "VOCABULARY",
                requiredCount = 100,
                currentProgress = 42,
                isUnlocked = false,
                tier = "Gold",
                xpReward = 150
            ),
            BadgeItem(
                id = "badge_lang_master",
                title = "Language Master",
                titleNative = "የቋንቋ መምህር",
                description = "Complete all advanced curriculum levels in any Horn language",
                iconEmoji = "👑",
                category = "MASTERY",
                requiredCount = 8,
                currentProgress = 3,
                isUnlocked = false,
                tier = "Diamond",
                xpReward = 250
            ),
            BadgeItem(
                id = "badge_fidel_pioneer",
                title = "Fidel Pioneer",
                titleNative = "የፊደል አርበኛ",
                description = "Master the Ethiopic 7-vowel series and phonetic soundboard",
                iconEmoji = "✨",
                category = "CULTURE",
                requiredCount = 1,
                currentProgress = 1,
                isUnlocked = true,
                unlockedAt = System.currentTimeMillis() - 86400000L,
                tier = "Bronze",
                xpReward = 50
            ),
            BadgeItem(
                id = "badge_polyglot",
                title = "Horn Polyglot",
                titleNative = "ባለብዙ ቋንቋ አዋቂ",
                description = "Practice lessons across 3 or more Horn of Africa languages",
                iconEmoji = "🌍",
                category = "MASTERY",
                requiredCount = 3,
                currentProgress = 3,
                isUnlocked = true,
                unlockedAt = System.currentTimeMillis() - 43200000L,
                tier = "Silver",
                xpReward = 100
            ),
            BadgeItem(
                id = "badge_grammar_guru",
                title = "Grammar Guru",
                titleNative = "የሰዋስው ሊቅ",
                description = "Complete lessons covering verb stems, copulas, and noun cases",
                iconEmoji = "🧠",
                category = "GRAMMAR",
                requiredCount = 5,
                currentProgress = 2,
                isUnlocked = false,
                tier = "Gold",
                xpReward = 120
            ),
            BadgeItem(
                id = "badge_roots_scholar",
                title = "Leslau Roots Explorer",
                titleNative = "የሥርወ-ቃል ተመራማሪ",
                description = "Inspect and study 10 comparative Semitic roots in Ge'ez Lexicon",
                iconEmoji = "📜",
                category = "CULTURE",
                requiredCount = 10,
                currentProgress = 8,
                isUnlocked = false,
                tier = "Gold",
                xpReward = 150
            ),
            BadgeItem(
                id = "badge_goal_crusher",
                title = "Goal Crusher",
                titleNative = "የዕለት ግብ አሸናፊ",
                description = "Hit your chosen daily minutes goal 5 consecutive times",
                iconEmoji = "🎯",
                category = "STREAK",
                requiredCount = 5,
                currentProgress = 2,
                isUnlocked = false,
                tier = "Silver",
                xpReward = 80
            )
        )
    }

    private fun getEnglishLessons(): List<Lesson> {
        return listOf(
            Lesson(
                id = "english_1_1",
                languageId = "english",
                levelNumber = 1,
                categoryName = "English Foundations",
                title = "1. Greetings & Essential Introductions",
                description = "Master international greetings and common conversational phrases with Horn language translations.",
                iconName = "language",
                questions = listOf(
                    Question(
                        id = "q_en_1",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "How do you translate 'Welcome' into Amharic?",
                        promptTranslations = mapOf(
                            "amharic" to "የእንግሊዝኛውን ቃል 'Welcome' ወደ አማርኛ ተርጉም፦",
                            "geez" to "ተርጉም 'Welcome' በነቢብ፦"
                        ),
                        targetWordOrPhrase = "Welcome",
                        targetTranslations = mapOf(
                            "amharic" to "እንኳን ደህና መጡ",
                            "geez" to "በሰላም መጻእከ",
                            "tigrinya" to "እንቋዕ ብደሓን መጻእኩም",
                            "oromifa" to "Baga nagaan dhuftan"
                        ),
                        phoneticTransliteration = "wel-kəm",
                        options = listOf("እንኳን ደህና መጡ", "ደህና ሁን", "አመሰግናለሁ", "እባክህ"),
                        optionsTranslations = mapOf(
                            "english" to listOf("Welcome", "Goodbye", "Thank you", "Please")
                        ),
                        correctAnswerIndex = 0,
                        culturalTip = "'Welcome' is universal hospitality in English, matching 'እንኳን ደህና መጡ' in Ethiopian culture."
                    ),
                    Question(
                        id = "q_en_2",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is the English word for 'ውሃ' (Water / ማይ / Bishaan)?",
                        promptTranslations = mapOf(
                            "amharic" to "የ 'ውሃ' የእንግሊዝኛ ቃል ምንድን ነው?",
                            "geez" to "የ 'ማይ' የእንግሊዝኛ ቃል ምንድን ነው?"
                        ),
                        targetWordOrPhrase = "ውሃ",
                        targetTranslations = mapOf(
                            "english" to "Water",
                            "geez" to "ማይ",
                            "tigrinya" to "ማይ",
                            "oromifa" to "Bishaan"
                        ),
                        phoneticTransliteration = "wuha",
                        options = listOf("Water", "Bread", "Milk", "Tea"),
                        optionsTranslations = mapOf(
                            "amharic" to listOf("ውሃ (Water)", "ዳቦ (Bread)", "ወተት (Milk)", "ሻይ (Tea)")
                        ),
                        correctAnswerIndex = 0,
                        isViceVersa = true
                    )
                )
            ),
            Lesson(
                id = "english_1_2",
                languageId = "english",
                levelNumber = 2,
                categoryName = "Daily Life & Dining",
                title = "2. Food, Family & Market Phrases",
                description = "Learn English terms for dining, family members, and polite market transactions.",
                iconName = "restaurant",
                questions = listOf(
                    Question(
                        id = "q_en_3",
                        type = QuestionType.MULTIPLE_CHOICE,
                        prompt = "What is 'Thank you' in Amharic?",
                        promptTranslations = mapOf(
                            "amharic" to "'Thank you' በአማርኛ ምን ይባላል?",
                            "tigrinya" to "'Thank you' ብትግርኛ እንታይ ይበሃል?"
                        ),
                        targetWordOrPhrase = "Thank you",
                        targetTranslations = mapOf(
                            "amharic" to "አመሰግናለሁ",
                            "geez" to "አእኩቶት",
                            "tigrinya" to "የቐንየለይ"
                        ),
                        phoneticTransliteration = "thank yoo",
                        options = listOf("አመሰግናለሁ", "ሰላም", "ደህና ሁን", "ይቅርታ"),
                        optionsTranslations = mapOf(
                            "english" to listOf("Thank you", "Peace/Hello", "Goodbye", "Sorry")
                        ),
                        correctAnswerIndex = 0
                    )
                )
            )
        )
    }
}
