package com.example.data.repository

import com.example.data.models.*

class AlternativeLearningRepository {

    private val comprehensiveGrammarRepo = ComprehensiveGrammarRepository()
    private val idiomsRepo = IdiomsAndProverbsRepository()
    private val linguisticDimensionsRepo = LinguisticDimensionsRepository()
    private val globalCorporaRepo = GlobalOpenSourceCorporaRepository()

    // 1. Graded Parallel Reader & Audio Stories (MeloLingua / Beelinguapp / LingQ)
    fun getStoriesForLanguage(languageId: String): List<GradedStory> {
        return when (languageId) {
            "amharic" -> getAmharicStories()
            "geez" -> getGeezStories()
            "oromifa" -> getOromoStories()
            "tigrinya" -> getTigrinyaStories()
            "somali" -> getSomaliStories()
            else -> getAmharicStories()
        }
    }

    // 2. Real-Life Conversational Roleplay Dialogues (Babbel / Busuu / Copycat Cafe)
    fun getDialoguesForLanguage(languageId: String): List<DialogueScenario> {
        return when (languageId) {
            "amharic" -> getAmharicDialogues()
            "geez" -> getGeezDialogues()
            "oromifa" -> getOromoDialogues()
            "tigrinya" -> getTigrinyaDialogues()
            "somali" -> getSomaliDialogues()
            else -> getAmharicDialogues()
        }
    }

    // 3. Spaced Audio Recall & Speaking Immersion (Pimsleur)
    fun getAudioPromptsForLanguage(languageId: String): List<PimsleurAudioPrompt> {
        return when (languageId) {
            "amharic" -> getAmharicAudioPrompts()
            "geez" -> getGeezAudioPrompts()
            "oromifa" -> getOromoAudioPrompts()
            "tigrinya" -> getTigrinyaAudioPrompts()
            "somali" -> getSomaliAudioPrompts()
            else -> getAmharicAudioPrompts()
        }
    }

    // 4. Grammar Rule Matrix & Syntax Breakdown (LingoDeer) - Comprehensive
    fun getGrammarTopicsForLanguage(languageId: String): List<GrammarTopic> {
        return comprehensiveGrammarRepo.getGrammarTopicsForLanguage(languageId)
    }

    // 5. Contextual Cloze Deletion Exercises (Clozemaster)
    fun getClozeSentencesForLanguage(languageId: String): List<ClozeSentence> {
        return when (languageId) {
            "amharic" -> getAmharicCloze()
            "geez" -> getGeezCloze()
            "oromifa" -> getOromoCloze()
            "tigrinya" -> getTigrinyaCloze()
            "somali" -> getSomaliCloze()
            else -> getAmharicCloze()
        }
    }

    // 6. Idioms, Proverbs & Wax/Gold Poetry (ተረትና ምሳሌ / ሰምና ወርቅ)
    fun getIdiomsForLanguage(languageId: String): List<IdiomProverbItem> {
        return idiomsRepo.getIdiomsForLanguage(languageId)
    }

    // 7. Comprehensive Linguistic Dimensions (Auditory, Morphology, Syntax, Semantics, Pragmatics, Culture)
    fun getLinguisticDimensionsForLanguage(languageId: String): List<LinguisticDeepDive> {
        return linguisticDimensionsRepo.getLinguisticDimensionsForLanguage(languageId)
    }

    // 8. Global Open Source Repositories, Corpora & Manuscript Archives
    fun getGlobalRepositories(languageId: String? = null): List<GlobalRepositoryItem> {
        return if (languageId != null) {
            globalCorporaRepo.getRepositoriesForLanguage(languageId)
        } else {
            globalCorporaRepo.getAllRepositories()
        }
    }

    // --- AMHARIC DATA ---

