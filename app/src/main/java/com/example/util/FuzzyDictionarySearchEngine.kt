package com.example.util

import com.example.data.models.DictionaryEntry

data class FuzzySearchResult(
    val entry: DictionaryEntry,
    val score: Int,
    val matchReasons: List<String>,
    val matchedLanguage: String?,
    val isCommonPhrase: Boolean
)

object FuzzyDictionarySearchEngine {

    private val COMMON_PHRASE_IDS = setOf(
        "dict_hello", "dict_how_are_you", "dict_thank_you", "dict_good_morning",
        "dict_good_evening", "dict_youre_welcome", "dict_please", "dict_yes",
        "dict_no", "dict_goodbye", "dict_welcome", "dict_my_name", "dict_peace",
        "dict_water", "dict_bread", "dict_coffee", "dict_how_much", "dict_excuse_me"
    )

    private val COMMON_CATEGORIES = setOf("Basics", "Greetings", "Phrases", "Daily Conversation", "Etiquette")

    /**
     * Executes real-time multi-language fuzzy search.
     * Prioritizes common phrases and high-frequency expressions.
     */
    fun search(
        query: String,
        entries: List<DictionaryEntry>,
        categoryFilter: String = "All"
    ): List<FuzzySearchResult> {
        val trimmed = query.trim()
        val normalizedQuery = normalize(trimmed)

        val results = mutableListOf<FuzzySearchResult>()

        for (entry in entries) {
            // Apply category filter if specified
            if (categoryFilter != "All" && entry.category != categoryFilter) {
                continue
            }

            if (trimmed.isEmpty()) {
                // If query is empty, return all with default priority (common phrases first)
                val isCommon = isCommonPhrase(entry)
                val baseScore = if (isCommon) 500 else 100
                results.add(
                    FuzzySearchResult(
                        entry = entry,
                        score = baseScore,
                        matchReasons = if (isCommon) listOf("🌟 Common Essential Phrase") else emptyList(),
                        matchedLanguage = null,
                        isCommonPhrase = isCommon
                    )
                )
                continue
            }

            var bestScore = 0
            val matchReasons = mutableListOf<String>()
            var bestMatchedLang: String? = null
            val isCommon = isCommonPhrase(entry)

            // Common phrase boost
            val commonBoost = if (isCommon) 350 else 0

            // 1. Check English word
            val normEnglish = normalize(entry.englishWord)
            val englishMatch = calculateMatchScore(normalizedQuery, normEnglish)
            if (englishMatch > 0) {
                val score = englishMatch + commonBoost
                if (score > bestScore) {
                    bestScore = score
                    bestMatchedLang = "English"
                }
                matchReasons.add("English: \"${entry.englishWord}\"")
            }

            // 2. Check Semitic root if present
            entry.geezRoot?.let { root ->
                val normRoot = normalize(root)
                val rootMatch = calculateMatchScore(normalizedQuery, normRoot)
                if (rootMatch > 0) {
                    val score = rootMatch + commonBoost + 100
                    if (score > bestScore) {
                        bestScore = score
                        bestMatchedLang = "Ge'ez Root"
                    }
                    matchReasons.add("Semitic Root: $root")
                }
            }

            // 3. Check all 5 language translations & transliterations
            for ((langId, trans) in entry.translations) {
                val langLabel = when (langId) {
                    "amharic" -> "Amharic (አማርኛ)"
                    "geez" -> "Ge'ez (ግዕዝ)"
                    "oromifa" -> "Afaan Oromoo"
                    "tigrinya" -> "Tigrinya (ትግርኛ)"
                    "somali" -> "Somali"
                    else -> langId
                }

                // Check native text
                val normNative = normalize(trans.nativeText)
                val nativeScore = calculateMatchScore(normalizedQuery, normNative)

                // Check phonetic transliteration (e.g. selam, akkam, bishaan)
                val normPhonetic = normalize(trans.phonetic)
                val phoneticScore = calculateMatchScore(normalizedQuery, normPhonetic)

                val maxLangScore = maxOf(nativeScore, phoneticScore)
                if (maxLangScore > 0) {
                    val score = maxLangScore + commonBoost + (if (isCommon) 150 else 50)
                    if (score > bestScore) {
                        bestScore = score
                        bestMatchedLang = langLabel
                    }
                    val matchTerm = if (nativeScore >= phoneticScore) trans.nativeText else "${trans.nativeText} (${trans.phonetic})"
                    matchReasons.add("$langLabel: \"$matchTerm\"")
                }

                // Check example sentences
                if (trans.exampleSentenceNative.isNotEmpty()) {
                    val normEx = normalize(trans.exampleSentenceNative)
                    if (normEx.contains(normalizedQuery)) {
                        val exScore = 120 + commonBoost
                        if (exScore > bestScore) {
                            bestScore = exScore
                            bestMatchedLang = langLabel
                        }
                    }
                }
            }

            // If matched, add to results
            if (bestScore > 0) {
                results.add(
                    FuzzySearchResult(
                        entry = entry,
                        score = bestScore,
                        matchReasons = matchReasons.distinct(),
                        matchedLanguage = bestMatchedLang,
                        isCommonPhrase = isCommon
                    )
                )
            }
        }

        // Sort descending by calculated match score (highest relevance first)
        return results.sortedWith(
            compareByDescending<FuzzySearchResult> { it.score }
                .thenByDescending { it.isCommonPhrase }
                .thenBy { it.entry.englishWord }
        )
    }

