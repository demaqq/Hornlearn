package com.example.data.repository

import com.example.data.models.IdiomProverbItem

/**
 * Repository for Horn of Africa Idioms, Proverbs, and the famous
 * Ethiopian "Wax and Gold" (ሰምና ወርቅ - Sem-nna-Werq) poetic tradition.
 *
 * Provides extensive, authentic datasets for Amharic (አማርኛ) and Ge'ez (ግዕዝ),
 * as well as Afaan Oromoo, Tigrinya, and Somali.
 */
class IdiomsAndProverbsRepository {

    fun getIdiomsForLanguage(languageId: String): List<IdiomProverbItem> {
        return when (languageId) {
            "amharic" -> getAmharicIdiomsAndProverbs()
            "geez" -> getGeezIdiomsAndProverbs()
            "oromifa" -> getOromoIdiomsAndProverbs()
            "tigrinya" -> getTigrinyaIdiomsAndProverbs()
            "somali" -> getSomaliIdiomsAndProverbs()
            else -> getAmharicIdiomsAndProverbs()
        }
    }

    // =========================================================================
    // 1. AMHARIC (አማርኛ) — Proverbs, Daily Idioms & Wax and Gold (ሰምና ወርቅ)
    // =========================================================================

    private fun getAmharicIdiomsAndProverbs(): List<IdiomProverbItem> = listOf(
        // --- A. WAX AND GOLD POETRY (ሰምና ወርቅ) ---
        IdiomProverbItem(
            id = "amh_wax_1",
            languageId = "amharic",
            nativeText = "ሞኝ ነው አሉ ገበሬው ዘሩን መሬት ጣለው።",
            phonetic = "Moñ näw alu gäbärew zärun märet t'aläw.",
            literalTranslation = "They said the farmer is a fool; he threw his seed into the ground.",
            figurativeMeaning = "True prosperity and resurrection require sacrifice; what seems like waste is actually patient investment.",
            waxMeaning = "ሰም (Wax): The farmer appears foolish to naive onlookers because he casts his precious grain into the dirt rather than eating it immediately.",
            goldMeaning = "ወርቅ (Gold): The profound mystery of sacrifice and rebirth—burying a treasure into obscurity produces an abundant harvest; self-giving love yields life.",
            usageContext = "Recited in classical Ethiopian salons and schools of thought to illustrate patience, faith, and the necessity of sacrifice.",
            category = "Wax & Gold (ሰምና ወርቅ)",
            difficulty = "Advanced"
        ),
        IdiomProverbItem(
            id = "amh_wax_2",
            languageId = "amharic",
            nativeText = "እኔስ እወዳለሁ የጠዋት ፀሐይ / ብርድ ያስታግሳል እስኪሞቅ ገላዬ።",
            phonetic = "Ənes əwäddallähu yät'äwat ts'ähay / bərd yastaggəsal əskimot' gälaye.",
            literalTranslation = "I love the morning sun; it relieves the chill until my body warms.",
            figurativeMeaning = "Yearning for the warmth, comfort, and affection of a beloved companion.",
            waxMeaning = "ሰም (Wax): The physical morning sunlight dispels the biting cold of the Ethiopian highlands.",
            goldMeaning = "ወርቅ (Gold): The 'morning sun' (ፀሐይ) represents a secret lover or cherished companion whose affection restores life to the lonely soul.",
            usageContext = "A lyric poem sung in Azmari Bet music venues expressing romantic devotion disguised as observation of nature.",
            category = "Wax & Gold (ሰምና ወርቅ)",
            difficulty = "Advanced"
        ),
        IdiomProverbItem(
            id = "amh_wax_3",
            languageId = "amharic",
            nativeText = "ባቄላ ጠብሱ አጃውንም ቆሉ / እንግዲህ ወዲያማ በወፍጮ አትማሉ።",
            phonetic = "Baqela t'äbsu ajawənəm q'olu / əngədih wädyama bä-wəftch'o attəmalu.",
            literalTranslation = "Roast the fava beans and toast the oats; from now on, do not take oaths by the grinding mill.",
            figurativeMeaning = "A satirical warning against swearing by unreliable leaders or corrupt institutional powers.",
            waxMeaning = "ሰም (Wax): Advice on kitchen grain preparation and warning women not to swear by the communal stone mill.",
            goldMeaning = "ወርቅ (Gold): A biting critique of corrupt magistrates (ወፍጮ referring to officials grinding the poor); warning citizens not to place faith in oppressive regimes.",
            usageContext = "Classical social and political satire used when critique could not be openly stated without peril.",
            category = "Wax & Gold (ሰምና ወርቅ)",
            difficulty = "Expert"
        ),
        IdiomProverbItem(
            id = "amh_wax_4",
            languageId = "amharic",
            nativeText = "ይህቺ ድመት ሁልጊዜ ወተቴን ትጠጣለች።",
            phonetic = "Yəhch'i dəmät hulgize wätäten tət'ät'alläch.",
            literalTranslation = "This cat always drinks up my milk.",
            figurativeMeaning = "A covert critique of an ungrateful sponger or false friend taking advantage of your kindness.",
            waxMeaning = "ሰም (Wax): A household nuisance where a domestic feline sneaks into the clay jar to lap up cow milk.",
            goldMeaning = "ወርቅ (Gold): An untrustworthy acquaintance or flatterer who quietly siphons away your wealth, time, and emotional energy behind your back.",
            usageContext = "Spoken subtly in group conversations to caution someone against a parasite without direct confrontation.",
            category = "Wax & Gold (ሰምና ወርቅ)",
            difficulty = "Intermediate"
        ),
        IdiomProverbItem(
            id = "amh_wax_5",
            languageId = "amharic",
            nativeText = "ተነሥ ዮናስ አትተኛ ተሳፈር በመርከብ።",
            phonetic = "Tänäś Yonas attəteñña täsafär bämäskäb.",
            literalTranslation = "Arise Jonah, do not sleep; board the ship.",
            figurativeMeaning = "An urgent spiritual and civic call to action before complacency causes destruction.",
            waxMeaning = "ሰም (Wax): The biblical prophet Jonah being woken up by the sea captain in the midst of a violent ocean tempest.",
            goldMeaning = "ወርቅ (Gold): A wake-up call to an idle person or society falling asleep at a critical historical turning point, urging courageous duty.",
            usageContext = "Used in ethical discourse and speeches encouraging young people to take responsibility.",
            category = "Wax & Gold (ሰምና ወርቅ)",
            difficulty = "Intermediate"
        ),

        // --- B. TRADITIONAL PROVERBS (ተረትና ምሳሌ) ---
        IdiomProverbItem(
            id = "amh_prov_1",
            languageId = "amharic",
            nativeText = "ድር ቢያብር አንበሳ ያስር።",
            phonetic = "Dər biyyabbər anbässa yassər.",
            literalTranslation = "When spiderwebs unite, they can tie up a lion.",
            figurativeMeaning = "Collective unity and solidarity can overcome the mightiest obstacle or tyrant.",
            usageContext = "The most celebrated Ethiopian proverb, emphasizing the supreme power of community cooperation (እድር / እቁብ).",
            category = "Wisdom (ተረትና ምሳሌ)",
            difficulty = "Beginner"
        ),
        IdiomProverbItem(
            id = "amh_prov_2",
            languageId = "amharic",
            nativeText = "ቀስ በቀስ ቋቁቋ ዕንቁላል በእግሯ ትሄዳለች።",
            phonetic = "Qäs bägäs qwaqwa ənq'ulal bä-əgrwa təhedalläch.",
            literalTranslation = "Slowly, slowly an egg hatches and walks on its feet.",
            figurativeMeaning = "Patience and steadfast perseverance achieve that which haste and force can never accomplish.",
            usageContext = "Consoling students, entrepreneurs, or patients undergoing long journeys of recovery or mastery.",
            category = "Patience (ትዕግሥት)",
            difficulty = "Beginner"
        ),
        IdiomProverbItem(
            id = "amh_prov_3",
            languageId = "amharic",
            nativeText = "ካለፈው አይቆጩም ካለው አይሰስቱም።",
            phonetic = "Kaläfäw ayəqq'och'um kaläw ayəsästum.",
            literalTranslation = "One does not regret what has passed; one is not stingy with what one has.",
            figurativeMeaning = "Live in the present: do not drown in past grief, and share generously with those in need today.",
            usageContext = "Encouraging a generous, forward-looking mindset during times of difficulty or family gathering.",
            category = "Wisdom (ተረትና ምሳሌ)",
            difficulty = "Intermediate"
        ),
        IdiomProverbItem(
            id = "amh_prov_4",
            languageId = "amharic",
            nativeText = "ሰው በዕድሉ በሬ በገመዱ።",
            phonetic = "Säw bä-'əddəlu bere bä-gämädu.",
            literalTranslation = "Man is guided by his destiny; an ox is led by its rope.",
            figurativeMeaning = "Human life unfolds under providence and circumstance, demanding humility and acceptance.",
            usageContext = "Reflecting on unexpected life fortunes, migrations, or career turns.",
            category = "Wisdom (ተረትና ምሳሌ)",
            difficulty = "Intermediate"
        ),
        IdiomProverbItem(
            id = "amh_prov_5",
            languageId = "amharic",
            nativeText = "እሳትና ጭስ አይሸሸግም።",
            phonetic = "Əsatənna ch'əs ayəshäshshägəm.",
            literalTranslation = "Fire and smoke cannot be hidden.",
            figurativeMeaning = "Truth, love, and deep wrongdoing can never stay concealed forever.",
            usageContext = "Reminding people that authenticity eventually surfaces despite all attempts at deception.",
            category = "Wisdom (ተረትና ምሳሌ)",
            difficulty = "Intermediate"
        ),
        IdiomProverbItem(
            id = "amh_prov_6",
            languageId = "amharic",
            nativeText = "ሆድ ሲያውቅ ዶሮ ማታ።",
            phonetic = "Hod siyaweq doro mata.",
            literalTranslation = "When the stomach knows the truth, the chicken comes at dusk.",
            figurativeMeaning = "You cannot deceive yourself about what you truly think or feel, no matter what outward show you put on.",
            usageContext = "Addressing hypocrisy or someone making excuses when everyone knows the inner truth.",
            category = "Caution (ማስጠንቀቂያ)",
            difficulty = "Intermediate"
        ),
        IdiomProverbItem(
            id = "amh_prov_7",
            languageId = "amharic",
            nativeText = "ከአህያ ጋር የዋለች ጊደር ፈስ ለምዳ ትመጣለች።",
            phonetic = "Kä-ahəya gar yäwaläch gidär fäs lämda təmät'alläch.",
            literalTranslation = "A heifer that spends the day grazing with a donkey returns having learned bad manners.",
            figurativeMeaning = "You adopt the habits and moral character of the companions you spend time with.",
            usageContext = "Parental advice to youth warning against associating with reckless or unprincipled friends.",
            category = "Caution (ማስጠንቀቂያ)",
            difficulty = "Intermediate"
        ),
        IdiomProverbItem(
            id = "amh_prov_8",
            languageId = "amharic",
            nativeText = "ስም ከመቃብር በላይ ይቆማል።",
            phonetic = "Səm kämäqabər bälay yəq'omal.",
            literalTranslation = "A good name stands taller than the grave.",
            figurativeMeaning = "Integrity, legacy, and honor endure long after physical life has ended.",
            usageContext = "Emphasizing honest conduct, public service, and protecting family reputation.",
            category = "Wisdom (ተረትና ምሳሌ)",
            difficulty = "Intermediate"
        ),

        // --- C. EVERYDAY IDIOMATIC EXPRESSIONS (ምሳልያዊ አነጋገሮች) ---
        IdiomProverbItem(
            id = "amh_idiom_1",
            languageId = "amharic",
            nativeText = "ልብ አለው (ልበ ሙሉ)",
            phonetic = "Ləbb alläw (Ləbbä mulu)",
            literalTranslation = "He has a heart (Full of heart)",
            figurativeMeaning = "Brave, mature, thoughtful, and possessing courage and emotional fortitude.",
            usageContext = "Praising a leader, child, or athlete who handles adversity with composure and boldness.",
            category = "Daily Idioms (ምሳልያዊ)",
            difficulty = "Beginner"
        ),
        IdiomProverbItem(
            id = "amh_idiom_2",
            languageId = "amharic",
            nativeText = "እጁ ረዘመ",
            phonetic = "Əju räzzämä",
            literalTranslation = "His hand is long",
            figurativeMeaning = "Depending on context: extraordinarily generous/charitable (charity reaches far), or sticky-fingered (prone to stealing).",
            usageContext = "Most commonly used in positive contexts for a philanthropist or host whose generosity reaches everyone.",
            category = "Daily Idioms (ምሳልያዊ)",
            difficulty = "Beginner"
        ),
        IdiomProverbItem(
            id = "amh_idiom_3",
            languageId = "amharic",
            nativeText = "ዓይን አውጣ",
            phonetic = "Ayən awt'a",
            literalTranslation = "Eye-remover",
            figurativeMeaning = "Brazen, shameless, insolent, or impudent without remorse.",
            usageContext = "Criticizing someone who acts disrespectfully without any feeling of shame or modesty.",
            category = "Daily Idioms (ምሳልያዊ)",
            difficulty = "Beginner"
        ),
        IdiomProverbItem(
            id = "amh_idiom_4",
            languageId = "amharic",
            nativeText = "አፉ ፈታ",
            phonetic = "Afu fätta",
            literalTranslation = "His mouth untied / loosened",
            figurativeMeaning = "A toddler beginning to speak words fluently, or a shy person becoming eloquently outspoken.",
            usageContext = "Said warmly about young children reaching verbal milestones or someone opening up in debate.",
            category = "Daily Idioms (ምሳልያዊ)",
            difficulty = "Beginner"
        ),
        IdiomProverbItem(
            id = "amh_idiom_5",
            languageId = "amharic",
            nativeText = "ሆዱ ሰፊ (ሆደ ሰፊ)",
            phonetic = "Hodu säffi (Hodä säffi)",
            literalTranslation = "Wide stomach",
            figurativeMeaning = "Exceptionally patient, tolerant, capable of bearing grievances without seeking revenge.",
            usageContext = "Admiring an elder or mediator who listens to insults calmly and forgives gracefully.",
            category = "Daily Idioms (ምሳልያዊ)",
            difficulty = "Intermediate"
        ),
        IdiomProverbItem(
            id = "amh_idiom_6",
            languageId = "amharic",
            nativeText = "እግሩ ቀለለ",
            phonetic = "Əgru qällälä",
            literalTranslation = "His feet became light",
            figurativeMeaning = "A frequent and warm visitor; someone who regularly checks in on friends and family.",
            usageContext = "Thanking a thoughtful friend who visits your house often without formality.",
            category = "Daily Idioms (ምሳልያዊ)",
            difficulty = "Beginner"
        ),
        IdiomProverbItem(
            id = "amh_idiom_7",
            languageId = "amharic",
            nativeText = "አንገት ደፋ",
            phonetic = "Angät däffa",
            literalTranslation = "He bowed his neck",
            figurativeMeaning = "Humbled himself, admitted fault, showed deference, or accepted shame.",
            usageContext = "Describing someone who realizes their mistake and seeks forgiveness sincerely.",
            category = "Daily Idioms (ምሳልያዊ)",
            difficulty = "Beginner"
        ),
        IdiomProverbItem(
            id = "amh_idiom_8",
            languageId = "amharic",
            nativeText = "ጆሮ ሰጠ",
            phonetic = "Joro sät't'ä",
            literalTranslation = "He gave an ear",
            figurativeMeaning = "Listened attentively with deep respect and earnest consideration.",
            usageContext = "Praising an audience or authority figure that genuinely heeded public grievances.",
            category = "Daily Idioms (ምሳልያዊ)",
            difficulty = "Beginner"
        )
    )