    private fun getAmharicStories(): List<GradedStory> = listOf(
        GradedStory(
            id = "amh_story_1",
            languageId = "amharic",
            titleNative = "የቡና ቁርስ እና የጠዋት ጨዋታ",
            titleEnglish = "The Morning Coffee & Warm Conversation",
            cefrLevel = "A1 Beginner",
            topicCategory = "Coffee Culture",
            coverEmoji = "☕",
            summary = "Experience the traditional Ethiopian coffee ceremony with fragrant frankincense and neighborly warmth.",
            culturalBackground = "In Ethiopia, coffee (Bunna) is not just a drink; it is a sacred social ritual where neighbors gather for three rounds: Abol, Tona, and Baraka.",
            paragraphs = listOf(
                StoryParagraph(
                    id = "p1",
                    nativeSentence = "ጠዋት ላይ እማማ አለሚቱ ትኩስ ቡና ማፍላት ጀመሩ።",
                    englishSentence = "In the morning, Mother Alemitu began brewing fresh coffee.",
                    phoneticTransliteration = "T'äwat lay əmmama Alämitu tək'us bunna maflat jämäru.",
                    speakerName = "Narrator",
                    vocabularyTokens = listOf(
                        VocabularyToken("ጠዋት", "Morning", "T'äwat", "Noun / Time"),
                        VocabularyToken("እማማ", "Mother", "Əmmama", "Noun"),
                        VocabularyToken("ትኩስ", "Hot / Fresh", "Tək'us", "Adjective"),
                        VocabularyToken("ቡና", "Coffee", "Bunna", "Noun"),
                        VocabularyToken("ማፍላት", "To brew / boil", "Maflat", "Infinitive Verb")
                    )
                ),
                StoryParagraph(
                    id = "p2",
                    nativeSentence = "የዕጣኑ መዓዛ ቤቱን በሙሉ ሞላው። ጎረቤቶችም ተሰበሰቡ።",
                    englishSentence = "The fragrance of frankincense filled the entire house. Neighbors gathered together.",
                    phoneticTransliteration = "Yä'ətanu mä'aza betun bämulu molaw. Goräbetochəm täsäbäsäbu.",
                    speakerName = "Narrator",
                    vocabularyTokens = listOf(
                        VocabularyToken("ዕጣን", "Frankincense", "Ətan", "Noun"),
                        VocabularyToken("መዓዛ", "Fragrance / Aroma", "Mä'aza", "Noun"),
                        VocabularyToken("ቤት", "House", "Bet", "Noun"),
                        VocabularyToken("ጎረቤቶች", "Neighbors", "Goräbetoch", "Plural Noun")
                    )
                ),
                StoryParagraph(
                    id = "p3",
                    nativeSentence = "«እንደምን አደራችሁ? ዛሬ ቀኑ እጅግ ያማረ ነው» አሉ አቶ ታሪኩ።",
                    englishSentence = "\"Good morning! Today is a truly beautiful day,\" said Ato Tariku.",
                    phoneticTransliteration = "\"Əndämən adärachu? Zare qänu əjjəg yamarrä näw\" alu Ato Tariku.",
                    speakerName = "Ato Tariku",
                    vocabularyTokens = listOf(
                        VocabularyToken("እንደምን አደራችሁ", "Good morning (plural)", "Əndämən adärachu", "Greeting"),
                        VocabularyToken("ዛሬ", "Today", "Zare", "Adverb / Time"),
                        VocabularyToken("ያማረ", "Beautiful", "Yamarrä", "Adjective"),
                        VocabularyToken("ነው", "Is / It is", "Näw", "Copula Verb")
                    )
                ),
                StoryParagraph(
                    id = "p4",
                    nativeSentence = "ሁሉም ሰው የመጀመሪያውን ጽዋ 'አቦል' በደስታ ጠጡ።",
                    englishSentence = "Everyone drank the first cup, 'Abol', with joy.",
                    phoneticTransliteration = "Hulum säw yämäjämäriyawn ts'əwa 'Abol' bädästa t'ät'u.",
                    speakerName = "Narrator",
                    vocabularyTokens = listOf(
                        VocabularyToken("ሁሉም", "All / Everyone", "Hulum", "Pronoun"),
                        VocabularyToken("የመጀመሪያ", "First", "Yämäjämäriya", "Ordinal Number"),
                        VocabularyToken("ጽዋ", "Cup (Cini)", "Ts'əwa", "Noun"),
                        VocabularyToken("በደስታ", "With happiness", "Bädästa", "Adverb")
                    )
                )
            ),
            comprehensionQuestions = listOf(
                Question(
                    id = "q1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    prompt = "What is the name of the first round of coffee served in the ceremony?",
                    targetWordOrPhrase = "አቦል (Abol)",
                    options = listOf("ቶና (Tona)", "አቦል (Abol)", "በረካ (Baraka)", "ቆሎ (Kolo)"),
                    correctAnswerIndex = 1,
                    culturalTip = "The Ethiopian coffee ceremony consists of 3 rounds: Abol (1st), Tona (2nd), and Baraka (3rd/Blessing)."
                )
            )
        ),
        GradedStory(
            id = "amh_story_2",
            languageId = "amharic",
            titleNative = "የመርካቶ የቅመማ ቅመም ጉዞ",
            titleEnglish = "The Spice Journey in Merkato",
            cefrLevel = "A2 Elementary",
            topicCategory = "Daily Life",
            coverEmoji = "🌶️",
            summary = "Navigating Africa's largest open-air market in search of authentic Berbere and Korarima.",
            culturalBackground = "Merkato in Addis Ababa is a sprawling economic epicenter where merchants trade textiles, spices, and artisan pottery.",
            paragraphs = listOf(
                StoryParagraph(
                    id = "p2_1",
                    nativeSentence = "መርካቶ ውስጥ የበርበሬ እና የኮረሪማ መዓዛ በአየር ላይ ይናፈሳል።",
                    englishSentence = "Inside Merkato, the aroma of red chili pepper (Berbere) and black cardamom (Korarima) wafts in the air.",
                    phoneticTransliteration = "Märkato wəsht' yäbərbärre əna yäkorärima mä'aza bə'ayär lay yənafäsal.",
                    speakerName = "Narrator",
                    vocabularyTokens = listOf(
                        VocabularyToken("በርበሬ", "Red chili spice blend", "Bərbärre", "Noun"),
                        VocabularyToken("ኮረሪማ", "Ethiopian black cardamom", "Korärima", "Noun"),
                        VocabularyToken("አየር", "Air", "Ayär", "Noun")
                    )
                ),
                StoryParagraph(
                    id = "p2_2",
                    nativeSentence = "«እባክዎ ይህ ንጹህ በርበሬ ዋጋው ስንት ነው?» ብላ ጠየቀች።",
                    englishSentence = "\"Excuse me, how much is the price of this pure Berbere?\" she asked.",
                    phoneticTransliteration = "\"Əbakwo yəh nət'uh bərbärre wagaw sənt näw?\" bəla t'äyäqäch.",
                    speakerName = "Shopper",
                    vocabularyTokens = listOf(
                        VocabularyToken("እባክዎ", "Please / Excuse me (polite)", "Əbakwo", "Courtesy"),
                        VocabularyToken("ንጹህ", "Pure / Clean", "Nət'uh", "Adjective"),
                        VocabularyToken("ዋጋ", "Price", "Waga", "Noun"),
                        VocabularyToken("ስንት", "How much / How many", "Sənt", "Interrogative")
                    )
                )
            )
        )
    )

    private fun getAmharicDialogues(): List<DialogueScenario> = listOf(
        DialogueScenario(
            id = "amh_dial_1",
            languageId = "amharic",
            title = "Bargaining at Merkato Market",
            titleNative = "በመርካቶ ገበያ መደራደር",
            situation = "You want to buy a traditional woven scarf (Netela) and negotiate a fair price politely.",
            settingLocation = "Merkato, Addis Ababa",
            coverEmoji = "🧣",
            culturalEtiquetteTip = "Bargaining in Ethiopia is always done with a smile, warmth, and respectful honorifics like 'እባክዎ' (Ebakwo) or 'ወንድሜ' (Wondime / My brother).",
            cefrLevel = "A1 Elementary",
            turns = listOf(
                DialogueTurn(
                    id = "t1",
                    speakerRole = "Merchant (ነጋዴ)",
                    speakerAvatar = "👨🏾‍🌾",
                    nativeText = "ሰላም ወንድሜ! እንኳን ደህና መጣህ። ምን ልርዳህ?",
                    englishText = "Peace my brother! Welcome. How may I help you?",
                    phonetic = "Sälam wändəme! Ənkwan dähna mätt'ah. Mən lərdah?"
                ),
                DialogueTurn(
                    id = "t2",
                    speakerRole = "You (አንተ)",
                    speakerAvatar = "🙋‍♂️",
                    nativeText = "ሰላም! ይህ ነጠላ ዋጋው ስንት ነው?",
                    englishText = "Peace! How much is this Netela scarf?",
                    phonetic = "Sälam! Yəh nät'äla wagaw sənt näw?",
                    isUserTurn = true,
                    userOptions = listOf(
                        "ሰላም! ይህ ነጠላ ዋጋው ስንት ነው? (How much is this Netela?)",
                        "እኔ በርበሬ አልፈልግም! (I don't want chili!)",
                        "ስሜ ዮናስ ነው! (My name is Yonas!)"
                    ),
                    correctOptionIndex = 0
                ),
                DialogueTurn(
                    id = "t3",
                    speakerRole = "Merchant (ነጋዴ)",
                    speakerAvatar = "👨🏾‍🌾",
                    nativeText = "ይህ ጥጥ በእጅ የተሸመነ ነው። ዋጋው ሦስት መቶ ብር ነው።",
                    englishText = "This cotton is hand-woven. The price is 300 Birr.",
                    phonetic = "Yəh t'ət' bä'əjj yätäshämänä näw. Wagaw sost mäto bərr näw.",
                    grammarNote = "ሦስት መቶ (Sost mäto) = 300; ብር (Birr) = Ethiopian currency unit."
                ),
                DialogueTurn(
                    id = "t4",
                    speakerRole = "You (አንተ)",
                    speakerAvatar = "🙋‍♂️",
                    nativeText = "እባክዎ ትንሽ ቀንስልኝ፣ ሁለት መቶ ሃምሳ ብር ይሁን።",
                    englishText = "Please reduce a little for me, let it be 250 Birr.",
                    phonetic = "Əbakwo tənəsh qänsələñ, hulät mäto hamsa bərr yəhun.",
                    isUserTurn = true,
                    userOptions = listOf(
                        "እባክዎ ትንሽ ቀንስልኝ፣ ሁለት መቶ ሃምሳ ብር ይሁን። (Please discount slightly to 250 Birr)",
                        "ውሃ አምጣልኝ! (Bring me water!)",
                        "ነገ እመጣለሁ። (I will come tomorrow.)"
                    ),
                    correctOptionIndex = 0
                ),
                DialogueTurn(
                    id = "t5",
                    speakerRole = "Merchant (ነጋዴ)",
                    speakerAvatar = "👨🏾‍🌾",
                    nativeText = "እሺ ደንበኛዬ፣ እጅ ነስተሃል! ተስማምተናል።",
                    englishText = "Alright my valued customer, you have a deal! We agree.",
                    phonetic = "Əshi dänbäññaye, əjj nästähall! Täsmamtänal."
                )
            )
        )
    )