    private fun isCommonPhrase(entry: DictionaryEntry): Boolean {
        return COMMON_PHRASE_IDS.contains(entry.id) ||
               COMMON_CATEGORIES.contains(entry.category) ||
               entry.partOfSpeech.equals("Greeting", ignoreCase = true) ||
               entry.partOfSpeech.equals("Phrase", ignoreCase = true)
    }

    /**
     * Calculates match score between query and target string.
     * Returns 0 if no match, or 100..1000 based on similarity.
     */
    private fun calculateMatchScore(query: String, target: String): Int {
        if (query.isEmpty() || target.isEmpty()) return 0

        // 1. Exact match
        if (query == target) {
            return 1000
        }

        // 2. Starts with query (Prefix match)
        if (target.startsWith(query)) {
            return 800 - (target.length - query.length) * 5
        }

        // 3. Word boundary match (e.g. query matches start of a token)
        val tokens = target.split(Regex("[\\s,;\\-/_()]+"))
        for (tok in tokens) {
            if (tok == query) return 750
            if (tok.startsWith(query)) return 650
        }

        // 4. Substring match
        if (target.contains(query)) {
            val idx = target.indexOf(query)
            return 500 - idx * 10
        }

        // 5. Fuzzy Damerau-Levenshtein distance
        // Only evaluate if lengths are reasonably close
        if (query.length >= 3 && Math.abs(query.length - target.length) <= 3) {
            val dist = damerauLevenshteinDistance(query, target)
            val maxAllowedDist = if (query.length <= 4) 1 else 2
            if (dist <= maxAllowedDist) {
                return 400 - dist * 100
            }
        }

        // 6. Token-level fuzzy match
        if (query.length >= 3) {
            for (tok in tokens) {
                if (tok.length >= 3 && Math.abs(query.length - tok.length) <= 2) {
                    val dist = damerauLevenshteinDistance(query, tok)
                    if (dist <= 1) {
                        return 350 - dist * 80
                    }
                }
            }
        }

        return 0
    }

