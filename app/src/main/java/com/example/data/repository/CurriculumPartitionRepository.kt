package com.example.data.repository

import com.example.data.models.*

/**
 * Repository providing partitioned curriculum units organized into:
 *  - BEGINNER (A1-A2): Script, Phonology, Core Vocabulary, Everyday Basic Sentences
 *  - INTERMEDIATE (B1-B2): Compound Verbs, Relative Clauses, Prepositions, Cultural Etiquette
 *  - ADVANCED (C1-C2): Classical Stems, Wax & Gold Poetry, Ancient Inscriptions, Liturgical Literature
 *
 * For Amharic, Ge'ez, Afaan Oromoo, Tigrinya, and Somali.
 */
class CurriculumPartitionRepository {

    fun getUnitsForLanguage(languageId: String, allLessons: List<Lesson>): List<CurriculumUnit> {
        return when (languageId) {
            "amharic" -> getAmharicUnits(allLessons)
            "geez" -> getGeezUnits(allLessons)
            "oromifa" -> getOromifaUnits(allLessons)
            "tigrinya" -> getTigrinyaUnits(allLessons)
            "somali" -> getSomaliUnits(allLessons)
            "english" -> getEnglishUnits(allLessons)
            else -> getAmharicUnits(allLessons)
        }
    }

    // =========================================================================
    // 1. AMHARIC CURRICULUM PARTITIONS
    // =========================================================================
    private fun getAmharicUnits(allLessons: List<Lesson>): List<CurriculumUnit> {
        val extraAmharic = getExtensiveAmharicLessons()
        val combined = (allLessons.filter { it.languageId == "amharic" } + extraAmharic).distinctBy { it.id }

        return listOf(
            CurriculumUnit(
                id = "amh_unit_1",
                unitNumber = 1,
                title = "Unit 1: Fidel Foundations & Everyday Greetings",
                amharicTitle = "ክፍል ፩፡ የፊደል መሠረቶችና የዕለት ሰላምታ",
                description = "Master the core Ethiopic consonants (ሀ, ለ, ሐ, መ), seven vowel orders, and polite formal greetings.",
                tier = ProficiencyTier.BEGINNER,
                iconEmoji = "🌱",
                lessons = combined.filter { it.unitId == "amh_unit_1" || it.id in listOf("amharic_1_1", "amharic_1_2") }
            ),
            CurriculumUnit(
                id = "amh_unit_2",
                unitNumber = 2,
                title = "Unit 2: Family, Food & Traditional Market",
                amharicTitle = "ክፍል ፪፡ ቤተሰብ፣ ምግብና ባህላዊ ገበያ",
                description = "Build vocabulary for kinship, dining (እንጀራ, ወጥ, ቡና), counting numbers, and asking prices in Merkato.",
                tier = ProficiencyTier.BEGINNER,
                iconEmoji = "☕",
                lessons = combined.filter { it.unitId == "amh_unit_2" || it.id in listOf("amharic_1_3", "amharic_1_4", "amharic_1_5") }
            ),
            CurriculumUnit(
                id = "amh_unit_3",
                unitNumber = 3,
                title = "Unit 3: SOV Syntax, Verbs & Daily Routine",
                amharicTitle = "ክፍል ፫፡ የዐረፍተ-ነገር አወቃቀርና ግሶች",
                description = "Understand Amharic Subject-Object-Verb word order, Type A/B verbs (መብላት, መሄድ), and aspectual tenses.",
                tier = ProficiencyTier.INTERMEDIATE,
                iconEmoji = "🌿",
                lessons = combined.filter { it.unitId == "amh_unit_3" || it.id in listOf("amharic_1_6", "amharic_1_7", "amharic_1_8") }
            ),
            CurriculumUnit(
                id = "amh_unit_4",
                unitNumber = 4,
                title = "Unit 4: Relative Clauses & Compound Tenses",
                amharicTitle = "ክፍል ፬፡ አገናዛቢ ዐረፍተ-ነገሮችና ቅጽሎች",
                description = "Master relative clauses with 'የ-' (The person who came = የመጣው ሰው), gerundive converbs (-ኦ), and compound auxiliaries.",
                tier = ProficiencyTier.INTERMEDIATE,
                iconEmoji = "🗣️",
                lessons = combined.filter { it.unitId == "amh_unit_4" || it.id in listOf("amharic_1_9", "amharic_1_10") }
            ),
            CurriculumUnit(
                id = "amh_unit_5",
                unitNumber = 5,
                title = "Unit 5: Classical Wax & Gold Poetry (ሰምና ወርቅ)",
                amharicTitle = "ክፍል ፭፡ የሰምና ወርቅ ጥበብና ፈሊጦች",
                description = "Decode the sophisticated Ethiopian rhetorical tradition: deciphering the literal surface 'Wax' and hidden 'Gold' metaphors.",
                tier = ProficiencyTier.ADVANCED,
                iconEmoji = "🍯",
                lessons = combined.filter { it.unitId == "amh_unit_5" }
            ),
            CurriculumUnit(
                id = "amh_unit_6",
                unitNumber = 6,
                title = "Unit 6: Literary Prose & Royal Chronicles",
                amharicTitle = "ክፍል ፮፡ ስነ-ጽሑፍና የነገሥታት ዜና-መዋዕል",
                description = "Analyze advanced 20th-century Ethiopian literature, formal speeches, philosophical essays, and historical chronicles.",
                tier = ProficiencyTier.ADVANCED,
                iconEmoji = "🏛️",
                lessons = combined.filter { it.unitId == "amh_unit_6" }
            )
        )
    }

