package com.example.course

/**
 * Tigrinya writes one sound with two letters: ጸ is usual in Eritrea and ፀ in Ethiopia. Sources mix them,
 * so the app shows one everywhere and the learner picks which. Search accepts both.
 */
object Spelling {
    @Volatile var tigrinyaPha = false

    fun show(languageId: String, text: String): String {
        if (languageId != "tigrinya") return text
        val (from, to) = if (tigrinyaPha) 'ጸ' to 'ፀ' else 'ፀ' to 'ጸ'
        return if (text.none { it in from..from + 6 }) text else text.map { if (it in from..from + 6) to + (it - from) else it }.joinToString("")
    }
}
