package com.example.course

import com.example.data.models.Question
import com.example.data.models.QuestionType

/** Something said aloud: what to show, what to speak, and how to read it. */
data class Spoken(
    val text: String, val languageId: String, val clipId: String? = null, val reading: String? = null,
    /** The spelling has two readings, so only a recording of this very one may be played. */
    val exact: Boolean = false
) {
    val sound: String get() = reading ?: if (Fidel.isEthiopic(text)) Fidel.reading(text, languageId) else ""
}

enum class ChooseKind { MEANING, WORD, LISTEN, SOUND, LETTER, QUESTION, FORM, HEAR }

sealed interface Exercise {
    /** Word this exercise tests, used for the review schedule. Null for letters and culture questions. */
    val conceptId: String?

    /** Ungraded steps teach or practise. They never count for or against the learner. */
    val graded: Boolean get() = this is Choose || this is Match || this is Arrange || this is Trace

    /** A short note on how the language works. */
    data class Tip(val text: String) : Exercise { override val conceptId: String? = null }

    /** A whole verb table to read and listen to before practising it. */
    data class Table(val tableId: String, val emoji: String, val rows: List<FormRow>, val languageId: String, val title: String? = null) : Exercise { override val conceptId: String? = null }

    /** Two look-alikes side by side: how each one sounds and what it means. */
    data class Contrast(val sides: List<Pair<Spoken, String>>) : Exercise { override val conceptId: String? = null }

    /** Hear it, say it, compare. The learner is the judge, so nothing is scored. */
    data class Speak(override val conceptId: String, val word: Spoken, val meaning: String) : Exercise

    /** Write the letter with a finger over a faint guide. */
    data class Trace(val letter: Spoken, val sound: String) : Exercise { override val conceptId: String? = null }

    data class Intro(
        override val conceptId: String, val emoji: String, val word: Spoken, val meaning: String,
        val relatives: List<Pair<String, String>>, val sameAsNative: Boolean,
        /** The noun with "the", where that has to be learned with the word. */
        val withThe: String? = null,
        /** The learner's own word, when the two are clearly related. */
        val alike: String? = null
    ) : Exercise

    data class Choose(
        override val conceptId: String?, val kind: ChooseKind, val prompt: String, val emoji: String?,
        /** Shown above the options. Never contains the answer. */
        val shown: Spoken?, val options: List<String>, val answer: String,
        /** Spoken after answering, or at once for LISTEN. */
        val audio: Spoken?, val note: String? = null,
        /** What the finished sentence means, for filling in a verb form. */
        val meaning: String? = null
    ) : Exercise

    data class Match(val pairs: List<Triple<String, String, String>>, val languageId: String) : Exercise {
        override val conceptId: String? = null
    }

    /** Assemble a word from letters, or a sentence from words. */
    data class Arrange(
        override val conceptId: String?, val prompt: String, val emoji: String?, val tiles: List<String>,
        val answer: List<String>, val isSentence: Boolean, val audio: Spoken
    ) : Exercise {
        val answerText: String get() = answer.joinToString(if (isSentence) " " else "")
        fun isCorrect(given: List<String>) = given == answer
    }
}

enum class LessonKind { WORDS, SENTENCES, CHECKPOINT, FIDEL, CULTURE, GRAMMAR, SOUNDS }

data class CourseLesson(
    val id: String, val kind: LessonKind, val number: Int, val title: String,
    val conceptIds: List<String> = emptyList(), val families: List<Fidel.Family> = emptyList(),
    val questions: List<Question> = emptyList(),
    /** Unit whose grammar tip opens this lesson. */
    val tipTopic: String? = null,
    /** Verb tables this lesson practises, and the note that explains them. */
    val tables: List<String> = emptyList(), val grammarUnit: String? = null,
    /** Look-alike pairs to tell apart. */
    val pairs: List<String> = emptyList(),
    val drill: Drill? = null
)

data class CourseUnit(val id: String, val number: Int, val emoji: String, val title: String, val lessons: List<CourseLesson>)

object Course {
    private const val WORDS_PER_LESSON = 4
    private val COUNTED = setOf("numbers", "tens")

    fun title(topic: Topic, languageId: String) =
        topic.title[languageId] ?: topic.title.getValue(if (languageId == "geez") "amharic" else "english")