    // =========================================================================
    // 2. GE'EZ CURRICULUM PARTITIONS
    // =========================================================================
    private fun getGeezUnits(allLessons: List<Lesson>): List<CurriculumUnit> {
        val extraGeez = getExtensiveGeezLessons()
        val combined = (allLessons.filter { it.languageId == "geez" } + extraGeez).distinctBy { it.id }

        return listOf(
            CurriculumUnit(
                id = "gez_unit_1",
                unitNumber = 1,
                title = "Unit 1: Ge'ez Script & Sacred Phonology",
                amharicTitle = "ክፍል ፩፡ የፊደል አመጣጥና ጥንታዊ ድምፆች",
                description = "Master ancient consonant pronunciations, classical pharyngeal sounds (ሐ, ዐ, ኀ), and traditional liturgical greetings.",
                tier = ProficiencyTier.BEGINNER,
                iconEmoji = "📜",
                lessons = combined.filter { it.unitId == "gez_unit_1" || it.id in listOf("geez_1_1", "geez_1_2", "geez_1_3") }
            ),
            CurriculumUnit(
                id = "gez_unit_2",
                unitNumber = 2,
                title = "Unit 2: Traditional Numerals & Daily Vocabulary",
                amharicTitle = "ክፍል ፪፡ አኃዛት (፩-፻) እና መሠረታዊ ቃላት",
                description = "Read traditional Ethiopic numerals (፩ to ፼) and learn ancient terms for sky, earth, light, bread, and water.",
                tier = ProficiencyTier.BEGINNER,
                iconEmoji = "🔢",
                lessons = combined.filter { it.unitId == "gez_unit_2" || it.id in listOf("geez_1_4", "geez_1_5") }
            ),
            CurriculumUnit(
                id = "gez_unit_3",
                unitNumber = 3,
                title = "Unit 3: Construct State & Pronominal Suffixes",
                amharicTitle = "ክፍል ፫፡ ቅጽል፣ አገናዛቢ ድምፆችና ተውላጠ-ስም",
                description = "Master the ancient annexation vowel -ä (ንጉሠ ሰላም), possessive suffixes (-የ, -ከ, -ኪ, -ሁ, -ሃ), and Leslau comparative roots.",
                tier = ProficiencyTier.INTERMEDIATE,
                iconEmoji = "🌿",
                lessons = combined.filter { it.unitId == "gez_unit_3" || it.id in listOf("geez_1_6", "geez_1_8") }
            ),
            CurriculumUnit(
                id = "gez_unit_4",
                unitNumber = 4,
                title = "Unit 4: Verb Stems & Tri-Radical Conjugations",
                amharicTitle = "ክፍል ፬፡ የሦስትዮሽ ግስ እርባታ (ቀተለ፣ ገብረ)",
                description = "Conjugate Perfect (ቀተለ), Imperfect (ይቀትል), Jussive (ይቅትል), and Imperative across masculine, feminine, and plural.",
                tier = ProficiencyTier.INTERMEDIATE,
                iconEmoji = "📐",
                lessons = combined.filter { it.unitId == "gez_unit_4" || it.id in listOf("geez_1_7") }
            ),
            CurriculumUnit(
                id = "gez_unit_5",
                unitNumber = 5,
                title = "Unit 5: Classical Qene Poetry (ቅኔ - ጉባኤ ቃና)",
                amharicTitle = "ክፍል ፭፡ የቅኔ ቤት ትምህርትና ፍልስፍና",
                description = "Analyze 8 centuries of monastic philosophical verse: Guba'e Qana, Ze'amlakye, and the theological riddle of Wax and Gold.",
                tier = ProficiencyTier.ADVANCED,
                iconEmoji = "👑",
                lessons = combined.filter { it.unitId == "gez_unit_5" || it.id in listOf("geez_1_9", "geez_1_10") }
            ),
            CurriculumUnit(
                id = "gez_unit_6",
                unitNumber = 6,
                title = "Unit 6: Axumite Inscriptions & Kebra Nagast",
                amharicTitle = "ክፍል ፮፡ የአክሱም ጽላቶችና ክብረ ነገሥት",
                description = "Read 4th-century royal stelae inscriptions of King Ezana, biblical manuscripts, and the classical Kebra Nagast epic.",
                tier = ProficiencyTier.ADVANCED,
                iconEmoji = "🏛️",
                lessons = combined.filter { it.unitId == "gez_unit_6" }
            )
        )
    }

