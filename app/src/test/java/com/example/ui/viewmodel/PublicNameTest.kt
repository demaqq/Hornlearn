package com.example.ui.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Test

class PublicNameTest {
    @Test fun rankingsShowFirstNameAndInitialOnly() {
        assertEquals("Abebe K.", publicName("Abebe Kebede"))
        assertEquals("Hana T.", publicName("  Hana  Girma   Tesfaye "))
        assertEquals("Selam", publicName("Selam"))
        assertEquals("ሰላም አ.", publicName("ሰላም አበበ"))
        assertEquals("Learner", publicName(null))
        assertEquals("Learner", publicName("   "))
    }

    @Test fun neverSplitsAnEmojiOrLongName() {
        assertEquals("Abebe \uD83D\uDE00.", publicName("Abebe \uD83D\uDE00"))
        assertEquals("\uD83C\uDF1F".repeat(30), publicName("\uD83C\uDF1F".repeat(40)))
        assertEquals("a".repeat(30), publicName("a".repeat(100)))
    }
}
