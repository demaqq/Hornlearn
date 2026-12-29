package com.example.data.repository

import com.example.data.models.AgeParallelSentence
import com.example.data.models.CorpusDomain
import com.example.util.EthiopicTextNormalizer

/**
 * Hybrid AGE Parallel Corpus Repository
 * 
 * Curated from the AGE (Amharic, Ge'ez, English) tripartite dataset
 * (LoResMT 2024, Ademtew & Birbo) and augmented with modern conversational,
 * literary, and classical liturgical texts.
 */
class AgeParallelCorpusRepository {

    private val tripartiteCorpus: List<AgeParallelSentence> = listOf(
        // --- 1. MODERN & NOVEL/NEWS DOMAIN (The AGE 1,000 Modern Sentences) ---
        AgeParallelSentence(
            id = "age_mod_001",
            geezText = "ጥበብ ወፍልስፍና ይመርሑ ኅሊና ሰብእ ውስተ ብርሃን።",
            amharicText = "ጥበብና ፍልስፍና የሰውን አእምሮ ወደ ብርሃን ይመራሉ።",
            englishText = "Wisdom and philosophy lead the human mind into light.",
            domain = CorpusDomain.MODERN_SECULAR,
            sourceReference = "HornLearn example, source not confirmed",
            geezPhonetic = "T'əbäb wä-fəlsəfna yəmärrəhu həllina säb' wəstä bərhan.",
            amharicPhonetic = "T'əbäbənna fəlsəfna yäsäwən a'əmro wädä bərhan yəmärralu.",
            linguisticNotes = "Demonstrates secular vocabulary development in modern Ge'ez prose."
        ),
        AgeParallelSentence(
            id = "age_mod_002",
            geezText = "ሀገር ትትሐነጽ በእደወ ደቂቃ ወበጽንዐ ሕዝባ።",
            amharicText = "አገር በልጆቿ እጆችና በሕዝቧ ጥንካሬ ትገነባለች።",
            englishText = "A nation is built by the hands of its children and the resilience of its people.",
            domain = CorpusDomain.MODERN_SECULAR,
            sourceReference = "HornLearn example, source not confirmed",
            geezPhonetic = "Hagär təthännäts' bä-'ədäwä däqiqa wä-bä-ts'ən'ä həzba.",
            amharicPhonetic = "Agär bäləjjochwa əjjochənna bähəzbwa t'ənkare təgännäballäch.",
            linguisticNotes = "Passive-reflexive stem ትትሐነጽ (təthännäts') matching Amharic ትገነባለች."
        ),
        AgeParallelSentence(
            id = "age_mod_003",
            geezText = "ትምህርት ውእቱ መሠረተ ኵሉ ዕበይ ወልዕልና።",
            amharicText = "ትምህርት የሁሉም ታላቅነትና ልዕልና መሠረት ነው።",
            englishText = "Education is the foundation of all greatness and dignity.",
            domain = CorpusDomain.MODERN_SECULAR,
            sourceReference = "HornLearn example, source not confirmed",
            geezPhonetic = "Təməhərt wə'ətu mäsärätä kwellu 'əbäy wä-lə'əlna.",
            amharicPhonetic = "Təməhərt yähullum talaqənnätənna lə'əlna mäsärät näw.",
            linguisticNotes = "Construct state 'መሠረተ ኵሉ' (foundation of all) with classical -ä ending."
        ),
        AgeParallelSentence(
            id = "age_mod_004",
            geezText = "ነጋድያን ይትጋብኡ ውስተ ዕዳጋ ከመ ይሣየጡ ወይሢጡ ንዋየ።",
            amharicText = "ነጋዴዎች ሸቀጥ ለመግዛትና ለመሸጥ በገበያ ይሰበሰባሉ።",
            englishText = "Merchants gather at the market to buy and sell goods.",
            domain = CorpusDomain.MODERN_SECULAR,
            sourceReference = "HornLearn example, source not confirmed",
            geezPhonetic = "Nägadyan yətgab'u wəstä 'ədaga kämä yəśśayät'u wä-yəśśit'u nəwayä.",
            amharicPhonetic = "Nägadewoch shäqät' lämägzatənna lämäshät' bägäbäya yəsäbässäbalu.",
            linguisticNotes = "Verb of trade: ይሣየጡ (to buy) vs ይሢጡ (to sell) with accusative ንዋየ."
        ),

        // --- 2. CONVERSATIONAL & DAILY DIALOGUES ---
        AgeParallelSentence(
            id = "age_conv_001",
            geezText = "ሰላም ለከ! እፎ ኀደርከ በዳኅና ወበዕረፍት?",
            amharicText = "ሰላም ለአንተ! እንዴት አደርክ በደኅናና በእረፍት?",
            englishText = "Peace be upon you! How did you spend the night in health and rest?",
            domain = CorpusDomain.CONVERSATIONAL,
            sourceReference = "HornLearn Dialogue Alignment",
            geezPhonetic = "Sälam läkä! Əfo hadärkä bä-dähanā wä-bä-'ərəft?",
            amharicPhonetic = "Sälam la'antä! Əndet adärk bädähnan na bə'ərəft?",
            linguisticNotes = "Standard polite morning greeting with second-person masculine suffix -ከ (-kä)."
        ),
        AgeParallelSentence(
            id = "age_conv_002",
            geezText = "እግዚአብሔር ይባርክ ቤተከ ወሕይወተከ!",
            amharicText = "እግዚአብሔር ቤትህንና ሕይወትህን ይባርክ!",
            englishText = "May God bless your home and your life!",
            domain = CorpusDomain.CONVERSATIONAL,
            sourceReference = "HornLearn Traditional Greetings",
            geezPhonetic = "Əgzi'abəher yəbarək betäkä wä-həywätäkä!",
            amharicPhonetic = "Əgzi'abəher betəhənna həywätəhən yəbarək!",
            linguisticNotes = "Type C verb ባረከ in Jussive form: ይባርክ (yəbarək)."
        ),
        AgeParallelSentence(
            id = "age_conv_003",
            geezText = "ንዑ ንስተይ ቡና ማዕከለ አዝማድ ወአዕሩክ።",
            amharicText = "ኑ በዘመዶችና በወዳጆች መካከል ቡና እንጠጣ።",
            englishText = "Come, let us drink coffee among relatives and companions.",
            domain = CorpusDomain.CONVERSATIONAL,
            sourceReference = "HornLearn example, source not confirmed",
            geezPhonetic = "Nə'u nəstäy bunna ma'əkälä 'azmad wä-'a'əruk.",
            amharicPhonetic = "Nu bäzämädochənna bäwäddajoch mäkkakäl bunna ənt'ät'a.",
            linguisticNotes = "Imperative plural 'ንዑ' (Come ye!) with 1st person plural cohortative 'ንስተይ'."
        ),
        AgeParallelSentence(
            id = "age_conv_004",
            geezText = "መኑ ውእቱ ስምከ ወእምአይቴ ብሔር መጻእከ?",
            amharicText = "ስምህ ማን ነው? ከየትስ አገር መጣህ?",
            englishText = "What is your name and from which land did you come?",
            domain = CorpusDomain.CONVERSATIONAL,
            sourceReference = "HornLearn example, source not confirmed",
            geezPhonetic = "Männu wə'ətu səməkä wä-'əm-'ayte bəher mäts'a'kä?",
            amharicPhonetic = "Səməh man näw? Käyətəs agär mätt'ah?",
            linguisticNotes = "Interrogative syntax: መኑ ውእቱ (who is) + እምአይቴ (from where)."
        ),

        // --- 3. LITURGICAL & CLASSICAL SCRIPTURE (Book of Jubilees / Kufale, Bible, Siddur) ---
        AgeParallelSentence(
            id = "age_lit_001",
            geezText = "ቀዳሚሁ ቃል ውእቱ ወውእቱ ቃል ኀበ እግዚአብሔር ውእቱ ወእግዚአብሔር ውእቱ ቃል።",
            amharicText = "በመጀመሪያ ቃል ነበረ፥ ቃልም በእግዚአብሔር ዘንድ ነበረ፥ ቃልም እግዚአብሔር ነበረ።",
            englishText = "In the beginning was the Word, and the Word was with God, and the Word was God.",
            domain = CorpusDomain.LITURGICAL_BIBLICAL,
            sourceReference = "AGE Biblical Corpus (John 1:1 / Ethiopic Bible)",
            geezPhonetic = "Qädamihu qal wə'ətu wä-wə'ətu qal habä Əgzi'abəher wə'ətu...",
            amharicPhonetic = "Bämäjämäriya qal näbärä, qaləm ba'Əgzi'abəher zänd näbärä...",
            linguisticNotes = "Classic copula construct with temporal adverb ቀዳሚሁ (in the origin of it)."
        ),
        AgeParallelSentence(
            id = "age_lit_002",
            geezText = "ወነገሠት ንግሥተ ሳባ በብሔረ አክሱም በጥበብ ወበሞገስ።",
            amharicText = "ንግሥት ሳባ በአክሱም ምድር በጥበብና በሞገስ ነገሠች።",
            englishText = "And the Queen of Sheba reigned in the land of Axum in wisdom and grace.",
            domain = CorpusDomain.LITURGICAL_BIBLICAL,
            sourceReference = "HornLearn example, source not confirmed",
            geezPhonetic = "Wä-nägäśät Nəgəśtä Saba bä-Bəherä Aksum bä-t'əbäb wä-bä-mogäs.",
            amharicPhonetic = "Nəgəśt Saba ba'Aksum mədər bät'əbäbənna bämogäs näggäsäch.",
            linguisticNotes = "Historical chronicle: 3rd fem. sing. perfect ነገሠት (nägäśät)."
        ),
        AgeParallelSentence(
            id = "age_lit_003",
            geezText = "ስብሐት ለእግዚአብሔር በአርያም ወሰላም በምድር ሥምረቱ ለሰብእ።",
            amharicText = "ክብር ለእግዚአብሔር በአርያም ይሁን፥ ሰላምም በምድር ለሰውም በጎ ፈቃድ።",
            englishText = "Glory to God in the highest, and on earth peace, goodwill toward men.",
            domain = CorpusDomain.LITURGICAL_BIBLICAL,
            sourceReference = "Liturgical Doxology (Luke 2:14 / Awde Mehret)",
            geezPhonetic = "Səbhat lä-'Əgzi'abəher bä-'aryam wä-sälam bä-mədər śəmrätu lä-säb'.",
            amharicPhonetic = "Kəbər la'Əgzi'abəher bä'aryam yəhun, sälaməm bämədər...",
            linguisticNotes = "The angels' song from Luke 2:14, used in church prayer."
        ),
        AgeParallelSentence(
            id = "age_lit_004",
            geezText = "ወጸሐፈ ሙሴ ኵሎ ቃላተ እግዚአብሔር ውስተ መጽሐፈ ሕግ።",
            amharicText = "ሙሴም የእግዚአብሔርን ቃላት ሁሉ በሕግ መጽሐፍ ውስጥ ጻፈ።",
            englishText = "And Moses wrote all the words of God in the book of the law.",
            domain = CorpusDomain.LITURGICAL_BIBLICAL,
            sourceReference = "Compare Exodus 24:4 and Deuteronomy 31:24",
            geezPhonetic = "Wä-ts'ähäfä Muse kwəllo qalatä 'Əgzi'abəher wəstä mäts'hafä həgg.",
            amharicPhonetic = "Musem ya'Əgzi'abəherən qalat hullu bähəgg mäts'haf wəsht' ts'afä.",
            linguisticNotes = "Plural accusative ቃላተ (words) with status constructus መጽሐፈ ሕግ."
        ),

        // --- 4. SCHOLARLY & GRAMMAR PARADIGMS (Lambdin & Leslau Lexicon) ---
        AgeParallelSentence(
            id = "age_gram_001",
            geezText = "ቀተለ (Type A) ↔ ቀደሰ (Type B) ↔ ባረከ (Type C)",
            amharicText = "ገደለ (ቀተለ) ↔ ቀደሰ (ቀደሰ) ↔ ባረከ (ባረከ)",
            englishText = "He killed (Type A) ↔ He sanctified (Type B) ↔ He blessed (Type C)",
            domain = CorpusDomain.SCHOLARLY_GRAMMAR,
            sourceReference = "Thomas O. Lambdin & Leslau (1987)",
            geezPhonetic = "Qätälä ↔ Qäddäsä ↔ Baräkä",
            amharicPhonetic = "Gäddälä ↔ Qäddäsä ↔ Baräkä",
            linguisticNotes = "The 3 fundamental verbal stems of Semitic morphology."
        ),
        AgeParallelSentence(
            id = "age_gram_002",
            geezText = "ንጉሠ ነገሥት ውእቱ መጋቤ ኵሉ ዓለም።",
            amharicText = "የነገሥታት ንጉሥ የዓለም ሁሉ መጋቢ (አስተዳዳሪ) ነው።",
            englishText = "The King of Kings is the governor of the entire universe.",
            domain = CorpusDomain.SCHOLARLY_GRAMMAR,
            sourceReference = "Leslau Root Lexicon (√ n-g-ś & √ m-g-b)",
            geezPhonetic = "Nəguśä Nägäśt wə'ətu mäggabe kwəllu 'aläm.",
            amharicPhonetic = "Yänägaśtat nəguś yä'aläm hullu mäggabi näw.",
            linguisticNotes = "Shows double construct state: ንጉሠ ነገሥት and መጋቤ ኵሉ."
        )
    )

