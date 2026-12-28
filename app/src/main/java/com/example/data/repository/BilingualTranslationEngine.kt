package com.example.data.repository

import com.example.data.models.HornLanguage
import com.example.data.models.Question

data class BilingualOption(
    val text: String,
    val translation: String,
    val phonetic: String = ""
)

data class BilingualQuestionData(
    val id: String,
    val promptPrimary: String,
    val promptNative: String,
    val targetWord: String,
    val targetPhonetic: String,
    val targetTranslation: String,
    val options: List<BilingualOption>,
    val correctAnswerIndex: Int,
    val culturalTip: String? = null,
    val isViceVersa: Boolean = false
)

object BilingualTranslationEngine {

    // Multilingual dictionary database mapping canonical concepts across all 6 languages
    // canonical key -> Map<languageId, translation>
    private val canonicalDictionary = mapOf(
        // Core Divine & Cosmic Concepts
        "god" to mapOf(
            "geez" to "እግዚአብሔር",
            "amharic" to "እግዚአብሔር (አምላክ)",
            "english" to "God / Supreme Lord",
            "tigrinya" to "እግዚአብሔር (ኣምላኽ)",
            "oromifa" to "Waaqa",
            "somali" to "Eebbe / Ilaah"
        ),
        "king" to mapOf(
            "geez" to "ንጉሥ",
            "amharic" to "ንጉሥ (መሪ)",
            "english" to "King / Emperor",
            "tigrinya" to "ንጉስ",
            "oromifa" to "Mootii",
            "somali" to "Boqor"
        ),
        "lord" to mapOf(
            "geez" to "እግዚእ",
            "amharic" to "ጌታ / አሳዳሪ",
            "english" to "Lord / Master",
            "tigrinya" to "ጎይታ",
            "oromifa" to "Gooftaa",
            "somali" to "Sayid / Sayidka"
        ),
        "priest" to mapOf(
            "geez" to "ካህን",
            "amharic" to "ካህን / ቄስ",
            "english" to "Priest / Clergy",
            "tigrinya" to "ካህን",
            "oromifa" to "Lubaa",
            "somali" to "Baadaari / Wadaad"
        ),
        "doctor" to mapOf(
            "geez" to "ሐኪም",
            "amharic" to "ሐኪም (ባለ መድኃኒት)",
            "english" to "Doctor / Physician",
            "tigrinya" to "ሓኪም",
            "oromifa" to "Ogeessa Fayyaa",
            "somali" to "Dhakhtar"
        ),
        "light" to mapOf(
            "geez" to "ብርሃን",
            "amharic" to "ብርሃን (ፀዳል)",
            "english" to "Light / Illumination",
            "tigrinya" to "ብርሃን",
            "oromifa" to "Ifa",
            "somali" to "Nuur / Iftiin"
        ),
        "darkness" to mapOf(
            "geez" to "ጽልመት",
            "amharic" to "ጨለማ",
            "english" to "Darkness",
            "tigrinya" to "ጸልማት",
            "oromifa" to "Dukkana",
            "somali" to "Gudcur"
        ),
        "peace" to mapOf(
            "geez" to "ሰላም",
            "amharic" to "ሰላም",
            "english" to "Peace / Hello",
            "tigrinya" to "ሰላም",
            "oromifa" to "Nagaa",
            "somali" to "Nabad"
        ),
        "peace_upon_you_m" to mapOf(
            "geez" to "ሰላም ለከ",
            "amharic" to "ሰላም ላንተ ይሁን (እንደምን አለህ)",
            "english" to "Peace be upon you (to male)",
            "tigrinya" to "ሰላም ንዓኻ",
            "oromifa" to "Nagaan siif haa ta'u",
            "somali" to "Nabad gelyo korkaada ha ahaato"
        ),
        "peace_upon_you_f" to mapOf(
            "geez" to "ሰላም ለኪ",
            "amharic" to "ሰላም ላንቺ ይሁን (እንደምን አለሽ)",
            "english" to "Peace be upon you (to female)",
            "tigrinya" to "ሰላም ንዓኺ",
            "oromifa" to "Nagaan siif haa ta'u",
            "somali" to "Nabad gelyo korkaada ha ahaato"
        ),
        "good_morning" to mapOf(
            "geez" to "እፎ ኀደርከ?",
            "amharic" to "እንደምን አደርክ?",
            "english" to "Good morning / How was your night?",
            "tigrinya" to "ከመይ ሓዲርካ?",
            "oromifa" to "Akkam bulte?",
            "somali" to "Sidee u seexatay?"
        ),
        "thank_you" to mapOf(
            "geez" to "አእኩቶት",
            "amharic" to "አመሰግናለሁ",
            "english" to "Thank you / Gratitude",
            "tigrinya" to "የቐንየለይ",
            "oromifa" to "Galatoomaa",
            "somali" to "Mahadsanid"
        ),
        "amen" to mapOf(
            "geez" to "አሜን",
            "amharic" to "አሜን (ይሁን)",
            "english" to "Amen (So be it)",
            "tigrinya" to "ኣሜን",
            "oromifa" to "Amiin",
            "somali" to "Aamiin"
        ),
        "blessed" to mapOf(
            "geez" to "ቡሩክ አንተ",
            "amharic" to "የተባረክህ ነህ",
            "english" to "Blessed are you",
            "tigrinya" to "ብሩኽ ኢኻ",
            "oromifa" to "Eebbifamaa dha",
            "somali" to "Barakaysan tahay"
        ),
        "name_of_father" to mapOf(
            "geez" to "በስመ አብ",
            "amharic" to "በአብ ስም",
            "english" to "In the name of the Father",
            "tigrinya" to "ብስሚ ኣብ",
            "oromifa" to "Maqaa Abbaatiin",
            "somali" to "Magaca Aabbaha"
        ),

        // Kinship
        "father" to mapOf(
            "geez" to "አብ",
            "amharic" to "አባት",
            "english" to "Father",
            "tigrinya" to "ኣቦ",
            "oromifa" to "Abbaa",
            "somali" to "Aabbo"
        ),
        "mother" to mapOf(
            "geez" to "እም",
            "amharic" to "እናት",
            "english" to "Mother",
            "tigrinya" to "ኣደ",
            "oromifa" to "Haadha",
            "somali" to "Hooyo"
        ),
        "son" to mapOf(
            "geez" to "ወልድ",
            "amharic" to "ወንድ ልጅ (ልጅ)",
            "english" to "Son / Male child",
            "tigrinya" to "ወዲ",
            "oromifa" to "Ilma",
            "somali" to "Wiil"
        ),
        "daughter" to mapOf(
            "geez" to "ወለት",
            "amharic" to "ሴት ልጅ",
            "english" to "Daughter",
            "tigrinya" to "ጓል",
            "oromifa" to "Intala",
            "somali" to "Gabar"
        ),
        "brother" to mapOf(
            "geez" to "እኅው",
            "amharic" to "ወንድም",
            "english" to "Brother",
            "tigrinya" to "ሓው",
            "oromifa" to "Obboleessa",
            "somali" to "Walaal"
        ),
        "sister" to mapOf(
            "geez" to "እኅት",
            "amharic" to "እህት",
            "english" to "Sister",
            "tigrinya" to "ሓፍቲ",
            "oromifa" to "Obboleettii",
            "somali" to "Walaashaa"
        ),
        "child" to mapOf(
            "geez" to "ውሉድ",
            "amharic" to "ልጅ",
            "english" to "Child / Offspring",
            "tigrinya" to "ቆልዓ",
            "oromifa" to "Mucaa",
            "somali" to "Ilmo"
        ),

        // Elements, Nature & Sustenance
        "water" to mapOf(
            "geez" to "ማይ",
            "amharic" to "ውሃ",
            "english" to "Water",
            "tigrinya" to "ማይ",
            "oromifa" to "Bishaan",
            "somali" to "Biyo"
        ),
        "bread" to mapOf(
            "geez" to "ኅብስት",
            "amharic" to "ዳቦ (ኅብስት)",
            "english" to "Bread / Holy Loaf",
            "tigrinya" to "ባኒ / ጣይታ",
            "oromifa" to "Daabboo",
            "somali" to "Roodhi"
        ),
        "house" to mapOf(
            "geez" to "ቤት",
            "amharic" to "ቤት (መኖሪያ)",
            "english" to "House / Home",
            "tigrinya" to "ገዛ",
            "oromifa" to "Mana",
            "somali" to "Guri"
        ),
        "book" to mapOf(
            "geez" to "መጽሐፍ",
            "amharic" to "መጽሐፍ",
            "english" to "Book / Manuscript",
            "tigrinya" to "መጽሓፍ",
            "oromifa" to "Kitaaba",
            "somali" to "Buug"
        ),
        "sky" to mapOf(
            "geez" to "ሰማይ",
            "amharic" to "ሰማይ",
            "english" to "Sky / Heaven",
            "tigrinya" to "ሰማይ",
            "oromifa" to "Sami",
            "somali" to "Cir"
        ),
        "earth" to mapOf(
            "geez" to "ምድር",
            "amharic" to "ምድር (መሬት)",
            "english" to "Earth / Land",
            "tigrinya" to "ምድሪ",
            "oromifa" to "Dachee",
            "somali" to "Dhul"
        ),
        "fire" to mapOf(
            "geez" to "እሳት",
            "amharic" to "እሳት",
            "english" to "Fire",
            "tigrinya" to "ሓዊ",
            "oromifa" to "Ibiddan",
            "somali" to "Dab"
        ),
        "sun" to mapOf(
            "geez" to "ፀሐይ",
            "amharic" to "ፀሐይ",
            "english" to "Sun",
            "tigrinya" to "ጸሓይ",
            "oromifa" to "Aduu",
            "somali" to "Qorrax"
        ),
        "moon" to mapOf(
            "geez" to "ወርኅ",
            "amharic" to "ጨረቃ",
            "english" to "Moon",
            "tigrinya" to "ወርሒ",
            "oromifa" to "Ji'a",
            "somali" to "Dayax"
        ),
        "lion" to mapOf(
            "geez" to "አንበሳ",
            "amharic" to "አንበሳ",
            "english" to "Lion",
            "tigrinya" to "ኣንበሳ",
            "oromifa" to "Leenca",
            "somali" to "Libaax"
        ),
        "elephant" to mapOf(
            "geez" to "ዝሆን",
            "amharic" to "ዝሆን",
            "english" to "Elephant",
            "tigrinya" to "ሓርማዝ",
            "oromifa" to "Arba",
            "somali" to "Maroodi"
        ),
        "horse" to mapOf(
            "geez" to "ፈረስ",
            "amharic" to "ፈረስ",
            "english" to "Horse",
            "tigrinya" to "ፈረስ",
            "oromifa" to "Farda",
            "somali" to "Faras"
        ),
        "leopard" to mapOf(
            "geez" to "ነብር",
            "amharic" to "ነብር",
            "english" to "Leopard",
            "tigrinya" to "ነብሪ",
            "oromifa" to "Qeerransa",
            "somali" to "Shabeel"
        ),

        // Verbs & Conjugations
        "he_killed" to mapOf(
            "geez" to "ቀተለ",
            "amharic" to "ገደለ (ድል ነሳ)",
            "english" to "He killed / conquered",
            "tigrinya" to "ቀተለ",
            "oromifa" to "Ajjeese",
            "somali" to "Wuu dilay"
        ),
        "i_killed" to mapOf(
            "geez" to "ቀተልኩ",
            "amharic" to "ገደልኩ (ድል ነሳሁ)",
            "english" to "I killed / conquered",
            "tigrinya" to "ቀተልኩ",
            "oromifa" to "Ajjeesen",
            "somali" to "Waan dilay"
        ),
        "you_m_killed" to mapOf(
            "geez" to "ቀተልከ",
            "amharic" to "ገደልክ (ድል ነሳህ)",
            "english" to "You (m) killed",
            "tigrinya" to "ቀተልካ",
            "oromifa" to "Ajjeeste",
            "somali" to "Waad dishay"
        ),
        "she_killed" to mapOf(
            "geez" to "ቀተለት",
            "amharic" to "ገደለች",
            "english" to "She killed",
            "tigrinya" to "ቀተለት",
            "oromifa" to "Ajjeeste",
            "somali" to "Way dishay"
        ),
        "they_killed" to mapOf(
            "geez" to "ቀተሉ",
            "amharic" to "ገደሉ",
            "english" to "They killed",
            "tigrinya" to "ቀተሉ",
            "oromifa" to "Ajjeesan",
            "somali" to "Way dileen"
        ),
        "he_went" to mapOf(
            "geez" to "ሖረ",
            "amharic" to "ሄደ",
            "english" to "He went / walked",
            "tigrinya" to "ኸደ",
            "oromifa" to "Deeme",
            "somali" to "Wuu tagay"
        ),
        "he_spoke" to mapOf(
            "geez" to "ነበበ",
            "amharic" to "ተናገረ (አነበበ)",
            "english" to "He spoke / read",
            "tigrinya" to "ተዛረበ",
            "oromifa" to "Dubbate",
            "somali" to "Wuu hadlay"
        ),
        "he_sat" to mapOf(
            "geez" to "ነበረ",
            "amharic" to "ተቀመጠ (ኖረ)",
            "english" to "He sat / remained",
            "tigrinya" to "ተቐመጠ",
            "oromifa" to "Taa'e",
            "somali" to "Wuu fadhiistay"
        ),
        "he_reigned" to mapOf(
            "geez" to "ነገሠ",
            "amharic" to "ነገሠ",
            "english" to "He reigned as king",
            "tigrinya" to "ነገሰ",
            "oromifa" to "Mootii ta'e",
            "somali" to "Boqor noqday"
        ),
        "he_did" to mapOf(
            "geez" to "ገብረ",
            "amharic" to "አደረገ (ሠራ)",
            "english" to "He made / did",
            "tigrinya" to "ገበረ",
            "oromifa" to "Hojjete",
            "somali" to "Wuu sameeyay"
        ),
        "i_broke" to mapOf(
            "geez" to "ሰበርኩ",
            "amharic" to "ሰበርኩ",
            "english" to "I broke",
            "tigrinya" to "ሰበርኩ",
            "oromifa" to "Caccabse",
            "somali" to "Waan jebiyay"
        ),
        "i_will_break" to mapOf(
            "geez" to "እሰብር",
            "amharic" to "እሰብራለሁ",
            "english" to "I will break",
            "tigrinya" to "ክሰብሮ እየ",
            "oromifa" to "Nan caccabsa",
            "somali" to "Waan jebinayaa"
        ),
        "she_is" to mapOf(
            "geez" to "ይእቲ",
            "amharic" to "ናት (ነች)",
            "english" to "She is (copula)",
            "tigrinya" to "እያ",
            "oromifa" to "Isheedha",
            "somali" to "Waa iyada"
        ),
        "he_is" to mapOf(
            "geez" to "ውእቱ",
            "amharic" to "ነው",
            "english" to "He is (copula)",
            "tigrinya" to "እዩ",
            "oromifa" to "Inniidha",
            "somali" to "Waa isaga"
        ),
        "they_are" to mapOf(
            "geez" to "እሙንቱ",
            "amharic" to "ናቸው",
            "english" to "They are (copula)",
            "tigrinya" to "እዮም",
            "oromifa" to "Isaaniidha",
            "somali" to "Waa iyaga"
        ),
        "i_am" to mapOf(
            "geez" to "አነ",
            "amharic" to "ነኝ",
            "english" to "I am (copula)",
            "tigrinya" to "እየ",
            "oromifa" to "Anadha",
            "somali" to "Waxaan ahay"
        ),

        // Ethiopic Numerals (፩ - ፲)
        "one" to mapOf(
            "geez" to "፩ (አሐዱ)",
            "amharic" to "፩ (አንድ)",
            "english" to "1 (One / ፩)",
            "tigrinya" to "፩ (ሓደ)",
            "oromifa" to "1 (Tokko)",
            "somali" to "1 (Kow)"
        ),
        "two" to mapOf(
            "geez" to "፪ (ክልኤቱ)",
            "amharic" to "፪ (ሁለት)",
            "english" to "2 (Two / ፪)",
            "tigrinya" to "፪ (ክልተ)",
            "oromifa" to "2 (Lama)",
            "somali" to "2 (Laba)"
        ),
        "three" to mapOf(
            "geez" to "፫ (ሠለስቱ)",
            "amharic" to "፫ (ሦስት)",
            "english" to "3 (Three / ፫)",
            "tigrinya" to "፫ (ሰለስተ)",
            "oromifa" to "3 (Sadii)",
            "somali" to "3 (Saddex)"
        ),
        "four" to mapOf(
            "geez" to "፬ (አርባዕቱ)",
            "amharic" to "፬ (አራት)",
            "english" to "4 (Four / ፬)",
            "tigrinya" to "፬ (ኣርባዕተ)",
            "oromifa" to "4 (Afur)",
            "somali" to "4 (Afar)"
        ),
        "five" to mapOf(
            "geez" to "፭ (ኀምስቱ)",
            "amharic" to "፭ (አምስት)",
            "english" to "5 (Five / ፭)",
            "tigrinya" to "፭ (ሓሙሽተ)",
            "oromifa" to "5 (Shan)",
            "somali" to "5 (Shan)"
        ),
        "ten" to mapOf(
            "geez" to "፲ (ዐሠርቱ)",
            "amharic" to "፲ (አስር)",
            "english" to "10 (Ten / ፲)",
            "tigrinya" to "፲ (ዓሰርተ)",
            "oromifa" to "10 (Kudhan)",
            "somali" to "10 (Toban)"
        ),
        "hundred" to mapOf(
            "geez" to "፻ (ምዕት)",
            "amharic" to "፻ (መቶ)",
            "english" to "100 (Hundred / ፻)",
            "tigrinya" to "፻ (ሚእቲ)",
            "oromifa" to "100 (Dhibba)",
            "somali" to "100 (Boqol)"
        ),

        // Classical Phrases & Advanced Prose
        "king_of_kings" to mapOf(
            "geez" to "ንጉሠ ነገሥት",
            "amharic" to "የነገሥታት ንጉሥ (ንጉሠ ነገሥት)",
            "english" to "King of Kings (Emperor)",
            "tigrinya" to "ንጉሰ ነገስት",
            "oromifa" to "Mootii Moototaa",
            "somali" to "Boqorka Boqorrada"
        ),
        "power_of_god" to mapOf(
            "geez" to "በኃይለ እግዚአብሔር",
            "amharic" to "በእግዚአብሔር ኃይል",
            "english" to "By the power of God",
            "tigrinya" to "ብሓይሊ እግዚአብሔር",
            "oromifa" to "Humna Waaqaatiin",
            "somali" to "Xoogga Eebbe"
        ),
        "where_is_it" to mapOf(
            "geez" to "አይቴ ውእቱ?",
            "amharic" to "የት ነው?",
            "english" to "Where is it?",
            "tigrinya" to "ኣበይ ኣሎ?",
            "oromifa" to "Eessa jira?",
            "somali" to "Xaggee bay ku taal?"
        ),
        "taxi_stop" to mapOf(
            "geez" to "አቁም ዝየ",
            "amharic" to "ወራጅ አለ!",
            "english" to "Stop here, please (Passenger descending)",
            "tigrinya" to "ወራዲ ኣሎ!",
            "oromifa" to "Asitti dhaabi!",
            "somali" to "Halkan igu jooji!"
        ),
        "unity_lion" to mapOf(
            "geez" to "ኅብረት የአስር አንበሳ",
            "amharic" to "ድር ቢያብር አንበሳ ያስራል",
            "english" to "When threads unite, they tie up a lion (Unity)",
            "tigrinya" to "ሓድነት ሓይሊ እዩ",
            "oromifa" to "Tokkummaan humna",
            "somali" to "Midnimadu waa awood"
        ),
        "human_dignity" to mapOf(
            "geez" to "ሰብእ በሰብእናሁ ይከብር",
            "amharic" to "ሰው በሰውነቱ ይከበራል",
            "english" to "Humans are honored by virtue of humanity",
            "tigrinya" to "ሰብ ብሰብነቱ ይኽበር",
            "oromifa" to "Namni namummaa isaatiin kabajama",
            "somali" to "Qofka dadnimadiisaa lagu qadariyaa"
        )
    )

