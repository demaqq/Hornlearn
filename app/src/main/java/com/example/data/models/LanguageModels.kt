package com.example.data.models

enum class HornLanguage(
    val id: String,
    val englishName: String,
    val nativeName: String,
    val scriptType: ScriptType,
    val flagEmoji: String,
    val primaryColorHex: Long,
    val description: String
) {
    AMHARIC(
        id = "amharic",
        englishName = "Amharic",
        nativeName = "አማርኛ",
        scriptType = ScriptType.ETHIOPIC,
        flagEmoji = "🇪🇹",
        primaryColorHex = 0xFF00875A, // Emerald Green
        description = "Official working language of Ethiopia, written in the Ethiopic Fidel script."
    ),
    GEEZ(
        id = "geez",
        englishName = "Ge'ez",
        nativeName = "ግዕዝ",
        scriptType = ScriptType.ETHIOPIC,
        flagEmoji = "📜",
        primaryColorHex = 0xFFFFAB00, // Ancient Gold
        description = "Ancient classical and liturgical language, mother of the Ethiopic Fidel script."
    ),
    OROMIFA(
        id = "oromifa",
        englishName = "Afaan Oromoo",
        nativeName = "Afaan Oromoo",
        scriptType = ScriptType.LATIN,
        flagEmoji = "🌳",
        primaryColorHex = 0xFF36B37E, // Forest Green
        description = "Cushitic language spoken by millions across the Horn, written in Qubee script."
    ),
    TIGRINYA(
        id = "tigrinya",
        englishName = "Tigrinya",
        nativeName = "ትግርኛ",
        scriptType = ScriptType.ETHIOPIC,
        flagEmoji = "🇪🇷",
        primaryColorHex = 0xFFDE350B, // Crimson Red
        description = "Semitic language of Eritrea and Tigray, rich in literature and Fidel script."
    ),
    SOMALI(
        id = "somali",
        englishName = "Somali",
        nativeName = "Af-Soomaali",
        scriptType = ScriptType.LATIN,
        flagEmoji = "🇸🇴",
        primaryColorHex = 0xFF00B8D9, // Ocean Blue
        description = "Cushitic language spoken across Somalia, Djibouti, and Eastern Ethiopia."
    ),
    ENGLISH(
        id = "english",
        englishName = "English",
        nativeName = "English",
        scriptType = ScriptType.LATIN,
        flagEmoji = "🇬🇧",
        primaryColorHex = 0xFF1976D2, // Royal Blue
        description = "Global international language for comparative study and bilingual translation."
    )
}

enum class ScriptType {
    ETHIOPIC, // Fidel (ሀ, ሁ, ሂ...)
    LATIN     // Qubee / Somali Latin
}

enum class GameType {
    FIDEL_MATCHER,
    WORD_BLITZ,
    MEMORY_PAIRS,
    SENTENCE_BUILDER
}

data class FidelCharacter(
    val baseGlyph: String, // e.g. "ሀ"
    val series: List<FidelVowelOrder> // 1st to 7th order: ä, u, i, a, e, ə, o
)

data class FidelVowelOrder(
    val glyph: String,       // e.g. "ሀ", "ሁ", "ሂ", "ሃ", "ሄ", "ህ", "ሆ"
    val orderIndex: Int,      // 1 to 7
    val phonetic: String,     // "hä", "hu", "hi", "ha", "he", "hə", "ho"
    val sampleWord: String = "",
    val sampleMeaning: String = ""
)

enum class ProficiencyTier(
    val title: String,
    val subtitle: String,
    val badgeIcon: String,
    val colorHex: Long,
    val levelCode: String
) {
    BEGINNER("Beginner (መሰረታዊ)", "Foundations, Script, Phonetics & Core Vocabulary", "🌱", 0xFF00875A, "A1-A2"),
    INTERMEDIATE("Intermediate (መካከለኛ)", "Sentence Syntax, Verb Conjugations & Daily Life", "🌿", 0xFFD97706, "B1-B2"),
    ADVANCED("Advanced (ከፍተኛ / ሊቅ)", "Complex Clauses, Classical Literature, Wax & Gold", "🏛️", 0xFF7C3AED, "C1-C2")
}