    fun units(languageId: String, nativeId: String): List<CourseUnit> {
        var number = 0
        val grammar = GrammarBank.shared.unitsFor(languageId, nativeId).groupBy { it.after }
        return WordBank.topics.flatMap { topic ->
            listOfNotNull(wordUnit(topic, languageId, nativeId)) + grammar[topic.id].orEmpty().map { grammarUnit(it, languageId, nativeId) } +
                listOfNotNull(if (topic.id == SOUNDS_AFTER) soundUnit(languageId, nativeId) else null) +
                Drill.entries.filter { it.after == topic.id && it.languageId == languageId }.mapNotNull { drillUnit(it, nativeId) }
        }.map { it.copy(number = ++number) }
    }

    private fun soundUnit(languageId: String, nativeId: String): CourseUnit? {
        val pairs = SoundBank.shared.pairs(languageId, nativeId)
        if (pairs.size < 2) return null
        val prefix = "${languageId}_x"
        // Two to four pairs each, never a lesson with one pair left over.
        val size = if (pairs.size % 4 == 1) 3 else 4
        val lessons = pairs.chunked(size).mapIndexed { i, chunk ->
            CourseLesson("${prefix}_$i", LessonKind.SOUNDS, i + 1, chunk.joinToString(" · ") { p -> p.sides.map { it.label }.distinct().joinToString(" / ") },
                pairs = chunk.map { it.id }, tipTopic = "sounds".takeIf { i == 0 })
        }
        return CourseUnit(prefix, 0, "👂🏾", SOUNDS_TITLE[nativeId] ?: SOUNDS_TITLE.getValue("english"), lessons)
    }

    private fun drillUnit(drill: Drill, nativeId: String): CourseUnit? {
        val items = drillItems(drill, nativeId)
        if (items.size < 3) return null
        val prefix = "${drill.languageId}_d_${drill.name.lowercase()}"
        val lessons = items.take(DRILL_LESSONS * DRILL_SIZE).chunked(DRILL_SIZE).filterIndexed { i, l -> i == 0 || l.size >= 3 }.mapIndexed { i, chunk ->
            CourseLesson("${prefix}_$i", LessonKind.GRAMMAR, i + 1, chunk.take(3).joinToString(" · ") { it.inLanguage(nativeId)!! }, chunk.map { it.id },
                tipTopic = drill.name.lowercase().takeIf { i == 0 }, drill = drill)
        }
        return CourseUnit(prefix, 0, drill.emoji, drill.title[nativeId] ?: drill.title.getValue("english"), lessons)
    }

    private fun drillItems(drill: Drill, nativeId: String): List<Concept> = (if (drill == Drill.THE) NOUN_TOPICS.map { id -> WordBank.topics.first { it.id == id } } else WordBank.topics)
        .flatMap { if (drill == Drill.FOCUS) it.sentences else it.words }
        .filter { c ->
            val text = c.inLanguage(drill.languageId)
            text != null && c.inLanguage(nativeId) != null && when (drill) {
                Drill.THE -> NounBank.shared[text] != null
                Drill.FOCUS -> Drill.stressed(text) != null && Drill.tokens(text).count { !Drill.isFocusWord(it) } >= 2
                Drill.OBJECT -> text in Drill.GEEZ_OBJECTS
            }
        }.distinctBy { it.inLanguage(drill.languageId) }

    /** Things one can point at. Greetings and qualities are nouns in Somali too, but "the hello" helps nobody. */
    private val NOUN_TOPICS = listOf("home", "family", "city", "nature", "body", "animals", "food")
    private const val SOUNDS_AFTER = "food"
    private const val DRILL_SIZE = 6
    private const val DRILL_LESSONS = 4
    private val SOUNDS_TITLE = mapOf(
        "english" to "Almost the same sound", "amharic" to "ተቀራራቢ ድምፆች", "tigrinya" to "ዝመሳሰሉ ድምጽታት",
        "oromifa" to "Sagalee wal fakkaatu", "somali" to "Codad isku eg"
    )

    private fun grammarUnit(unit: GrammarUnit, languageId: String, nativeId: String): CourseUnit {
        val prefix = "${languageId}_g_${unit.id}"
        val lessons = unit.tables.mapIndexed { i, t ->
            CourseLesson("${prefix}_$i", LessonKind.GRAMMAR, i + 1, GrammarBank.shared.rows(t, languageId, nativeId).take(2).joinToString(" · ") { it.meaning },
                tables = listOf(t), grammarUnit = unit.id.takeIf { i == 0 })
        }
        val title = unit.title[nativeId] ?: unit.title.getValue(if (nativeId == "geez") "amharic" else "english")
        return CourseUnit(prefix, 0, unit.emoji, title, if (lessons.size < 2) lessons else lessons +
            CourseLesson("${prefix}_c", LessonKind.GRAMMAR, lessons.size + 1, "", tables = unit.tables))
    }

