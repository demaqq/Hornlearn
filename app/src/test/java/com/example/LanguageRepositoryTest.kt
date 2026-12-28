package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.models.HornLanguage
import com.example.data.repository.LanguageRepository
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LanguageRepositoryTest {

    private lateinit var repository: LanguageRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        repository = LanguageRepository(context)
    }

    @Test
    fun testAllLanguagesHaveLessons() {
        HornLanguage.entries.forEach { lang ->
            val lessons = repository.getLessonsForLanguage(lang.id)
            assertTrue("Language ${lang.id} should have lessons", lessons.isNotEmpty())
            lessons.forEach { lesson ->
                assertTrue("Lesson ${lesson.id} should have questions", lesson.questions.isNotEmpty())
            }
        }
    }

    @Test
    fun testGeezLessonsIncludeClassicalGrammarAndNumerals() {
        val geezLessons = repository.getLessonsForLanguage("geez")
        assertTrue("Ge'ez should have multiple lessons", geezLessons.size >= 4)

        val categories = geezLessons.map { it.categoryName }
        assertTrue(categories.contains("Classical Script"))
        assertTrue(categories.contains("Ancient Greetings"))
        assertTrue(categories.contains("Verbal Morphology"))
        assertTrue(categories.contains("Ethiopic Numerals"))
    }

    @Test
    fun testComparativeDictionaryContainsLeslauRoots() {
        val entries = repository.getDictionaryEntries()
        assertTrue("Dictionary should have multiple entries", entries.size >= 8)

        val helloEntry = entries.firstOrNull { it.id == "dict_hello" }
        assertNotNull(helloEntry)
        assertNotNull(helloEntry?.geezRoot)
        assertTrue(helloEntry!!.geezRoot!!.contains("ሰ-ለ-መ"))
        assertTrue(helloEntry.comparativeNotes!!.contains("Leslau"))
    }

    @Test
    fun testGeezReferenceLibraryContainsAllRequestedSources() {
        val refs = repository.getGeezReferenceLibrary()
        assertTrue("Reference library should contain all requested sources", refs.size >= 7)

        val allText = refs.map { "${it.title} ${it.authorOrPublisher} ${it.description}" }
        assertTrue(allText.any { it.contains("Wolf Leslau") || it.contains("Comparative Dictionary of Ge'ez") })
        assertTrue(allText.any { it.contains("Abyssinica") })
        assertTrue(allText.any { it.contains("Mazgaba Qalat") })
        assertTrue(allText.any { it.contains("GeezOrg") })
        assertTrue(allText.any { it.contains("Lambdin") })
        assertTrue(allText.any { it.contains("Dillmann") })
        assertTrue(allText.any { it.contains("Blog") })

        refs.forEach { ref ->
            assertTrue("URL should be non-empty", ref.webUrl.startsWith("http"))
            assertTrue("Key features should not be empty", ref.keyFeatures.isNotEmpty())
            assertTrue("Sample entry text should not be empty", ref.sampleEntryText.isNotEmpty())
        }
    }

    @Test
    fun testLeaderboardCuratedEntries() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val leaderboardRepo = com.example.data.repository.LeaderboardRepository(context)
        val entries = leaderboardRepo.getCuratedLeaderboard(null)
        assertTrue("Curated leaderboard should have top learners", entries.size >= 5)
        val amharicEntries = leaderboardRepo.getCuratedLeaderboard("amharic")
        assertTrue("Filtered entries should have amharic entries", amharicEntries.all { it.selectedLanguageId == "amharic" })
    }

    @Test
    fun testMultiLanguageFuzzySearch() {
        val entries = repository.getDictionaryEntries()

        // 1. English search
        val englishResults = com.example.util.FuzzyDictionarySearchEngine.search("water", entries)
        assertTrue("Searching for 'water' should return results", englishResults.isNotEmpty())
        assertEquals("dict_water", englishResults.first().entry.id)

        // 2. Transliteration / Typo fuzzy search
        val fuzzyResults = com.example.util.FuzzyDictionarySearchEngine.search("selamm", entries)
        assertTrue("Fuzzy typo 'selamm' should match 'ሰላም'", fuzzyResults.isNotEmpty())
        assertTrue("Top match should be hello/peace", fuzzyResults.any { it.entry.id == "dict_hello" })

        // 3. Multi-language input (Oromo Qubee)
        val oromoResults = com.example.util.FuzzyDictionarySearchEngine.search("Akkam", entries)
        assertTrue("Searching for 'Akkam' should match greetings", oromoResults.isNotEmpty())

        // 4. Common phrases prioritized
        val defaultResults = com.example.util.FuzzyDictionarySearchEngine.search("", entries)
        assertTrue("Default results should place common phrases on top", defaultResults.first().isCommonPhrase)
    }
}
