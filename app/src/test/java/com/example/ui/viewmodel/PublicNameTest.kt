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
}
