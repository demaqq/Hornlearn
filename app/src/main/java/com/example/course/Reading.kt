package com.example.course

/** A short text translated line by line by professional translators. */
data class Story(val id: String, val emoji: String, val lines: List<Map<String, String>>) {
    fun has(languageId: String) = lines.all { !it[languageId].isNullOrEmpty() }
    fun title(languageId: String): String = lines.first()[languageId].orEmpty().let { if (it.length > 60) it.take(57).trimEnd() + "…" else it }
}

object Reading {
    private val COLUMNS = listOf("english", "amharic", "tigrinya", "oromifa", "somali", "geez")

    fun parse(tsv: String): List<Story> {
        val stories = mutableListOf<Story>()
        tsv.lineSequence().filter { it.isNotBlank() }.forEach { line ->
            val cells = line.split('\t')
            if (cells[0] == "#") stories += Story(cells[1], cells[2], emptyList())
            else stories += stories.removeAt(stories.lastIndex).let { it.copy(lines = it.lines + COLUMNS.zip(cells).associate { (l, t) -> l to Spelling.show(l, t) }) }
        }
        return stories
    }

    /** Ge'ez has one text, Genesis, and its translation is the English of the King James Bible. */
    fun available(languageId: String, nativeId: String) = languageId != "geez" || nativeId == "english"
}