data class CurriculumUnit(
    val id: String,
    val unitNumber: Int,
    val title: String,
    val amharicTitle: String,
    val description: String,
    val tier: ProficiencyTier,
    val iconEmoji: String,
    val lessons: List<Lesson>
)

data class Lesson(
    val id: String,
    val languageId: String,
    val levelNumber: Int,
    val categoryName: String,
    val title: String,
    val description: String,
    val iconName: String, // Material icon indicator
    val xpReward: Int = 20,
    val gemReward: Int = 5,
    val questions: List<Question>,
    val tier: ProficiencyTier = ProficiencyTier.BEGINNER,
    val unitId: String = "unit_1",
    val grammarFocus: String = "",
    val estimatedMinutes: Int = 5
)

enum class QuestionType {
    MULTIPLE_CHOICE,
    FIDEL_RECOGNITION,
    WORD_MATCH,
    SENTENCE_BUILD
}

data class Question(
    val id: String,
    val type: QuestionType,
    val prompt: String,
    val promptTranslations: Map<String, String> = emptyMap(),
    val targetWordOrPhrase: String = "",
    val targetTranslations: Map<String, String> = emptyMap(),
    val phoneticTransliteration: String = "",
    val options: List<String>,
    val optionsTranslations: Map<String, List<String>> = emptyMap(),
    val correctAnswerIndex: Int,
    val sentenceParts: List<String> = emptyList(), // For SENTENCE_BUILD
    val correctSentenceOrder: List<Int> = emptyList(), // For SENTENCE_BUILD
    val culturalTip: String? = null,
    val culturalTipTranslations: Map<String, String> = emptyMap(),
    val isViceVersa: Boolean = false
)

data class DictionaryTranslation(
    val nativeText: String,
    val phonetic: String,
    val scriptType: ScriptType,
    val exampleSentenceNative: String = "",
    val exampleSentenceEnglish: String = ""
)

data class DictionaryEntry(
    val id: String,
    val englishWord: String,
    val partOfSpeech: String, // Noun, Verb, Adjective, Phrase, Greeting, Number
    val category: String,     // Basics, Food, Family, Numbers, Travel, Market, Nature, Liturgical, Verbs
    val translations: Map<String, DictionaryTranslation>, // languageId -> translation
    val isBookmarked: Boolean = false,
    val geezRoot: String? = null,             // e.g. "√ ሰ-ለ-መ (s-l-m)"
    val comparativeNotes: String? = null,    // Leslau-style comparative Semitic / Ethiopic notes
    val referenceSource: String? = null      // "Leslau (1987) / Abyssinica / geezorg"
)

data class GeezReferenceItem(
    val id: String,
    val title: String,
    val amharicTitle: String,
    val authorOrPublisher: String,
    val yearOrEdition: String,
    val webUrl: String,
    val description: String,
    val keyFeatures: List<String>,
    val sampleEntryText: String,
    val badgeLabel: String
)

data class UserProgress(
    val streakDays: Int = 3,
    val hearts: Int = 5,
    val maxHearts: Int = 5,
    val gems: Int = 150,
    val totalXp: Int = 350,
    val completedLessonIds: Set<String> = setOf("amharic_1_1", "geez_1_1", "oromifa_1_1"),
    val bookmarkedWordIds: Set<String> = emptySet(),
    val fidelMasterHighScore: Int = 0,
    val wordBlitzHighScore: Int = 0,
    val memoryPairsHighScore: Int = 0,
    val lastActiveDate: String = "",
    val streakFreezeCount: Int = 2,
    val activeDaysThisWeekMask: Int = 0b0000111, // Mon, Tue, Wed active
    val dailyGoalLessonsTarget: Int = 2,
    val dailyLessonsCompletedToday: Int = 1,
    val dailyGoalMinutes: Int = 15,
    val minutesPracticedToday: Int = 8,
    val wordsLearnedCount: Int = 42
)

data class BadgeItem(
    val id: String,
    val title: String,
    val titleNative: String,
    val description: String,
    val iconEmoji: String,
    val category: String, // STREAK, VOCABULARY, MASTERY, SPEED, GRAMMAR, CULTURE
    val requiredCount: Int,
    val currentProgress: Int,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long = 0L,
    val tier: String = "Bronze", // Bronze, Silver, Gold, Diamond
    val xpReward: Int = 50
)