    // Reverse lookup map: Normalized text -> Canonical key
    private val textToCanonicalKey: Map<String, String> by lazy {
        val map = mutableMapOf<String, String>()
        for ((key, langMap) in canonicalDictionary) {
            for ((_, text) in langMap) {
                val clean = normalizeText(text)
                if (clean.isNotEmpty()) {
                    map[clean] = key
                }
            }
        }
        // Add manual aliases for common Fidel forms and options
        map["ሀ"] = "fidel_ha"
        map["ለ"] = "fidel_la"
        map["ሐ"] = "fidel_hha"
        map["መ"] = "fidel_ma"
        map["ረ"] = "fidel_ra"
        map["ሰ"] = "fidel_sa"
        map["ቀ"] = "fidel_qa"
        map["፩"] = "one"
        map["፪"] = "two"
        map["፫"] = "three"
        map["፬"] = "four"
        map["፭"] = "five"
        map["፮"] = "six"
        map["፯"] = "seven"
        map["፰"] = "eight"
        map["፱"] = "nine"
        map["፲"] = "ten"
        map["፻"] = "hundred"
        map
    }

    private fun normalizeText(text: String): String {
        return text.trim()
            .replace(Regex("[()/,?!.፣፤፡]"), "")
            .trim()
            .lowercase()
    }