    private fun wordUnit(topic: Topic, languageId: String, nativeId: String): CourseUnit? {
            val number = 0
            if (topic.only != null && topic.only != languageId) return null
            fun teachable(c: Concept) = c.inLanguage(languageId) != null && c.inLanguage(nativeId) != null
            val known = topic.words.filter(::teachable)
            // Between related languages the words a learner half knows already come first. Counting keeps its order.
            val words = if (topic.id in COUNTED || !Fidel.isEthiopic(known.firstOrNull()?.inLanguage(nativeId).orEmpty())) known
                else known.sortedBy { !Fidel.alike(it.inLanguage(languageId)!!, it.inLanguage(nativeId)!!) }
            val sentences = topic.sentences.filter(::teachable)
            if (words.size < WORDS_PER_LESSON && (topic.words.isNotEmpty() || sentences.isEmpty())) return null
            // Avoid a leftover lesson with a single word: 9 words become 5 + 4, not 4 + 4 + 1.
            val groups = ((words.size + 1) / WORDS_PER_LESSON).coerceAtLeast(1)
            val size = ((words.size + groups - 1) / groups).coerceAtLeast(1)
            val prefix = "${languageId}_${topic.id}"
            val lessons = words.chunked(size).mapIndexed { i, chunk ->
                CourseLesson(
                    "${prefix}_w$i", LessonKind.WORDS, i + 1,
                    chunk.joinToString(" · ") { it.inLanguage(nativeId)!! }, chunk.map { it.id },
                    tipTopic = topic.id.takeIf { i == 0 && sentences.isEmpty() }
                )
            }.toMutableList()
            if (sentences.isNotEmpty()) lessons += CourseLesson(
                "${prefix}_s", LessonKind.SENTENCES, lessons.size + 1, sentences.first().inLanguage(nativeId)!!,
                sentences.map { it.id }, tipTopic = topic.id
            )
            lessons += CourseLesson(
                "${prefix}_c", LessonKind.CHECKPOINT, lessons.size + 1, "", (words + sentences).map { it.id }
            )
            return CourseUnit(prefix, number, topic.emoji, title(topic, nativeId), lessons)
    }

    fun fidelLessons(languageId: String): List<CourseLesson> =
        Fidel.familiesFor(languageId).chunked(3).let { chunks ->
            if (chunks.size > 1 && chunks.last().size == 1) chunks.dropLast(2) + listOf(chunks.takeLast(2).flatten()) else chunks
        }.mapIndexed { i, f ->
            CourseLesson("${languageId}_fidel_$i", LessonKind.FIDEL, i + 1, f.joinToString(" ") { it.base.toString() }, families = f)
        }
}

/** Prompt wording in the learner's own language. */
data class Prompts(
    val meaning: String, val word: String, val listen: String, val sound: String, val letter: String,
    val spell: String, val build: String, val form: String = word,
    val hear: String = listen, val theForm: String = form, val stressed: String = form, val objectForm: String = form
)

