package com.example.data.repository

import com.example.data.models.GrammarExample
import com.example.data.models.LinguisticBranch
import com.example.data.models.LinguisticDeepDive

/**
 * Repository providing systematic linguistic deep-dives across the 6 core pillars:
 * 1. Auditory & Phonetics (Pronunciation, acoustics, ejectives, gemination)
 * 2. Morphology (Triliteral roots, word formation, non-concatenative templates)
 * 3. Syntax (Sentence architecture, SOV word order, construct states, clauses)
 * 4. Semantics (Meaning, semantic drift from Ge'ez to modern tongues, lexical relations)
 * 5. Pragmatics (Contextual interpretation, honorific registers, indirect speech acts)
 * 6. Cultural Context (Social & historical background, Wax & Gold, coffee ceremony etiquette)
 */
class LinguisticDimensionsRepository {

    fun getLinguisticDimensionsForLanguage(languageId: String): List<LinguisticDeepDive> {
        return when (languageId) {
            "geez" -> getGeezLinguisticDimensions()
            "amharic" -> getAmharicLinguisticDimensions()
            "oromifa" -> getOromoLinguisticDimensions()
            "tigrinya" -> getTigrinyaLinguisticDimensions()
            "somali" -> getSomaliLinguisticDimensions()
            else -> getAmharicLinguisticDimensions()
        }
    }

    // =========================================================================
    // 1. AMHARIC (አማርኛ) — 6 LINGUISTIC DIMENSIONS
    // =========================================================================