    // =========================================================================
    // 2. CLASSICAL GE'EZ (ግዕዝ) — Classical Maxims, Wisdom & Qəne Wax & Gold
    // =========================================================================

    private fun getGeezIdiomsAndProverbs(): List<IdiomProverbItem> = listOf(
        // --- A. CLASSICAL PROVERBS & PHILOSOPHICAL MAXIMS (ምሳሌያት ወጥበባት) ---
        IdiomProverbItem(
            id = "gez_max_1",
            languageId = "geez",
            nativeText = "ጥበብ ትሐንጽ ቤታ ወታቀውም አዕማዲሃ።",
            phonetic = "T'əbäb təhännəts' beta wä-taqäwwəm 'a'əmadiha.",
            literalTranslation = "Wisdom builds her house and establishes her pillars.",
            figurativeMeaning = "True knowledge is not transient trivia; it is an enduring architectural fortress that sustains families and nations.",
            usageContext = "Proverbs 9:1. The foundational motto inscribed above monastic scriptoriums and Ethiopian scholarly schools.",
            category = "Wisdom (ምሳሌያት)",
            difficulty = "Intermediate"
        ),
        IdiomProverbItem(
            id = "gez_max_2",
            languageId = "geez",
            nativeText = "አልቦ ነገር ዘይሰአኖ ለእግዚአብሔር።",
            phonetic = "'Albo nägär zä-yəsə'ano lä-'Əgzi'abəher.",
            literalTranslation = "There is no thing that is impossible for the Lord God.",
            figurativeMeaning = "No trial, illness, or impossible historical situation is beyond ultimate redemption and divine power.",
            usageContext = "Luke 1:37. Uttered across millennia of Ethiopic manuscripts as an invocation of absolute faith in adversity.",
            category = "Spiritual (መንፈሳዊ)",
            difficulty = "Beginner"
        ),
        IdiomProverbItem(
            id = "gez_max_3",
            languageId = "geez",
            nativeText = "ዘዘርአ ይዓጽድ።",
            phonetic = "Zä-zär'a yə'ats'əd.",
            literalTranslation = "He who sows shall reap.",
            figurativeMeaning = "Universal moral consequence: deeds performed in secret invariably harvest their corresponding rewards or retribution.",
            usageContext = "Quoted in the Didascalia and ethical commentaries to teach accountability and honest labor.",
            category = "Wisdom (ምሳሌያት)",
            difficulty = "Beginner"
        ),
        IdiomProverbItem(
            id = "gez_max_4",
            languageId = "geez",
            nativeText = "ዝምታ ወርቅ ውእቱ ወነገር ብሩር።",
            phonetic = "Zəməta wärq wə'ətu wä-nägär bərur.",
            literalTranslation = "Silence is gold, and speech is silver.",
            figurativeMeaning = "Reflective silence and contemplation are vastly superior to excessive, unconsidered talk.",
            usageContext = "A monastic maxim teaching monks and leaders the spiritual discipline of preserving inner tranquility.",
            category = "Wisdom (ምሳሌያት)",
            difficulty = "Intermediate"
        ),
        IdiomProverbItem(
            id = "gez_max_5",
            languageId = "geez",
            nativeText = "ዕንቈ ባሕርይ ኢይትነደፍ በጸሊም ጸዓዳ።",
            phonetic = "'Ənqwä bahrəy 'i-yətnädäf bä-ts'älim ts'ä'ada.",
            literalTranslation = "A precious sea-pearl is not diminished whether surrounded by black or white dust.",
            figurativeMeaning = "True noble character and moral purity remain undefiled regardless of hostile surroundings or poverty.",
            usageContext = "Used in classical panegyrics and hagiographies to honor scholars persevering through hardship.",
            category = "Wisdom (ምሳሌያት)",
            difficulty = "Advanced"
        ),
        IdiomProverbItem(
            id = "gez_max_6",
            languageId = "geez",
            nativeText = "ሕይወት ዘእንበለ ጥበብ ከመ ጽላሎት ኀላፊ።",
            phonetic = "Həywät zä-'ənbälä t'əbäb kämä ts'əlalot halafi.",
            literalTranslation = "Life without wisdom is like a fleeting shadow.",
            figurativeMeaning = "Mere biological existence without philosophy, virtue, and learning leaves no enduring footprint.",
            usageContext = "Attributed to the Book of the Philosophers (መጽሐፈ ፈላስፋ - Mäts'hafä Fälasfa, 16th century translation).",
            category = "Wisdom (ምሳሌያት)",
            difficulty = "Advanced"
        ),
        IdiomProverbItem(
            id = "gez_max_7",
            languageId = "geez",
            nativeText = "ማይ ዘውሕዘ ኢይገብእ ድኅሪት።",
            phonetic = "May zä-wəhzä 'i-yəgäbbə' dəhrit.",
            literalTranslation = "Water that has flowed past does not return backward.",
            figurativeMeaning = "Time past and words spoken can never be recalled; act with prudence in the present moment.",
            usageContext = "Classical proverb reminding judges and kings to measure their decrees before pronouncement.",
            category = "Caution (ማስጠንቀቂያ)",
            difficulty = "Intermediate"
        ),
        IdiomProverbItem(
            id = "gez_max_8",
            languageId = "geez",
            nativeText = "ፈሪሃ እግዚአብሔር መጀመሪያሃ ለጥበብ።",
            phonetic = "Färiha 'Əgzi'abəher mäjämmäryaha lä-t'əbäb.",
            literalTranslation = "The reverent awe of God is the beginning of wisdom.",
            figurativeMeaning = "Genuine intellect begins with humility before the cosmos and recognition of supreme truth.",
            usageContext = "Psalm 111:10. The core educational premise of all traditional Ethiopic Qəne and Nebab schools.",
            category = "Spiritual (መንፈሳዊ)",
            difficulty = "Beginner"
        ),

        // --- B. CLASSICAL QƏNE (ቅኔ) & WAX AND GOLD IN GE'EZ ---
        IdiomProverbItem(
            id = "gez_qne_1",
            languageId = "geez",
            nativeText = "ሰላም ለኪ ማርያም ድንግለ ሥጋ ወሕሊና / ማዕከለ አዕላፍ ወለተ ዳዊት ሐና።",
            phonetic = "Sälam läki Maryam dənglə śəga wä-həllina / ma'əkälä 'a'əlaf wälätä Dawit Hanna.",
            literalTranslation = "Peace be upon thee Mary, pure in flesh and mind / among myriad daughters of David and Hannah.",
            figurativeMeaning = "The archetypal Ethiopian Qəne meter (ጉባኤ ቃና - Guba'e Qana) uniting classical rhyme and theological depth.",
            waxMeaning = "ሰም (Wax): Traditional liturgical praise of the Virgin Mary, honoring her royal lineage from King David.",
            goldMeaning = "ወርቅ (Gold): The mystical Ark preserving the divine spark within mortal human history against cosmic dissolution.",
            usageContext = "Sung in St. Yared's liturgical Deggwa chant across ecclesiastical ceremonies.",
            category = "Wax & Gold (ሰምና ወርቅ)",
            difficulty = "Expert"
        ),
        IdiomProverbItem(
            id = "gez_qne_2",
            languageId = "geez",
            nativeText = "ንጉሠ ሰላም መጽአ ውስተ ዓለም / ከመ ያድኅን ፍጥረተ ዘተኰነነ በሞት።",
            phonetic = "Nəguśä sälam mäts'a wəstä 'aläm / kämä yad-hən fət'rätä zä-täkwännänä bä-mot.",
            literalTranslation = "The King of Peace arrived into the world / that he might redeem creation condemned to death.",
            figurativeMeaning = "The triumph of light and justice over existential despair and systemic mortality.",
            waxMeaning = "ሰም (Wax): The historical nativity of the Prince of Peace into mortal earthly geography.",
            goldMeaning = "ወርቅ (Gold): The illumination of the human consciousness from spiritual blindness and ethical corruption into enduring freedom.",
            usageContext = "Celebrated during the Feast of the Nativity (ልደት - Gänna) in church and cultural festivals.",
            category = "Wax & Gold (ሰምና ወርቅ)",
            difficulty = "Expert"
        ),
        IdiomProverbItem(
            id = "gez_qne_3",
            languageId = "geez",
            nativeText = "ወልድ ዋሕድ ኀደረ ውስተ ከርሥ / ዘኢይክል ሰማይ ወምድር ጾሮቶ።",
            phonetic = "Wäld Wahəd hadärä wəstä kärś / zä-'i-yəkəl sämay wä-mədər ts'oroto.",
            literalTranslation = "The Only-Begotten dwelt within a womb / whom neither heaven nor earth could contain.",
            figurativeMeaning = "The ultimate Semitic poetic paradox: that the infinite encompasses itself in the humble and finite.",
            waxMeaning = "ሰም (Wax): The physical mystery of a mother bearing a child.",
            goldMeaning = "ወርቅ (Gold): The philosophical wonder that the limitless Universe resides inside the humility of the human heart.",
            usageContext = "Classical theological Qəne analyzed in monasteries for deep poetic composition drills.",
            category = "Wax & Gold (ሰምና ወርቅ)",
            difficulty = "Expert"
        )
    )