data class LeaderboardEntry(
    val userId: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val selectedLanguageId: String = "amharic",
    val languageName: String = "Amharic",
    val languageFlag: String = "🇪🇹",
    val totalXp: Int = 0,
    val streakDays: Int = 0,
    val wordsMastered: Int = 0,
    val updatedAt: com.google.firebase.Timestamp? = null
)

// --- ALTERNATIVE METHODOLOGY MODELS (MeloLingua, Babbel, Pimsleur, LingoDeer, Clozemaster) ---

// 1. Graded Parallel Reader & Audio Stories (MeloLingua / Beelinguapp / LingQ style)
data class StoryParagraph(
    val id: String,
    val nativeSentence: String,
    val englishSentence: String,
    val phoneticTransliteration: String,
    val speakerName: String? = null,
    val vocabularyTokens: List<VocabularyToken> = emptyList()
)

data class VocabularyToken(
    val word: String,
    val translation: String,
    val phonetic: String,
    val grammaticalRole: String = ""
)

data class GradedStory(
    val id: String,
    val languageId: String,
    val titleNative: String,
    val titleEnglish: String,
    val cefrLevel: String, // A1 Beginner, A2 Elementary, B1 Intermediate, B2 Upper
    val topicCategory: String, // Folklore, Daily Life, History, Coffee Culture, Travel
    val coverEmoji: String,
    val summary: String,
    val culturalBackground: String,
    val paragraphs: List<StoryParagraph>,
    val comprehensionQuestions: List<Question> = emptyList(),
    val xpReward: Int = 40,
    val estimatedMinutes: Int = 4
)

// 2. Real-Life Conversational Roleplay Dialogues (Babbel / Busuu / Copycat Cafe style)
data class DialogueTurn(
    val id: String,
    val speakerRole: String, // e.g. "Merchant (ሻጭ)", "Customer (ገዢ)", "Barista (አፍዪ)"
    val speakerAvatar: String,
    val nativeText: String,
    val englishText: String,
    val phonetic: String,
    val isUserTurn: Boolean = false,
    val userOptions: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val grammarNote: String? = null
)

data class DialogueScenario(
    val id: String,
    val languageId: String,
    val title: String,
    val titleNative: String,
    val situation: String,
    val settingLocation: String,
    val coverEmoji: String,
    val culturalEtiquetteTip: String,
    val cefrLevel: String,
    val turns: List<DialogueTurn>,
    val xpReward: Int = 35
)

// 3. Spaced Audio Recall & Speaking Immersion (Pimsleur style)
data class PimsleurAudioPrompt(
    val id: String,
    val languageId: String,
    val englishPrompt: String,
    val targetNativeResponse: String,
    val targetPhonetic: String,
    val breakdownPhonetics: List<String>, // syllables or word-by-word buildup
    val recallPauseSeconds: Int = 3,
    val usageContextTip: String
)

// 4. Grammar Rule Matrix & Syntax Breakdown (LingoDeer style)
data class GrammarTopic(
    val id: String,
    val languageId: String,
    val title: String,
    val titleNative: String,
    val cefrLevel: String,
    val coreRuleSummary: String,
    val formulas: List<String>, // e.g. "Subject + Object + Verb (SOV)"
    val examples: List<GrammarExample>,
    val commonMistakesToAvoid: List<String>
)

data class GrammarExample(
    val nativeSentence: String,
    val englishTranslation: String,
    val phonetic: String,
    val breakdown: String
)

// 5. Contextual Cloze Deletion Exercises (Clozemaster style)
data class ClozeSentence(
    val id: String,
    val languageId: String,
    val fullNativeSentence: String,
    val sentenceWithBlank: String, // e.g. "እኔ ቡና _____ እወዳለሁ።"
    val missingWord: String,
    val englishTranslation: String,
    val options: List<String>,
    val correctIndex: Int,
    val grammarExplanation: String
)

// --- HYBRID DATASET & TRIPARTITE PARALLEL CORPUS (AGE ALIGNMENT) ---

