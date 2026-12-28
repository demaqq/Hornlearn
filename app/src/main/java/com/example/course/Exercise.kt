package com.example.course

import com.example.data.models.Question
import com.example.data.models.QuestionType

/** Something said aloud: what to show, what to speak, and how to read it. */
data class Spoken(val text: String, val languageId: String, val clipId: String? = null) {
    val sound: String get() = if (Fidel.isEthiopic(text)) Fidel.romanize(text) else ""
}

enum class ChooseKind { MEANING, WORD, LISTEN, SOUND, LETTER, QUESTION, FORM }

sealed interface Exercise {
    /** Word this exercise tests, used for the review schedule. Null for letters and culture questions. */
    val conceptId: String?

    /** Ungraded steps teach or practise. They never count for or against the learner. */
    val graded: Boolean get() = this is Choose || this is Match || this is Arrange || this is Trace

    /** A short note on how the language works. */
    data class Tip(val text: String) : Exercise { override val conceptId: String? = null }

    /** A whole verb table to read and listen to before practising it. */
    data class Table(val tableId: String, val emoji: String, val rows: List<FormRow>, val languageId: String) : Exercise { override val conceptId: String? = null }

    /** Hear it, say it, compare. The learner is the judge, so nothing is scored. */
    data class Speak(override val conceptId: String, val word: Spoken, val meaning: String) : Exercise

    /** Write the letter with a finger over a faint guide. */
    data class Trace(val letter: Spoken, val sound: String) : Exercise { override val conceptId: String? = null }