class ExerciseFactory(
    private val languageId: String,
    private val nativeId: String,
    private val prompts: Prompts,
    /** Whether this word has a recording or a real voice. Listening with a wrong voice would teach wrong sounds. */
    private val canHear: (String) -> Boolean,
    private val random: kotlin.random.Random = kotlin.random.Random.Default,
    /** Whether there is a recording of exactly this. Two readings of one spelling cannot be told apart by a synthetic voice. */
    private val hasClip: (String) -> Boolean = { false }
) {
    private val pool = WordBank.wordsFor(languageId, nativeId)
    private fun Concept.target() = inLanguage(languageId)!!
    private fun Concept.meaning() = inLanguage(nativeId)!!

    fun forLesson(lesson: CourseLesson): List<Exercise> = when (lesson.kind) {
        LessonKind.WORDS -> tip(lesson) + wordLesson(lesson.concepts())
        LessonKind.SENTENCES -> tip(lesson) + sentenceLesson(lesson.concepts())
        LessonKind.CHECKPOINT -> {
            val (sentences, words) = lesson.concepts().partition(::isSentence)
            (words.shuffled(random).mapIndexedNotNull { i, c -> if (i % 3 == 2) spell(c) else recall(c) } +
                sentences.mapNotNull { build(it) }).shuffled(random)
        }
        LessonKind.FIDEL -> fidelLesson(lesson.families)
        LessonKind.GRAMMAR -> if (lesson.drill != null) tip(lesson) + drillLesson(lesson.drill, lesson.concepts()) else grammarLesson(lesson)
        LessonKind.SOUNDS -> tip(lesson) + soundLesson(SoundBank.shared.pairs(languageId, nativeId).filter { it.id in lesson.pairs })
        LessonKind.CULTURE -> lesson.questions.mapNotNull(::fromQuestion).shuffled(random)
    }

    /** Review asks for recall, the harder direction, more often as a word gets stronger. */
    fun forReview(due: List<Pair<Concept, Memory>>): List<Exercise> = due.map { (c, m) ->
        when {
            GrammarBank.isForm(c.id) -> GrammarBank.shared.row(c.id, languageId, nativeId)?.let { fill(it) } ?: word(c)
            isSentence(c) -> build(c)
            m.stability < 3 -> if (random.nextBoolean()) meaning(c) else word(c)
            m.stability < 10 -> recall(c)
            else -> spell(c)
        // A word the learner's own language spells the same way, with no voice to test it by ear, is still asked once
        // so the schedule moves on.
        } ?: choose(c, ChooseKind.MEANING, pool)
    }

    private fun tip(lesson: CourseLesson): List<Exercise> =
        listOfNotNull(lesson.tipTopic?.let { GrammarTips.forTopic(languageId, it, nativeId) }?.let(Exercise::Tip))

    private fun SoundSide.spoken() = Spoken(text, languageId, id, sound.takeIf { exact }, exact)
    private fun SoundSide.meaning() = Spelling.show(nativeId, meaning.getValue(nativeId))
    private fun audible(p: SoundPair) = p.sides.all { if (it.exact) hasClip(it.id) else canHear(it.id) }

    /** See both, then tell them apart: by ear where there are voices, and by reading and meaning either way. */
    private fun soundLesson(pairs: List<SoundPair>): List<Exercise> = buildList {
        pairs.forEach { p ->
            add(Exercise.Contrast(p.sides.map { it.spoken() to it.meaning() }))
            tell(p, p.sides.random(random), ChooseKind.WORD, pairs)?.let(::add)
        }
        pairs.shuffled(random).filter(::audible).forEach { p -> p.sides.shuffled(random).forEach { add(hear(p, it)) } }
        pairs.flatMap { p -> p.sides.map { p to it } }.shuffled(random)
            .forEachIndexed { i, (p, s) -> tell(p, s, if (i % 2 == 0) ChooseKind.MEANING else ChooseKind.WORD, pairs)?.let(::add) }
    }

    private fun hear(p: SoundPair, side: SoundSide): Exercise {
        fun face(s: SoundSide) = "${s.label} · ${s.meaning()}"
        return Exercise.Choose(null, ChooseKind.HEAR, prompts.hear, null, null, p.sides.map(::face), face(side), side.spoken())
    }

    /** The partner is always among the options, because it is the mistake worth making here. */
    private fun tell(p: SoundPair, side: SoundSide, wanted: ChooseKind, pairs: List<SoundPair>): Exercise? {
        // Where the learner's own word is spelled like this one, one direction prints the answer: ask the other.
        // If both would, ask for the word by its English meaning, which every pair has.
        fun gives(k: ChooseKind) = bare(side.meaning()) == bare(if (k == ChooseKind.MEANING) side.text else side.label)
        val kind = listOf(wanted, if (wanted == ChooseKind.MEANING) ChooseKind.WORD else ChooseKind.MEANING).firstOrNull { !gives(it) }
        val english = if (kind == null) side.meaning["english"] ?: return null else null
        val face: (SoundSide) -> String = if (kind == ChooseKind.MEANING) { s -> s.meaning() } else { s -> s.label }
        val partner = p.sides.first { it.id != side.id }
        val others = pairs.filter { it.id != p.id }.flatMap { it.sides }.shuffled(random).map(face)
        val wrong = (listOf(face(partner)) + others).distinct().filter { it != face(side) }.take(3)
        return Exercise.Choose(
            null, kind ?: ChooseKind.WORD, if (kind == ChooseKind.MEANING) prompts.meaning else prompts.word, null,
            when { english != null -> Spoken(english, "english"); kind == ChooseKind.MEANING -> side.spoken(); else -> Spoken(side.meaning(), nativeId) },
            (wrong + face(side)).shuffled(random), face(side), side.spoken()
        )
    }


    private fun drillLesson(drill: Drill, items: List<Concept>): List<Exercise> = buildList {
        fun question(c: Concept): Exercise {
            val text = c.target()
            val (prompt, answer, wrong) = when (drill) {
                Drill.THE -> NounBank.shared[text]!!.let { Triple(prompts.theForm, it.the, listOf(it.wrong, it.word)) }
                Drill.FOCUS -> Drill.stressed(text)!!.let { a ->
                    Triple(prompts.stressed, a, Drill.tokens(text).filter { it != a }.distinct().shuffled(random).take(3))
                }
                // The -u form exists too, but it means "his house".
                Drill.OBJECT -> Drill.GEEZ_OBJECTS.getValue(text).let { Triple(prompts.objectForm, it, listOf(text, text.dropLast(1) + (text.last() - (text.last() - '\u1200') % 8 + 1))) }
            }
            return Exercise.Choose(null, ChooseKind.FORM, prompt, c.emoji, spoken(c), (wrong + answer).distinct().shuffled(random), answer,
                if (drill == Drill.FOCUS) spoken(c) else null, meaning = c.meaning())
        }
        if (drill == Drill.THE) add(Exercise.Table("", "📖", items.map { FormRow("", "", NounBank.shared[it.target()]!!.the, it.meaning()) }, languageId, drill.title[nativeId] ?: drill.title.getValue("english")))
        items.shuffled(random).forEach { add(question(it)) }
        if (drill != Drill.FOCUS && items.size >= 3) add(Exercise.Match(items.shuffled(random).take(4).map { c ->
            Triple("", if (drill == Drill.THE) NounBank.shared[c.target()]!!.the else Drill.GEEZ_OBJECTS.getValue(c.target()), c.meaning())
        }.distinctBy { it.third }, languageId))
        items.shuffled(random).forEach { add(question(it)) }
    }

    /** Read the table, use it, then mix it with what came before. A lesson over several tables is the unit's checkpoint. */
    private fun grammarLesson(lesson: CourseLesson): List<Exercise> = buildList {
        val bank = GrammarBank.shared
        lesson.grammarUnit?.let { GrammarNotes.forUnit(languageId, it, nativeId) }?.takeIf { nativeId == "english" || nativeId == "amharic" }?.let { add(Exercise.Tip(it)) }
        if (lesson.tables.size == 1) {
            val table = lesson.tables[0]
            val rows = bank.rows(table, languageId, nativeId)
            add(Exercise.Table(table, bank.tables.getValue(table).emoji, rows, languageId))
            rows.shuffled(random).forEach { add(fill(it)) }
            rows.distinctBy { it.form }.distinctBy { it.meaning }.takeIf { it.size >= 3 }
                ?.let { d -> add(Exercise.Match(d.shuffled(random).take(4).map { Triple(it.id, it.full, it.meaning) }, languageId)) }
            // A form spelled like its meaning, as ቤቱ in Ge'ez and Amharic, would print the answer.
            rows.filter { bare(it.full) != bare(it.meaning) }.shuffled(random).take(3).forEach { add(understand(it, rows)) }
        } else lesson.tables.flatMap { bank.rows(it, languageId, nativeId).shuffled(random).take(4) }.shuffled(random).forEach { add(fill(it)) }
    }

    /** Wrong answers are other persons of the same table, then other tenses of the same verb. */
    private fun fill(row: FormRow): Exercise {
        val bank = GrammarBank.shared
        val table = GrammarBank.tableOf(row.id)
        val mine = bank.rows(table, languageId, nativeId).map { it.form }
        val other = bank.siblings(table).flatMap { t -> bank.rows(t, languageId, nativeId).filter { it.id.substringAfterLast('.') == row.id.substringAfterLast('.') }.map { it.form } }
        val same = mine.filter { it != row.form }.distinct().shuffled(random)
        val wrong = (same.take(2) + other.shuffled(random) + same.drop(2)).filter { it != row.form }.distinct().take(3)
        val blank = if (row.lead.isEmpty()) Spoken(row.meaning, nativeId) else Spoken("${row.lead} ___", languageId)
        return Exercise.Choose(
            row.id, ChooseKind.FORM, prompts.form, bank.tables[table]?.emoji, blank, (wrong + row.form).shuffled(random), row.form,
            Spoken(row.full, languageId, row.id), meaning = row.meaning.takeIf { row.lead.isNotEmpty() }
        )
    }

    private fun understand(row: FormRow, rows: List<FormRow>): Exercise = Exercise.Choose(
        row.id, ChooseKind.MEANING, prompts.meaning, null, Spoken(row.full, languageId, row.id),
        (rows.map { it.meaning }.filter { it != row.meaning }.distinct().shuffled(random).take(3) + row.meaning).shuffled(random), row.meaning,
        Spoken(row.full, languageId, row.id)
    )

    private fun CourseLesson.concepts() = conceptIds.mapNotNull { WordBank.concepts[it] }
    private fun isSentence(c: Concept) = c.id.substringBefore('.').let { t -> WordBank.topics.none { it.id == t } }

    /** Meet two words, use them, meet the next two, then mix everything. Repeats are spaced apart. */
    private fun wordLesson(words: List<Concept>): List<Exercise> = buildList {
        words.chunked(2).forEachIndexed { i, pair ->
            pair.forEach { add(intro(it)) }
            pair.forEach { meaning(it)?.let(::add) }
            words.take(i * 2).lastOrNull()?.let { word(it)?.let(::add) }
            pair.reversed().forEach { word(it)?.let(::add) }
        }
        match(words)?.let(::add)
        words.filter { canHear(it.id) }.randomOrNull(random)?.let { add(Exercise.Speak(it.id, spoken(it), it.meaning())) }
        words.shuffled(random).forEach { (if (canHear(it.id) && random.nextInt(3) == 0) listen(it) else spell(it))?.let(::add) }
    }

    private fun sentenceLesson(sentences: List<Concept>): List<Exercise> = buildList {
        sentences.forEach { s -> add(intro(s)); build(s)?.let(::add) }
        sentences.shuffled(random).forEach { s ->
            add(choose(s, ChooseKind.MEANING, sentences + allSentences()))
        }
        sentences.shuffled(random).forEach { build(it)?.let(::add) }
    }

    private fun allSentences() = WordBank.topics.flatMap { it.sentences }
        .filter { it.inLanguage(languageId) != null && it.inLanguage(nativeId) != null }

    private fun intro(c: Concept): Exercise {
        val relatives = listOf("amharic", "tigrinya", "geez", "oromifa", "somali", "english")
            .filter { it != languageId && it != nativeId }
            .mapNotNull { id -> c.inLanguage(id)?.let { id to it } }
        return Exercise.Intro(c.id, c.emoji, spoken(c), c.meaning(), relatives, c.target().equals(c.meaning(), true),
            if (languageId == "somali") NounBank.shared[c.target()]?.the else null, c.meaning().takeIf { it != c.target() && Fidel.alike(c.target(), it) })
    }

    private fun spoken(c: Concept) = Spoken(c.target(), languageId, c.id)

    /**
     * Words spelled the same in both languages, like ሰላም in Amharic and Tigrinya. Asking what they mean
     * would print the answer above the options, so they are practised by ear or by spelling instead.
     */
    private fun same(c: Concept) = bare(c.target()) == bare(c.meaning())
    private fun bare(s: String) = s.lowercase().trim().trimEnd('.', '?', '!', '።', '፧')
    private fun instead(c: Concept): Exercise? = if (canHear(c.id)) listen(c) else null
    private fun meaning(c: Concept): Exercise? = if (same(c)) instead(c) else choose(c, ChooseKind.MEANING, pool)
    private fun word(c: Concept): Exercise? = if (same(c)) instead(c) else choose(c, ChooseKind.WORD, pool)
    private fun listen(c: Concept) = choose(c, ChooseKind.LISTEN, pool)
    private fun recall(c: Concept): Exercise? = when (random.nextInt(if (canHear(c.id)) 3 else 2)) { 0 -> meaning(c); 1 -> word(c); else -> listen(c) }

    private fun choose(c: Concept, kind: ChooseKind, from: List<Concept>): Exercise.Choose {
        val face: (Concept) -> String = if (kind == ChooseKind.MEANING) { x -> x.meaning() } else { x -> x.target() }
        val topic = c.id.substringBefore('.')
        val rivals = from.filter { it.id != c.id && bare(it.target()) != bare(c.target()) && bare(it.meaning()) != bare(c.meaning()) }.shuffled(random)
        // Same-topic rivals first: telling "sun" from "moon" teaches more than "sun" from "goodbye".
        val wrong = (rivals.filter { it.id.substringBefore('.') == topic }.take(2) + rivals)
            .map(face).distinctBy(::bare).filter { bare(it) != bare(face(c)) }.take(3)
        return Exercise.Choose(
            c.id, kind,
            prompt = when (kind) {
                ChooseKind.MEANING -> prompts.meaning
                ChooseKind.LISTEN -> prompts.listen
                else -> prompts.word
            },
            emoji = if (kind == ChooseKind.WORD) c.emoji else null,
            shown = when (kind) {
                ChooseKind.MEANING -> spoken(c)
                ChooseKind.WORD -> Spoken(c.meaning(), nativeId)
                else -> null
            },
            options = (wrong + face(c)).shuffled(random), answer = face(c), audio = spoken(c)
        )
    }

    private fun match(words: List<Concept>): Exercise? {
        val distinct = words.filterNot(::same).distinctBy { it.target() }.distinctBy { it.meaning() }
        return if (distinct.size < 3) null
        else Exercise.Match(distinct.take(5).map { Triple(it.id, it.target(), it.meaning()) }, languageId)
    }

    fun spell(c: Concept, fallback: (Concept) -> Exercise? = ::word): Exercise? {
        // The hint above the tiles is the learner's own word, which here would be the answer.
        if (same(c)) return instead(c)
        val target = c.target()
        // Multi-word phrases are arranged by word; single words by letter.
        if (' ' in target) return build(c, fallback)
        val letters = target.filterNot { it in "?!.።" }.map { it.toString() }
        if (letters.size < 2) return fallback(c)
        val alphabet = pool.flatMap { it.target().toList() }.filter { it.isLetter() }.map { it.toString() }.distinct()
        val extra = (alphabet - letters.toSet()).shuffled(random).filter { it != it.uppercase() || Fidel.isEthiopic(it) }
            .take((7 - letters.size).coerceIn(1, 3))
        return Exercise.Arrange(c.id, "${prompts.spell}|${c.meaning()}", c.emoji, mix(letters, extra), letters, false, spoken(c))
    }

    private fun build(c: Concept, fallback: (Concept) -> Exercise? = ::word): Exercise? {
        if (same(c)) return instead(c)
        // Punctuation would mark the last tile, so tiles are bare words.
        fun bare(text: String) = text.split(' ').map { it.trim('።', '?', '.', '!', ',', '፣') }.filter { it.isNotEmpty() }
        val words = bare(c.target())
        if (words.size < 2) return fallback(c)
        val extra = (pool + allSentences()).flatMap { bare(it.target()) }.distinct()
            .filter { w -> words.none { it.equals(w, ignoreCase = true) } }
            .shuffled(random).take(2)
        return Exercise.Arrange(c.id, "${prompts.build}|${c.meaning()}", c.emoji, mix(words, extra), words, true, spoken(c))
    }

    private fun mix(answer: List<String>, extra: List<String>): List<String> {
        val all = answer + extra
        repeat(10) { all.shuffled(random).let { if (it.take(answer.size) != answer) return it } }
        return all.reversed()
    }

    private fun fidelLesson(families: List<Fidel.Family>): List<Exercise> = buildList {
        val letters = families.flatMap { f -> f.glyphs.mapIndexed { o, g -> Triple(g.toString(), f.sound(o), f) } }
        fun rivals(answer: Triple<String, String, Fidel.Family>) =
            (letters.filter { it.third == answer.third }.shuffled(random).take(2) + letters.shuffled(random))
                .filter { it.second != answer.second && it.first != answer.first }.distinctBy { it.second }.take(3)

        fun sound(l: Triple<String, String, Fidel.Family>) = Exercise.Choose(
            null, ChooseKind.SOUND, prompts.sound, null, Spoken(l.first, languageId),
            (rivals(l).map { it.second } + l.second).shuffled(random), l.second, Spoken(l.first, languageId)
        )
        fun letter(l: Triple<String, String, Fidel.Family>) = Exercise.Choose(
            null, ChooseKind.LETTER, prompts.letter, null, Spoken(l.second, "latin"),
            (rivals(l).map { it.first } + l.first).shuffled(random), l.first, Spoken(l.first, languageId)
        )
        families.forEach { f ->
            add(Exercise.Trace(Spoken(f.base.toString(), languageId), f.sound(0)))
            val own = letters.filter { it.third == f }.shuffled(random)
            own.take(2).forEach { add(sound(it)) }
            own.drop(2).take(2).forEach { add(letter(it)) }
        }
        val mixed = letters.distinctBy { it.second }.shuffled(random).take(4)
        add(Exercise.Match(mixed.map { Triple("", it.first, it.second) }, languageId))
        letters.filter { it.first[0] != it.third.base }.randomOrNull(random)?.let { add(Exercise.Trace(Spoken(it.first, languageId), it.second)) }
        letters.shuffled(random).take(4).forEach { add(if (random.nextBoolean()) sound(it) else letter(it)) }
    }

    /**
     * Adapts the older hand-written questions. Many of them printed the answer above the options and
     * always listed it first, so the shown word is withheld when it gives the answer away.
     */
    fun fromQuestion(q: Question): Exercise? {
        if (q.type == QuestionType.SENTENCE_BUILD) {
            val answer = q.correctSentenceOrder.mapNotNull { q.sentenceParts.getOrNull(it) }
            if (answer.size < 2) return null
            return Exercise.Arrange(null, q.prompt, null, mix(answer, emptyList()), answer, true,
                Spoken(answer.joinToString(" "), languageId))
        }
        val answer = q.options.getOrNull(q.correctAnswerIndex) ?: return null
        val target = q.targetWordOrPhrase
        val gloss = target.substringBefore(" (").trim()
        val leaks = gloss.isNotEmpty() && q.options.any { it.contains(gloss) || gloss.contains(it.substringBefore(" (")) }
        return Exercise.Choose(
            null, ChooseKind.QUESTION, q.prompt, null,
            if (target.isBlank() || leaks || q.prompt.contains(gloss)) null else Spoken(target, languageId),
            q.options.shuffled(random), answer, if (gloss.isEmpty()) null else Spoken(gloss, languageId), q.culturalTip
        )
    }
}