    private fun getAmharicAudioPrompts(): List<PimsleurAudioPrompt> = listOf(
        PimsleurAudioPrompt(
            id = "amh_pim_1",
            languageId = "amharic",
            englishPrompt = "Say: \"Good morning, how are you?\" (to a male)",
            targetNativeResponse = "እንደምን አደርክ? ደህና ነህ?",
            targetPhonetic = "Əndämən adärk? Dähna näh?",
            breakdownPhonetics = listOf("Ən-dä-mən", "a-därk", "Däh-na", "näh"),
            usageContextTip = "Use '-k' for masculine singular (አደርክ/ነህ), '-sh' for feminine (አደርሽ/ነሽ), and '-wot' for formal elders (አደሩ/ነዎት)."
        ),
        PimsleurAudioPrompt(
            id = "amh_pim_2",
            languageId = "amharic",
            englishPrompt = "Say: \"I would like to drink traditional coffee.\"",
            targetNativeResponse = "እኔ ባህላዊ ቡና መጠጣት እፈልጋለሁ።",
            targetPhonetic = "Əne bahəlawi bunna mät'ät'at əfäləgallähu.",
            breakdownPhonetics = listOf("Ə-ne", "bah-lawi", "bun-na", "mä-t'ä-t'at", "ə-fä-lə-gal-lä-hu"),
            usageContextTip = "Amharic follows SOV (Subject-Object-Verb): 'I' (እኔ) + 'coffee' (ቡና) + 'to drink want' (መጠጣት እፈልጋለሁ)."
        )
    )

