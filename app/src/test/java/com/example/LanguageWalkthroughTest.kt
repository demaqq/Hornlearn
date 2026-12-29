package com.example

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.course.Exercise
import com.example.data.models.HornLanguage
import com.example.ui.viewmodel.LessonViewModel
import com.example.ui.viewmodel.MainViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * A learner agent for each course: through the real screens, it finishes a word lesson and a sentence lesson
 * without a mistake, in courses the main walkthrough doesn't visit. Pictures go to build/screens/courses.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w392dp-h850dp-xhdpi")
class LanguageWalkthroughTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    /**
     * The app keeps one database for the whole process, and tests share a process. Close it afterwards so the next
     * test, like the first-launch walkthrough, starts from an empty app.
     */
    @After fun forgetDatabase() {
        val field = com.example.data.local.AppDatabase::class.java.getDeclaredField("INSTANCE").apply { isAccessible = true }
        (field.get(null) as? com.example.data.local.AppDatabase)?.close()
        field.set(null, null)
        rule.activity.deleteDatabase("horn_learn_database.db")
    }

    private fun shot(name: String) {
        rule.waitForIdle()
        val f = File("build/screens/courses/$name.png").apply { parentFile!!.mkdirs() }
        rule.runOnUiThread {
            val view = rule.activity.window.decorView
            val bitmap = android.graphics.Bitmap.createBitmap(view.width, view.height, android.graphics.Bitmap.Config.ARGB_8888)
            view.draw(android.graphics.Canvas(bitmap))
            f.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 90, it) }
        }
    }
    private fun poll(what: String, done: () -> Boolean) {
        repeat(300) { rule.waitForIdle(); if (done()) return; Thread.sleep(50) }
        shot("stuck"); throw AssertionError("Timed out waiting for $what")
    }
    private fun waitFor(tag: String) = poll(tag) { rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
    private fun tap(tag: String) { rule.onNodeWithTag(tag).performClick(); rule.waitForIdle() }
    private fun pick(tag: String) { rule.onNodeWithTag(tag).performScrollTo().performClick(); rule.waitForIdle() }
    private fun lessonVm() = rule.runOnUiThread { androidx.lifecycle.ViewModelProvider(rule.activity.nav!!.currentBackStackEntry!!)[LessonViewModel::class.java] }

    private fun play(lessonId: String, name: String) {
        rule.runOnUiThread { rule.activity.nav!!.navigate("lesson/$lessonId") }
        waitFor("primary_action")
        val vm = lessonVm()
        val seen = mutableSetOf<String>()
        var guard = 0
        while (vm.state.value.summary == null && guard++ < 80) {
            rule.waitForIdle()
            val step = vm.state.value.step
            val e = vm.state.value.exercise!!
            if (seen.add(e::class.simpleName!!)) shot("${name}_${e::class.simpleName}")
            when (e) {
                is Exercise.Intro, is Exercise.Tip, is Exercise.Speak, is Exercise.Table, is Exercise.Contrast -> tap("primary_action")
                is Exercise.Trace -> error("no letters in word lessons")
                is Exercise.Choose -> { pick("option_${e.options.indexOf(e.answer)}"); tap("primary_action"); tap("primary_action") }
                is Exercise.Match -> { e.pairs.forEach { p -> pick("left_${p.second}"); pick("right_${p.second}") }; tap("primary_action") }
                is Exercise.Arrange -> {
                    val used = mutableSetOf<Int>()
                    e.answer.forEach { want -> val i = e.tiles.indices.first { it !in used && e.tiles[it] == want }; used += i; pick("tile_$i") }
                    tap("primary_action"); tap("primary_action")
                }
            }
            poll("next step in $lessonId") { vm.state.value.step != step || vm.state.value.summary != null }
        }
        poll("summary of $lessonId") { vm.state.value.summary != null }
        assertEquals(lessonId, 100, vm.state.value.summary!!.accuracy)
        shot("${name}_summary")
        tap("primary_action")
        waitFor("learn_list")
    }

    @Test fun `each course can be finished through the screens`() {
        // A test before this one may have finished setup already.
        poll("setup or learn") { listOf("setup_done", "learn_list").any { rule.onAllNodesWithTag(it).fetchSemanticsNodes().isNotEmpty() } }
        if (rule.onAllNodesWithTag("setup_done").fetchSemanticsNodes().isNotEmpty()) tap("setup_done")
        waitFor("learn_list")
        val main = androidx.lifecycle.ViewModelProvider(rule.activity)[MainViewModel::class.java]
        listOf(
            HornLanguage.ENGLISH to HornLanguage.TIGRINYA, HornLanguage.ENGLISH to HornLanguage.OROMIFA,
            HornLanguage.ENGLISH to HornLanguage.SOMALI, HornLanguage.TIGRINYA to HornLanguage.AMHARIC,
            HornLanguage.AMHARIC to HornLanguage.TIGRINYA, HornLanguage.SOMALI to HornLanguage.OROMIFA,
            HornLanguage.OROMIFA to HornLanguage.SOMALI
        ).forEach { (native, target) ->
            rule.runOnUiThread { main.completeLanguageSetup(native, target, 10) }
            rule.waitForIdle(); Thread.sleep(400)
            waitFor("learn_list")
            val name = "${target.id}_from_${native.id}"
            shot("${name}_learn")
            play("${target.id}_greet_w0", "${name}_words")
            play("${target.id}_people_s", "${name}_sentences")
        }
    }
}