    // =========================================================================
    // 3. AFAAN OROMOO CURRICULUM PARTITIONS
    // =========================================================================
    private fun getOromifaUnits(allLessons: List<Lesson>): List<CurriculumUnit> {
        val extra = getExtensiveOromifaLessons()
        val combined = (allLessons.filter { it.languageId == "oromifa" } + extra).distinctBy { it.id }

        return listOf(
            CurriculumUnit(
                id = "oro_unit_1",
                unitNumber = 1,
                title = "Unit 1: Qubee Alphabet & Polite Greetings",
                amharicTitle = "ክፍል ፩፡ የቁቤ ፊደላትና ሰላምታ (Nagaa)",
                description = "Master Latin-based Qubee orthography, geminated consonants (dh, ch, sh), and daily morning/evening greetings.",
                tier = ProficiencyTier.BEGINNER,
                iconEmoji = "🌱",
                lessons = combined.filter { it.unitId == "oro_unit_1" || it.id in listOf("oromifa_1_1", "oromifa_1_2") }
            ),
            CurriculumUnit(
                id = "oro_unit_2",
                unitNumber = 2,
                title = "Unit 2: Family, Livestock & Food",
                amharicTitle = "ክፍል ፪፡ ማቲ፣ ሎን እና ባህላዊ ምግቦች",
                description = "Vocabulary for kin relationships (Abbaa, Haadha), counting numbers (Tokko to Kudhan), and traditional Oromo cuisine.",
                tier = ProficiencyTier.BEGINNER,
                iconEmoji = "🌾",
                lessons = combined.filter { it.unitId == "oro_unit_2" || it.id in listOf("oromifa_1_3", "oromifa_1_4", "oromifa_1_5") }
            ),
            CurriculumUnit(
                id = "oro_unit_3",
                unitNumber = 3,
                title = "Unit 3: Grammatical Cases & Nominative -ni",
                amharicTitle = "ክፍል ፫፡ የኦሮምኛ ሰዋሰውና የተሳቢ ምልክት",
                description = "Learn how Oromo marks the grammatical subject with -ni, accusative case, and polite honorific imperatives.",
                tier = ProficiencyTier.INTERMEDIATE,
                iconEmoji = "🌿",
                lessons = combined.filter { it.unitId == "oro_unit_3" || it.id in listOf("oromifa_1_6", "oromifa_1_7", "oromifa_1_8") }
            ),
            CurriculumUnit(
                id = "oro_unit_4",
                unitNumber = 4,
                title = "Unit 4: Gadaa Philosophy & Advanced Proverbs",
                amharicTitle = "ክፍል ፬፡ የገዳ ስርዓት ፍልስፍናና ተረቶች",
                description = "Explore democratic governance concepts of the Gadaa system, traditional proverbs (Mammaksa), and oral poetry.",
                tier = ProficiencyTier.ADVANCED,
                iconEmoji = "🌳",
                lessons = combined.filter { it.unitId == "oro_unit_4" }
            )
        )
    }