    // =========================================================================
    // 3. AFAAN OROMOO — Mammaaksa (Proverbs & Wisdom)
    // =========================================================================

    private fun getOromoIdiomsAndProverbs(): List<IdiomProverbItem> = listOf(
        IdiomProverbItem(
            id = "oro_prov_1",
            languageId = "oromifa",
            nativeText = "Haati hattuun intala hin amantu.",
            phonetic = "Haati hattuun intala hin amantu.",
            literalTranslation = "A thief mother does not trust her daughter.",
            figurativeMeaning = "Guilty people suspect everyone else of their own vices.",
            usageContext = "Addressing paranoid or dishonest individuals who falsely accuse innocent peers.",
            category = "Wisdom (Mammaaksa)",
            difficulty = "Beginner"
        ),
        IdiomProverbItem(
            id = "oro_prov_2",
            languageId = "oromifa",
            nativeText = "Kan lafatti wal dhabe muka wajjin hin koru.",
            phonetic = "Kan lafatti wal dhabe muka wajjin hin koru.",
            literalTranslation = "Those who cannot agree on the ground cannot climb a tree together.",
            figurativeMeaning = "Resolve foundational, basic issues before embarking on ambitious joint enterprises.",
            usageContext = "Gadaa reconciliation councils counseling partners to make peace before starting business.",
            category = "Wisdom (Mammaaksa)",
            difficulty = "Intermediate"
        ),
        IdiomProverbItem(
            id = "oro_prov_3",
            languageId = "oromifa",
            nativeText = "Ijjolleen waa nyaatti malee waa hin beektu.",
            phonetic = "Ijjolleen waa nyaatti malee waa hin beektu.",
            literalTranslation = "Children consume things, but they do not understand the consequences.",
            figurativeMeaning = "Inexperience leads to taking actions without realizing long-term gravity.",
            usageContext = "Counseling younger community members to seek counsel from elders.",
            category = "Caution (Mammaaksa)",
            difficulty = "Beginner"
        ),
        IdiomProverbItem(
            id = "oro_prov_4",
            languageId = "oromifa",
            nativeText = "Namni farda barbaadu harree hin dhawatu.",
            phonetic = "Namni farda barbaadu harree hin dhawatu.",
            literalTranslation = "A man seeking a thoroughbred horse does not beat his donkey.",
            figurativeMeaning = "Do not mistreat or abandon the humble resources you possess today while aspiring for greatness tomorrow.",
            usageContext = "Emphasizing contentment, gratitude, and pragmatic stewardship.",
            category = "Wisdom (Mammaaksa)",
            difficulty = "Intermediate"
        )
    )