    private fun getAmharicGrammar(): List<GrammarTopic> = listOf(
        GrammarTopic(
            id = "amh_g1",
            languageId = "amharic",
            title = "SOV Word Order & Pronouns",
            titleNative = "የዐረፍተ ነገር አወቃቀር (SOV)",
            cefrLevel = "A1",
            coreRuleSummary = "Unlike English (SVO), Amharic places the verb strictly at the very end of the sentence.",
            formulas = listOf("Subject + (Direct/Indirect Object) + Adverb/Modifier + Main Verb"),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ዮናስ እንጀራ ይበላል።",
                    englishTranslation = "Yonas eats Injera.",
                    phonetic = "Yonas ənjära yəbälal.",
                    breakdown = "Yonas (Subject) + Injera (Object) + eats (Verb at end)"
                ),
                GrammarExample(
                    nativeSentence = "እሷ አማርኛ ታጠናለች።",
                    englishTranslation = "She studies Amharic.",
                    phonetic = "Əsswa Amarəñña tat'änalläch.",
                    breakdown = "She (እሷ) + Amharic (አማርኛ) + studies (ታጠናለች)"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Never place the verb in the middle like in English (*ዮናስ ይበላል እንጀራ is incorrect).",
                "Remember that adjectives precede nouns: 'ትኩስ ቡና' (Hot coffee), not 'ቡና ትኩስ'."
            )
        ),
        GrammarTopic(
            id = "amh_g2",
            languageId = "amharic",
            title = "Possessive Suffix Pronouns",
            titleNative = "ባለቤት አመልካች ቅጥያዎች",
            cefrLevel = "A1-A2",
            coreRuleSummary = "Possession is indicated by attaching suffixes to the end of nouns rather than separate words.",
            formulas = listOf("Noun + [-ዬ (my), -ህ (your-m), -ሽ (your-f), -ው (his), -ዋ (her), -ኣችን (our)]"),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ቤቴ (Bet-e)",
                    englishTranslation = "My house",
                    phonetic = "Bete",
                    breakdown = "Bet (House) + -e (My)"
                ),
                GrammarExample(
                    nativeSentence = "ስምሽ ማን ነው? (Səm-əsh man näw?)",
                    englishTranslation = "What is your (female) name?",
                    phonetic = "Səməsh man näw?",
                    breakdown = "Səm (Name) + -əsh (Your-fem) + man (who/what) + näw (is)"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Do not use separate pronouns for basic possession when a suffix is required (e.g. say 'መጽሐፌ' instead of '*የእኔ መጽሐፍ' in natural speech)."
            )
        )
    )

    private fun getAmharicCloze(): List<ClozeSentence> = listOf(
        ClozeSentence(
            id = "amh_cloze_1",
            languageId = "amharic",
            fullNativeSentence = "እኔ ጠዋት ላይ ትኩስ ቡና እጠጣለሁ።",
            sentenceWithBlank = "እኔ ጠዋት ላይ ትኩስ _____ እጠጣለሁ።",
            missingWord = "ቡና",
            englishTranslation = "I drink hot coffee in the morning.",
            options = listOf("ቡና (Coffee)", "መጽሐፍ (Book)", "ወንበር (Chair)", "ፀሐይ (Sun)"),
            correctIndex = 0,
            grammarExplanation = "ቡና (Bunna) fits the beverage context of 'ትኩስ' (hot) and 'እጠጣለሁ' (I drink)."
        ),
        ClozeSentence(
            id = "amh_cloze_2",
            languageId = "amharic",
            fullNativeSentence = "ኢትዮጵያ ውብ እና ታሪካዊ ሀገር ናት።",
            sentenceWithBlank = "ኢትዮጵያ ውብ እና ታሪካዊ ሀገር _____።",
            missingWord = "ናት",
            englishTranslation = "Ethiopia is a beautiful and historical country.",
            options = listOf("ናት (is-fem)", "ነው (is-masc)", "ናቸው (are-plural)", "ነበር (was)"),
            correctIndex = 0,
            grammarExplanation = "Countries and motherlands are treated grammatically as feminine, hence 'ናት' (nat) is used."
        ),
        ClozeSentence(
            id = "amh_cloze_3",
            languageId = "amharic",
            fullNativeSentence = "ድር ቢያብር አንበሳ ያስራል።",
            sentenceWithBlank = "ድር ቢያብር _____ ያስራል።",
            missingWord = "አንበሳ",
            englishTranslation = "When spiderwebs unite, they tie up a lion (Famous proverb on unity).",
            options = listOf("አንበሳ (Lion)", "ዝሆን (Elephant)", "ፈረስ (Horse)", "ነብር (Leopard)"),
            correctIndex = 0,
            grammarExplanation = "The iconic Ethiopian proverb 'ድር ቢያብር አንበሳ ያስር' teaches the unbeatable strength of collective solidarity."
        ),
        ClozeSentence(
            id = "amh_cloze_4",
            languageId = "amharic",
            fullNativeSentence = "ቁርስ በልቶ ወደ ሥራ ሄደ።",
            sentenceWithBlank = "ቁርስ _____ ወደ ሥራ ሄደ።",
            missingWord = "በልቶ",
            englishTranslation = "Having eaten breakfast, he went to work (Gerundive converb chaining).",
            options = listOf("በልቶ (having eaten)", "በላ (he ate)", "እየበላ (while eating)", "ሊበላ (to eat)"),
            correctIndex = 0,
            grammarExplanation = "The 3ms gerundive 'በልቶ' (bälto) correctly chains the prior completed action to the main verb 'ሄደ'."
        )
    )

    // --- GE'EZ DATA ---

    private fun getGeezStories(): List<GradedStory> = listOf(
        GradedStory(
            id = "gez_story_1",
            languageId = "geez",
            titleNative = "ንግሥተ ሳባ ወንጉሥ ሰሎሞን",
            titleEnglish = "The Queen of Sheba and King Solomon",
            cefrLevel = "B1 Classical Intermediate",
            topicCategory = "History & Scripture",
            coverEmoji = "👑",
            summary = "The ancient Aksumite narrative from the Kebra Nagast detailing Queen Makeda's voyage to Jerusalem.",
            culturalBackground = "The Kebra Nagast (Glory of the Kings) is the 14th-century national epic written in classical Ge'ez.",
            paragraphs = listOf(
                StoryParagraph(
                    id = "gp1",
                    nativeSentence = "ወነገሠት ንግሥተ ሳባ በብሔረ አክሱም በጥበብ ወበሞገስ።",
                    englishSentence = "And the Queen of Sheba reigned in the land of Aksum with wisdom and grace.",
                    phoneticTransliteration = "Wänäggäśät Nəgəśtä Saba bä-Bəherä Aksum bä-t'əbäb wä-bä-mogäs.",
                    speakerName = "Chronicler",
                    vocabularyTokens = listOf(
                        VocabularyToken("ወነገሠት", "And she reigned", "Wänäggäśät", "Verb / 3rd Fem Perf"),
                        VocabularyToken("ንግሥት", "Queen", "Nəgəśt", "Noun"),
                        VocabularyToken("ብሔር", "Land / Country", "Bəher", "Noun"),
                        VocabularyToken("ጥበብ", "Wisdom", "T'əbäb", "Noun")
                    )
                ),
                StoryParagraph(
                    id = "gp2",
                    nativeSentence = "ወሰምዐት ዜና ጥበቡ ለሰሎሞን ንጉሠ እስራኤል ወሖረት ኀቤሁ።",
                    englishSentence = "And she heard the news of the wisdom of Solomon king of Israel, and journeyed to him.",
                    phoneticTransliteration = "Wäsäm'at zena t'əbäbu lä-Sälomon nəguśä Əsra'el wä-horät habehu.",
                    speakerName = "Chronicler",
                    vocabularyTokens = listOf(
                        VocabularyToken("ወሰምዐት", "And she heard", "Wäsäm'at", "Verb"),
                        VocabularyToken("ዜና", "News / Report", "Zena", "Noun"),
                        VocabularyToken("ሖረት", "She went / traveled", "Horät", "Verb")
                    )
                )
            )
        )
    )

    private fun getGeezDialogues(): List<DialogueScenario> = listOf(
        DialogueScenario(
            id = "gez_dial_1",
            languageId = "geez",
            title = "Monastic Scholarly Greeting",
            titleNative = "ሰላምታ ወቡራኬ በገዳም",
            situation = "Exchanging classical blessings with an ancient church manuscript scholar in Axum Zion.",
            settingLocation = "Aksum Tsion Monastery",
            coverEmoji = "📜",
            culturalEtiquetteTip = "Ge'ez greetings invoke peace (ሰላም / Sälam) and divine light, bowing respectfully with right hand over chest.",
            cefrLevel = "A2 Classical",
            turns = listOf(
                DialogueTurn(
                    id = "gt1",
                    speakerRole = "Scholarly Monk (መነኮስ)",
                    speakerAvatar = "🧔🏾‍♂️",
                    nativeText = "ሰላመ እግዚአብሔር የሃሉ ምስሌከ!",
                    englishText = "May the peace of God be with you!",
                    phonetic = "Sälamä Əgzi'abəher yähallu məslekä!"
                ),
                DialogueTurn(
                    id = "gt2",
                    speakerRole = "You (አንተ)",
                    speakerAvatar = "🙋‍♂️",
                    nativeText = "ምስለ መንፈስከ! እግዚአብሔር ይባርክከ።",
                    englishText = "And with your spirit! May God bless you.",
                    phonetic = "Məslä mänfäskä! Əgzi'abəher yəbarəkkä.",
                    isUserTurn = true,
                    userOptions = listOf(
                        "ምስለ መንፈስከ! እግዚአብሔር ይባርክከ። (And with your spirit! God bless you.)",
                        "እንጀራ እበላለሁ። (I eat Injera.)",
                        "ስሜ ዮሴፍ ነው። (My name is Joseph.)"
                    ),
                    correctOptionIndex = 0
                )
            )
        )
    )

    private fun getGeezAudioPrompts(): List<PimsleurAudioPrompt> = listOf(
        PimsleurAudioPrompt(
            id = "gez_pim_1",
            languageId = "geez",
            englishPrompt = "Say in Ge'ez: \"Glory to God on high.\"",
            targetNativeResponse = "ስብሐት ለእግዚአብሔር በአርያም።",
            targetPhonetic = "Səbhat lä'Əgzi'abəher bä'aryam.",
            breakdownPhonetics = listOf("Səb-hat", "lä-Əg-zi-'a-bə-her", "bä-'ar-yam"),
            usageContextTip = "The foundational liturgical doxology echoing Luke 2:14 in classical Ethiopic."
        )
    )

    private fun getGeezGrammar(): List<GrammarTopic> = listOf(
        GrammarTopic(
            id = "gez_g1",
            languageId = "geez",
            title = "The Triconsonantal Root System",
            titleNative = "ሥርወ ቃላት በግዕዝ (Triliteral Roots)",
            cefrLevel = "A2-B1",
            coreRuleSummary = "Nearly all Ge'ez vocabulary stems from a 3-consonant root (e.g., Q-T-L = kill, N-G-S = rule, K-T-B = write).",
            formulas = listOf("Root: √ C1-C2-C3 -> Qätälä (He killed), Qätil (Killing), Mäqtäl (Slaughter)"),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ነገሠ (Nägäśä) -> ንጉሥ (Nəguś)",
                    englishTranslation = "He reigned -> King",
                    phonetic = "Nägäśä -> Nəguś",
                    breakdown = "√ N-G-S: Perfect verb vs Noun pattern"
                ),
                GrammarExample(
                    nativeSentence = "ጸሐፈ (Ts'ähäfä) -> መጽሐፍ (Mäts'haf)",
                    englishTranslation = "He wrote -> Book / Scripture",
                    phonetic = "Ts'ähäfä -> Mäts'haf",
                    breakdown = "√ Ts'-H-F: Prefix Mä- + Root consonants = Instrument/Noun"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Observe the construct state: When a noun possesses another, it takes an '-ä' ending (e.g., 'ንጉሠ እስራኤል' Nəguś-ä Əsra'el = King of Israel)."
            )
        )
    )

    private fun getGeezCloze(): List<ClozeSentence> = listOf(
        ClozeSentence(
            id = "gez_cloze_1",
            languageId = "geez",
            fullNativeSentence = "ቀዳሚሁ ቃል ነበረ ወውእቱ ቃል ኀበ እግዚአብሔር ነበረ።",
            sentenceWithBlank = "ቀዳሚሁ _____ ነበረ ወውእቱ ቃል ኀበ እግዚአብሔር ነበረ።",
            missingWord = "ቃል",
            englishTranslation = "In the beginning was the Word, and the Word was with God.",
            options = listOf("ቃል (Word / Logos)", "ብርሃን (Light)", "ሰማይ (Sky)", "ምድር (Earth)"),
            correctIndex = 0,
            grammarExplanation = "John 1:1 in Ge'ez: 'ቃል' (Qal) translates 'Logos' (The Divine Word)."
        ),
        ClozeSentence(
            id = "gez_cloze_2",
            languageId = "geez",
            fullNativeSentence = "ጥበብ ትሐንጽ ቤታ ወታቀውም አዕማዲሃ።",
            sentenceWithBlank = "_____ ትሐንጽ ቤታ ወታቀውም አዕማዲሃ።",
            missingWord = "ጥበብ",
            englishTranslation = "Wisdom builds her house and sets up her pillars (Proverbs 9:1).",
            options = listOf("ጥበብ (Wisdom)", "ንጉሥ (King)", "ኀይል (Might)", "ፍትሕ (Justice)"),
            correctIndex = 0,
            grammarExplanation = "Proverbs 9:1: 'ጥበብ' (T'əbäb - Wisdom) takes 3fs verb 'ትሐንጽ' (təhännəts' - she builds)."
        ),
        ClozeSentence(
            id = "gez_cloze_3",
            languageId = "geez",
            fullNativeSentence = "ንጉሠ ሰላም መጽአ ውስተ ዓለም።",
            sentenceWithBlank = "_____ ሰላም መጽአ ውስተ ዓለም።",
            missingWord = "ንጉሠ",
            englishTranslation = "The King of Peace came into the world (Construct State).",
            options = listOf("ንጉሠ (King of - construct)", "ንጉሥ (King - base)", "ነገሥት (Kings)", "መንግሥት (Kingdom)"),
            correctIndex = 0,
            grammarExplanation = "Construct state: In classical Ge'ez, the first noun MUST take the -ä ending: 'ንጉሠ' (Nəguś-ä), not *ንጉሥ."
        )
    )

    // --- AFAAN OROMOO DATA ---

    private fun getOromoStories(): List<GradedStory> = listOf(
        GradedStory(
            id = "oro_story_1",
            languageId = "oromifa",
            titleNative = "Ayyaana Irreechaa fi Hora Finfinnee",
            titleEnglish = "The Irreecha Thanksgiving at the Sacred Lake",
            cefrLevel = "A2 Elementary",
            topicCategory = "Folklore & Festival",
            coverEmoji = "🌳",
            summary = "Celebrating the arrival of spring (Birraa) with green grass (Coqorsa) and songs of gratitude to Waaqayyo.",
            culturalBackground = "Irreecha is the premier Oromo festival of thanksgiving where millions gather annually wearing traditional Callee and Aadaa attire.",
            paragraphs = listOf(
                StoryParagraph(
                    id = "op1",
                    nativeSentence = "Bariidhaan uummatni Oromoo uffata aadaa miidhagaa uffatanii gara Horaatti qajeelan.",
                    englishSentence = "At dawn, the Oromo people dressed in beautiful traditional clothes and headed towards the sacred lake.",
                    phoneticTransliteration = "Bariidhaan uummatni Oromoo uffata aadaa miidhagaa uffatanii gara Horaatti qajeelan.",
                    speakerName = "Narrator",
                    vocabularyTokens = listOf(
                        VocabularyToken("Bariidhaan", "At dawn / Early morning", "Bariidhaan", "Time Adverb"),
                        VocabularyToken("Uffata aadaa", "Traditional clothing", "Uffata aadaa", "Noun phrase"),
                        VocabularyToken("Miidhagaa", "Beautiful", "Miidhagaa", "Adjective"),
                        VocabularyToken("Hora", "Sacred lake / Mineral water", "Hora", "Noun")
                    )
                ),
                StoryParagraph(
                    id = "op2",
                    nativeSentence = "Harka isaaniitti marga jiidhaa qabatanii Waaqayyoon galateeffatan: «Mareewoo! Mareewoo!»",
                    englishSentence = "Holding wet green grass in their hands, they thanked God chanting: \"Mareewoo! Mareewoo!\"",
                    phoneticTransliteration = "Harka isaaniitti marga jiidhaa qabatanii Waaqayyoon galateeffatan: \"Mareewoo! Mareewoo!\"",
                    speakerName = "Narrator",
                    vocabularyTokens = listOf(
                        VocabularyToken("Harka", "Hand", "Harka", "Noun"),
                        VocabularyToken("Marga jiidhaa", "Fresh green grass (Coqorsa)", "Marga jiidhaa", "Noun phrase"),
                        VocabularyToken("Galateeffatan", "They gave thanks", "Galateeffatan", "Past Verb")
                    )
                )
            )
        )
    )

    private fun getOromoDialogues(): List<DialogueScenario> = listOf(
        DialogueScenario(
            id = "oro_dial_1",
            languageId = "oromifa",
            title = "Welcoming a Guest at Home",
            titleNative = "Keessummaa Simachuu",
            situation = "Welcoming an honorable guest with traditional Oromo hospitality, coffee (Buna Qalaa), and fresh milk.",
            settingLocation = "Adama, Oromia",
            coverEmoji = "🏡",
            culturalEtiquetteTip = "In Oromo hospitality, the greeting 'Akkam jirtu?' is followed by blessing queries ('Fayyaan keessani?').",
            cefrLevel = "A1 Beginner",
            turns = listOf(
                DialogueTurn(
                    id = "ot1",
                    speakerRole = "Host (Abbaa Warraa)",
                    speakerAvatar = "👨🏾",
                    nativeText = "Ashamaa! Baga nagaan dhuftan. Maaloo ol seenaa!",
                    englishText = "Greetings! Welcome in peace. Please come inside!",
                    phonetic = "Ashamaa! Baga nagaan dhuftan. Maaloo ol seenaa!"
                ),
                DialogueTurn(
                    id = "ot2",
                    speakerRole = "You (Keessummaa)",
                    speakerAvatar = "🙋‍♂️",
                    nativeText = "Fayyaa ta'aa! Akkam jirtu? Fayyaan keessani?",
                    englishText = "Be healthy! How are you? Is your health good?",
                    phonetic = "Fayyaa ta'aa! Akkam jirtu? Fayyaan keessani?",
                    isUserTurn = true,
                    userOptions = listOf(
                        "Fayyaa ta'aa! Akkam jirtu? Fayyaan keessani? (Be healthy! How are you?)",
                        "Manni kun fago在该! (This house is far!)",
                        "Bishaan dhabe. (I ran out of water.)"
                    ),
                    correctOptionIndex = 0
                ),
                DialogueTurn(
                    id = "ot3",
                    speakerRole = "Host (Abbaa Warraa)",
                    speakerAvatar = "👨🏾",
                    nativeText = "Nagaa dha, galata Waaqayyoo. Buna moo aannaniin isiniif dhiyeessu?",
                    englishText = "Peace it is, praise to God. Shall I serve you coffee or fresh milk?",
                    phonetic = "Nagaa dha, galata Waaqayyoo. Buna moo aannaniin isiniif dhiyeessu?"
                )
            )
        )
    )

    private fun getOromoAudioPrompts(): List<PimsleurAudioPrompt> = listOf(
        PimsleurAudioPrompt(
            id = "oro_pim_1",
            languageId = "oromifa",
            englishPrompt = "Say: \"Thank you very much, have a blessed day!\"",
            targetNativeResponse = "Baay'ee galatoomaa, guyyaa gaarii qabaadhaa!",
            targetPhonetic = "Baay'ee galatoomaa, guyyaa gaarii qabaadhaa!",
            breakdownPhonetics = listOf("Baay-'ee", "ga-la-too-maa", "guy-yaa", "gaa-rii", "qa-baa-dhaa"),
            usageContextTip = "Notice the long double vowels ('aa', 'ii') which must be held twice as long as short vowels."
        )
    )

    private fun getOromoGrammar(): List<GrammarTopic> = listOf(
        GrammarTopic(
            id = "oro_g1",
            languageId = "oromifa",
            title = "Vowel Length & Gemination in Qubee",
            titleNative = "Sagalee Dheeressuu fi Jabeessuu",
            cefrLevel = "A1",
            coreRuleSummary = "In Afaan Oromoo, double vowels (aa, ee, ii, oo, uu) change meaning drastically (e.g. 'lafa' = earth vs 'laafaa' = soft).",
            formulas = listOf("Short Vowel: CV -> Long Vowel: CVV | Single Consonant -> Double Geminate Consonant"),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "Bona (Dry season) vs Boonaa (Proud)",
                    englishTranslation = "Dry season vs Proud person",
                    phonetic = "Bona vs Boonaa",
                    breakdown = "Vowel length distinction"
                ),
                GrammarExample(
                    nativeSentence = "Dhadhaa (Butter) vs Dhaabaa (Firm / Fixed)",
                    englishTranslation = "Butter vs Fixed",
                    phonetic = "Dhadhaa vs Dhaabaa",
                    breakdown = "Phonetic length changes vocabulary completely"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Do not pronounce double letters as a single short burst; elongate vowels and stress double consonants."
            )
        )
    )

    private fun getOromoCloze(): List<ClozeSentence> = listOf(
        ClozeSentence(
            id = "oro_cloze_1",
            languageId = "oromifa",
            fullNativeSentence = "Ani Oromiyaa fi aadaa ishee baay'ee jaalladha.",
            sentenceWithBlank = "Ani Oromiyaa fi aadaa ishee baay'ee _____.",
            missingWord = "jaalladha",
            englishTranslation = "I love Oromia and its rich culture very much.",
            options = listOf("jaalladha (I love)", "nyaadha (I eat)", "deema (I go)", "bita (I buy)"),
            correctIndex = 0,
            grammarExplanation = "'Jaalladha' is the first-person singular present form of 'to love / appreciate'."
        )
    )

    // --- TIGRINYA DATA ---

    private fun getTigrinyaStories(): List<GradedStory> = listOf(
        GradedStory(
            id = "tir_story_1",
            languageId = "tigrinya",
            titleNative = "ቀይሕ ባሕሪን ወደብ ባጽዕን",
            titleEnglish = "The Red Sea & The Historic Port of Massawa",
            cefrLevel = "A2 Elementary",
            topicCategory = "Travel & Heritage",
            coverEmoji = "⛵",
            summary = "Exploring the Ottoman coral-stone architecture and sea breeze of Massawa.",
            culturalBackground = "Massawa (ባጽዕ) is the Pearl of the Red Sea, connecting Highland Tigrinya merchants with ancient maritime trade routes.",
            paragraphs = listOf(
                StoryParagraph(
                    id = "tp1",
                    nativeSentence = "ናብ ባጽዕ ምስ በጻሕና፡ ንፋስ ቀይሕ ባሕሪ ብልስሉስ ተቐበለና።",
                    englishSentence = "When we arrived at Massawa, the breeze of the Red Sea welcomed us gently.",
                    phoneticTransliteration = "Nab Bats'ə məs bäs'ahna: nfas Qäyh Bahri bələslus täqäbäläna.",
                    speakerName = "Traveler",
                    vocabularyTokens = listOf(
                        VocabularyToken("ባጽዕ", "Massawa Port", "Bats'ə", "Proper Noun"),
                        VocabularyToken("ቀይሕ ባሕሪ", "Red Sea", "Qäyh Bahri", "Noun phrase"),
                        VocabularyToken("ንፋስ", "Wind / Breeze", "Nfas", "Noun")
                    )
                ),
                StoryParagraph(
                    id = "tp2",
                    nativeSentence = "ኣብቲ ጥንታዊ ዕዳጋ ሓደ ኩባያ ምቁር ሻሂ ብቐረፋ ሰቴና።",
                    englishSentence = "In the ancient market, we drank a cup of sweet cinnamon tea.",
                    phoneticTransliteration = "Abti t'əntawi 'ədaga hadä kubaya məqur shahi bəqäräfa sätena.",
                    speakerName = "Traveler",
                    vocabularyTokens = listOf(
                        VocabularyToken("ጥንታዊ", "Ancient", "T'əntawi", "Adjective"),
                        VocabularyToken("ሻሂ", "Tea", "Shahi", "Noun"),
                        VocabularyToken("ሰቴና", "We drank", "Sätena", "Verb / 1st Pl Perf")
                    )
                )
            )
        )
    )

    private fun getTigrinyaDialogues(): List<DialogueScenario> = listOf(
        DialogueScenario(
            id = "tir_dial_1",
            languageId = "tigrinya",
            title = "Ordering Macchiato in Asmara Cafe",
            titleNative = "ኣብ ካፌ ኣስመራ ማኪያቶ ምእዛዝ",
            situation = "Ordering a traditional layered macchiato and pastry on Harnet Avenue, Asmara.",
            settingLocation = "Avenue Harnet, Asmara",
            coverEmoji = "☕",
            culturalEtiquetteTip = "Asmara has a famous Italian-influenced espresso culture; asking for 'ሓደ ማኪያቶ' (one macchiato) is standard morning routine.",
            cefrLevel = "A1 Beginner",
            turns = listOf(
                DialogueTurn(
                    id = "tt1",
                    speakerRole = "Barista (ኣሰላፊ)",
                    speakerAvatar = "👨🏾‍🍳",
                    nativeText = "ሰላም ሓወይ! ከመይ ኣለኻ? እንታይ ክእዝዘልካ?",
                    englishText = "Peace my brother! How are you? What can I serve you?",
                    phonetic = "Sälam hawäy! Kämäy aläka? Əntay kə'əzzäzəlka?"
                ),
                DialogueTurn(
                    id = "tt2",
                    speakerRole = "You (ተጠቃሚ)",
                    speakerAvatar = "🙋‍♂️",
                    nativeText = "ጽቡቕ ኣለኹ የቀንየለይ! ሓደ ማኪያቶ ብሽኮር ሃበኒ።",
                    englishText = "I am good, thank you! Give me one macchiato with sugar.",
                    phonetic = "Ts'əbuq aläku yäqänyäläy! Hadä makiyato bə-shəkor habäni.",
                    isUserTurn = true,
                    userOptions = listOf(
                        "ጽቡቕ ኣለኹ የቀንየለይ! ሓደ ማኪያቶ ብሽኮር ሃበኒ። (I'm good thank you! Give me a macchiato)",
                        "መንገዲ ኣበይ ኣሎ? (Where is the road?)",
                        "ደቂሰ ነይረ። (I was sleeping.)"
                    ),
                    correctOptionIndex = 0
                )
            )
        )
    )

    private fun getTigrinyaAudioPrompts(): List<PimsleurAudioPrompt> = listOf(
        PimsleurAudioPrompt(
            id = "tir_pim_1",
            languageId = "tigrinya",
            englishPrompt = "Say: \"Welcome! How are you doing today?\"",
            targetNativeResponse = "እንቋዕ ብደሓን መጻእኩም! ሎሚ ከመይ ኣለኹም?",
            targetPhonetic = "Ənqua' bədähan mäts'a'kum! Lomi kämäy aläkum?",
            breakdownPhonetics = listOf("Ən-qua'", "bə-dä-han", "mä-ts'a'-kum", "Lo-mi", "kä-mäy", "a-lä-kum"),
            usageContextTip = "Using '-kum' pluralizes politely for respectful greetings in Tigrinya."
        )
    )

    private fun getTigrinyaGrammar(): List<GrammarTopic> = listOf(
        GrammarTopic(
            id = "tir_g1",
            languageId = "tigrinya",
            title = "The Genitive Particle 'ናይ' (Nay)",
            titleNative = "ናይ ሓባርን ዋንነትን ቅጥያ (Nay)",
            cefrLevel = "A1",
            coreRuleSummary = "In Tigrinya, 'ናይ' (Nay) is placed before nouns to express 'of' or ownership.",
            formulas = listOf("ናይ (Nay) + Possessor + Possessed Object"),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ናይ ኣስመራ መንገዲ",
                    englishTranslation = "The road of Asmara",
                    phonetic = "Nay Asmära mängädi",
                    breakdown = "Nay (of) + Asmara + road"
                ),
                GrammarExample(
                    nativeSentence = "ናይ ትግርኛ መጽሓፍ",
                    englishTranslation = "A Tigrinya book",
                    phonetic = "Nay Təgrəñña mäts'haf",
                    breakdown = "Nay (of) + Tigrinya + book"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Do not omit 'ናይ' when forming compound genitives in Tigrinya."
            )
        )
    )

    private fun getTigrinyaCloze(): List<ClozeSentence> = listOf(
        ClozeSentence(
            id = "tir_cloze_1",
            languageId = "tigrinya",
            fullNativeSentence = "ትግርኛ ሓደ ካብቶም ጥንታውያን ቋንቋታት እዩ።",
            sentenceWithBlank = "ትግርኛ ሓደ ካብቶም ጥንታውያን _____ እዩ።",
            missingWord = "ቋንቋታት",
            englishTranslation = "Tigrinya is one of the ancient languages.",
            options = listOf("ቋንቋታት (languages)", "ኣኽራናት (mountains)", "ባሕርታት (seas)", "ቤታት (houses)"),
            correctIndex = 0,
            grammarExplanation = "ቋንቋታት (Qwanqwatat) is the plural form of ቋንቋ (language)."
        )
    )

    // --- SOMALI DATA ---

    private fun getSomaliStories(): List<GradedStory> = listOf(
        GradedStory(
            id = "som_story_1",
            languageId = "somali",
            titleNative = "Geela iyo Nolasha Reer Guuraaga",
            titleEnglish = "The Camel and Pastoral Life in the Horn",
            cefrLevel = "A2 Elementary",
            topicCategory = "Pastoral Heritage",
            coverEmoji = "🐪",
            summary = "The central role of the camel (Geel) as the lifeblood and poetic pride of Somali nomadic life.",
            culturalBackground = "Somalis possess one of the richest oral poetic traditions in Africa, celebrating the endurance of the camel in desert droughts.",
            paragraphs = listOf(
                StoryParagraph(
                    id = "sp1",
                    nativeSentence = "Geelu waa hantida ugu qaalisan ee dadka Soomaaliyeed.",
                    englishSentence = "The camel is the most precious treasure of the Somali people.",
                    phoneticTransliteration = "Geelu waa hantida ugu qaalisan ee dadka Soomaaliyeed.",
                    speakerName = "Narrator",
                    vocabularyTokens = listOf(
                        VocabularyToken("Geelu", "The camel", "Geelu", "Noun with def article"),
                        VocabularyToken("Waa", "Is / Affirmative focus marker", "Waa", "Focus Marker"),
                        VocabularyToken("Hanti", "Wealth / Treasure", "Hanti", "Noun"),
                        VocabularyToken("Qaalisan", "Precious / Expensive", "Qaalisan", "Adjective")
                    )
                ),
                StoryParagraph(
                    id = "sp2",
                    nativeSentence = "Caanihiisu waa dawo iyo nafaqo macaan oo jidhka xoojisa.",
                    englishSentence = "Its milk is medicine and sweet nutrition that strengthens the body.",
                    phoneticTransliteration = "Caanihiisu waa dawo iyo nafaqo macaan oo jidhka xoojisa.",
                    speakerName = "Narrator",
                    vocabularyTokens = listOf(
                        VocabularyToken("Caano", "Milk", "Caano", "Noun"),
                        VocabularyToken("Dawo", "Medicine / Cure", "Dawo", "Noun"),
                        VocabularyToken("Macaan", "Sweet / Delicious", "Macaan", "Adjective")
                    )
                )
            )
        )
    )

    private fun getSomaliDialogues(): List<DialogueScenario> = listOf(
        DialogueScenario(
            id = "som_dial_1",
            languageId = "somali",
            title = "Drinking Spiced Somali Tea (Shaah)",
            titleNative = "Cabbitaanka Shaah Cadays ah",
            situation = "Ordering traditional Somali tea spiced with cardamom, cloves, and ginger.",
            settingLocation = "Mogadishu Lido Beach Cafe",
            coverEmoji = "🫖",
            culturalEtiquetteTip = "Somali tea is steeped with milk (Shaah Cadays) and generous fragrant spices (Heyl & Qorfe).",
            cefrLevel = "A1 Beginner",
            turns = listOf(
                DialogueTurn(
                    id = "st1",
                    speakerRole = "Cafe Host (Kariyo)",
                    speakerAvatar = "👨🏾",
                    nativeText = "Asc walal! Soo dhowow. Ma shaah cadays baad doonaysaa?",
                    englishText = "Peace brother! Welcome. Would you like spiced milk tea?",
                    phonetic = "Asc walal! Soo dhowow. Ma shaah cadays baad doonaysaa?"
                ),
                DialogueTurn(
                    id = "st2",
                    speakerRole = "You (Macaamiil)",
                    speakerAvatar = "🙋‍♂️",
                    nativeText = "Haa fadlan, koob shaah kulul oo heyl leh i sii.",
                    englishText = "Yes please, give me a cup of hot tea with cardamom.",
                    phonetic = "Haa fadlan, koob shaah kulul oo heyl leh i sii.",
                    isUserTurn = true,
                    userOptions = listOf(
                        "Haa fadlan, koob shaah kulul oo heyl leh i sii. (Yes please, hot tea with cardamom)",
                        "Badda ayaan tagayaa. (I am going to the sea.)",
                        "Waa goor dambe. (It is late.)"
                    ),
                    correctOptionIndex = 0
                )
            )
        )
    )

    private fun getSomaliAudioPrompts(): List<PimsleurAudioPrompt> = listOf(
        PimsleurAudioPrompt(
            id = "som_pim_1",
            languageId = "somali",
            englishPrompt = "Say: \"Good morning, peace be upon you!\"",
            targetNativeResponse = "Subax wanaagsan, Assalaamu calaykum!",
            targetPhonetic = "Subax wanaagsan, Assalaamu calaykum!",
            breakdownPhonetics = listOf("Su-bax", "wa-naag-san", "As-sa-laa-mu", "ca-lay-kum"),
            usageContextTip = "'X' in Somali represents a voiceless pharyngeal fricative (like Arabic ح), and 'C' represents a voiced pharyngeal (ع)."
        )
    )

    private fun getSomaliGrammar(): List<GrammarTopic> = listOf(
        GrammarTopic(
            id = "som_g1",
            languageId = "somali",
            title = "Focus Markers 'Waa', 'Baa', and 'Ayaa'",
            titleNative = "Qodobada Tilmaanta (Focus Particles)",
            cefrLevel = "A1-A2",
            coreRuleSummary = "Somali syntax requires an overt focus marker indicating whether the subject, object, or whole sentence is stressed.",
            formulas = listOf("Waa + Predicate (Neutral focus) | Noun + Baa / Ayaa (Subject/Object focus)"),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "Cali waa macallin.",
                    englishTranslation = "Ali is a teacher.",
                    phonetic = "Ali waa macallin.",
                    breakdown = "Waa focuses on the predicate 'teacher'"
                ),
                GrammarExample(
                    nativeSentence = "Cali baa yimid.",
                    englishTranslation = "It was Ali who arrived.",
                    phonetic = "Ali baa yimid.",
                    breakdown = "Baa puts emphatic focus on Ali"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Never omit 'Waa' in declarative sentences with predicate nouns or adjectives (say 'Shaahu waa macaan yahay', not '*Shaahu macaan')."
            )
        )
    )

    private fun getSomaliCloze(): List<ClozeSentence> = listOf(
        ClozeSentence(
            id = "som_cloze_1",
            languageId = "somali",
            fullNativeSentence = "Af-Soomaaligu waa af hodan ah oo leh gabayo badan.",
            sentenceWithBlank = "Af-Soomaaligu waa af hodan ah oo leh _____ badan.",
            missingWord = "gabayo",
            englishTranslation = "The Somali language is a rich tongue with abundant poetry.",
            options = listOf("gabayo (poetry / poems)", "guryo (houses)", "waddooyin (roads)", "baabuur (cars)"),
            correctIndex = 0,
            grammarExplanation = "Somalia is renowned as the 'Nation of Poets', where 'gabayo' (plural of gabay) denotes classical poetry."
        )
    )
}
