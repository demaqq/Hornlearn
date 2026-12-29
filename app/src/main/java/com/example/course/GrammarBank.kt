package com.example.course

/** One person of one table: what comes before the changing part, and the changing part itself. */
data class Form(val lead: String, val form: String) {
    val full: String get() = if (lead.isEmpty()) form else "$lead $form"
}

/** The same verb and tense in every language, always in the order I, you ♂, you ♀, he, she, we, you all, they. */
data class FormTable(val id: String, val emoji: String, val cells: Map<String, List<Form>>)

/** One line of a table as this learner sees it. */
data class FormRow(val id: String, val lead: String, val form: String, val meaning: String) {
    val full: String get() = if (lead.isEmpty()) form else "$lead $form"
}

data class GrammarUnit(val id: String, val emoji: String, val after: String, val title: Map<String, String>, val tables: List<String>, val only: String? = null)

/**
 * Verb tables shared by all languages, so every pair works in both directions.
 *
 * Loaded from assets/grammar/forms.tsv. docs/grammar-review.csv shows how each form was checked.
 */
class GrammarBank(tsv: String) {
    val tables: Map<String, FormTable> = tsv.lineSequence().filter { it.isNotBlank() }.map { it.split('\t') }
        .groupBy { it[0] }.mapValues { (id, lines) ->
            FormTable(id, lines[0][1], lines.associate { l ->
                require(l.size == 3 + PERSONS) { "Bad grammar line: $l" }
                l[2] to l.drop(3).map { Form(it.substringBefore('~'), it.substringAfter('~')) }
            })
        }

    /**
     * Rows worth learning for this pair. Oromo, Somali and English use one word for "you" where Amharic,
     * Tigrinya and Ge'ez have two, so a repeated line is dropped and an unclear meaning is marked ♂ or ♀.
     */
    fun rows(tableId: String, languageId: String, nativeId: String): List<FormRow> {
        val table = tables[tableId] ?: return emptyList()
        fun cells(id: String) = table.cells[id]?.map { Form(Spelling.show(id, it.lead), Spelling.show(id, it.form)) }
        val target = cells(languageId) ?: return emptyList()
        val native = cells(nativeId) ?: return emptyList()
        return (0 until PERSONS).filter { i -> target.indexOfFirst { it.full == target[i].full } == i }.map { i ->
            val split = target[YOU_MAN].full != target[YOU_WOMAN].full && native[YOU_MAN].full == native[YOU_WOMAN].full
            val clash = native.withIndex().any { (j, f) -> j != i && f.full == native[i].full && target[j].full != target[i].full }
            val mark = when {
                split && i == YOU_MAN -> " ♂"
                split && i == YOU_WOMAN -> " ♀"
                clash && i == YOU_ALL -> " (2+)"
                else -> ""
            }
            FormRow("$PREFIX$tableId.$i", target[i].lead, target[i].form, native[i].full + mark)
        }
    }

    fun row(id: String, languageId: String, nativeId: String): FormRow? =
        if (!isForm(id)) null else rows(tableOf(id), languageId, nativeId).firstOrNull { it.id == id }

    /** Tables of the same verb, to borrow believable wrong answers from. */
    fun siblings(tableId: String): List<String> = tables.keys.filter { it.substringBefore('.') == tableId.substringBefore('.') && it != tableId }

    fun unitsFor(languageId: String, nativeId: String): List<GrammarUnit> = UNITS.filter { it.only == null || it.only == languageId }.mapNotNull { u ->
        u.copy(tables = u.tables.filter { rows(it, languageId, nativeId).size >= 4 && drillable(it, languageId) }).takeIf { it.tables.isNotEmpty() }
    }

    /** A verb that never changes, as in the Oromo and Somali negative past, is explained but still practised by contrast. */
    private fun drillable(tableId: String, languageId: String) = tables[tableId]?.cells?.get(languageId) != null