    /**
     * Search the tripartite parallel corpus with fuzzy matching and homophone normalization.
     */
    fun searchTripartiteCorpus(
        query: String,
        domainFilter: CorpusDomain? = null,
        enableHomophoneNormalization: Boolean = true
    ): List<AgeParallelSentence> {
        val q = query.trim()
        if (q.isEmpty()) {
            return if (domainFilter != null) {
                tripartiteCorpus.filter { it.domain == domainFilter }
            } else {
                tripartiteCorpus
            }
        }

        val normalizedQuery = if (enableHomophoneNormalization) {
            EthiopicTextNormalizer.fullClean(q).lowercase()
        } else {
            q.lowercase()
        }

        return tripartiteCorpus.filter { item ->
            val matchesDomain = (domainFilter == null || item.domain == domainFilter)
            if (!matchesDomain) return@filter false

            val geezNormalized = if (enableHomophoneNormalization) {
                EthiopicTextNormalizer.fullClean(item.geezText).lowercase()
            } else {
                item.geezText.lowercase()
            }

            val amharicNormalized = if (enableHomophoneNormalization) {
                EthiopicTextNormalizer.fullClean(item.amharicText).lowercase()
            } else {
                item.amharicText.lowercase()
            }

            val englishMatches = item.englishText.lowercase().contains(normalizedQuery)
            val geezMatches = geezNormalized.contains(normalizedQuery)
            val amharicMatches = amharicNormalized.contains(normalizedQuery)

            englishMatches || geezMatches || amharicMatches
        }
    }

    fun getAllSentences(): List<AgeParallelSentence> = tripartiteCorpus

    fun getSentencesByDomain(domain: CorpusDomain): List<AgeParallelSentence> {
        return tripartiteCorpus.filter { it.domain == domain }
    }

    /**
     * Export the corpus as a JSON dataset string (ready for fine-tuning or dataset sharing).
     */
    fun exportDatasetAsJson(): String {
        val sb = StringBuilder()
        sb.append("[\n")
        tripartiteCorpus.forEachIndexed { index, item ->
            sb.append("  {\n")
            sb.append("    \"id\": \"${item.id}\",\n")
            sb.append("    \"gez\": \"${item.geezText}\",\n")
            sb.append("    \"amh\": \"${item.amharicText}\",\n")
            sb.append("    \"eng\": \"${item.englishText}\",\n")
            sb.append("    \"domain\": \"${item.domain.name}\",\n")
            sb.append("    \"source\": \"${item.sourceReference}\"\n")
            sb.append("  }")
            if (index < tripartiteCorpus.size - 1) sb.append(",")
            sb.append("\n")
        }
        sb.append("]")
        return sb.toString()
    }
}
