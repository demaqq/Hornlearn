package com.example.course

import com.example.i18n.stringsFor
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

/**
 * Simulated learners. Two personas, a beginner who misses about a third of the time and an intermediate learner who
 * rarely misses, play every lesson of every course pair through the real engine, then review everything it taught.
 * They report anything a real learner would trip on: an answer printed above its own options, two options that read
 * the same, tiles that cannot make the answer, text in the wrong script, a lesson that never ends or scores nothing.
 */
class LearnerAgentsTest {
    private fun asset(name: String) = File("src/main/assets/$name").readText()
    private val natives = listOf("english", "amharic", "tigrinya", "oromifa", "somali")
    private val targets = natives + "geez"
    private val ethiopic = setOf("amharic", "tigrinya", "geez")
    private val problems = mutableListOf<String>()

    init {
        GrammarBank.shared = GrammarBank(asset("grammar/forms.tsv"))
        SoundBank.shared = SoundBank(asset("sounds/pairs.tsv"))
        NounBank.shared = NounBank(asset("grammar/somali_nouns.tsv"))
        Fidel.loadDoubling(asset("pronunciation/amharic.tsv"))
        Spelling.tigrinyaPha = false
    }

    private fun scriptOk(lang: String, text: String): Boolean {
        val letters = text.filter { it.isLetter() }
        if (letters.isEmpty()) return true
        val eth = letters.count { Fidel.isEthiopic(it) }
        return if (lang in ethiopic) eth * 5 >= letters.length * 4 else eth == 0
    }
    private fun norm(s: String) = s.lowercase().trim().trimEnd('.', '?', '!', '።', '፧').replace(Regex("\\s+"), " ")

    @Test fun `learners finish every lesson of every course without tripping`() {
        var lessons = 0
        for (t in targets) for (n in natives - t) {
            val s = stringsFor(n)
            val prompts = Prompts(s.meaning, s.word, s.listen, s.sound, s.letter, s.spell, s.build, s.fillForm, s.hear, s.theForm, s.stressed, s.objectForm)
            val course = Course.units(t, n).flatMap { it.lessons } + Course.fidelLessons(t)
            for (lesson in course) for (beginner in listOf(true, false)) {
                val rnd = Random(lesson.id.hashCode() + if (beginner) 1 else 0)
                val all = ExerciseFactory(t, n, prompts, { rnd.nextBoolean() }, rnd).forLesson(lesson)
                if (all.none { it.graded }) problems += "$t←$n ${lesson.id}: nothing is scored"
                all.forEach { check("$t←$n ${lesson.id}", it, t, n, lesson.kind) }
                val session = LessonSession(all)
                var steps = 0
                while (!session.isFinished && steps++ < 400) session.answer(!session.current!!.graded || if (beginner) rnd.nextInt(3) != 0 || session.isRetry else rnd.nextInt(20) != 0)
                if (!session.isFinished) problems += "$t←$n ${lesson.id}: never ends"
                lessons++
            }
            val taught = course.flatMap { it.conceptIds }.distinct().mapNotNull { reviewable(it, t, n) }
            listOf(1.0, 5.0, 20.0).forEach { st ->
                ExerciseFactory(t, n, prompts, { true }, Random(1)).forReview(taught.map { it to Memory(st, 5.0, 0L, 0L, 1, 0) })
                    .forEach { check("$t←$n review", it, t, n, LessonKind.WORDS) }
            }
        }
        assertTrue("only $lessons lessons", lessons > 5000)
        assertTrue(problems.distinct().take(25).joinToString("\n", "${problems.size} problems:\n"), problems.isEmpty())
    }

    private fun check(where: String, e: Exercise, t: String, n: String, kind: LessonKind) {
        val related = t != "english" && n != "english"
        when (e) {
            is Exercise.Choose -> {
                if (e.answer !in e.options || e.options.size < 2) problems += "$where: '${e.answer}' not answerable from ${e.options}"
                if (e.options.map(::norm).toSet().size < e.options.size) problems += "$where: options read the same ${e.options}"
                if (related && e.kind in setOf(ChooseKind.MEANING, ChooseKind.WORD) && e.shown?.let { norm(it.text) } == norm(e.answer))
                    problems += "$where: the answer '${e.answer}' is printed above the options"
                val lang = when (e.kind) { ChooseKind.MEANING -> n; ChooseKind.WORD, ChooseKind.LISTEN, ChooseKind.FORM -> t; else -> null }
                if (lang != null && kind != LessonKind.SOUNDS && (e.kind != ChooseKind.FORM || e.meaning != null))
                    e.options.filterNot { scriptOk(lang, it) }.forEach { problems += "$where: option '$it' is not written like $lang" }
            }
            is Exercise.Arrange -> {
                val left = e.tiles.toMutableList()
                if (!e.answer.all { left.remove(it) }) problems += "$where: tiles ${e.tiles} cannot make ${e.answer}"
                if (e.isSentence && left.any { x -> e.answer.any { norm(it) == norm(x) } }) problems += "$where: a spare tile reads like an answer tile"
                if (related && norm(e.prompt.substringAfter('|')) == norm(e.answerText)) problems += "$where: the hint is the answer '${e.answerText}'"
                if (!scriptOk(t, e.answerText)) problems += "$where: '${e.answerText}' is not written like $t"
            }
            is Exercise.Match -> if (e.pairs.map { norm(it.second) }.toSet().size < e.pairs.size || e.pairs.map { norm(it.third) }.toSet().size < e.pairs.size)
                problems += "$where: match has two pairs that read the same"
            is Exercise.Intro -> if (!scriptOk(t, e.word.text) || e.meaning.isBlank()) problems += "$where: intro '${e.word.text}' = '${e.meaning}'"
            else -> {}
        }
    }
}
