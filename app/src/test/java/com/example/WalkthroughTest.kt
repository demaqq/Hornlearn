package com.example

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.course.Exercise
import com.example.data.local.AppDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Plays the real app from first launch to a finished lesson, saving pictures to build/screens. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w392dp-h850dp-xhdpi")
class WalkthroughTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun shot(name: String) {
        rule.waitForIdle()
        val f = File("build/screens/$name.png").apply { parentFile!!.mkdirs() }
        rule.runOnUiThread {
            val view = rule.activity.window.decorView
            val bitmap = android.graphics.Bitmap.createBitmap(view.width, view.height, android.graphics.Bitmap.Config.ARGB_8888)
            view.draw(android.graphics.Canvas(bitmap))
            f.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 90, it) }
        }
    }
    /** Room answers on background threads, so give them real time and drain the main looper. */
    private fun poll(what: String, done: () -> Boolean) {
        repeat(300) { rule.waitForIdle(); if (done()) return; Thread.sleep(50) }
        shot("stuck"); throw AssertionError("Timed out waiting for $what")
    }
    private fun waitFor(tag: String) = poll(tag) { rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
    private fun backUp() { rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }; rule.waitForIdle() }
    private fun tap(tag: String) { rule.onNodeWithTag(tag).performClick(); rule.waitForIdle() }

    @Test fun `first launch to finished lesson`() {
        waitFor("setup_done")
        shot("1_setup")
        tap("setup_done")
        waitFor("learn_list")
        waitFor("lesson_amharic_greet_w0")
        shot("2_learn")
        tap("lesson_amharic_greet_w0")
        waitFor("primary_action")

        val vm = androidx.lifecycle.ViewModelProvider(currentEntry())[com.example.ui.viewmodel.LessonViewModel::class.java]
        val seen = mutableSetOf<String>()
        var missed = false
        var guard = 0
        while (vm.state.value.summary == null && guard++ < 80) {
            rule.waitForIdle()
            val step = vm.state.value.step
            val e = vm.state.value.exercise!!
            if (seen.add(e::class.simpleName!!)) shot("3_${e::class.simpleName}")
            when (e) {
                is Exercise.Intro, is Exercise.Tip, is Exercise.Speak, is Exercise.Table, is Exercise.Contrast -> tap("primary_action")
                is Exercise.Trace -> error("no letters in word lessons")
                is Exercise.Choose -> {
                    val i = if (!missed) e.options.indices.first { e.options[it] != e.answer } else e.options.indexOf(e.answer)
                    rule.onNodeWithTag("option_$i").performScrollTo().performClick()
                    tap("primary_action")
                    if (!missed) { missed = true; shot("4_wrong") } else if (seen.add("right")) shot("4_right")
                    tap("primary_action")
                }
                is Exercise.Match -> {
                    e.pairs.forEach { p ->
                        rule.onNodeWithTag("left_${p.second}").performScrollTo().performClick()
                        rule.onNodeWithTag("right_${p.second}").performScrollTo().performClick()
                    }
                    tap("primary_action")
                }
                is Exercise.Arrange -> {
                    val used = mutableSetOf<Int>()
                    e.answer.forEach { want ->
                        val i = e.tiles.indices.first { it !in used && e.tiles[it] == want }
                        used += i
                        rule.onNodeWithTag("tile_$i").performScrollTo().performClick()
                    }
                    if (seen.add("filled")) shot("3_Arrange_filled")
                    tap("primary_action"); tap("primary_action")
                }
            }
            poll("next step") { vm.state.value.step != step || vm.state.value.summary != null }
        }
        poll("summary") { vm.state.value.summary != null }
        val summary = vm.state.value.summary!!
        assertTrue("one miss, got ${summary.accuracy}", summary.accuracy in 80..99)
        assertEquals(1, summary.reward.streak)
        shot("5_summary")
        tap("primary_action")
        waitFor("learn_list")
        shot("6_learn_after")
        runBlocking {
            assertEquals(5, AppDatabase.getInstance(rule.activity as Context).wordMemoryDao().getAll("amharic").size)
        }
        tap("tab_practice"); waitFor("open_letters"); shot("7_practice")
        tap("open_letters"); waitFor("letters_1"); shot("8_letters")
        tap("letters_1"); waitFor("trace_area")
        rule.onNodeWithTag("trace_area").performTouchInput { swipe(percentOffset(.3f, .2f), percentOffset(.3f, .8f), 200); swipe(percentOffset(.3f, .5f), percentOffset(.7f, .5f), 200) }
        shot("8_trace")
        tap("primary_action"); shot("8_trace_checked")
        leaveLesson(); waitFor("letters_1")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.onNodeWithTag("open_tutor").assertDoesNotExist()
        listOf("open_games", "open_stories", "open_library").forEach { tag ->
            waitFor("open_letters")
            rule.onNodeWithTag(tag).performScrollTo().performClick()
            shot("9_$tag")
            rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        }
        waitFor("open_letters")
        tap("open_grammar"); waitFor("grammar_be"); shot("9_grammar"); tap("grammar_be"); shot("9_grammar_open"); backUp()
        waitFor("open_letters"); rule.onNodeWithTag("open_reading").performScrollTo().performClick(); waitFor("story_331"); shot("9_reading")
        tap("story_331"); waitFor("line_1"); tap("line_1"); shot("9_story"); backUp(); waitFor("story_331"); backUp(); waitFor("open_letters")
        tap("tab_dictionary"); waitFor("entry_hello"); shot("9_dictionary_all")
        rule.onNodeWithTag("dictionary_search").performTextInput("buna"); waitFor("entry_coffee"); tap("entry_coffee"); shot("9_dictionary")
        rule.onNodeWithTag("dictionary_search").performTextReplacement("go"); waitFor("entry_go"); tap("entry_go"); shot("9_dictionary_verb")
        tap("forms_go"); waitFor("form_table"); shot("9_forms"); backUp(); waitFor("dictionary_search")
        rule.runOnUiThread { rule.activity.nav!!.navigate("lesson/amharic_g_now_0") }; waitFor("primary_action")
        shot("9_lesson_note"); tap("primary_action"); waitFor("form_table"); shot("9_lesson_table"); tap("primary_action"); shot("9_lesson_form"); leaveLesson()
        listOf("amharic_x_0" to "sounds", "somali_x_0" to "sounds_somali", "somali_d_the_0" to "the", "somali_d_focus_0" to "focus", "geez_d_object_0" to "object").forEach { (id, name) ->
            val vm2 = androidx.lifecycle.ViewModelProvider(rule.activity)[com.example.ui.viewmodel.MainViewModel::class.java]
            rule.runOnUiThread { vm2.selectLanguage(com.example.data.models.HornLanguage.entries.first { it.id == id.substringBefore('_') }) }
            rule.waitForIdle(); Thread.sleep(400)
            rule.runOnUiThread { rule.activity.nav!!.navigate("lesson/$id") }; waitFor("primary_action")
            shot("N_${name}_1"); tap("primary_action"); shot("N_${name}_2")
            if (rule.onAllNodesWithTag("option_0").fetchSemanticsNodes().isEmpty()) { tap("primary_action"); shot("N_${name}_3") }
            leaveLesson()
        }
        rule.runOnUiThread { rule.activity.nav!!.navigate("reading") }; waitFor("story_genesis"); tap("story_genesis"); waitFor("line_1"); tap("line_1"); shot("N_genesis"); backUp(); backUp()
        tap("tab_dictionary"); rule.onNodeWithTag("dictionary_search").performTextReplacement(""); waitFor("entry_gez:ከመ"); shot("G_dictionary")
        tap("part_verb"); waitFor("entry_gez:ገብረ"); tap("entry_gez:ገብረ"); tap("tense_PAST"); shot("G_verb")
        tap("part_verb"); rule.onNodeWithTag("dictionary_search").performTextReplacement("king"); waitFor("entry_gez:ንጉሥ"); tap("entry_gez:ንጉሥ"); shot("G_king")
        rule.onNodeWithTag("dictionary_search").performTextReplacement("ወለቤትከ"); waitFor("entry_gez:ቤት"); shot("G_additions"); rule.onNodeWithTag("dictionary_search").performTextReplacement("")
        rule.runOnUiThread { rule.activity.nav!!.navigate("grammar") }; waitFor("grammar_be"); shot("G_grammar")
        rule.onNode(androidx.compose.ui.test.hasScrollToNodeAction()).performScrollToNode(hasTestTag("guide_three")); tap("guide_three"); shot("G_guide"); backUp()
        rule.runOnUiThread { androidx.lifecycle.ViewModelProvider(rule.activity)[com.example.ui.viewmodel.MainViewModel::class.java].selectLanguage(com.example.data.models.HornLanguage.AMHARIC) }; rule.waitForIdle(); Thread.sleep(300)
        tap("tab_profile"); shot("9_profile")
        rule.onNodeWithTag("doubling_switch").performScrollTo(); shot("N_profile_reading")
        rule.onNodeWithTag("open_studio").performScrollTo().performClick(); waitFor("studio_record"); shot("9_studio")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }; waitFor("tab_home")
        // Every interface language, light and dark.
        val main = androidx.lifecycle.ViewModelProvider(rule.activity)[com.example.ui.viewmodel.MainViewModel::class.java]
        tap("tab_home")
        listOf("AMHARIC" to "SOMALI", "OROMIFA" to "TIGRINYA", "TIGRINYA" to "AMHARIC", "SOMALI" to "OROMIFA").forEachIndexed { i, (n, t) ->
            rule.runOnUiThread {
                main.setThemeMode(if (i % 2 == 0) "dark" else "light")
                main.completeLanguageSetup(com.example.data.models.HornLanguage.valueOf(n), com.example.data.models.HornLanguage.valueOf(t), 10)
            }
            rule.waitForIdle(); Thread.sleep(300)
            shot("L_$n")
            if (n == "AMHARIC") { tap("tab_profile"); shot("L_AMHARIC_profile"); tap("tab_home") }
        }
        // A learner agent for each course the steps above don't visit: a word lesson and a sentence lesson, without a mistake.
        listOf(
            "ENGLISH" to "TIGRINYA", "ENGLISH" to "OROMIFA", "ENGLISH" to "SOMALI", "TIGRINYA" to "AMHARIC",
            "AMHARIC" to "TIGRINYA", "SOMALI" to "OROMIFA", "OROMIFA" to "SOMALI"
        ).forEach { (n, t) ->
            val native = com.example.data.models.HornLanguage.valueOf(n); val target = com.example.data.models.HornLanguage.valueOf(t)
            rule.runOnUiThread { main.completeLanguageSetup(native, target, 10) }
            rule.waitForIdle(); Thread.sleep(400)
            waitFor("learn_list")
            val name = "${target.id}_from_${native.id}"
            shot("courses/${name}_learn")
            playPerfectly("${target.id}_greet_w0", "${name}_words")
            playPerfectly("${target.id}_people_s", "${name}_sentences")
        }
    }

    /** Leaves a lesson. Once it has been started the app asks first. */
    private fun leaveLesson() {
        tap("close_lesson")
        val leave = rule.onAllNodesWithText(com.example.i18n.stringsFor("english").leave)
        if (leave.fetchSemanticsNodes().isNotEmpty()) leave[0].performClick()
        rule.waitForIdle()
    }

    private fun pick(tag: String) { rule.onNodeWithTag(tag).performScrollTo().performClick(); rule.waitForIdle() }

    /** Finishes one lesson without a mistake, through the real screens, and checks it scored 100%. */
    private fun playPerfectly(lessonId: String, name: String) {
        rule.runOnUiThread { rule.activity.nav!!.navigate("lesson/$lessonId") }
        waitFor("primary_action")
        val vm = androidx.lifecycle.ViewModelProvider(currentEntry())[com.example.ui.viewmodel.LessonViewModel::class.java]
        val seen = mutableSetOf<String>()
        var guard = 0
        while (vm.state.value.summary == null && guard++ < 80) {
            rule.waitForIdle()
            val step = vm.state.value.step
            val e = vm.state.value.exercise!!
            if (seen.add(e::class.simpleName!!)) shot("courses/${name}_${e::class.simpleName}")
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
        shot("courses/${name}_summary")
        tap("primary_action")
        waitFor("learn_list")
    }

    /** The lesson view model belongs to its navigation entry, reached through the content view's NavController. */
    private fun currentEntry(): androidx.navigation.NavBackStackEntry = rule.runOnUiThread { rule.activity.nav!!.currentBackStackEntry!! }
}