    /**
     * Damerau-Levenshtein edit distance for typo tolerance.
     */
    fun damerauLevenshteinDistance(source: String, target: String): Int {
        val srcLen = source.length
        val tgtLen = target.length
        if (srcLen == 0) return tgtLen
        if (tgtLen == 0) return srcLen

        val d = Array(srcLen + 1) { IntArray(tgtLen + 1) }

        for (i in 0..srcLen) d[i][0] = i
        for (j in 0..tgtLen) d[0][j] = j

        for (i in 1..srcLen) {
            val sChar = source[i - 1]
            for (j in 1..tgtLen) {
                val tChar = target[j - 1]
                val cost = if (sChar == tChar) 0 else 1

                d[i][j] = minOf(
                    d[i - 1][j] + 1,       // deletion
                    d[i][j - 1] + 1,       // insertion
                    d[i - 1][j - 1] + cost // substitution
                )

                // Transposition
                if (i > 1 && j > 1 && sChar == target[j - 2] && source[i - 2] == tChar) {
                    d[i][j] = minOf(d[i][j], d[i - 2][j - 2] + cost)
                }
            }
        }

        return d[srcLen][tgtLen]
    }

    /**
     * Script-agnostic normalization:
     * - Lowercases
     * - Normalizes Ethiopic homophones (ሀ/ሐ/ኀ, ሠ/ሰ, አ/ዐ, ፀ/ጸ)
     * - Removes common Latin diacritics and collapses repeated vowels
     */
    fun normalize(text: String): String {
        if (text.isEmpty()) return ""
        val lower = text.lowercase()
        val sb = StringBuilder(lower.length)

        for (ch in lower) {
            when (ch) {
                // Ethiopic homophone canonical normalization
                'ሐ', 'ኀ', 'ኻ' -> sb.append('ሀ')
                'ሑ', 'ኁ', 'ኹ' -> sb.append('ሁ')
                'ሒ', 'ኂ', 'ኺ' -> sb.append('ሂ')
                'ሓ', 'ኃ', 'ኻ' -> sb.append('ሃ')
                'ሔ', 'ኄ', 'ኼ' -> sb.append('ሄ')
                'ሕ', 'ኅ', 'ኽ' -> sb.append('ህ')
                'ሖ', 'ኆ', 'ኾ' -> sb.append('ሆ')
                'ሠ' -> sb.append('ሰ')
                'ሡ' -> sb.append('ሱ')
                'ሢ' -> sb.append('ሲ')
                'ሣ' -> sb.append('ሳ')
                'ሤ' -> sb.append('ሴ')
                'ሥ' -> sb.append('ስ')
                'ሦ' -> sb.append('ሶ')
                'ዐ' -> sb.append('አ')
                'ዑ' -> sb.append('ኡ')
                'ዒ' -> sb.append('ኢ')
                'ዓ' -> sb.append('ኣ')
                'ዔ' -> sb.append('ኤ')
                'ዕ' -> sb.append('እ')
                'ዖ' -> sb.append('ኦ')
                'ፀ' -> sb.append('ጸ')
                'ፁ' -> sb.append('ጹ')
                'ፂ' -> sb.append('ጺ')
                'ፃ' -> sb.append('ጻ')
                'ፄ' -> sb.append('ጼ')
                'ፅ' -> sb.append('ጽ')
                'ፆ' -> sb.append('ጾ')
                // Latin diacritic normalization
                'ä', 'ā', 'á', 'à', 'â' -> sb.append('a')
                'ē', 'é', 'è', 'ê', 'ə' -> sb.append('e')
                'ī', 'í', 'ì', 'î' -> sb.append('i')
                'ō', 'ó', 'ò', 'ô' -> sb.append('o')
                'ū', 'ú', 'ù', 'û' -> sb.append('u')
                'ḥ' -> sb.append('h')
                'ṣ', 'ś', 'š' -> sb.append('s')
                'ṭ' -> sb.append('t')
                'č', 'ç' -> sb.append('c')
                'ñ' -> sb.append('n')
                '‘', '’', '\'', '`', '?', '!', '.', ',', ':', ';', '።', '፣', '፤', '?' -> {
                    // Skip punctuation
                }
                else -> sb.append(ch)
            }
        }
        return sb.toString().trim()
    }
}
