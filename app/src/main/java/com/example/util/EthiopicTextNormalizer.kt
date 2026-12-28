package com.example.util

/**
 * Ethiopic Text Normalizer & Linguistic Cleaner
 * 
 * Implements homophone reduction, punctuation standardization,
 * and Fidel order decomposition as standard practice in modern
 * Ge'ez & Amharic Natural Language Processing (NLP).
 */
object EthiopicTextNormalizer {

    // 1. Homophone Mapping Tables
    // H-series: ሐ, ኀ -> ሀ
    private val H_HOMOPHONES = mapOf(
        'ሐ' to 'ሀ', 'ሑ' to 'ሁ', 'ሒ' to 'ሂ', 'ሓ' to 'ሃ', 'ሔ' to 'ሄ', 'ሕ' to 'ህ', 'ሖ' to 'ሆ',
        'ኀ' to 'ሀ', 'ኁ' to 'ሁ', 'ኂ' to 'ሂ', 'ኃ' to 'ሃ', 'ኄ' to 'ሄ', 'ኅ' to 'ህ', 'ኆ' to 'ሆ',
        'ሗ' to 'ኋ', 'ኈ' to 'ኰ', 'ኊ' to 'ኲ', 'ኋ' to 'ኋ', 'ኌ' to 'ኴ', 'ኍ' to 'ኵ'
    )

    // S-series: ሠ (Śawt) -> ሰ (Sat)
    private val S_HOMOPHONES = mapOf(
        'ሠ' to 'ሰ', 'ሡ' to 'ሱ', 'ሢ' to 'ሲ', 'ሣ' to 'ሳ', 'ሤ' to 'ሴ', 'ሥ' to 'ስ', 'ሦ' to 'ሶ', 'ሧ' to 'ሷ'
    )

    // A-series: ዐ ('Ayn) -> አ (Alf)
    private val A_HOMOPHONES = mapOf(
        'ዐ' to 'አ', 'ዑ' to 'ኡ', 'ዒ' to 'ኢ', 'ዓ' to 'ኣ', 'ዔ' to 'ኤ', 'ዕ' to 'እ', 'ዖ' to 'ኦ'
    )

    // Ts-series: ፀ (Ts'äppä) -> ጸ (Ts'ädäy)
    private val TS_HOMOPHONES = mapOf(
        'ፀ' to 'ጸ', 'ፁ' to 'ጹ', 'ፂ' to 'ጺ', 'ፃ' to 'ጻ', 'ፄ' to 'ጼ', 'ፅ' to 'ጽ', 'ፆ' to 'ጾ', 'ፇ' to 'ጿ'
    )

    // Ethiopic Punctuation
    private val PUNCTUATION_MAP = mapOf(
        '፡' to ' ', // Word divider to whitespace
        '፣' to ',', // Ethiopic comma to Latin comma
        '፤' to ';', // Ethiopic semicolon
        '፥' to ':', // Ethiopic colon
        '፦' to ':', // Ethiopic preface colon
        '።' to '.', // Ethiopic full stop
        '፧' to '?', // Ethiopic question mark
        '፨' to '\n' // Paragraph separator
    )

    /**
     * Normalizes text by standardizing homophone characters to their base representations.
     * Useful for search indexing, machine translation tokenization, and fuzzy matching.
     */
    fun normalizeHomophones(input: String): String {
        val sb = StringBuilder(input.length)
        for (char in input) {
            val replacement = H_HOMOPHONES[char]
                ?: S_HOMOPHONES[char]
                ?: A_HOMOPHONES[char]
                ?: TS_HOMOPHONES[char]
                ?: char
            sb.append(replacement)
        }
        return sb.toString()
    }

    /**
     * Replaces Ethiopic punctuation marks (፡, ።, ፣, ፤) with standard universal punctuation.
     */
    fun normalizePunctuation(input: String): String {
        val sb = StringBuilder(input.length)
        for (char in input) {
            val replacement = PUNCTUATION_MAP[char] ?: char
            sb.append(replacement)
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }

    /**
     * Comprehensive cleaning pipeline:
     * Strips duplicate spaces, standardizes punctuation, and merges homophones.
     */
    fun fullClean(input: String): String {
        return normalizeHomophones(normalizePunctuation(input))
    }

    /**
     * Tests if two Ethiopic sentences or words are functionally equivalent
     * despite orthographic differences (e.g. ሠላም vs ሰላም, ምሕረት vs ምህረት).
     */
    fun areHomophonicallyEquivalent(text1: String, text2: String): Boolean {
        val clean1 = fullClean(text1).lowercase().trim()
        val clean2 = fullClean(text2).lowercase().trim()
        return clean1 == clean2
    }

    /**
     * Converts integer (1 to 10000) to traditional Ge'ez numerals (፩ to ፼).
     */
    fun toGeezNumeral(num: Int): String {
        if (num <= 0) return num.toString()
        if (num > 10000) return num.toString()

        val ones = arrayOf("", "፩", "፪", "፫", "፬", "፭", "፮", "፯", "፰", "፱")
        val tens = arrayOf("", "፲", "፳", "፴", "፵", "፶", "፷", "፸", "፹", "፺")

        fun convertUnder100(n: Int): String {
            val t = n / 10
            val o = n % 10
            return tens[t] + ones[o]
        }

        if (num < 100) return convertUnder100(num)
        if (num == 100) return "፻"
        if (num < 10000) {
            val h = num / 100
            val rem = num % 100
            val hPart = if (h == 1) "፻" else convertUnder100(h) + "፻"
            val rPart = if (rem > 0) convertUnder100(rem) else ""
            return hPart + rPart
        }
        if (num == 10000) return "፼"
        return num.toString()
    }
}