    // =========================================================================
    // 4. TIGRINYA CURRICULUM PARTITIONS
    // =========================================================================
    private fun getTigrinyaUnits(allLessons: List<Lesson>): List<CurriculumUnit> {
        val extra = getExtensiveTigrinyaLessons()
        val combined = (allLessons.filter { it.languageId == "tigrinya" } + extra).distinctBy { it.id }

        return listOf(
            CurriculumUnit(
                id = "tir_unit_1",
                unitNumber = 1,
                title = "Unit 1: Tigrinya Script & Warm Greetings",
                amharicTitle = "ክፍል ፩፡ የትግርኛ ፊደልና ሰላምታ (ሰላም)",
                description = "Master the Tigrinya Fidel alphabet, spirantization variations (ቐ, ኸ), and respectful community greetings.",
                tier = ProficiencyTier.BEGINNER,
                iconEmoji = "🌱",
                lessons = combined.filter { it.unitId == "tir_unit_1" || it.id in listOf("tigrinya_1_1", "tigrinya_1_2") }
            ),
            CurriculumUnit(
                id = "tir_unit_2",
                unitNumber = 2,
                title = "Unit 2: Kinship, Home & Cuisine",
                amharicTitle = "ክፍል ፪፡ ስድራቤት፣ ምግቢ እና መስተንግዶ",
                description = "Vocabulary for parents, siblings, local dishes (ጣይታ, ጸብሒ), and everyday dining expressions.",
                tier = ProficiencyTier.BEGINNER,
                iconEmoji = "🍲",
                lessons = combined.filter { it.unitId == "tir_unit_2" || it.id in listOf("tigrinya_1_3", "tigrinya_1_4") }
            ),
            CurriculumUnit(
                id = "tir_unit_3",
                unitNumber = 3,
                title = "Unit 3: Pronouns, Copula & Negation",
                amharicTitle = "ክፍል ፫፡ ተውላጠ ስም፣ እዩ/እያ እና ኣይ...ን",
                description = "Master personal pronouns, affirmative copulas (እዩ, እያ, እየ), and the negative discontinuous morpheme (ኣይ...ን).",
                tier = ProficiencyTier.INTERMEDIATE,
                iconEmoji = "🌿",
                lessons = combined.filter { it.unitId == "tir_unit_3" || it.id in listOf("tigrinya_1_5", "tigrinya_1_6", "tigrinya_1_7", "tigrinya_1_8") }
            ),
            CurriculumUnit(
                id = "tir_unit_4",
                unitNumber = 4,
                title = "Unit 4: Traditional Proverbs & Classical Poetry",
                amharicTitle = "ክፍል ፬፡ ምስላታትን ባህላዊ ግጥምታትን",
                description = "Delve into ancient Eritrean and Tigray wisdom literature, ancestral proverbs (ምስላታት), and poetic rhythm.",
                tier = ProficiencyTier.ADVANCED,
                iconEmoji = "🏛️",
                lessons = combined.filter { it.unitId == "tir_unit_4" }
            )
        )
    }

