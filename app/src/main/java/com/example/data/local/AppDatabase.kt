package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.*
import com.example.data.local.entities.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserProgressEntity::class,
        VocabularyItemEntity::class,
        DictionaryEntryEntity::class,
        LessonProgressEntity::class,
        BadgeEntity::class,
        CachedLessonEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userProgressDao(): UserProgressDao
    abstract fun vocabularyDao(): VocabularyDao
    abstract fun dictionaryDao(): DictionaryDao
    abstract fun lessonProgressDao(): LessonProgressDao
    abstract fun badgeDao(): BadgeDao
    abstract fun cachedLessonDao(): CachedLessonDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "horn_learn_database.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Prepopulate default dataset
                            CoroutineScope(Dispatchers.IO).launch {
                                val database = getInstance(context)
                                database.prepopulateDefaults()
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    suspend fun prepopulateDefaults() {
        // 1. Initial User Progress with Daily Learning Goal
        userProgressDao().insertOrUpdate(
            UserProgressEntity(
                id = 1,
                selectedLanguageId = "amharic",
                streakDays = 3,
                hearts = 5,
                maxHearts = 5,
                gems = 150,
                totalXp = 350,
                dailyGoalMinutes = 15,
                minutesPracticedToday = 8,
                wordsLearnedCount = 42,
                dailyGoalLessonsTarget = 2,
                dailyLessonsCompletedToday = 1
            )
        )

        // 2. Prepopulate Badges Module
        val defaultBadges = listOf(
            BadgeEntity(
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
            BadgeEntity(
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
            BadgeEntity(
                id = "badge_lang_master",
                title = "Language Master",
                titleNative = "የቋንቋ መምህር",
                description = "Complete all advanced curriculum levels in any Horn language",
                iconEmoji = "👑",
                category = "MASTERY",
                requiredCount = 6,
                currentProgress = 3,
                isUnlocked = false,
                tier = "Diamond",
                xpReward = 250
            ),
            BadgeEntity(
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
            BadgeEntity(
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
            BadgeEntity(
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
            BadgeEntity(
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
            BadgeEntity(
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
        badgeDao().insertAll(defaultBadges)

        // 2. Initial Completed Lessons
        lessonProgressDao().markLessonCompleted(
            LessonProgressEntity("amharic_1_1", "amharic", true, 100, 3)
        )
        lessonProgressDao().markLessonCompleted(
            LessonProgressEntity("geez_1_1", "geez", true, 100, 3)
        )
        lessonProgressDao().markLessonCompleted(
            LessonProgressEntity("oromifa_1_1", "oromifa", true, 100, 3)
        )

        // 3. Prepopulate Core Vocabulary Lists for Supported Languages
        val vocabList = listOf(
            // Amharic
            VocabularyItemEntity("am_1", "amharic", "ሰላም", "Selam", "Peace / Hello", "Greeting", "Basics", "ሰላም! እንዴት ነህ?", "Hello! How are you?"),
            VocabularyItemEntity("am_2", "amharic", "አመሰግናለሁ", "Ameseginalehu", "Thank you", "Phrase", "Basics", "በጣም አመሰግናለሁ!", "Thank you very much!"),
            VocabularyItemEntity("am_3", "amharic", "መጽሐፍ", "Metṣ’ḥäf", "Book", "Noun", "Education", "መጽሐፍ እያነበብኩ ነው", "I am reading a book"),
            VocabularyItemEntity("am_4", "amharic", "ውሃ", "Wuha", "Water", "Noun", "Food", "ውሃ መጠጣት እፈልጋለሁ", "I want to drink water"),
            VocabularyItemEntity("am_5", "amharic", "ቡና", "Buna", "Coffee", "Noun", "Culture", "ኢትዮጵያዊ ቡና", "Ethiopian coffee"),

            // Amharic Grammar & Extended Vocabulary
            VocabularyItemEntity("am_6", "amharic", "ሰበረ", "Säbbärä", "He broke (Past Verb)", "Verb", "Grammar", "ሰበርኩ - I broke", "ሰበረው - He broke it"),
            VocabularyItemEntity("am_7", "amharic", "ነው", "New", "Is / He is (Copula)", "Phrase", "Grammar", "ይህ ትክክል ነው", "This is correct"),
            VocabularyItemEntity("am_8", "amharic", "ናት", "Nat", "She is (Feminine Copula)", "Phrase", "Grammar", "እሷ ተማሪ ናት", "She is a student"),
            VocabularyItemEntity("am_9", "amharic", "ቤቱ", "Betu", "The house (Definite Masculine)", "Noun", "Grammar", "ቤቱ ትልቅ ነው", "The house is big"),
            VocabularyItemEntity("am_10", "amharic", "ረዳኝ", "Rädañ", "He helped me (Object Suffix)", "Verb", "Grammar", "ጓደኛዬ ረዳኝ", "My friend helped me"),
            VocabularyItemEntity("am_11", "amharic", "ስንት ነው?", "Sənt new?", "How much is it?", "Phrase", "Market", "ኪሎው ስንት ነው?", "How much is the kilo?"),
            VocabularyItemEntity("am_12", "amharic", "እንጀራ", "Injera", "Fermented sourdough flatbread", "Noun", "Food", "እንጀራ በሽሮ", "Injera with shiro"),
            VocabularyItemEntity("am_13", "amharic", "አባት", "Abbat", "Father", "Noun", "Family", "አባቴ አስተማሪ ነው", "My father is a teacher"),
            VocabularyItemEntity("am_14", "amharic", "እናት", "Ənnat", "Mother", "Noun", "Family", "እናት ውድ ናት", "Mother is precious"),

            // Ge'ez
            VocabularyItemEntity("gz_1", "geez", "ሰላም", "Sälam", "Peace be upon you", "Greeting", "Liturgical", "ሰላም ለከ", "Peace be upon you"),
            VocabularyItemEntity("gz_2", "geez", "እግዚአብሔር", "‘əgzī’abḥēr", "God / Lord", "Noun", "Liturgical", "እግዚአብሔር ብርሃንየ", "The Lord is my light"),
            VocabularyItemEntity("gz_3", "geez", "ንጉሥ", "Nəguś", "King / Sovereign", "Noun", "Basics", "ንጉሠ ነገሥት", "King of Kings"),
            VocabularyItemEntity("gz_4", "geez", "ቀተለ", "Qätälä", "He conquered / killed", "Verb", "Verbs", "ቀተለ ፀሮ", "He conquered his enemy"),
            VocabularyItemEntity("gz_5", "geez", "ማይ", "May", "Water of life", "Noun", "Nature", "ማይ ሕይወት", "Water of life"),

            // Afaan Oromoo Grammar & Extended Vocabulary
            VocabularyItemEntity("or_1", "oromifa", "Nagaa", "Na-gaa", "Peace / Hello", "Greeting", "Basics", "Nagaa, akkam jirta?", "Peace, how are you?"),
            VocabularyItemEntity("or_2", "oromifa", "Galatoomaa", "Ga-la-too-maa", "Thank you", "Phrase", "Basics", "Guddaa galatoomaa!", "Thank you very much!"),
            VocabularyItemEntity("or_3", "oromifa", "Bishaan", "Bi-shaan", "Water", "Noun", "Food", "Bishaan dhuguun gaariidha", "Drinking water is good"),
            VocabularyItemEntity("or_4", "oromifa", "Kitaaba", "Ki-taa-ba", "Book", "Noun", "Education", "Kitaaba kana dubbisi", "Read this book"),
            VocabularyItemEntity("or_5", "oromifa", "Jaalala", "Jaa-la-la", "Love", "Noun", "Emotions", "Jaalalli hunda caala", "Love is above all"),
            VocabularyItemEntity("or_6", "oromifa", "Namichi", "Na-mi-chi", "The man (Subject Nominative)", "Noun", "Grammar", "Namichi dhufe", "The man came"),
            VocabularyItemEntity("or_7", "oromifa", "Kitaabni", "Ki-taab-ni", "The book (Subject Nominative)", "Noun", "Grammar", "Kitaabni minjaala irra jira", "The book is on the table"),
            VocabularyItemEntity("or_8", "oromifa", "Nan deema", "Nan dee-ma", "I am going (Verb Focus)", "Phrase", "Grammar", "Gara mana koo nan deema", "I am going to my house"),
            VocabularyItemEntity("or_9", "oromifa", "Deemne", "Deem-ne", "We went (1st Plural Past)", "Verb", "Grammar", "Kaleessa magaalaa deemne", "We went to town yesterday"),
            VocabularyItemEntity("or_10", "oromifa", "Buna Qalaa", "Bu-na Qa-laa", "Ceremonial butter coffee", "Noun", "Culture", "Buna qalaa dhandhami", "Taste the ceremonial coffee"),
            VocabularyItemEntity("or_11", "oromifa", "Meeqa?", "Mee-qa?", "How much / How many?", "Phrase", "Market", "Gatiin isaa meeqa?", "How much is its price?"),
            VocabularyItemEntity("or_12", "oromifa", "Abbaa", "Ab-baa", "Father", "Noun", "Family", "Abbaan koo na gargaare", "My father helped me"),
            VocabularyItemEntity("or_13", "oromifa", "Haadha", "Haa-dha", "Mother", "Noun", "Family", "Haati koo eebba qabdi", "My mother has blessing"),

            // Tigrinya Grammar & Extended Vocabulary
            VocabularyItemEntity("ti_1", "tigrinya", "ሰላም", "Sälam", "Hello / Peace", "Greeting", "Basics", "ሰላም! ከመይ አለኻ?", "Hello! How are you?"),
            VocabularyItemEntity("ti_2", "tigrinya", "የቐንየለይ", "Yäqänyäläy", "Thank you", "Phrase", "Basics", "ብጣዕሚ የቐንየለይ!", "Thank you so much!"),
            VocabularyItemEntity("ti_3", "tigrinya", "ማይ", "May", "Water", "Noun", "Food", "ማይ ክሰቲ ደልየ", "I want to drink water"),
            VocabularyItemEntity("ti_4", "tigrinya", "መጽሐፍ", "Mätṣ’ḥäf", "Book", "Noun", "Education", "መጽሐፍ የንብብ አለኹ", "I am reading a book"),
            VocabularyItemEntity("ti_5", "tigrinya", "ፍቅሪ", "Fiqri", "Love", "Noun", "Emotions", "ዓቢ ፍቅሪ", "Great love"),
            VocabularyItemEntity("ti_6", "tigrinya", "እዩ", "‘Əyu", "He / It is (Affirmative Copula)", "Phrase", "Grammar", "ንሱ መምህር እዩ", "He is a teacher"),
            VocabularyItemEntity("ti_7", "tigrinya", "እያ", "‘Əya", "She is (Feminine Copula)", "Phrase", "Grammar", "ንሳ ሓኪም እያ", "She is a doctor"),
            VocabularyItemEntity("ti_8", "tigrinya", "እየ", "‘Əyyä", "I am (1st Person Copula)", "Phrase", "Grammar", "ኣነ ተማሃራይ እየ", "I am a student"),
            VocabularyItemEntity("ti_9", "tigrinya", "ኣይከድኩን", "‘Ay-käd-kun", "I did not go (Negation)", "Verb", "Grammar", "ትማሊ ኣይከድኩን", "I did not go yesterday"),
            VocabularyItemEntity("ti_10", "tigrinya", "ኣይፈልጥን", "‘Ay-fäl-t'ən", "I do not know", "Phrase", "Grammar", "ኣነ ኣይፈልጥን", "I do not know"),
            VocabularyItemEntity("ti_11", "tigrinya", "ጣይታ", "T'ayta", "Fermented sourdough flatbread", "Noun", "Food", "ጣይታ ምስ ጸብሒ", "Injera with stew"),
            VocabularyItemEntity("ti_12", "tigrinya", "ክንደይ እዩ?", "Kəndäy ‘əyu?", "How much is it?", "Phrase", "Market", "ዋጋኡ ክንደይ እዩ?", "What is its price?"),
            VocabularyItemEntity("ti_13", "tigrinya", "ኣቦ", "‘Abbo", "Father", "Noun", "Family", "ኣቦይ መጺኡ", "My father has come"),
            VocabularyItemEntity("ti_14", "tigrinya", "ኣደ", "‘Addä", "Mother", "Noun", "Family", "ኣደይ ፍቅርቲ እያ", "My mother is beloved"),

            // Somali
            VocabularyItemEntity("so_1", "somali", "Iska warran", "Is-ka war-ran", "Hello / What's up", "Greeting", "Basics", "Iska warran sxb?", "What's up friend?"),
            VocabularyItemEntity("so_2", "somali", "Mahadsanid", "Ma-had-sa-nid", "Thank you", "Phrase", "Basics", "Waad mahadsan tahay!", "You are thanked!"),
            VocabularyItemEntity("so_3", "somali", "Biyo", "Bi-yo", "Water", "Noun", "Food", "Biyo ley sii fadlan", "Give me water please"),
            VocabularyItemEntity("so_4", "somali", "Buug", "Buug", "Book", "Noun", "Education", "Buuggan wuu wanaagsan yahay", "This book is good"),
            VocabularyItemEntity("so_5", "somali", "Jaceyl", "Ja-ceyl", "Love", "Noun", "Emotions", "Jaceylku wuxuu siiyaa xornimo", "Love gives freedom")
        )
        vocabularyDao().insertAll(vocabList)

        // 4. Prepopulate Inter-Language & Ge'ez Comparative Dictionary
        val dictList = listOf(
            DictionaryEntryEntity(
                id = "dict_hello",
                englishWord = "Hello / Peace",
                partOfSpeech = "Greeting",
                category = "Basics",
                geezRoot = "√ ሰ-ለ-መ (s-l-m)",
                comparativeNotes = "Leslau (1987) p. 501: Ge'ez 'ሰላም' (sälam); Tigrinya 'ሰላም', Amharic 'ሰላም'. Cognate with Arabic salām, Hebrew shālōm.",
                referenceSource = "Wolf Leslau / Abyssinica",
                amharicText = "ሰላም", amharicPhonetic = "Selam",
                geezText = "ሰላም", geezPhonetic = "Sälam",
                oromifaText = "Nagaa / Akkam", oromifaPhonetic = "Na-gaa",
                tigrinyaText = "ሰላም", tigrinyaPhonetic = "Sälam",
                somaliText = "Iska warran / Nabad", somaliPhonetic = "Iska warran"
            ),
            DictionaryEntryEntity(
                id = "dict_thankyou",
                englishWord = "Thank you",
                partOfSpeech = "Phrase",
                category = "Basics",
                geezRoot = "√ አ-ከ-ተ (‘-k-t)",
                comparativeNotes = "Leslau (1987) p. 11: Ge'ez 'አእኮተ' (to give thanks) -> 'አእኩቶት'. Amharic uses root √ መ-ሰ-ገ-ነ ('አመሰገነ'). Tigrinya uses root √ ቐ-ነ-የ ('የቐንየለይ').",
                referenceSource = "Leslau / Abyssinica",
                amharicText = "አመሰግናለሁ", amharicPhonetic = "Ameseginalehu",
                geezText = "አእኩቶት", geezPhonetic = "‘A'əkutot",
                oromifaText = "Galatoomaa", oromifaPhonetic = "Ga-la-too-maa",
                tigrinyaText = "የቐንየለይ", tigrinyaPhonetic = "Yäqänyäläy",
                somaliText = "Mahadsanid", somaliPhonetic = "Ma-had-sa-nid"
            ),
            DictionaryEntryEntity(
                id = "dict_water",
                englishWord = "Water",
                partOfSpeech = "Noun",
                category = "Food & Drink",
                geezRoot = "√ ማ-ይ (m-y)",
                comparativeNotes = "Leslau (1987) p. 375: Classical Semitic root in Ge'ez (ማይ) and Tigrinya (ማይ). Cognate with Arabic mā', Hebrew mayim. Shifted to 'ውሃ' in Amharic.",
                referenceSource = "Leslau / geezorg data",
                amharicText = "ውሃ", amharicPhonetic = "Wuha",
                geezText = "ማይ", geezPhonetic = "May",
                oromifaText = "Bishaan", oromifaPhonetic = "Bi-shaan",
                tigrinyaText = "ማይ", tigrinyaPhonetic = "May",
                somaliText = "Biyo", somaliPhonetic = "Bi-yo"
            ),
            DictionaryEntryEntity(
                id = "dict_book",
                englishWord = "Book",
                partOfSpeech = "Noun",
                category = "Education",
                geezRoot = "√ ጸ-ሐ-ፈ (ṣ-ḥ-f)",
                comparativeNotes = "Leslau (1987) p. 553: Noun from verb 'ጸሐፈ' (to write). Shared across Ge'ez, Tigrinya, and Amharic. Arabic saḥīfah.",
                referenceSource = "Leslau / Abyssinica",
                amharicText = "መጽሐፍ", amharicPhonetic = "Metṣ’ḥäf",
                geezText = "መጽሐፍ", geezPhonetic = "Mätṣ’ḥäf",
                oromifaText = "Kitaaba", oromifaPhonetic = "Ki-taa-ba",
                tigrinyaText = "መጽሐፍ", tigrinyaPhonetic = "Mätṣ’ḥäf",
                somaliText = "Buug", somaliPhonetic = "Buug"
            ),
            DictionaryEntryEntity(
                id = "dict_god",
                englishWord = "God / Supreme Lord",
                partOfSpeech = "Noun",
                category = "Liturgical",
                geezRoot = "√ እ-ግ-ዚ-እ (‘-g-z-’)",
                comparativeNotes = "Leslau (1987) p. 16: Compound of 'እግዚእ' (lord, sovereign) and 'ብሔር' (country, world).",
                referenceSource = "Leslau / Mazgaba Qalat",
                amharicText = "እግዚአብሔር", amharicPhonetic = "‘əgzī’abḥēr",
                geezText = "እግዚአብሔር", geezPhonetic = "‘əgzī’abḥēr",
                oromifaText = "Waaqayyo", oromifaPhonetic = "Waa-qay-yo",
                tigrinyaText = "እግዚአብሔር", tigrinyaPhonetic = "‘əgzī’abḥēr",
                somaliText = "Ilaah / Eebbe", somaliPhonetic = "I-laah"
            ),
            DictionaryEntryEntity(
                id = "dict_king",
                englishWord = "King / Sovereign",
                partOfSpeech = "Noun",
                category = "Basics",
                geezRoot = "√ ነ-ገ-ሠ (n-g-ś)",
                comparativeNotes = "Leslau (1987) p. 391: Epigraphic South Arabian ngśy (prince, ruler). Ge'ez 'ንጉሥ', Tigrinya 'ንጉስ', Amharic 'ንጉሥ'.",
                referenceSource = "Leslau / geezorg data",
                amharicText = "ንጉሥ", amharicPhonetic = "Nəguś",
                geezText = "ንጉሥ", geezPhonetic = "Nəguś",
                oromifaText = "Mootii", oromifaPhonetic = "Moo-tii",
                tigrinyaText = "ንጉስ", tigrinyaPhonetic = "Nəgus",
                somaliText = "Boqor", somaliPhonetic = "Bo-qor"
            ),
            DictionaryEntryEntity(
                id = "dict_kill",
                englishWord = "He conquered / killed (Verb)",
                partOfSpeech = "Verb",
                category = "Verbs",
                geezRoot = "√ ቀ-ተ-ለ (q-t-l)",
                comparativeNotes = "Leslau (1987) p. 450; Lambdin p. 19: The classical paradigm verb in Semitic linguistics. Arabic qatala, Hebrew qāṭal.",
                referenceSource = "Leslau / Lambdin Ge'ez Study",
                amharicText = "ገደለ", amharicPhonetic = "Gäddälä",
                geezText = "ቀተለ", geezPhonetic = "Qätälä",
                oromifaText = "Ajjeese", oromifaPhonetic = "Aj-jee-se",
                tigrinyaText = "ቀተለ", tigrinyaPhonetic = "Qätälä",
                somaliText = "Diley", somaliPhonetic = "Di-ley"
            ),
            DictionaryEntryEntity(
                id = "dict_go",
                englishWord = "He went / walked (Verb)",
                partOfSpeech = "Verb",
                category = "Verbs",
                geezRoot = "√ ሖ-ረ (ḥ-w-r)",
                comparativeNotes = "Leslau (1987) p. 248: Root √ ḥ-w-r. Arabic ḥāra (to turn, return). Preserved in Tigrinya and classical liturgical hymns.",
                referenceSource = "Leslau / geezorg data",
                amharicText = "ሄደ", amharicPhonetic = "Hedä",
                geezText = "ሖረ", geezPhonetic = "Ḥorä",
                oromifaText = "Deeme", oromifaPhonetic = "Dee-me",
                tigrinyaText = "ከደ / ሖረ", tigrinyaPhonetic = "Kädä / Ḥorä",
                somaliText = "Tagey", somaliPhonetic = "Ta-gey"
            )
        )
        dictionaryDao().insertAll(dictList)

        // 5. Prepopulate Cached Lessons for Offline Access
        val initialCachedLessons = listOf(
            CachedLessonEntity(
                id = "amharic_1_1",
                languageId = "amharic",
                levelNumber = 1,
                categoryName = "Fidel Basics",
                title = "1. Introduction to Fidel (ሀ, ለ, መ)",
                description = "Learn the first three primary consonants of the Ge'ez abugida and their standard forms.",
                grammarExplanation = "Ethiopic is an abugida where each consonant character inherently contains the 'ä' vowel (1st order). Adding modifications creates the other 6 vowel orders.",
                xpReward = 20,
                gemReward = 5
            ),
            CachedLessonEntity(
                id = "amharic_1_2",
                languageId = "amharic",
                levelNumber = 1,
                categoryName = "Greetings & Polite Speech",
                title = "2. Greetings & Salutations (ሰላም)",
                description = "Master essential polite greetings in Amharic, including gender-specific forms (Endemen neh / nesh).",
                grammarExplanation = "In Amharic, 2nd person greetings distinguish male ('neh') and female ('nesh'), and plural/polite ('nawot').",
                xpReward = 25,
                gemReward = 5
            ),
            CachedLessonEntity(
                id = "amharic_2_1",
                languageId = "amharic",
                levelNumber = 2,
                categoryName = "Verb Conjugation",
                title = "3. Present & Copula Verbs (ነኝ, ነው)",
                description = "Learn the Amharic copula 'to be' and basic subject pronouns.",
                grammarExplanation = "Amharic is an SOV (Subject-Object-Verb) language. The verb always appears at the end of the clause.",
                xpReward = 30,
                gemReward = 8
            ),
            CachedLessonEntity(
                id = "geez_1_1",
                languageId = "geez",
                levelNumber = 1,
                categoryName = "Classical Abugida",
                title = "1. Classical Ge'ez Alphabet & Vowels",
                description = "Study the 26 classical consonants and the 7 vocalic vowel orders.",
                grammarExplanation = "Ge'ez has strictly preserved Semitic guttural phonemes (ሀ, ሐ, ኀ, ዐ, አ) and emphatic consonants.",
                xpReward = 25,
                gemReward = 6
            ),
            CachedLessonEntity(
                id = "geez_1_2",
                languageId = "geez",
                levelNumber = 1,
                categoryName = "Liturgical Greetings",
                title = "2. Ancient Greetings & Blessings",
                description = "Learn classical greetings like 'ሰላም ለኪ' (Salām laki) and 'እግዚአብሔር ምስሌከ'.",
                grammarExplanation = "Ge'ez uses prepositions 'ለ-' (to/for) and 'ምስለ-' (with) suffixed with pronominal clitics.",
                xpReward = 25,
                gemReward = 6
            ),
            CachedLessonEntity(
                id = "oromifa_1_1",
                languageId = "oromifa",
                levelNumber = 1,
                categoryName = "Qubee Alphabet",
                title = "1. Qubee Basics & Long Vowels",
                description = "Learn the Latin-based Qubee writing system and vowel lengthening (aa, ee, ii, oo, uu).",
                grammarExplanation = "Afaan Oromoo uses double vowels to denote long phonemic vowels, which change word meanings.",
                xpReward = 20,
                gemReward = 5
            ),
            CachedLessonEntity(
                id = "oromifa_1_2",
                languageId = "oromifa",
                levelNumber = 1,
                categoryName = "Greetings",
                title = "2. Daily Greetings (Akkam)",
                description = "Master common Oromo greetings like 'Akkam jirtu' and 'Nagaan bulaa'.",
                grammarExplanation = "'Jirtu' is the plural/respectful form of 'jirta' (male) or 'jirta' (female).",
                xpReward = 25,
                gemReward = 5
            ),
            CachedLessonEntity(
                id = "tigrinya_1_1",
                languageId = "tigrinya",
                levelNumber = 1,
                categoryName = "Fidel Nuances",
                title = "1. Tigrinya Fidel & Guttural Sounds",
                description = "Learn Tigrinya's unique letters (ቀ, ቐ, ኸ) and distinct pronunciation.",
                grammarExplanation = "Tigrinya distinguishes spirantized forms like ቐ (qha) and ኸ (kha) not found in modern standard Amharic.",
                xpReward = 25,
                gemReward = 5
            ),
            CachedLessonEntity(
                id = "somali_1_1",
                languageId = "somali",
                levelNumber = 1,
                categoryName = "Somali Script",
                title = "1. Somali Latin Script & Pharyngeals",
                description = "Understand the Somali orthography, including 'C' (voiced pharyngeal) and 'X' (voiceless pharyngeal).",
                grammarExplanation = "'X' corresponds to Arabic /ḥ/ and 'C' to Arabic /'ayn/.",
                xpReward = 25,
                gemReward = 5
            )
        )
        cachedLessonDao().insertAll(initialCachedLessons)
    }
}