    /**
     * Translates a given word or option text into the target native language.
     * If the text already contains a translation in parenthesis or is already in that language,
     * it smartly formats it.
     */
    fun translateToNative(
        text: String,
        targetLanguageId: String,
        nativeLanguageId: String
    ): String {
        if (text.isBlank()) return ""
        if (nativeLanguageId == targetLanguageId) return text

        val clean = normalizeText(text)

        // 1. Check direct canonical dictionary hit
        val canonicalKey = textToCanonicalKey[clean]
        if (canonicalKey != null) {
            val entry = canonicalDictionary[canonicalKey]
            val nativeText = entry?.get(nativeLanguageId)
            if (nativeText != null) {
                return nativeText
            }
        }

        // 2. Substring matching for multi-word or parenthesized items
        for ((key, entry) in canonicalDictionary) {
            val targetVal = entry[targetLanguageId]
            if (targetVal != null && (clean.contains(normalizeText(targetVal)) || normalizeText(targetVal).contains(clean))) {
                val nativeVal = entry[nativeLanguageId]
                if (nativeVal != null) {
                    return nativeVal
                }
            }
            // Check English fallback
            val engVal = entry["english"]
            if (engVal != null && clean.contains(normalizeText(engVal))) {
                val nativeVal = entry[nativeLanguageId]
                if (nativeVal != null) {
                    return nativeVal
                }
            }
        }

        // 3. Fallback translation based on native language conventions
        return when (nativeLanguageId) {
            "amharic" -> {
                when {
                    text.contains("ንጉሥ") -> "ንጉሥ (መሪ)"
                    text.contains("ቀተለ") -> "ገደለ (ድል ነሳ)"
                    text.contains("ሰላም") -> "ሰላም"
                    text.contains("ማይ") -> "ውሃ"
                    text.contains("ኅብስት") -> "ዳቦ"
                    text.contains("ቤት") -> "ቤት"
                    text.contains("ብርሃን") -> "ብርሃን"
                    text.contains("፩") -> "አንድ (፩)"
                    text.contains("፪") -> "ሁለት (፪)"
                    text.contains("፫") -> "ሦስት (፫)"
                    text.contains("፬") -> "አራት (፬)"
                    text.contains("፭") -> "አምስት (፭)"
                    text.contains("፲") -> "አስር (፲)"
                    text.contains("God") || text.contains("Lord") -> "እግዚአብሔር (አምላክ)"
                    text.contains("King") -> "ንጉሥ"
                    text.contains("Water") -> "ውሃ"
                    text.contains("Bread") -> "ዳቦ"
                    text.contains("Peace") -> "ሰላም"
                    text.contains("Thank") -> "አመሰግናለሁ"
                    else -> text
                }
            }
            "english" -> {
                when {
                    text.contains("እግዚአብሔር") -> "God / Supreme Lord"
                    text.contains("ንጉሥ") -> "King"
                    text.contains("ሰላም") -> "Peace / Hello"
                    text.contains("ውሃ") || text.contains("ማይ") -> "Water"
                    text.contains("ዳቦ") || text.contains("ኅብስት") -> "Bread"
                    text.contains("ቤት") -> "House"
                    text.contains("ብርሃን") -> "Light"
                    text.contains("አባት") || text.contains("አብ") -> "Father"
                    text.contains("እናት") || text.contains("እም") -> "Mother"
                    text.contains("ቀተለ") -> "He killed / conquered"
                    text.contains("ቀተልኩ") -> "I killed / conquered"
                    else -> text
                }
            }
            "tigrinya" -> {
                when {
                    text.contains("እግዚአብሔር") -> "እግዚአብሔር (ኣምላኽ)"
                    text.contains("ንጉሥ") -> "ንጉስ"
                    text.contains("ውሃ") -> "ማይ"
                    text.contains("አባት") -> "ኣቦ"
                    text.contains("እናት") -> "ኣደ"
                    text.contains("ሰላም") -> "ሰላም"
                    text.contains("አመሰግናለሁ") -> "የቐንየለይ"
                    else -> text
                }
            }
            "oromifa" -> {
                when {
                    text.contains("እግዚአብሔር") -> "Waaqa"
                    text.contains("ንጉሥ") -> "Mootii"
                    text.contains("ውሃ") || text.contains("ማይ") -> "Bishaan"
                    text.contains("ሰላም") -> "Nagaa"
                    text.contains("አባት") -> "Abbaa"
                    text.contains("እናት") -> "Haadha"
                    text.contains("አመሰግናለሁ") -> "Galatoomaa"
                    else -> text
                }
            }
            "somali" -> {
                when {
                    text.contains("እግዚአብሔር") -> "Eebbe / Ilaah"
                    text.contains("ንጉሥ") -> "Boqor"
                    text.contains("ውሃ") || text.contains("ማይ") -> "Biyo"
                    text.contains("ሰላም") -> "Nabad"
                    text.contains("አባት") -> "Aabbo"
                    text.contains("እናት") -> "Hooyo"
                    text.contains("አመሰግናለሁ") -> "Mahadsanid"
                    else -> text
                }
            }
            else -> text
        }
    }