    companion object {
        const val PREFIX = "g."
        const val PERSONS = 8
        private const val YOU_MAN = 1
        private const val YOU_WOMAN = 2
        private const val YOU_ALL = 6
        val TENSES = listOf("pres", "past", "npres", "npast")

        fun isForm(id: String) = id.startsWith(PREFIX)
        fun tableOf(id: String) = id.removePrefix(PREFIX).substringBeforeLast('.')

        /** Filled once when the app starts. Empty in tests that do not need grammar. */
        @Volatile var shared: GrammarBank = GrammarBank("")

        private fun unit(id: String, emoji: String, after: String, title: String, tables: String, only: String? = null) = GrammarUnit(
            id, emoji, after, listOf("english", "amharic", "tigrinya", "oromifa", "somali").zip(title.split('|')).toMap(), tables.split(' '), only
        )

        val UNITS = listOf(
            unit("be", "🧑🏾‍🎓", "people", "I am, you are|ነኝ፣ ነህ፣ ነው|እየ፣ ኢኻ፣ እዩ|Ani … dha|Ahay, tahay, yahay", "be.now be.not"),
            unit("my", "🏠", "family", "My, your, his|የእኔ፣ የአንተ፣ የእሱ|ናተይ፣ ናትካ፣ ናቱ|Koo, kee, isaa|-ayga, -aaga, -iisa", "my.house my.name"),
            unit("have", "📖", "food", "I have|አለኝ|ኣለኒ|Nan qaba|Waan leeyahay", "have.now have.not"),
            unit("now", "🚶🏾", "home", "I go, I eat, I drink|እሄዳለሁ፣ እበላለሁ፣ እጠጣለሁ|እኸይድ፣ እበልዕ፣ እሰቲ|Nan deema, nan nyaadha|Waan tagaa, waan cunaa", "go.pres eat.pres drink.pres"),
            unit("past", "👣", "colours", "I went, I ate, I came|ሄድኩ፣ በላሁ፣ መጣሁ|ከይደ፣ በሊዐ፣ መጺአ|Nan deeme, nan nyaadhe|Waan tagay, waan cunay", "go.past eat.past come.past"),
            unit("not", "🚫", "actions", "I don't|አልሄድም፣ አልፈልግም|ኣይከይድን፣ ኣይደልን|Hin deemu, hin barbaadu|Ma tago, ma rabo", "go.npres want.pres want.npres eat.npres"),
            unit("before", "⏮️", "time", "I was, I didn't|ነበርኩ፣ አልሄድኩም|ነይረ፣ ኣይከድኩን|Ture, hin deemne|Ma tagin", "be.was go.npast eat.npast"),
            unit("work", "🛠️", "city", "Work and buy|መሥራትና መግዛት|ምስራሕን ምግዛእን|Hojjechuu fi bituu|Shaqo iyo iibsasho", "work.pres work.past buy.pres buy.past"),
            unit("know", "🗣️", "questions", "Know and speak|ማወቅና መናገር|ምፍላጥን ምዝራብን|Beekuu fi dubbachuu|Aqoon iyo hadal", "know.pres know.npres speak.pres speak.past"),
            unit("kin", "👨🏾‍🦱", "greet", "My father, your father|አባቴ፣ አባትህ|ኣቦይ፣ ኣቦኻ|Abbaa koo, abbaa kee|Aabbahay, aabbahaa", "father.my", "geez"),
            unit("to", "🫴🏾", "numbers", "To me, with me|ለእኔ፣ ከእኔ ጋር|ንዓይ፣ ምሳይ|Anaaf, na waliin|Aniga, ila", "to.me with.me", "geez"),
            unit("let", "👂🏾", "animals", "Go! Let him go|ሂድ! ይሂድ|ኪድ! ይኺድ|Deemi! Haa deemu|Tag! Ha tago", "let.go let.hear", "geez"),
            unit("me", "🎁", "linking", "He gave me, he gave you|ሰጠኝ፣ ሰጠህ|ሂቡኒ፣ ሂቡካ|Naaf kenne, siif kenne|Wuu i siiyay, wuu ku siiyay", "gave.me", "geez")
        )
    }
}