/**
 * Runs one lesson. A missed exercise comes back later in the same lesson until it is right,
 * and only first attempts count towards accuracy. Nobody is ever locked out for making mistakes.
 */
class LessonSession(exercises: List<Exercise>) {
    private val queue = ArrayDeque(exercises.map { it to false })
    private val total = exercises.count { it.graded }
    private var solved = 0
    private var firstTryRight = 0
    private val results = linkedMapOf<String, Boolean>()

    val current: Exercise? get() = queue.firstOrNull()?.first
    val isRetry: Boolean get() = queue.firstOrNull()?.second == true
    val isFinished: Boolean get() = queue.isEmpty()
    val progress: Float get() = if (total == 0) 1f else solved.toFloat() / total
    val accuracy: Int get() = if (total == 0) 100 else firstTryRight * 100 / total
    val mistakes: Int get() = total - firstTryRight

    /** First-attempt result per word. Any miss in the lesson marks the word as missed. */
    val wordResults: Map<String, Boolean> get() = results

    fun answer(correct: Boolean) {
        val (exercise, retry) = queue.removeFirstOrNull() ?: return
        if (!exercise.graded) return
        if (!retry) {
            if (correct) firstTryRight++
            exercise.conceptId?.let { results[it] = (results[it] ?: true) && correct }
            // A mismatched pair does not say which of the words was at fault, so matching is not graded.
        }
        // Drawing is judged loosely, so a second try always moves on. Nobody should be stuck on a shape.
        if (correct || exercise is Exercise.Trace && retry) solved++ else queue.addLast(exercise to true)
    }
}

/** Anything the review schedule can hold: a word, a sentence or one form of a verb. Null if it does not exist for this pair. */
fun reviewable(id: String, languageId: String, nativeId: String): Concept? =
    if (GrammarBank.isForm(id)) GrammarBank.shared.row(id, languageId, nativeId)
        ?.let { Concept(id, GrammarBank.shared.tables.getValue(GrammarBank.tableOf(id)).emoji, mapOf(languageId to it.full, nativeId to it.meaning)) }
    else WordBank.concepts[id]?.takeIf { it.inLanguage(nativeId) != null && it.inLanguage(languageId) != null && WordBank.taughtIn(languageId, id) }