    /**
     * Converts a Question into BilingualQuestionData with:
     *  - Bilingual prompts (Native Tongue + Contextual Prompt)
     *  - Target phrase translated into user's native tongue
     *  - EVERY option paired with its translated meaning in user's native tongue!
     */
    fun buildBilingualQuestion(
        question: Question,
        targetLanguageId: String,
        nativeLanguageId: String
    ): BilingualQuestionData {
        // 1. Resolve Target Word Translation
        val targetNative = if (question.targetWordOrPhrase.isNotBlank()) {
            question.targetTranslations[nativeLanguageId]
                ?: translateToNative(question.targetWordOrPhrase, targetLanguageId, nativeLanguageId)
        } else {
            ""
        }

        // 2. Resolve Bilingual Prompts
        val nativeLang = HornLanguage.entries.firstOrNull { it.id == nativeLanguageId } ?: HornLanguage.AMHARIC
        val targetLang = HornLanguage.entries.firstOrNull { it.id == targetLanguageId } ?: HornLanguage.GEEZ

        val promptNative = question.promptTranslations[nativeLanguageId] ?: generateNativePrompt(
            basePrompt = question.prompt,
            targetWord = question.targetWordOrPhrase,
            targetLang = targetLang,
            nativeLang = nativeLang,
            isViceVersa = question.isViceVersa
        )

        // 3. Resolve Bilingual Options: Target word + Native meaning
        val explicitOptionTranslations = question.optionsTranslations[nativeLanguageId]
        val bilingualOptions = question.options.mapIndexed { index, option ->
            val trans = if (explicitOptionTranslations != null && index < explicitOptionTranslations.size) {
                explicitOptionTranslations[index]
            } else {
                translateToNative(option, targetLanguageId, nativeLanguageId)
            }
            BilingualOption(
                text = option,
                translation = trans,
                phonetic = ""
            )
        }

        // 4. Cultural Tip bilingual
        val culturalTip = question.culturalTipTranslations[nativeLanguageId] ?: question.culturalTip

        return BilingualQuestionData(
            id = question.id,
            promptPrimary = question.prompt,
            promptNative = promptNative,
            targetWord = question.targetWordOrPhrase,
            targetPhonetic = question.phoneticTransliteration,
            targetTranslation = targetNative,
            options = bilingualOptions,
            correctAnswerIndex = question.correctAnswerIndex,
            culturalTip = culturalTip,
            isViceVersa = question.isViceVersa
        )
    }