    // =========================================================================
    // 5. SOMALI CURRICULUM PARTITIONS
    // =========================================================================
    private fun getSomaliUnits(allLessons: List<Lesson>): List<CurriculumUnit> {
        val extra = getExtensiveSomaliLessons()
        val combined = (allLessons.filter { it.languageId == "somali" } + extra).distinctBy { it.id }

        return listOf(
            CurriculumUnit(
                id = "som_unit_1",
                unitNumber = 1,
                title = "Unit 1: Somali Phonetics & Daily Greetings",
                amharicTitle = "ክፍል ፩፡ የሶማሊኛ ድምፆችና ሰላምታ",
                description = "Learn the Somali Latin orthography, guttural consonants (X, C, Q, KH), and warm courtesy phrases.",
                tier = ProficiencyTier.BEGINNER,
                iconEmoji = "🌊",
                lessons = combined.filter { it.unitId == "som_unit_1" || it.id in listOf("somali_1_1", "somali_1_2") }
            ),
            CurriculumUnit(
                id = "som_unit_2",
                unitNumber = 2,
                title = "Unit 2: Family, Livestock & Market Trade",
                amharicTitle = "ክፍል ፪፡ ቤተሰብ፣ እንስሳትና ንግድ",
                description = "Explore words for camel trade, kinship terms (Hooyo, Aabbo), counting (Kow to Toban), and coastal market haggling.",
                tier = ProficiencyTier.BEGINNER,
                iconEmoji = "🐪",
                lessons = combined.filter { it.unitId == "som_unit_2" || it.id in listOf("somali_1_3", "somali_1_4") }
            ),
            CurriculumUnit(
                id = "som_unit_3",
                unitNumber = 3,
                title = "Unit 3: Focus Particles & Verb Conjugations",
                amharicTitle = "ክፍል ፫፡ የትኩረት ምልክቶች (Waa, Baa) እና ግሶች",
                description = "Master the famous Somali focus marker system (Waa, Baa, Ayaa) and regular verb suffix conjugations.",
                tier = ProficiencyTier.INTERMEDIATE,
                iconEmoji = "🌿",
                lessons = combined.filter { it.unitId == "som_unit_3" || it.id in listOf("somali_1_5", "somali_1_6") }
            ),
            CurriculumUnit(
                id = "som_unit_4",
                unitNumber = 4,
                title = "Unit 4: Classical Gabay Poetry & Proverbs",
                amharicTitle = "ክፍል ፬፡ የጋባይ ግጥም ጥበብና ተረቶች",
                description = "Experience the legendary 'Nation of Poets' heritage through alliterative Gabay verse, wisdom, and pastoral proverbs.",
                tier = ProficiencyTier.ADVANCED,
                iconEmoji = "⭐",
                lessons = combined.filter { it.unitId == "som_unit_4" }
            )
        )
    }

    // =========================================================================
    // EXTENSIVE LESSON GENERATORS (ADVANCED & INTERMEDIATE)
    // =========================================================================

    private fun getExtensiveAmharicLessons(): List<Lesson> = listOf(
        // Unit 5: Wax and Gold (Advanced)
        Lesson(
            id = "amh_adv_01",
            languageId = "amharic",
            levelNumber = 11,
            categoryName = "Wax & Gold (ሰምና ወርቅ)",
            title = "11. Deciphering Surface Wax & Hidden Gold",
            description = "Analyze the poetic dual-entendre where words carry a surface meaning (ሰም) and secret gold (ወርቅ).",
            iconName = "auto_awesome",
            xpReward = 45,
            gemReward = 12,
            tier = ProficiencyTier.ADVANCED,
            unitId = "amh_unit_5",
            grammarFocus = "Homophones, Pun Meter, Metaphorical Annexation",
            questions = listOf(
                Question(
                    id = "amh_q_adv_1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    prompt = "In 'እባክሽን ማሪኝ', said to a woman, what does 'ማሪኝ' mean?",
                    options = listOf(
                        "Pardon me / Have mercy on me",
                        "Make honey for me (from ማር)",
                        "Sell me gold",
                        "Go away quickly"
                    ),
                    correctAnswerIndex = 0,
                    culturalTip = "ማሪኝ means 'have mercy on me'. It sounds like ማር (honey), but it does not mean 'make honey for me'."
                ),
                Question(
                    id = "amh_q_adv_2",
                    type = QuestionType.MULTIPLE_CHOICE,
                    prompt = "What does the proverb 'ሰው በሰውነቱ ይከበራል' teach about Ethiopian human dignity?",
                    options = listOf(
                        "A human is honored purely by being human",
                        "Only rich people deserve honor",
                        "A person must fight for honor",
                        "Honor is earned through trade"
                    ),
                    correctAnswerIndex = 0,
                    culturalTip = "Core philosophy of Ethiopian humanistic ethics: inherent dignity transcending wealth and status."
                )
            )
        ),
        Lesson(
            id = "amh_adv_02",
            languageId = "amharic",
            levelNumber = 12,
            categoryName = "Classical Literature",
            title = "12. Royal Chronicle Prose & Complex Subordination",
            description = "Understand historical narrative structures, archaisms, and compound sentence linkages.",
            iconName = "menu_book",
            xpReward = 50,
            gemReward = 15,
            tier = ProficiencyTier.ADVANCED,
            unitId = "amh_unit_6",
            grammarFocus = "Converbs, Participial Subordination, Historical Past",
            questions = listOf(
                Question(
                    id = "amh_q_adv_3",
                    type = QuestionType.MULTIPLE_CHOICE,
                    prompt = "In royal chronicle narratives, how is 'Upon having arrived, he decreed' expressed?",
                    options = listOf(
                        "ደርሶ አዘዘ (Därso azzäzä)",
                        "ይደርሳል ያዝዛል",
                        "ሲደርስ አይቶ",
                        "ከመድረሱ በፊት"
                    ),
                    correctAnswerIndex = 0,
                    culturalTip = "The gerundive converb ደርሶ (having arrived) is chained directly to the main verb አዘዘ (decreed)."
                )
            )
        )
    )