enum class CorpusDomain(val label: String, val badgeIcon: String) {
    MODERN_SECULAR("Modern & Literature", "📰"),
    CONVERSATIONAL("Conversational & Daily", "💬"),
    LITURGICAL_BIBLICAL("Classical Liturgical", "📜"),
    SCHOLARLY_GRAMMAR("Grammar & Lexicon", "📚")
}

data class AgeParallelSentence(
    val id: String,
    val geezText: String,
    val amharicText: String,
    val englishText: String,
    val domain: CorpusDomain,
    val sourceReference: String,
    val geezPhonetic: String = "",
    val amharicPhonetic: String = "",
    val linguisticNotes: String? = null
)

// 6. Idioms, Proverbs & Wax/Gold Poetry (ተረትና ምሳሌ / ሰምና ወርቅ)
data class IdiomProverbItem(
    val id: String,
    val languageId: String,
    val nativeText: String,
    val phonetic: String,
    val literalTranslation: String,
    val figurativeMeaning: String,
    val waxMeaning: String? = null, // Sem (Surface Wax)
    val goldMeaning: String? = null, // Werq (Hidden Gold)
    val usageContext: String,
    val category: String, // Wisdom, Relationships, Patience, Caution, Spiritual
    val difficulty: String = "Intermediate"
)

// 7. Comprehensive Linguistic Dimensions (Auditory, Morphology, Syntax, Semantics, Pragmatics, Cultural Context)
enum class LinguisticBranch(
    val title: String,
    val icon: String,
    val definition: String,
    val functionDescription: String
) {
    AUDITORY_PHONOLOGY(
        "Auditory & Phonetics",
        "🔊",
        "The auditory aspects of language, influencing how words are spoken and heard.",
        "Governs speech sound production (ejectives, gutturals), consonant gemination (መጥበቅ), the 7 vowel orders of Fidel, stress, and acoustic auditory perception."
    ),
    MORPHOLOGY(
        "Morphology",
        "🧬",
        "The study of the structure and formation of words.",
        "Analyzes non-concatenative triliteral roots (√C1-C2-C3), derivational prefixes, infixes, suffixes, and internal vowel-pattern templates."
    ),
    SYNTAX(
        "Syntax",
        "📐",
        "The arrangement of words and phrases to create well-formed sentences.",
        "Determines how different parts of speech interact within a sentence (strict SOV word order, construct states, relative clauses, case markers), affecting meaning and clarity."
    ),
    SEMANTICS(
        "Semantics",
        "💡",
        "The study of meaning in language.",
        "Explores denotation, figurative connotations, semantic shifts from classical Ge'ez to modern spoken vernaculars, and lexical fields."
    ),
    PRAGMATICS(
        "Pragmatics",
        "🎭",
        "The study of how context influences the interpretation of meaning.",
        "Examines speech acts, conversational implicature, Ethiopian social politeness (እርስዎ honorifics), indirectness, and situational deference."
    ),
    CULTURAL_CONTEXT(
        "Cultural Context",
        "🏛️",
        "The social and historical background that influences language use.",
        "Shapes idiomatic expressions, slang, Wax and Gold (ሰምና ወርቅ) poetry, coffee ceremony rituals, and the historical evolution of the language, making it unique to its speakers."
    )
}

data class LinguisticDeepDive(
    val id: String,
    val languageId: String,
    val branch: LinguisticBranch,
    val topicTitle: String,
    val nativeTitle: String,
    val coreConcept: String,
    val auditoryOrTechnicalNote: String,
    val practicalApplication: String,
    val examples: List<GrammarExample>,
    val culturalEtiquetteOrHistoricalNote: String? = null
)

// 8. Global Open Source Repositories, Datasets & Archives
data class GlobalRepositoryItem(
    val id: String,
    val title: String,
    val nativeName: String,
    val hostingPlatform: String, // e.g. "Hugging Face", "GitHub", "Hamburg University", "Universal Dependencies", "Mozilla Common Voice", "Leipzig University"
    val languagesCovered: List<String>,
    val primaryDomain: String, // e.g. "Parallel Corpus", "Auditory & Speech", "Syntax Treebank", "Liturgical Manuscripts", "Lexicon", "NLP Models"
    val description: String,
    val urlOrReference: String,
    val linguisticValue: String,
    val licenseOrAccess: String,
    val iconEmoji: String
)