    private fun generateNativePrompt(
        basePrompt: String,
        targetWord: String,
        targetLang: HornLanguage,
        nativeLang: HornLanguage,
        isViceVersa: Boolean
    ): String {
        return when (nativeLang) {
            HornLanguage.AMHARIC -> {
                when {
                    isViceVersa -> "የአማርኛውን ቃል ወደ ${targetLang.nativeName} ይተርጉሙ፦"
                    basePrompt.contains("What is the Ge'ez word") || basePrompt.contains("What is '") ->
                        "በ${targetLang.nativeName} ትክክለኛውን ቃል ወይም ትርጉም ይምረጡ፦"
                    basePrompt.contains("How do you say") ->
                        "በ${targetLang.nativeName} እንዴት ይባላል?"
                    basePrompt.contains("Translate") ->
                        "ይህን ዐረፍተ-ነገር ወደ አማርኛ ተርጉም፦"
                    basePrompt.contains("Which character") ->
                        "ትክክለኛውን ፊደል ወይም ድምጽ ይምረጡ፦"
                    else -> basePrompt
                }
            }
            HornLanguage.ENGLISH -> {
                when {
                    isViceVersa -> "Translate into ${targetLang.englishName}:"
                    else -> basePrompt
                }
            }
            HornLanguage.TIGRINYA -> {
                when {
                    isViceVersa -> "ናብ ${targetLang.nativeName} ተርጉሙ፦"
                    else -> "ናይ ${targetLang.nativeName} ትኽክለኛ ትርጉም ምረጹ፦"
                }
            }
            HornLanguage.OROMIFA -> {
                when {
                    isViceVersa -> "Gara afaan ${targetLang.englishName}tti hiikaa:"
                    else -> "Hiika afaan ${targetLang.englishName} sirrii filadhaa:"
                }
            }
            HornLanguage.SOMALI -> {
                when {
                    isViceVersa -> "U turjun afka ${targetLang.englishName}:"
                    else -> "Dooro macnaha saxda ah ee afka ${targetLang.englishName}:"
                }
            }
            HornLanguage.GEEZ -> {
                "ሕረይ ቃለ ጽድቅ በነቢብ፦"
            }
        }
    }
}