    private fun getExtensiveGeezLessons(): List<Lesson> = listOf(
        // Unit 6: Axumite Inscriptions & Advanced Literature
        Lesson(
            id = "gez_adv_01",
            languageId = "geez",
            levelNumber = 11,
            categoryName = "Axumite Epigraphy",
            title = "11. 4th-Century Inscriptions of King Ezana",
            description = "Read authentic epigraphic Ge'ez from the famous trilingual stelae of Axum.",
            iconName = "temple_hindu",
            xpReward = 50,
            gemReward = 15,
            tier = ProficiencyTier.ADVANCED,
            unitId = "gez_unit_6",
            grammarFocus = "Triliteral roots, Pre-Christian Ge'ez titles, Epigraphic syntax",
            questions = listOf(
                Question(
                    id = "gez_q_adv_1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    prompt = "What does the classical royal title 'ንጉሠ ነገሥት' (Nəguśä Nägäśt) literally mean?",
                    options = listOf(
                        "King of Kings (Emperor)",
                        "Great Warrior of Axum",
                        "Servant of the Sun",
                        "High Priest of the Temple"
                    ),
                    correctAnswerIndex = 0,
                    culturalTip = "Uses the archaic construct state ending -ä to annex 'King' to 'Kings'."
                ),
                Question(
                    id = "gez_q_adv_2",
                    type = QuestionType.MULTIPLE_CHOICE,
                    prompt = "Translate the ancient Ge'ez phrase: 'በኃይለ እግዚአብሔር አምላክ' (Bä-ḫaylä ʾƎgziʾabəḥer ʾAmlak)",
                    options = listOf(
                        "By the power of the Lord God",
                        "In the house of the holy king",
                        "Through peace and righteousness",
                        "Under the light of the stars"
                    ),
                    correctAnswerIndex = 0,
                    culturalTip = "Ezana's own inscription (DAE 11 / RIE 189) uses a different title, እግዚአ ሰማይ (Lord of Heaven)."
                )
            )
        ),
        Lesson(
            id = "gez_adv_02",
            languageId = "geez",
            levelNumber = 12,
            categoryName = "Kebra Nagast Epic",
            title = "12. The Glory of Kings (ክብረ ነገሥት) Prose",
            description = "Translate passages from the 14th-century national epic detailing the Queen of Sheba and King Solomon.",
            iconName = "library_books",
            xpReward = 55,
            gemReward = 15,
            tier = ProficiencyTier.ADVANCED,
            unitId = "gez_unit_6",
            grammarFocus = "Classical narrative prose, Archaisms, Theological vocabulary",
            questions = listOf(
                Question(
                    id = "gez_q_adv_3",
                    type = QuestionType.MULTIPLE_CHOICE,
                    prompt = "How would you write 'Wisdom is better than jewels' in Ge'ez? (Compare Proverbs 8:11.)",
                    options = listOf(
                        "ጥበብ ትኄይስ እምዕንቍ (T'əbäb təḫeys əm-ʻənq'w)",
                        "ጥበብ ከመ ወርቅ ይእቲ",
                        "ዕንቍ ይበልጣል",
                        "ወርቅና ብር ይሻላል"
                    ),
                    correctAnswerIndex = 0,
                    culturalTip = "Uses the comparative preposition እም- (better than) with the classical stative verb ትኄይስ."
                )
            )
        )
    )