    // =========================================================================
    // 4. TIGRINYA (ትግርኛ) — ምስላታትን ተረትን
    // =========================================================================

    private fun getTigrinyaIdiomsAndProverbs(): List<IdiomProverbItem> = listOf(
        IdiomProverbItem(
            id = "tig_prov_1",
            languageId = "tigrinya",
            nativeText = "ቀስ ብቀስ ቋቚሓ ብእግራ ትኸይድ።",
            phonetic = "Qäs bə-qäs qwaqwəha bə-'əgra təxäyyəd.",
            literalTranslation = "Slowly, slowly an egg walks on its legs.",
            figurativeMeaning = "Steadfast patience and perseverance overcome impossible odds.",
            usageContext = "Encouraging patience during long-term studies, apprenticeships, or hardships.",
            category = "Patience (ትዕግስቲ)",
            difficulty = "Beginner"
        ),
        IdiomProverbItem(
            id = "tig_prov_2",
            languageId = "tigrinya",
            nativeText = "ድሪ እንተ ሓበረ ኣንበሳ ይኣስር።",
            phonetic = "Dəri 'əntä habärä 'anbässa yə'assər.",
            literalTranslation = "When threads unite, they tie up a lion.",
            figurativeMeaning = "Collective unity and communal solidarity conquer any adversary.",
            usageContext = "A direct Tigrinya cognate of the ancient pan-Ethio-Semitic unity proverb.",
            category = "Wisdom (ምስላታት)",
            difficulty = "Beginner"
        ),
        IdiomProverbItem(
            id = "tig_prov_3",
            languageId = "tigrinya",
            nativeText = "ሰብ ብተስፋ ይነብር።",
            phonetic = "Säb bə-täsfa yənäbbər.",
            literalTranslation = "A human being lives by hope.",
            figurativeMeaning = "Hope and vision are the bedrock that sustain life through famine and trial.",
            usageContext = "Consoling the bereaved or those enduring severe economic distress.",
            category = "Wisdom (ምስላታት)",
            difficulty = "Beginner"
        ),
        IdiomProverbItem(
            id = "tig_prov_4",
            languageId = "tigrinya",
            nativeText = "ልቢ ኣለዎ።",
            phonetic = "Ləbbi 'alläwo.",
            literalTranslation = "He has a heart.",
            figurativeMeaning = "He possesses courage, maturity, wisdom, and deep compassion.",
            usageContext = "Commending an upright, courageous community leader.",
            category = "Daily Idioms (ምሳልያዊ)",
            difficulty = "Beginner"
        )
    )