    private fun getAmharicLinguisticDimensions(): List<LinguisticDeepDive> = listOf(
        // 1. AUDITORY & PHONETICS
        LinguisticDeepDive(
            id = "amh_ling_auditory",
            languageId = "amharic",
            branch = LinguisticBranch.AUDITORY_PHONOLOGY,
            topicTitle = "Ejectives, Gemination & Acoustic Rhythm",
            nativeTitle = "ድምፃዊ ሥርዓትና መጥበቅ (Auditory & Phonetics)",
            coreConcept = "The auditory landscape of Amharic is defined by two signature phonetic phenomena: 1) Ejective consonants (ጠ, ጨ, ጰ, ጸ, ቀ) produced with glottalic egressive airstream, and 2) Consonant gemination (መጥበቅ) which audibly doubles consonant duration and differentiates words.",
            auditoryOrTechnicalNote = "Ejectives (ቆላ ድምፆች) create an acoustic 'pop' by closing the vocal folds (glottis) and raising the larynx prior to oral release. Gemination doubles duration (~150ms vs ~75ms) and carries phonemic weight.",
            practicalApplication = "Listen closely to 'አለ' ('alä - single l: he said) versus 'አለ' ('allä - geminated ll: there is). In speech, a dropped gemination alters the entire statement.",
            examples = listOf(
                GrammarExample(
                    nativeSentence = "አለ ('alä) [He said] vs አለ ('allä) [There is / exists]",
                    englishTranslation = "Single 'l' means 'said'; geminated 'll' means 'there exists'.",
                    phonetic = "‘alä vs ‘allä",
                    breakdown = "Auditory gemination contrasts lexical meaning without any difference in Fidel spelling"
                ),
                GrammarExample(
                    nativeSentence = "ቀይ (Q'äy - Red) | ጠጅ (T'äj - Mead) | ጨው (Ch'äw - Salt)",
                    englishTranslation = "Signature ejective consonants: Q', T', Ch'",
                    phonetic = "q'äy / t'äj / ch'äw",
                    breakdown = "Glottalic air pressure creates the distinct sharp acoustic burst of Highland Semitic"
                )
            ),
            culturalEtiquetteOrHistoricalNote = "Traditional Azmari bards and elders evaluate verbal eloquence by the rhythmic sharpness of ejective pronunciation and proper gemination pauses."
        ),

        // 2. MORPHOLOGY
        LinguisticDeepDive(
            id = "amh_ling_morphology",
            languageId = "amharic",
            branch = LinguisticBranch.MORPHOLOGY,
            topicTitle = "Root & Pattern Templatic Morphology",
            nativeTitle = "ሥርወ ቃልና ቅርጸ ቃላት (Morphology)",
            coreConcept = "Amharic words are not formed by simply gluing words together in a line (concatenation). Instead, a discontinuous 3-consonant root (√C1-C2-C3) is slotted into vocalic templates and prefixed/suffixed with grammatical affixes.",
            auditoryOrTechnicalNote = "Root √ S-B-R (break) -> Säbbärä (past: C1äC2C2äC3ä), Yəsäbral (present: yə-C1äC2C3-al), Säbari (active participle: C1äC2aC3i), Məsbär (infinitive/verbal noun: mə-C1C2äC3).",
            practicalApplication = "Recognizing the triliteral root allows a learner to instantly deduce the meaning of hundreds of derived words from one single foundation.",
            examples = listOf(
                GrammarExample(
                    nativeSentence = "√ ሰ-በ-ረ: ሰበረ (he broke) -> ሰባሪ (breaker) -> ስብርባሪ (fragments)",
                    englishTranslation = "Root √ S-B-R across verbal and nominal derivations.",
                    phonetic = "säbbärä -> säbari -> səbərbari",
                    breakdown = "Root remains constant while internal vowel templates and reduplication express nuance"
                ),
                GrammarExample(
                    nativeSentence = "√ ጻ-ፈ: ጻፈ (he wrote) -> ጸሐፊ (scribe/secretary) -> መጽሐፍ (book)",
                    englishTranslation = "Root √ Ts'-F / Ts'-H-F generates agent, action, and instrument.",
                    phonetic = "ts'afä -> ts'ähafi -> mäts'haf",
                    breakdown = "Prefix mä- produces instrument/place noun; internal a-e vowels produce active agent"
                )
            ),
            culturalEtiquetteOrHistoricalNote = "Monastic scribes and modern lexicographers organize Ethiopian dictionaries by root consonants rather than superficial initial letters."
        ),

        // 3. SYNTAX
        LinguisticDeepDive(
            id = "amh_ling_syntax",
            languageId = "amharic",
            branch = LinguisticBranch.SYNTAX,
            topicTitle = "Strict SOV Architecture & Clause Hierarchy",
            nativeTitle = "የዐረፍተ ነገር አወቃቀር (Syntax & Word Order)",
            coreConcept = "Amharic syntax is strictly head-final (Subject-Object-Verb). All modifiers, adjectives, relative clauses, and possessors precede their head noun; the main finite verb anchors the entire sentence as the final element (ማሰሪያ አንቀጽ).",
            auditoryOrTechnicalNote = "Clause structure: [Subject NP] + [Adverbial Phrases] + [Direct/Indirect Object NP] + [Auxiliary / Finite Verb Predicate]. Subordinate clauses precede main clauses.",
            practicalApplication = "Never construct an Amharic sentence by translating English word-by-word. Always build the subject first, stage the scene with objects/prepositions, and seal the thought with the verb at the very end.",
            examples = listOf(
                GrammarExample(
                    nativeSentence = "አስቴር ትናንት ማታ ትልቁን መጽሐፍ አነበበች።",
                    englishTranslation = "Aster read the big book yesterday evening.",
                    phonetic = "Aster tənant mata təlqun mäts'haf anäbbäbäch.",
                    breakdown = "Aster (S) + tənant mata (Time Adv) + təlqun mäts'haf (O + Def + Acc) + anäbbäbäch (V at end)"
                )
            ),
            culturalEtiquetteOrHistoricalNote = "In formal Ethiopian oratory, great speakers build suspense by delaying the decisive verb until the end of a grand rhythmic cadence."
        ),

        // 4. SEMANTICS
        LinguisticDeepDive(
            id = "amh_ling_semantics",
            languageId = "amharic",
            branch = LinguisticBranch.SEMANTICS,
            topicTitle = "Lexical Meaning & Semantic Drift from Ge'ez",
            nativeTitle = "ትርጓሜ ቃላትና የትርጉም ዝውውር (Semantics)",
            coreConcept = "Semantics examines how words encode conceptual meaning. Amharic features rich semantic layering: classical Ge'ez liturgical roots retain high elevated/sacred connotations, while everyday vernacular words carry warm social intimacy.",
            auditoryOrTechnicalNote = "Semantic drift: Classical Ge'ez 'ብእሲ' (bə'si - man) shifted into Amharic 'ሰው' (säw - human/person); Ge'ez 'ማይ' (may - water) transitioned to Amharic 'ውሃ' (wəha).",
            practicalApplication = "Use classical Ge'ez-derived words in speeches, academic writing, and formal blessings to convey gravitas and solemn dignity.",
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ሰላም (Peace) -> ሰላምታ (Greeting) -> ሰላማዊ (Peaceful) -> አስታራቂ (Peacemaker)",
                    englishTranslation = "Semantic field of harmony and interpersonal goodwill.",
                    phonetic = "sälam -> sälamta -> sälamawi",
                    breakdown = "Lexical expansion radiating from the core Semitic semantic domain of peace"
                )
            ),
            culturalEtiquetteOrHistoricalNote = "Using elevated semantic terms demonstrates education and deep respect for the Ethiopian literary tradition."
        ),

        // 5. PRAGMATICS
        LinguisticDeepDive(
            id = "amh_ling_pragmatics",
            languageId = "amharic",
            branch = LinguisticBranch.PRAGMATICS,
            topicTitle = "Context, Honorifics (እርስዎ) & Social Deference",
            nativeTitle = "ሁኔታዊ አጠቃቀምና የአክብሮት ሥርዓት (Pragmatics)",
            coreConcept = "Pragmatics explores how context shapes meaning. In Ethiopian society, how something is said depends on hierarchy, intimacy, and setting. Flat directness ('አይ' No) is avoided in favor of polite indirectness, honorific plural pronouns (እርስዎ), and deferential silence.",
            auditoryOrTechnicalNote = "Deference morphology: 2nd person singular honorific pronoun 'እርስዎ' (ərswo) triggers 3rd person plural verb morphology ('ይመጣሉ' yəmät'allu = you-polite come).",
            practicalApplication = "When speaking to parents, strangers, elders, or professionals, always employ 'እርስዎ' and indirect phrasing to show good upbringing (ስነ-ምግባር).",
            examples = listOf(
                GrammarExample(
                    nativeSentence = "እርስዎ ቡና ይጠጣሉ? (Polite) vs አንተ ቡና ትጠጣለህ? (Informal)",
                    englishTranslation = "Would you (honored) drink coffee? vs Will you (intimate guy) drink coffee?",
                    phonetic = "Ərswo bunna yət'ät'allu? vs Antä bunna tət'ät'alläh?",
                    breakdown = "Pragmatic distinction between deferential social honorific and informal peer banter"
                )
            ),
            culturalEtiquetteOrHistoricalNote = "Greeting an elder while standing with hands clasped modestly is the quintessential pragmatic physical gesture that accompanies spoken honorifics."
        ),

        // 6. CULTURAL CONTEXT
        LinguisticDeepDive(
            id = "amh_ling_culture",
            languageId = "amharic",
            branch = LinguisticBranch.CULTURAL_CONTEXT,
            topicTitle = "Wax & Gold (ሰምና ወርቅ), Coffee Rituals & Community",
            nativeTitle = "ባህላዊ መሠረትና ሰምና ወርቅ (Cultural Context)",
            coreConcept = "Language does not exist in a vacuum; Amharic is deeply sculpted by millennia of communal solidarity (እድር, እቁብ), the 3-round Ethiopian Coffee Ceremony (Abol, Tona, Bereka), and the celebrated 'Wax and Gold' (ሰምና ወርቅ) tradition of double-entendre poetry.",
            auditoryOrTechnicalNote = "Wax and Gold relies on phonological puns, lexical homonyms, and cultural allusions to deliver dual meanings: a surface message (ሰም - Wax) that conceals an esoteric truth (ወርቅ - Gold).",
            practicalApplication = "Learn the ritual vocabulary of hospitality: offering 'ቡና አፍሉልን' (brew coffee for us) is not merely a beverage request, but an invitation into holy friendship.",
            examples = listOf(
                GrammarExample(
                    nativeSentence = "አቦል (Abol - 1st round) -> ቶና (Tona - 2nd round) -> በረካ (Bereka - 3rd Blessing round)",
                    englishTranslation = "The three sacred stages of the Ethiopian coffee ritual.",
                    phonetic = "Abol -> Tona -> Bereka",
                    breakdown = "Cultural linguistic terms derived from centuries of communal peacemaking around frankincense"
                )
            ),
            culturalEtiquetteOrHistoricalNote = "Never leave after only the first cup of coffee; completing all three rounds bestows the elders' blessing (በረከት) upon the household."
        )
    )

    // =========================================================================
    // 2. CLASSICAL GE'EZ (ግዕዝ) — 6 LINGUISTIC DIMENSIONS
    // =========================================================================

    private fun getGeezLinguisticDimensions(): List<LinguisticDeepDive> = listOf(
        // 1. AUDITORY & PHONETICS
        LinguisticDeepDive(
            id = "gez_ling_auditory",
            languageId = "geez",
            branch = LinguisticBranch.AUDITORY_PHONOLOGY,
            topicTitle = "7 Vowel Orders, Pharyngeals & Liturgical Chant",
            nativeTitle = "ድምፃዊ ሥርዓት ወዜማ ቅዱስ (Auditory & Chant)",
            coreConcept = "Ge'ez phonology preserves the pristine Semitic consonant inventory, featuring distinct pharyngeals (ዐ 'ayn, ሐ hawt), velar fricatives (ኀ harm), glottal stops (አ 'alf), and ejectives (ጸ, ጰ, ጠ, ቀ). Its auditory delivery is immortalized in St. Yared's 3 sacred liturgical musical modes (ግዕዝ Ge'ez, ዕዝል 'Izl, አራራይ Araray).",
            auditoryOrTechnicalNote = "The 7 Fidel vowel orders (ግዕዝ ä, ካዕብ u, ሣልስ i, ራብዕ a, ኃምስ e, ሳድስ ə, ሳብዕ o) are pronounced with absolute acoustic purity without reduction. Pharyngeals require active vocal tract constriction.",
            practicalApplication = "Practice distinguishing ዐ (voiced pharyngeal) from አ (glottal stop): 'ዓለም' ('Aläm - world) vs 'አምላክ' ('Amlak - God).",
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ግዕዝ (Dignified/Plain) | ዕዝል (Slow/Melancholy) | አራራይ (Tender/Tearful)",
                    englishTranslation = "The three classical auditory chant modes of St. Yared (6th Century).",
                    phonetic = "Gə'əz, 'Əzl, 'Araray",
                    breakdown = "Acoustic musical systems governing how Ge'ez poetry is chanted in manuscripts"
                )
            ),
            culturalEtiquetteOrHistoricalNote = "St. Yared's chant system was composed without modern staff notation using Ethiopic musical neumes (ስርዓተ ምልክት) over 1,500 years ago."
        ),

        // 2. MORPHOLOGY
        LinguisticDeepDive(
            id = "gez_ling_morphology",
            languageId = "geez",
            branch = LinguisticBranch.MORPHOLOGY,
            topicTitle = "Classical Triliteral Stems & Internal Vowel Shifts",
            nativeTitle = "አዕማደ ግሥ ወሥርወ ቃላት (Morphology & Verb Stems)",
            coreConcept = "Ge'ez represents the classical archetypal Semitic morphological model. Roots form four distinct functional stems (Base, Passive-Reflexive ተ-, Causative አ-, Causative-Reflexive አስ-) paired with internal ablaut vowel mutations.",
            auditoryOrTechnicalNote = "Verb Type A (ቀተለ Qätälä: yəqättəl / yəqtəl) vs Type B (ፈጸመ Fäts'ämä: yəfetts'əm / yəfätts'əm) vs Type C (ባረከ Baräkä: yəbarək).",
            practicalApplication = "Look at the prefix and vowel pattern to deduce tense and voice instantly in ecclesiastical manuscripts.",
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ቀተለ (He killed) -> ተቀትለ (He was killed) -> አቅተለ (He caused to kill)",
                    englishTranslation = "Stems I, II, and III of the classical root √ Q-T-L.",
                    phonetic = "qätälä -> täqätlä -> 'aqtälä",
                    breakdown = "Classical derivational morphology in purest Semitic form"
                )
            ),
            culturalEtiquetteOrHistoricalNote = "Scholars at Qəne monastic universities spend decades mastering these morphological permutations to compose extemporaneous poetry."
        ),

        // 3. SYNTAX
        LinguisticDeepDive(
            id = "gez_ling_syntax",
            languageId = "geez",
            branch = LinguisticBranch.SYNTAX,
            topicTitle = "Construct State (ስሙር ቃል) & The Accusative -ä",
            nativeTitle = "ሁኔታ ቅጽል ወተሳቢ (Syntax & Construct State)",
            coreConcept = "Unlike modern Amharic which is strictly SOV, classical Ge'ez possesses versatile syntactic word order (frequently VSO or SVO). Possession is expressed via the Construct State (adding -ä to the first noun), and direct objects are marked by the accusative -ä suffix.",
            auditoryOrTechnicalNote = "Construct syntax: Noun1-ä + Noun2 (ቤተ ክርስቲያን Bet-ä Krəstiyan = House of Christ). Direct object: Verb + Noun-ä (ርእየ ብእሴ Rə'əyä bə'si-yä = He saw a man).",
            practicalApplication = "Never write *ቤት ክርስቲያን without the connecting -ä vocalic ligature; in classical Ge'ez, construct case endings are syntactically obligatory.",
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ንጉሠ ሰላም መጽአ ውስተ ዓለም።",
                    englishTranslation = "The King of Peace came into the world.",
                    phonetic = "Nəguś-ä sälam mäts'a wəstä 'aläm.",
                    breakdown = "Nəguś-ä (Construct state King of) + sälam (Peace) + mäts'a (Verb came) + wəstä 'aläm (into world)"
                )
            ),
            culturalEtiquetteOrHistoricalNote = "The construct state remains the living basis of thousands of Ethiopian personal names: ገብረ ማርያም (Gäbr-ä Maryam = Servant of Mary), ወልደ ጻድቅ (Wäld-ä Ts'adəq = Son of the Righteous)."
        ),

        // 4. SEMANTICS
        LinguisticDeepDive(
            id = "gez_ling_semantics",
            languageId = "geez",
            branch = LinguisticBranch.SEMANTICS,
            topicTitle = "Sacred Semantics, Cosmic Lexicon & Semitic Cognates",
            nativeTitle = "ትርጓሜ መንፈሳዊ ወሥነ ቃል (Sacred Semantics)",
            coreConcept = "Ge'ez semantics is rich with metaphysical, cosmic, and judicial vocabulary. Words carry profound polysemous depth, connecting directly to ancient Semitic sister languages (Aramaic, Classical Hebrew, Syriac, and Arabic).",
            auditoryOrTechnicalNote = "Cognate mapping: Ge'ez 'ማይ' (may) = Hebrew 'mayim' = Arabic 'mā''; Ge'ez 'ሰላም' (sälam) = Hebrew 'shalom' = Arabic 'salām'; Ge'ez 'ቤት' (bet) = Hebrew 'bayit' = Arabic 'bayt'.",
            practicalApplication = "Studying Ge'ez vocabulary unlocks the comparative linguistic key to the entire Semitic family.",
            examples = listOf(
                GrammarExample(
                    nativeSentence = "እግዚአብሔር (‘Əgzi’abḥēr) = እግዚእ (Lord) + ብሔር (Land/Nation/Universe)",
                    englishTranslation = "The supreme Ethiopic term for God: Lord of the Universe.",
                    phonetic = "‘Əgzi’ + bəḥēr",
                    breakdown = "Compound semantic synthesis preserving ancient pre-Christian conceptual majesty"
                )
            ),
            culturalEtiquetteOrHistoricalNote = "Wolf Leslau's Comparative Dictionary of Ge'ez documents over 10,000 cognate cross-references across Semitic philology."
        ),

        // 5. PRAGMATICS
        LinguisticDeepDive(
            id = "gez_ling_pragmatics",
            languageId = "geez",
            branch = LinguisticBranch.PRAGMATICS,
            topicTitle = "Imperial Chronicles, Ecclesiastical Deference & Invocations",
            nativeTitle = "ሥርዓተ ዜና ወአክብሮት (Pragmatics of Chronicles)",
            coreConcept = "Ge'ez pragmatics reflects the solemn registers of royal imperial courts (ቤተ መንግሥት) and ecclesiastical hierarchy (ቤተ ክህነት). Documents unfailingly open with sacred trinitarian invocations ('በስመ አብ ወወልድ ወመንፈስ ቅዱስ') and address rulers with ritual deference titles.",
            auditoryOrTechnicalNote = "Epistolary pragmatics: Opening blessing -> Identification of sender with humility titles ('ኃጥእ' sinner / 'ገብር' servant) -> Petition -> Doxological sealing.",
            practicalApplication = "When writing classical Ge'ez dedications, always observe proper formal salutations like 'ሰላም ለከ' (Peace be unto you) and humble self-deprecation.",
            examples = listOf(
                GrammarExample(
                    nativeSentence = "በስመ አብ ወወልድ ወመንፈስ ቅዱስ አሐዱ አምላክ አሜን።",
                    englishTranslation = "In the name of the Father, and of the Son, and of the Holy Spirit, One God, Amen.",
                    phonetic = "Bä-səmä 'Ab wä-Wäld wä-Mänfäs Qəddus 'Ahadu 'Amlak, 'Amen.",
                    breakdown = "Pragmatic mandatory opening formula preceding all Ge'ez literary manuscripts"
                )
            ),
            culturalEtiquetteOrHistoricalNote = "Royal scribes who failed to use appropriate honorary formulas in imperial chronicles risked immediate banishment."
        ),

        // 6. CULTURAL CONTEXT
        LinguisticDeepDive(
            id = "gez_ling_culture",
            languageId = "geez",
            branch = LinguisticBranch.CULTURAL_CONTEXT,
            topicTitle = "Qəne Monastic Academies & Manuscript Culture",
            nativeTitle = "ትምህርተ ቅኔ ወብራና (Cultural Heritage & Scriptoriums)",
            coreConcept = "Ge'ez is the liturgical soul and classical literary vehicle of Ethiopia and Eritrea. Preserved on goat-skin parchment (ብራና) using natural inks, its highest cultural peak is Qəne (ቅኔ)—spontaneous poetic composition composed at twilight in monastic courtyards.",
            auditoryOrTechnicalNote = "The Qəne tradition requires mastery of classical meters: ጉባኤ ቃና (Guba'e Qana - 2 lines), ዘአምላኪየ (Zä'amlakiye - 5 lines), ሚበዝሑ (Mibäzhu - 3 lines), ዋዜማ (Wazema - 5 lines), and ሥላሴ (Śəllase - 6 lines).",
            practicalApplication = "Appreciate that Ge'ez is not merely a 'dead' classical tongue, but an active oral poetry and liturgical practice chanted daily across millions of people.",
            examples = listOf(
                GrammarExample(
                    nativeSentence = "መጽሐፈ ብራና (Mäts'hafä Bəranna - Parchment Manuscript) & ቀለም (Qäläm - Ink)",
                    englishTranslation = "Vellum manuscript production using reed pens.",
                    phonetic = "Bəranna & Qäläm",
                    breakdown = "Material culture sustaining the physical preservation of Ethiopic literature for 2,000 years"
                )
            ),
            culturalEtiquetteOrHistoricalNote = "Traditional Qolo Temari students live in austere simplicity for 10 to 15 years to attain the prestigious title of 'Meri-Geta' or 'Liq' (Master Scholar)."
        )
    )

    // =========================================================================
    // 3. AFAAN OROMOO, TIGRINYA & SOMALI (Supporting Dimensions)
    // =========================================================================

    private fun getOromoLinguisticDimensions(): List<LinguisticDeepDive> = listOf(
        LinguisticDeepDive(
            id = "oro_ling_all",
            languageId = "oromifa",
            branch = LinguisticBranch.CULTURAL_CONTEXT,
            topicTitle = "Gadaa Assemblies & Mammaaksa Oral Tradition",
            nativeTitle = "Aadaa Gadaa fi Mammaaksa",
            coreConcept = "Afaan Oromoo language culture is structured by the Gadaa democratic social system, characterized by rich oral jurisprudence and Mammaaksa (proverbial maxims).",
            auditoryOrTechnicalNote = "Phonetics feature retroflex and implosive 'dh' ([ɗ]), ejective 'c' ([tʃʼ]), 'q' ([kʼ]), and vowel length distinction.",
            practicalApplication = "Oral fluency relies on respectful greeting sequences ('Akkam jirtu') and quoting appropriate Mammaaksa during elder councils.",
            examples = emptyList()
        )
    )

    private fun getTigrinyaLinguisticDimensions(): List<LinguisticDeepDive> = listOf(
        LinguisticDeepDive(
            id = "tig_ling_all",
            languageId = "tigrinya",
            branch = LinguisticBranch.AUDITORY_PHONOLOGY,
            topicTitle = "Pharyngeal Consonants & Spirantization",
            nativeTitle = "ድምፃዊ ስርዓት ትግርኛ",
            coreConcept = "Tigrinya retains the classical Ge'ez pharyngeals (ዐ, ሐ) and features spirantization of k and q into fricatives (x and x') in post-vocalic positions.",
            auditoryOrTechnicalNote = "Auditory pharyngeal friction creates the crisp, ancient soundscape of northern Ethio-Semitic.",
            practicalApplication = "Listen for the sound difference between Amharic 'ወንድም' and Tigrinya 'ሓው' (haw - brother).",
            examples = emptyList()
        )
    )

    private fun getSomaliLinguisticDimensions(): List<LinguisticDeepDive> = listOf(
        LinguisticDeepDive(
            id = "som_ling_all",
            languageId = "somali",
            branch = LinguisticBranch.SYNTAX,
            topicTitle = "Focus Markers (Baa, Ayaa) & Poetic Meter",
            nativeTitle = "Qurubyada Xoojinta & Gabay",
            coreConcept = "Somali syntax organizes sentences strictly around information focus using particles (baa, ayaa, waxaa). Its cultural heritage is world-renowned for epic Gabay poetry.",
            auditoryOrTechnicalNote = "Phonetics features pharyngeal 'c' (/ʕ/) and 'x' (/ħ/), and grammatical pitch accent.",
            practicalApplication = "Every main declarative sentence requires identification of the focused constituent.",
            examples = emptyList()
        )
    )
}