    private fun getExtensiveOromifaLessons(): List<Lesson> = listOf(
        Lesson(
            id = "oro_adv_01",
            languageId = "oromifa",
            levelNumber = 9,
            categoryName = "Gadaa Philosophy",
            title = "9. Democratic Governance in the Gadaa System",
            description = "Learn political and social terms of the UNESCO-registered indigenous democratic institution.",
            iconName = "account_balance",
            xpReward = 45,
            gemReward = 12,
            tier = ProficiencyTier.ADVANCED,
            unitId = "oro_unit_4",
            grammarFocus = "Abstract nominalizations (-ummaa), Philosophical discourse",
            questions = listOf(
                Question(
                    id = "oro_q_adv_1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    prompt = "What is the primary role of the 'Abbaa Gadaa' in Oromo society?",
                    options = listOf(
                        "Elected leader and custodian of the Gadaa council",
                        "Hereditary autocratic monarch",
                        "Chief merchant of cattle",
                        "Military commander only"
                    ),
                    correctAnswerIndex = 0,
                    culturalTip = "The Abbaa Gadaa is an elected leader serving an 8-year term under the rule of law (Seera)."
                )
            )
        )
    )

    private fun getExtensiveTigrinyaLessons(): List<Lesson> = listOf(
        Lesson(
            id = "tir_adv_01",
            languageId = "tigrinya",
            levelNumber = 9,
            categoryName = "Ancestral Proverbs",
            title = "9. Tigrinya Ancient Maxims (ምስላታት)",
            description = "Master philosophical proverbs celebrating community, patience, and resilience.",
            iconName = "psychology",
            xpReward = 45,
            gemReward = 12,
            tier = ProficiencyTier.ADVANCED,
            unitId = "tir_unit_4",
            grammarFocus = "Elliptical poetic syntax, Archaic vocabulary",
            questions = listOf(
                Question(
                    id = "tir_q_adv_1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    prompt = "Complete the Tigrinya proverb: 'ሓድነት ... እዩ' (Unity is ...)",
                    options = listOf(
                        "ሓይሊ (Strength)",
                        "ወርቂ (Gold)",
                        "ማይ (Water)",
                        "መንገዲ (Path)"
                    ),
                    correctAnswerIndex = 0,
                    culturalTip = "ሓድነት ሓይሊ እዩ (Unity is strength) is a cornerstone of Eritrean and Tigray social solidarity."
                )
            )
        )
    )

    private fun getExtensiveSomaliLessons(): List<Lesson> = listOf(
        Lesson(
            id = "som_adv_01",
            languageId = "somali",
            levelNumber = 7,
            categoryName = "Gabay Poetry",
            title = "7. Classical Alliterative Gabay Poetry",
            description = "Explore the strict metric and alliterative principles of classical Somali poetry.",
            iconName = "format_quote",
            xpReward = 45,
            gemReward = 12,
            tier = ProficiencyTier.ADVANCED,
            unitId = "som_unit_4",
            grammarFocus = "Alliterative meter (Qaafiyad), Poetic syntax",
            questions = listOf(
                Question(
                    id = "som_q_adv_1",
                    type = QuestionType.MULTIPLE_CHOICE,
                    prompt = "What rule governs classical Somali 'Gabay' poetry?",
                    options = listOf(
                        "Every line must contain words starting with the same alliterative sound",
                        "It must rhyme only at the end of every stanza",
                        "It can only be sung in silence",
                        "It has no rhythmic structure"
                    ),
                    correctAnswerIndex = 0,
                    culturalTip = "Alliteration (xarafraac) runs through the whole poem: each half-line of a gabay has a word starting with the chosen sound. All vowels count as the same sound."
                )
            )
        )
    )

    private fun getEnglishUnits(allLessons: List<Lesson>): List<CurriculumUnit> {
        val englishLessons = allLessons.filter { it.languageId == "english" }
        return listOf(
            CurriculumUnit(
                id = "en_unit_1",
                unitNumber = 1,
                title = "Unit 1: English Foundations & Horn Translations",
                amharicTitle = "ክፍል ፩፡ የእንግሊዝኛ መሠረታዊ ቃላትና ሰላምታ",
                description = "Master international greetings, essential dialogue, and comparative vocabulary with Horn language translations.",
                tier = ProficiencyTier.BEGINNER,
                iconEmoji = "🌐",
                lessons = englishLessons
            )
        )
    }
}