    // =========================================================================
    // 5. SOMALI (Af-Soomaali) — Maahmaahyo (Proverbs)
    // =========================================================================

    private fun getSomaliIdiomsAndProverbs(): List<IdiomProverbItem> = listOf(
        IdiomProverbItem(
            id = "som_prov_1",
            languageId = "somali",
            nativeText = "Aqoon la'aani waa iftiin la'aan.",
            phonetic = "'Aqoon la'aani waa iftiin la'aan.",
            literalTranslation = "Being without knowledge is being without light.",
            figurativeMeaning = "Ignorance is darkness; education and knowledge illuminate the pathway of life.",
            usageContext = "The iconic national Somali educational proverb, celebrated across schools and poetry.",
            category = "Wisdom (Maahmaah)",
            difficulty = "Beginner"
        ),
        IdiomProverbItem(
            id = "som_prov_2",
            languageId = "somali",
            nativeText = "Far kaliya fool ma dhaqdo.",
            phonetic = "Far kaliya fool ma dhaqdo.",
            literalTranslation = "A single finger cannot wash the face.",
            figurativeMeaning = "One person alone cannot accomplish collective tasks; collaboration is necessary.",
            usageContext = "Used when rallying clan councils or teams to cooperate toward shared goals.",
            category = "Wisdom (Maahmaah)",
            difficulty = "Beginner"
        ),
        IdiomProverbItem(
            id = "som_prov_3",
            languageId = "somali",
            nativeText = "Nin geel ku jira geel baa lagu yaqaan.",
            phonetic = "Nin geel ku jira geel baa lagu yaqaan.",
            literalTranslation = "A man who herds camels is known among camels.",
            figurativeMeaning = "A person's environment, profession, and daily company define his identity and reputation.",
            usageContext = "Teaching self-awareness and awareness of how society perceives one's associates.",
            category = "Wisdom (Maahmaah)",
            difficulty = "Intermediate"
        ),
        IdiomProverbItem(
            id = "som_prov_4",
            languageId = "somali",
            nativeText = "Af daboolan waa dahab.",
            phonetic = "Af daboolan waa dahab.",
            literalTranslation = "A closed mouth is gold.",
            figurativeMeaning = "Restraint in speech and keeping quiet prevents unnecessary strife and saves lives.",
            usageContext = "Somali equivalent of 'silence is gold', highly respected in elder assemblies.",
            category = "Caution (Maahmaah)",
            difficulty = "Beginner"
        )
    )
}