    data class Intro(
        override val conceptId: String, val emoji: String, val word: Spoken, val meaning: String,
        val relatives: List<Pair<String, String>>, val sameAsNative: Boolean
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

enum class LessonKind { WORDS, SENTENCES, CHECKPOINT, FIDEL, CULTURE, GRAMMAR }

data class CourseLesson(
    val id: String, val kind: LessonKind, val number: Int, val title: String,
    val conceptIds: List<String> = emptyList(), val families: List<Fidel.Family> = emptyList(),
    val questions: List<Question> = emptyList(),
    /** Unit whose grammar tip opens this lesson. */
    val tipTopic: String? = null,
    /** Verb tables this lesson practises, and the note that explains them. */
    val tables: List<String> = emptyList(), val grammarUnit: String? = null
)

data class CourseUnit(val id: String, val number: Int, val emoji: String, val title: String, val lessons: List<CourseLesson>)

object Course {
    private const val WORDS_PER_LESSON = 4

    fun title(topic: Topic, languageId: String) =
        topic.title[languageId] ?: topic.title.getValue(if (languageId == "geez") "amharic" else "english")

    fun units(languageId: String, nativeId: String): List<CourseUnit> {
        var number = 0
        val grammar = GrammarBank.shared.unitsFor(languageId, nativeId).groupBy { it.after }
        return WordBank.topics.flatMap { topic ->
            listOfNotNull(wordUnit(topic, languageId, nativeId)) + grammar[topic.id].orEmpty().map { grammarUnit(it, languageId, nativeId) }
        }.map { it.copy(number = ++number) }
    }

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
            fun teachable(c: Concept) = c.inLanguage(languageId) != null && c.inLanguage(nativeId) != null
            val words = topic.words.filter(::teachable)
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
    val spell: String, val build: String, val form: String = word
)

class ExerciseFactory(
    private val languageId: String,
    private val nativeId: String,
    private val prompts: Prompts,
    /** Whether this word has a recording or a real voice. Listening with a wrong voice would teach wrong sounds. */
    private val canHear: (String) -> Boolean,
    private val random: kotlin.random.Random = kotlin.random.Random.Default
) {
    private val pool = WordBank.wordsFor(languageId, nativeId)
    private fun Concept.target() = inLanguage(languageId)!!
    private fun Concept.meaning() = inLanguage(nativeId)!!

    fun forLesson(lesson: CourseLesson): List<Exercise> = when (lesson.kind) {
        LessonKind.WORDS -> tip(lesson) + wordLesson(lesson.concepts())
        LessonKind.SENTENCES -> tip(lesson) + sentenceLesson(lesson.concepts())
        LessonKind.CHECKPOINT -> {
            val (sentences, words) = lesson.concepts().partition(::isSentence)
            (words.shuffled(random).mapIndexed { i, c -> if (i % 3 == 2) spell(c) else recall(c) } +
                sentences.map(::build)).shuffled(random)
        }
        LessonKind.FIDEL -> fidelLesson(lesson.families)
        LessonKind.GRAMMAR -> grammarLesson(lesson)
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
        }
    }

    private fun tip(lesson: CourseLesson): List<Exercise> =
        listOfNotNull(lesson.tipTopic?.let { GrammarTips.forTopic(languageId, it, nativeId) }?.let(Exercise::Tip))

    /** Read the table, use it, then mix it with what came before. A lesson over several tables is the unit's checkpoint. */
    private fun grammarLesson(lesson: CourseLesson): List<Exercise> = buildList {
        val bank = GrammarBank.shared
        lesson.grammarUnit?.let { GrammarNotes.forUnit(languageId, it, nativeId) }?.let { add(Exercise.Tip(it)) }
        if (lesson.tables.size == 1) {
            val table = lesson.tables[0]
            val rows = bank.rows(table, languageId, nativeId)
            add(Exercise.Table(table, bank.tables.getValue(table).emoji, rows, languageId))
            rows.shuffled(random).forEach { add(fill(it)) }
            rows.distinctBy { it.form }.distinctBy { it.meaning }.takeIf { it.size >= 3 }
                ?.let { d -> add(Exercise.Match(d.shuffled(random).take(4).map { Triple(it.id, it.full, it.meaning) }, languageId)) }
            rows.shuffled(random).take(3).forEach { add(understand(it, rows)) }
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
            pair.forEach { add(meaning(it)) }
            words.take(i * 2).lastOrNull()?.let { add(word(it)) }
            pair.reversed().forEach { add(word(it)) }
        }
        match(words)?.let(::add)
        words.filter { canHear(it.id) }.randomOrNull(random)?.let { add(Exercise.Speak(it.id, spoken(it), it.meaning())) }
        words.shuffled(random).forEach { add(if (canHear(it.id) && random.nextInt(3) == 0) listen(it) else spell(it)) }
    }

    private fun sentenceLesson(sentences: List<Concept>): List<Exercise> = buildList {
        sentences.forEach { s -> add(intro(s)); add(build(s)) }
        sentences.shuffled(random).forEach { s ->
            add(choose(s, ChooseKind.MEANING, sentences + allSentences()))
        }
        sentences.shuffled(random).forEach { add(build(it)) }
    }

    private fun allSentences() = WordBank.topics.flatMap { it.sentences }
        .filter { it.inLanguage(languageId) != null && it.inLanguage(nativeId) != null }

    private fun intro(c: Concept): Exercise {
        val relatives = listOf("amharic", "tigrinya", "geez", "oromifa", "somali", "english")
            .filter { it != languageId && it != nativeId }
            .mapNotNull { id -> c.inLanguage(id)?.let { id to it } }
        return Exercise.Intro(c.id, c.emoji, spoken(c), c.meaning(), relatives, c.target().equals(c.meaning(), true))
    }

    private fun spoken(c: Concept) = Spoken(c.target(), languageId, c.id)
    private fun meaning(c: Concept) = choose(c, ChooseKind.MEANING, pool)
    private fun word(c: Concept) = choose(c, ChooseKind.WORD, pool)
    private fun listen(c: Concept) = choose(c, ChooseKind.LISTEN, pool)
    private fun recall(c: Concept) = when (random.nextInt(if (canHear(c.id)) 3 else 2)) { 0 -> meaning(c); 1 -> word(c); else -> listen(c) }

    private fun choose(c: Concept, kind: ChooseKind, from: List<Concept>): Exercise.Choose {
        val face: (Concept) -> String = if (kind == ChooseKind.MEANING) { x -> x.meaning() } else { x -> x.target() }
        val topic = c.id.substringBefore('.')
        val rivals = from.filter { it.id != c.id && it.target() != c.target() && it.meaning() != c.meaning() }.shuffled(random)
        // Same-topic rivals first: telling "sun" from "moon" teaches more than "sun" from "goodbye".
        val wrong = (rivals.filter { it.id.substringBefore('.') == topic }.take(2) + rivals)
            .map(face).distinct().filter { it != face(c) }.take(3)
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
        val distinct = words.distinctBy { it.target() }.distinctBy { it.meaning() }
        return if (distinct.size < 3) null
        else Exercise.Match(distinct.take(5).map { Triple(it.id, it.target(), it.meaning()) }, languageId)
    }

    fun spell(c: Concept): Exercise {
        val target = c.target()
        // Multi-word phrases are arranged by word; single words by letter.
        if (' ' in target) return build(c)
        val letters = target.filterNot { it in "?!.።" }.map { it.toString() }
        if (letters.size < 2) return word(c)
        val alphabet = pool.flatMap { it.target().toList() }.filter { it.isLetter() }.map { it.toString() }.distinct()
        val extra = (alphabet - letters.toSet()).shuffled(random).filter { it != it.uppercase() || Fidel.isEthiopic(it) }
            .take((7 - letters.size).coerceIn(1, 3))
        return Exercise.Arrange(c.id, "${prompts.spell}|${c.meaning()}", c.emoji, mix(letters, extra), letters, false, spoken(c))
    }

    private fun build(c: Concept): Exercise {
        // Punctuation would mark the last tile, so tiles are bare words.
        fun bare(text: String) = text.split(' ').map { it.trim('።', '?', '.', '!', ',', '፣') }.filter { it.isNotEmpty() }
        val words = bare(c.target())
        if (words.size < 2) return word(c)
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
    else WordBank.concepts[id]?.takeIf { it.inLanguage(nativeId) != null && it.inLanguage(languageId) != null }
