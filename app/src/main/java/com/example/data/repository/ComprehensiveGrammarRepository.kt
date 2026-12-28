package com.example.data.repository

import com.example.data.models.GrammarExample
import com.example.data.models.GrammarTopic

/**
 * Exhaustive Linguistic Grammar Repository for Ge'ez (ግዕዝ) and Amharic (አማርኛ),
 * as well as Afaan Oromoo, Tigrinya, and Somali.
 *
 * Implements rigorous Semitic & Cushitic morphological and syntactic rules
 * based on Dillmann, Leslau, Lambdin, and Ethiopian scholarly tradition.
 */
class ComprehensiveGrammarRepository {

    fun getGrammarTopicsForLanguage(languageId: String): List<GrammarTopic> {
        return when (languageId) {
            "geez" -> getGeezGrammarTopics()
            "amharic" -> getAmharicGrammarTopics()
            "oromifa" -> getOromoGrammarTopics()
            "tigrinya" -> getTigrinyaGrammarTopics()
            "somali" -> getSomaliGrammarTopics()
            else -> getAmharicGrammarTopics()
        }
    }

    // =========================================================================
    // 1. CLASSICAL GE'EZ (ግዕዝ) — Comprehensive Semitic Grammar
    // =========================================================================

    private fun getGeezGrammarTopics(): List<GrammarTopic> = listOf(
        GrammarTopic(
            id = "gez_g1",
            languageId = "geez",
            title = "1. Triliteral Roots & Morphological Patterns",
            titleNative = "ሥርወ ቃላት ወአንቀጸ ቃላት (Triliteral Roots)",
            cefrLevel = "A1-A2",
            coreRuleSummary = "Nearly all Ge'ez vocabulary derives from a 3-consonant Semitic root (Radicals C1-C2-C3). Vowel patterns and prefixes generate verbs, verbal nouns, adjectives, and instruments.",
            formulas = listOf(
                "Root √ Q-T-L: ቀተለ (Qätälä - He killed) [Base Verb]",
                "Prefix mä- + Root: መቅተል (Mäqtäl - Slaughter / Killing Place) [Instrument / Noun of Place]",
                "Pattern qätil: ቀቲል (Qätil - Killing / To Kill) [Infinitive / Verbal Noun]",
                "Pattern qətul: ቅቱል (Qətul - Killed) [Passive Participle]"
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ነገሠ (Nägäśä) -> ንጉሥ (Nəguś) -> መንግሥት (Mängəśt)",
                    englishTranslation = "He reigned -> King -> Kingdom / Reign",
                    phonetic = "Nägäśä -> Nəguś -> Mängəśt",
                    breakdown = "Root √ N-G-Ś: Perfect 3ms -> Noun -> Abstract/Collective Noun with prefix män- and suffix -t"
                ),
                GrammarExample(
                    nativeSentence = "ጸሐፈ (Ts'ähäfä) -> ጸሐፊ (Ts'ähafi) -> መጽሐፍ (Mäts'haf)",
                    englishTranslation = "He wrote -> Scribe / Writer -> Book / Scripture",
                    phonetic = "Ts'ähäfä -> Ts'ähafi -> Mäts'haf",
                    breakdown = "Root √ Ts'-H-F: Perfect 3ms -> Active Participle -> Instrument Noun with prefix mä-"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Do not confuse the root consonants with inflectional prefixes (such as yə- for 3ms imperfect or tä- for passive).",
                "Weak roots containing gutturals (ሀ, ሐ, ኀ, ዐ, አ) or semi-vowels (ወ, የ) cause vowel contractions; always identify the underlying 3-letter radical."
            )
        ),
        GrammarTopic(
            id = "gez_g2",
            languageId = "geez",
            title = "2. The Three Basic Verb Types (A, B, C)",
            titleNative = "ሠለስቱ ጾታ ግሦች (Types A, B, and C)",
            cefrLevel = "A2",
            coreRuleSummary = "Ge'ez triliteral verbs belong to three distinct structural types characterized by vowel patterns and consonant gemination in the imperfect and jussive.",
            formulas = listOf(
                "Type A (ቀተለ Qätälä): Simple non-geminated stem (ይቀትል / ይቅትል). The most frequent category.",
                "Type B (ፈጸመ Fäts'ämä): Characteristic e-vowel or geminated 2nd radical (ይፌጽም / ይፈጽም). Intensified or causative meaning.",
                "Type C (ባረከ Baräkä): Contains long ā-vowel after 1st radical (ይባርክ / ይባርክ). Often reciprocal or iterative."
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ቀተለ (Type A): ይቀትል (yəqättəl) / ይቅትል (yəqtəl)",
                    englishTranslation = "He killed: He kills / Let him kill",
                    phonetic = "Qätälä: yəqättəl / yəqtəl",
                    breakdown = "Type A regular triliteral: imperfect geminated with ä-vowel; jussive ungeminated with ə-vowel"
                ),
                GrammarExample(
                    nativeSentence = "ፈጸመ (Type B): ይፌጽም (yəfetts'əm) / ይፈጽም (yəfätts'əm)",
                    englishTranslation = "He accomplished: He accomplishes / Let him accomplish",
                    phonetic = "Fäts'ämä: yəfetts'əm / yəfätts'əm",
                    breakdown = "Type B verb: 1st vowel e in imperfect (yəfetts'əm); 2nd radical remains geminated in jussive"
                ),
                GrammarExample(
                    nativeSentence = "ባረከ (Type C): ይባርክ (yəbarək) / ይባርክ (yəbarək)",
                    englishTranslation = "He blessed: He blesses / May he bless",
                    phonetic = "Baräkä: yəbarək / yəbarək",
                    breakdown = "Type C verb: Maintains long ā throughout (yəbarək) in both aspects"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Do not assume every verb conjugates like ቀተለ; check whether the dictionary marks the verb as Type A, B, or C.",
                "Notice that Type B verbs in Ge'ez evolved into Amharic Type B verbs (like ፈለገ fällägä)."
            )
        ),
        GrammarTopic(
            id = "gez_g3",
            languageId = "geez",
            title = "3. Derived Verb Stems (Stems I, II, III, IV)",
            titleNative = "አዕማደ ግሥ (Derived Stems: Basic, Passive, Causative)",
            cefrLevel = "B1",
            coreRuleSummary = "Ge'ez derives families of verbs from each root by adding prefixes: Stem I (Basic), Stem II (tä- Passive/Reflexive), Stem III ('a- Causative), and Stem IV ('as- Causative of Passive).",
            formulas = listOf(
                "Stem I (መሠረታዊ): ቀተለ (qätälä - he killed)",
                "Stem II (ተ- Passive): ተቀትለ (täqätlä - he was killed / committed suicide)",
                "Stem III (አ- Causative): አቅተለ ('aqtälä - he caused to kill)",
                "Stem IV (አስ- Causative): አስቀትለ ('asqätlä - he had someone killed / caused slaughter)"
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ነገሠ (Reigned) -> ተነግሠ (Was proclaimed king) -> አነግሠ (Crowned as king)",
                    englishTranslation = "Reigned -> Was made king -> Made king / Crowned",
                    phonetic = "Nägäśä -> Tänägśä -> 'Anägśä",
                    breakdown = "Root √ N-G-Ś across Stems I, II, and III"
                ),
                GrammarExample(
                    nativeSentence = "አእመረ (Stem III 'A- Causative): He knew / understood",
                    englishTranslation = "He knew / understood",
                    phonetic = "'A'märä",
                    breakdown = "Root √ 'A-M-R: Prefix 'a- forms the standard Ge'ez verb for knowing and recognizing"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Prefix tä- (ተ-) always creates a passive or reflexive meaning; never use it for direct active transitive actions.",
                "In Stem III ('a-), the vowel following the first radical is reduced or zero (e.g., 'aqtälä, not *'aqätälä)."
            )
        ),
        GrammarTopic(
            id = "gez_g4",
            languageId = "geez",
            title = "4. Tenses & Aspects: Perfect, Imperfect, Jussive, Imperative",
            titleNative = "ዘመናት ወአንቀጻት (Tenses & Moods)",
            cefrLevel = "B1",
            coreRuleSummary = "Ge'ez has four core finite verb moods: 1) Perfect (ኀለፈ - completed past), 2) Imperfect (ትንቢት - continuous/future), 3) Jussive (ዕዝዝ - wishes, let him...), and 4) Imperative (ቅትል - direct commands to 2nd person).",
            formulas = listOf(
                "Perfect (Past): ቀተልኩ (I killed), ቀተልከ (you-m killed), ቀተለ (he killed), ቀተለት (she killed)",
                "Imperfect (Present/Future): እቀትል (I kill), ትቀትል (you kill), ይቀትል (he kills), ንቀትል (we kill)",
                "Jussive (Third/First person command): ይቅትል (Let him kill!), ንቅትል (Let us kill!)",
                "Imperative (Second person command): ቅትል (Kill!-m), ቅትሊ (Kill!-f), ቅትሉ (Kill!-pl)"
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ሶበ ነገሠ ሰሎሞን ሐነጸ ቤተ መቅደስ።",
                    englishTranslation = "When Solomon reigned, he built the sanctuary.",
                    phonetic = "Sobä nägäśä Sälomon hänäts'ä betä mäqdäs.",
                    breakdown = "Sobä (when) + nägäśä (reigned - 3ms perfect) + hänäts'ä (built - 3ms perfect)"
                ),
                GrammarExample(
                    nativeSentence = "ይባርክ እግዚአብሔር ሕዝቦ በሰላም።",
                    englishTranslation = "May the Lord bless His people in peace.",
                    phonetic = "Yəbarək 'Əgzi'abəher həzbo bä-sälam.",
                    breakdown = "Jussive 3ms ይባርክ (yəbarək) expressing a prayerful blessing"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Never use the Imperative with negative commands! For 'Do not kill!', use the negative particle ኢ- with the Jussive: 'ኢትቅትል' ('i-təqtəl), not *ኢቅትል.",
                "Distinguish between Imperfect (ይቀትል yəqättəl) and Jussive (ይቅትል yəqtəl) by the gemination and vowel of the second radical."
            )
        ),
        GrammarTopic(
            id = "gez_g5",
            languageId = "geez",
            title = "5. The Gerundive / Converb (ንዑስ አንቀጽ - ቀቲሎ)",
            titleNative = "ንዑስ አንቀጽ (The Gerundive / Converb)",
            cefrLevel = "B2",
            coreRuleSummary = "The Ge'ez Gerundive (ቀቲሎ qätilo) expresses an action completed prior to or simultaneously with the main verb ('Having killed / After killing'). It takes personal pronominal suffixes for all subjects.",
            formulas = listOf(
                "Base Pattern: C1-ä-C2-i-C3- + Pronominal Suffix",
                "1s: ቀቲልየ (qätilyä - having killed)",
                "2ms: ቀቲለከ (qätilkä), 2fs: ቀቲለኪ (qätilki)",
                "3ms: ቀቲሎ (qätilo - he having killed), 3fs: ቀቲላ (qätila)",
                "1p: ቀቲለነ (qätilnä), 3mp: ቀቲሎሙ (qätilomu)"
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ወጺኦ እምቤቱ ሖረ ውስተ ሀገር።",
                    englishTranslation = "Having gone out from his house, he went into the city.",
                    phonetic = "Wäts'i'o 'əm-betu horä wəstä hagär.",
                    breakdown = "ወጺኦ (wäts'i'o - 3ms gerundive of ወጽአ) + ሖረ (horä - 3ms main perfect verb)"
                ),
                GrammarExample(
                    nativeSentence = "ሰሚዖሙ ነገሮ ተፈሥሑ ዓቢየ ፍሥሓ።",
                    englishTranslation = "Having heard his word, they rejoiced with great joy.",
                    phonetic = "Sämi'omu nägäro täfäśśəhu 'abiyä fəśśəha.",
                    breakdown = "ሰሚዖሙ (sämi'omu - 3mp gerundive of ሰምዐ) + ተፈሥሑ (täfäśśəhu - 3mp perfect main verb)"
                )
            ),
            commonMistakesToAvoid = listOf(
                "The gerundive cannot stand alone as the final predicate in a main sentence; it must always be chained to a following finite verb.",
                "This Ge'ez gerundive is the direct historical ancestor of the Amharic conjunctive gerund (ሰብሮ säbro)."
            )
        ),
        GrammarTopic(
            id = "gez_g6",
            languageId = "geez",
            title = "6. Construct State & The Accusative Case -ä",
            titleNative = "ሁኔታ ቅጽል ወተሳቢ (Construct State & Accusative Case)",
            cefrLevel = "A2-B1",
            coreRuleSummary = "In classical Ge'ez, nouns express possession and object case via the vocalic ending -ä (vowel of the 1st order): 1) Construct State: Noun-ä + Possessor (ንጉሠ ሰላም = King of peace); 2) Direct Object Accusative: Verb + Noun-ä (ርእየ ብእሴ = He saw a man).",
            formulas = listOf(
                "Construct State: [Head Noun + -ä] + [Dependent Noun] (e.g. ቤተ ክርስቲያን Bet-ä Krəstiyan = House of Christ / Church)",
                "Direct Object: [Subject] + [Verb] + [Object + -ä] (e.g. ጸሐፈ መጽሐፈ Ts'ähäfä mäts'haf-ä = He wrote a book)",
                "Adjective Agreement: Adjectives qualifying accusative nouns also take -ä (መጽሐፈ ቅዱሰ Mäts'haf-ä qəddus-ä = Holy book)"
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "አእመረ ሕገ እግዚአብሔር።",
                    englishTranslation = "He knew the law of God.",
                    phonetic = "'A'märä həgg-ä 'Əgzi'abəher.",
                    breakdown = "ሕግ (law) takes -ä as both direct object of አእመረ and construct state preceding እግዚአብሔር"
                ),
                GrammarExample(
                    nativeSentence = "ርእዩ ብርሃነ ዓቢየ።",
                    englishTranslation = "They saw a great light.",
                    phonetic = "Rə'əyu bərhan-ä 'abiy-ä.",
                    breakdown = "ብርሃን (light) and adjective ዓቢይ (great) both take accusative suffix -ä"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Never omit the -ä ending on the first noun in a construct relationship; saying *ቤት ክርስቲያን is incorrect classical Ge'ez grammar (it must be ቤተ ክርስቲያን).",
                "Proper names and nouns already ending in long vowels (-i, -u) do not add -ä."
            )
        ),
        GrammarTopic(
            id = "gez_g7",
            languageId = "geez",
            title = "7. Pronominal Suffixes on Nouns & Verbs",
            titleNative = "ተውላጠ ስም ቅጥያዎች (Pronominal Suffixes)",
            cefrLevel = "B1",
            coreRuleSummary = "Pronouns attach directly as suffixes to nouns (possessive: 'my, your, his') and to verbs (direct object: 'me, you, him').",
            formulas = listOf(
                "Possessive on Nouns: ቤት (House) -> ቤቴ / ቤትየ (my house), ቤትከ (your-m house), ቤትኪ (your-f house), ቤቱ (his house), ቤታ (her house), ቤትነ (our house), ቤትክሙ (your-pl house), ቤቶሙ (their house)",
                "Direct Object on Verbs: ቀተለ (He killed) -> ቀተለኒ (He killed me), ቀተለከ (He killed you-m), ቀተለኪ (He killed you-f), ቀተሎ (He killed him), ቀተላ (He killed her), ቀተለነ (He killed us), ቀተሎሙ (He killed them)"
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "እግዚአብሔር ይባርክ ቤተከ ወሕይወትከ።",
                    englishTranslation = "May God bless your house and your life.",
                    phonetic = "'Əgzi'abəher yəbarək betä-kä wä-həywätä-kä.",
                    breakdown = "betä-kä: Noun bet + accusative -ä + 2ms possessive suffix -kä"
                ),
                GrammarExample(
                    nativeSentence = "አድኅነኒ እግዚኦ እምእደ ጸላእትየ!",
                    englishTranslation = "Save me, O Lord, from the hand of my enemies!",
                    phonetic = "'Ad-hənä-ni 'Əgzio 'əm-'ədä ts'äla'ət-yä!",
                    breakdown = "አድኅን (Save!) + -ኒ (-ni me) | ጸላእት (enemies) + -የ (-yä my)"
                )
            ),
            commonMistakesToAvoid = listOf(
                "When a noun is in the accusative case, the accusative -ä appears between the noun stem and the possessive suffix: e.g., ቤተከ (bet-ä-kä), not *ቤትከ in accusative contexts.",
                "Object suffixes attach directly to the conjugated verb; do not use independent pronouns for direct objects."
            )
        ),
        GrammarTopic(
            id = "gez_g8",
            languageId = "geez",
            title = "8. Relative Pronouns (ዘ-, እለ, እንተ) & Conjunctions",
            titleNative = "አዛማጅ ተውላጠ ስምና መስተፃምራን (Relatives & Conjunctions)",
            cefrLevel = "B1-B2",
            coreRuleSummary = "Ge'ez forms relative clauses using the prefix particle ዘ- (zä- masculine singular 'who/which'), እንተ ('əntä feminine singular), and እለ ('əllä plural 'who/which'). Conjunctions include ከመ (kämä that/so that), እስመ ('əsmä because), and ሶበ (sobä when).",
            formulas = listOf(
                "ዘ- + Verb: ዘነገሠ (zä-nägäśä = he who reigned)",
                "እንተ + Verb: እንተ ጸሐፈት ('əntä ts'ähäfät = she who wrote)",
                "እለ + Verb: እለ ያአምኑ ('əllä ya'amnənu = those who believe)",
                "ዘ- + Noun: Possessive particle 'of' (መጽሐፍ ዘዳዊት = the book of David)"
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ቡሩክ ውእቱ ዘይመጽእ በስመ እግዚአብሔር።",
                    englishTranslation = "Blessed is he who comes in the name of the Lord.",
                    phonetic = "Buruk wə'ətu zä-yəmäts'ə' bä-səmä 'Əgzi'abəher.",
                    breakdown = "ዘ- (relative prefix) + ይመጽእ (3ms imperfect comes)"
                ),
                GrammarExample(
                    nativeSentence = "ተጋብኡ ከመ ይስምዑ ቃለ እግዚአብሔር።",
                    englishTranslation = "They assembled so that they might hear the word of God.",
                    phonetic = "Tägab'u kämä yəsmə'u qalä 'Əgzi'abəher.",
                    breakdown = "ከመ (kämä - so that / conjunction of purpose) + ይስምዑ (jussive/subjunctive)"
                )
            ),
            commonMistakesToAvoid = listOf(
                "In Amharic, the relative marker became የ- (yä-); in Ge'ez it is strictly ዘ- (zä-) for masculine singular.",
                "Conjunctions of purpose (ከመ kämä) require the verb in the subjunctive/jussive form."
            )
        ),
        GrammarTopic(
            id = "gez_g9",
            languageId = "geez",
            title = "9. Ethiopic Numerals & Numeral Syntax",
            titleNative = "ኈልቈ ፊደላት ወሥርዓተ ኍልቍ (Numerals ፩ to ፼)",
            cefrLevel = "A2-B1",
            coreRuleSummary = "Ge'ez numerals are written using traditional Ethiopic numerical glyphs derived from Greek uncial alphabetic numbers with over- and under-bars. Cardinal numbers 3-10 exhibit Semitic gender polarity.",
            formulas = listOf(
                "Units: ፩ (1), ፪ (2), ፫ (3), ፬ (4), ፭ (5), ፮ (6), ፯ (7), ፰ (8), ፱ (9)",
                "Tens: ፲ (10), ፳ (20), ፴ (30), ፵ (40), ፶ (50), ፷ (60), ፸ (70), ፹ (80), ፺ (90)",
                "Hundreds & Ten-Thousands: ፻ (100), ፼ (10,000)",
                "Compound Numbers: ፲ወ፭ or ፲፭ (15 = 10 + 5), ፪፻፳ (220 = 2 × 100 + 20)"
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "፩ አሐዱ (m) / አሐቲ (f) = One | ፪ ክልኤቱ (m) / ክልኤቲ (f) = Two",
                    englishTranslation = "1 = 'Ahadu / 'Ahati | 2 = Kəl'etu / Kəl'eti",
                    phonetic = "፩ 'Ahadu / ፪ Kəl'etu",
                    breakdown = "Classical Ethiopic cardinal numbers for 1 and 2"
                ),
                GrammarExample(
                    nativeSentence = "፫ ሠለስቱ (for masculine nouns) vs ሠለስ (for feminine nouns)",
                    englishTranslation = "3: Šälästu (with masculine nouns) vs Šäläs (with feminine nouns)",
                    phonetic = "Šälästu (m) vs Šäläs (f)",
                    breakdown = "Classical Semitic gender polarity: masculine nouns take numeral with -tu ending!"
                )
            ),
            commonMistakesToAvoid = listOf(
                "There is no numeral for zero (0) in classical Ethiopic script; zeroes are represented positional-free by combinations of units, tens, and hundreds.",
                "Notice gender polarity for numbers 3-10: an ending that looks feminine (-tu) is actually used with masculine nouns."
            )
        )
    )

    // =========================================================================
    // 2. MODERN AMHARIC (አማርኛ) — Comprehensive Ethio-Semitic Grammar
    // =========================================================================

    private fun getAmharicGrammarTopics(): List<GrammarTopic> = listOf(
        GrammarTopic(
            id = "amh_g1",
            languageId = "amharic",
            title = "1. SOV Clause Architecture & Topicalization",
            titleNative = "የዐረፍተ ነገር አወቃቀርና ማሰሪያ አንቀጽ (SOV Syntax)",
            cefrLevel = "A1",
            coreRuleSummary = "Amharic strictly follows Subject-Object-Verb (SOV) typology. The finite verb (ማሰሪያ አንቀጽ) MUST appear at the absolute end of the sentence. Adjectives and modifiers precede nouns.",
            formulas = listOf(
                "Basic Clause: [Subject] + [Indirect Object] + [Direct Object] + [Adverbs] + [Main Verb]",
                "Noun Phrase: [Demonstrative] + [Numeral] + [Adjective] + [Noun] (e.g. እነዚህ ሁለት ትልልቅ ቤቶች)",
                "Topicalization: A topicalized noun takes front position followed by resumptive pronoun suffixes"
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ዮናስ ትኩስ ቡና በጠዋት ይጠጣል።",
                    englishTranslation = "Yonas drinks hot coffee in the morning.",
                    phonetic = "Yonas təkuss bunna bät'äwat yət'ät'al.",
                    breakdown = "Yonas (Subject) + təkuss bunna (Object NP) + bät'äwat (Adverbial) + yət'ät'al (Verb at end)"
                ),
                GrammarExample(
                    nativeSentence = "ተማሪዋ ትምህርቷን በትጋት ታጠናለች።",
                    englishTranslation = "The student studies her lessons diligently.",
                    phonetic = "Tämariwa təməhərtwan bətəgat tat'änalläch.",
                    breakdown = "Tämariwa (Subj+Def) + təməhərtwan (Obj+Poss+Acc) + bətəgat (Adv) + tat'änalläch (Verb)"
                )
            ),
            commonMistakesToAvoid = listOf(
                "NEVER place the verb in the middle of the sentence like in English or French (*ዮናስ ይጠጣል ቡና is an unnatural English calque).",
                "Ensure adjectives always precede the noun: 'ጥሩ ሰው' (good person), not *ሰው ጥሩ."
            )
        ),
        GrammarTopic(
            id = "amh_g2",
            languageId = "amharic",
            title = "2. Verb Types (A, B, C) & Consonant Gemination",
            titleNative = "የግሥ ዓይነቶችና መጥበቅ (Types A, B, C & Gemination)",
            cefrLevel = "A2",
            coreRuleSummary = "Amharic triliteral verbs belong to three distinct classes distinguished by consonant gemination (መጥበቅ). Gemination in Amharic distinguishes completely different grammatical tenses and meanings.",
            formulas = listOf(
                "Type A (ሰበረ säbbärä): 2nd radical geminated in Past (säbbärä), ungeminated in Present (yəsäbral). Meaning: simple action.",
                "Type B (ፈለገ fällägä): 2nd radical PERMANENTLY GEMINATED in ALL forms (fällägä, yəfälləgal). Meaning: intensive, intentional.",
                "Type C (ባረከ baräkä): 1st vowel is long ā (baräkä, yəbarəkal). Meaning: associative or iterative."
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ሰበረ (Type A): ሰበረ (säbbärä - he broke) vs ይሰብራል (yəsäbral - he breaks)",
                    englishTranslation = "He broke vs He breaks",
                    phonetic = "Säbbärä vs Yəsäbral",
                    breakdown = "Notice geminated bb in past, single b in present"
                ),
                GrammarExample(
                    nativeSentence = "ፈለገ (Type B): ፈለገ (fällägä - he wanted) vs ይፈልጋል (yəfälləgal - he wants)",
                    englishTranslation = "He wanted vs He wants",
                    phonetic = "Fällägä vs Yəfälləgal",
                    breakdown = "Notice geminated ll is preserved in both past and present"
                ),
                GrammarExample(
                    nativeSentence = "ዋና (Swam) vs ዋኘ (waddñä) | ባረከ (Type C: baräkä)",
                    englishTranslation = "He blessed vs He blesses (yəbarəkal)",
                    phonetic = "Baräkä vs Yəbarəkal",
                    breakdown = "Type C maintains the ā vowel"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Failing to geminate can change the meaning of a word entirely: e.g., አለ ('alä - he said, single l) vs አለ ('allä - there is / exists, geminated ll).",
                "Since Fidel script does not explicitly write gemination marks in standard modern print, memorize whether a verb is Type A or Type B."
            )
        ),
        GrammarTopic(
            id = "amh_g3",
            languageId = "amharic",
            title = "3. Tenses: Past, Present/Future, & Negative Conjugations",
            titleNative = "የግሥ ዘመናትና አፍራሽ ቅጥያዎች (Tense & Negation)",
            cefrLevel = "A2-B1",
            coreRuleSummary = "Amharic forms affirmative present/future using the imperfect stem plus the auxiliary suffix -all. Negation uses the prefix al- + -m for past, and ay- + -m for present/future.",
            formulas = listOf(
                "Simple Past (Affirmative): ሰበርኩ (I broke), ሰበርክ (you-m), ሰበርሽ (you-f), ሰበረ (he), ሰበረች (she), ሰበርን (we), ሰበሩ (they)",
                "Past (Negative): አል- + Verb + -ም (አልሰበርኩም = I did not break, አልሰበረም = He did not break)",
                "Present/Future (Affirmative): እሰብራለሁ (I break/will break), ትሰብራለህ (you-m), ትሰብሪያለሽ (you-f), ይሰብራል (he), ትሰብራለች (she), እንሰብራለን (we), ይሰብራሉ (they)",
                "Present/Future (Negative): አል- / አይ- + Stem + -ም (አልሰብርም = I do not break, አይሰብርም = He does not break)"
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ነገ ወደ አዲስ አበባ እሄዳለሁ።",
                    englishTranslation = "Tomorrow I will go to Addis Ababa.",
                    phonetic = "Nägä wädä Addis Abäba əhedallähu.",
                    breakdown = "Nägä (tomorrow) + əhedallähu (1s present/future affirmative with -allähu)"
                ),
                GrammarExample(
                    nativeSentence = "ትናንት ወደ ትምህርት ቤት አልሄደም።",
                    englishTranslation = "Yesterday he did not go to school.",
                    phonetic = "Tənant wädä təməhərt bet alhedäm.",
                    breakdown = "Al- (negative prefix) + hedä (went) + -m (negative circumfix)"
                )
            ),
            commonMistakesToAvoid = listOf(
                "The affirmative auxiliary -all DISAPPEARS entirely under negation! Never say *አይሄዳልም; the correct form is አይሄድም (ayhedəm).",
                "Remember the 1st person singular negative present takes al-: አልሄድም ('alhedəm = I won't go), whereas 3rd person takes ay-: አይሄድም ('ayhedəm = he won't go)."
            )
        ),
        GrammarTopic(
            id = "amh_g4",
            languageId = "amharic",
            title = "4. The Gerundive / Converb Chaining (ሰብሮ / ነግሮ)",
            titleNative = "የግሥ ተቀጽላ / አስረጅ አንቀጽ (The Gerundive Converb)",
            cefrLevel = "B1",
            coreRuleSummary = "The Gerundive (ሰብሮ säbro) is Amharic's most essential connective device. It joins sequential actions by the same subject without repeating 'and'. It is equivalent to 'having done X, he did Y'.",
            formulas = listOf(
                "Conjugation Stem C1-ä-C2-C3- + Suffixes:",
                "1s: ሰብሬ (säbre - I having broken)",
                "2ms: ሰብረህ (säbräh - you-m having broken), 2fs: ሰብርሽ (säbrəsh)",
                "3ms: ሰብሮ (säbro - he having broken), 3fs: ሰብራ (säbra)",
                "1p: ሰብረን (säbrän - we having broken), 3p: ሰብረው (säbräw)"
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ቁርስ በልቶ ወደ ሥራ ሄደ።",
                    englishTranslation = "Having eaten breakfast, he went to work. (He ate breakfast and went to work).",
                    phonetic = "Qurs bälto wädä śəra hedä.",
                    breakdown = "bälto (3ms gerund of በላ) chained to hedä (main past verb)"
                ),
                GrammarExample(
                    nativeSentence = "መጽሐፉን አንብቤ ጨረስኩት።",
                    englishTranslation = "Having read the book, I finished it.",
                    phonetic = "Mäts'hafun anbbəbe ch'ärräskut.",
                    breakdown = "anbbəbe (1s gerund of አነበበ) chained to ch'ärräskut (1s past main verb)"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Do not use multiple coordinating conjunctions with 'እና' (and) for sequential actions when natural Amharic uses the gerundive.",
                "Compound tenses use the gerundive + ነበር: e.g. ሄዶ ነበር (hedo näbbär = he had gone - past perfect)."
            )
        ),
        GrammarTopic(
            id = "amh_g5",
            languageId = "amharic",
            title = "5. Definite Articles (-ኡ / -ዋ) & Direct Object Marker (-ን)",
            titleNative = "ወሰኝ መስተአምርና ተሳቢ አመልካች (-u, -wa & -n)",
            cefrLevel = "A1-A2",
            coreRuleSummary = "Amharic has no independent word for 'the'. Instead, definite articles attach as suffixes (-u / -w for masculine; -wa / -itu for feminine). Definite direct objects MUST take the accusative marker -n (ን).",
            formulas = listOf(
                "Definite Masculine: Noun ending in consonant + -u (ቤቱ bet-u = the house); ending in vowel + -w (ውሻው wəshsha-w = the dog)",
                "Definite Feminine: Noun + -wa (ልጅቷ / ልጇ ləj-wa = the girl/daughter)",
                "Accusative -n: Only definite direct objects take -n (መጽሐፍ ገዛሁ = I bought a book [indefinite] vs መጽሐፉን ገዛሁ = I bought THE book [definite])"
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ልጁ ውሻውን አየ።",
                    englishTranslation = "The boy saw the dog.",
                    phonetic = "Ləju wəshshawən ayyä.",
                    breakdown = "Ləj-u (The boy - Subj) + wəshsha-w-ən (the dog - Def Object + -n) + ayyä (saw)"
                ),
                GrammarExample(
                    nativeSentence = "አስተማሪዋን ጠየኳት።",
                    englishTranslation = "I asked the (female) teacher.",
                    phonetic = "Astämariwan t'äyyäkwat.",
                    breakdown = "Astämari-wa-n (teacher + fem def + acc -n) + t'äyyäkw-at (asked + her object suffix)"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Never add -n to indefinite non-specific objects: saying *ውሃን እፈልጋለሁ is incorrect; say ውሃ እፈልጋለሁ (I want water).",
                "When a noun has an adjective, the definite suffix and -n attach to the ADJECTIVE, not the noun: e.g. 'ትልቁን ቤት አየሁ' (I saw the big house), not *ትልቅ ቤቱን."
            )
        ),
        GrammarTopic(
            id = "amh_g6",
            languageId = "amharic",
            title = "6. Preposition-Postposition Envelopes",
            titleNative = "ጥምር መስተዋድድ (Circumpositional Frames)",
            cefrLevel = "A2-B1",
            coreRuleSummary = "Amharic frequently wraps nouns inside a paired preposition + postposition envelope to specify spatial and relational nuance.",
            formulas = listOf(
                "በ...ውስጥ (bä...wəst' = inside of)",
                "ከ...ጋር (kä...gar = together with)",
                "ወደ...ላይ (wädä...lay = upward onto / upon)",
                "ስለ...ብሎ (səlä...bəlo = on account of / for the sake of)",
                "ከ...በፊት (kä...bäfit = before)",
                "ከ...በኋላ (kä...bähwala = after)"
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "መጽሐፉ በጠረጴዛው ላይ አለ።",
                    englishTranslation = "The book is on top of the table.",
                    phonetic = "Mäts'hafu bät'äräp'ezaw lay allä.",
                    breakdown = "bä- (preposition) + t'äräp'ezaw (the table) + lay (postposition on top)"
                ),
                GrammarExample(
                    nativeSentence = "ከጓደኛዬ ጋር ወደ ገበያ ሄድኩ።",
                    englishTranslation = "I went to the market together with my friend.",
                    phonetic = "Kä-gwadäññaye gar wädä gäbäya hedku.",
                    breakdown = "kä- (with) + gwadäññaye (my friend) + gar (together) + wädä gäbäya (to market)"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Do not omit the postposition: saying *በጠረጴዛው alone often means 'by means of the table'; add 'ላይ' (lay) for 'on the table' and 'ውስጥ' (wəst') for 'inside'.",
                "Ensure prepositions attach as bound prefixes directly to the following word."
            )
        ),
        GrammarTopic(
            id = "amh_g7",
            languageId = "amharic",
            title = "7. Relative Clauses with የ- & Subordinating Prefixes",
            titleNative = "አዛማጅ አንቀጽና ጥገኛ ዓረፍተ ነገሮች (Relative & Subordinate Clauses)",
            cefrLevel = "B1-B2",
            coreRuleSummary = "Amharic turns entire sentences into relative adjective clauses by prefixing የ- (yä-) to past verbs and የም- (yäm-) to present verbs. The entire relative clause precedes the head noun.",
            formulas = listOf(
                "Past Relative: የ- + Past Verb + Noun (የመጣው ሰው = The man who came)",
                "Present Relative: የም- + Imperfect Verb + Noun (የሚመጣው እንግዳ = The guest who is coming)",
                "Conditional 'If': ብ- + Perfect Verb (ቢመጣ bimät'a = if he comes)",
                "Temporal 'When': ስ- + Imperfect Verb (ሲመጣ simät'a = when he comes)",
                "Without: ሳይ- + Verb (ሳይበላ saybäla = without eating)"
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ትናንት የገዛሁት መጽሐፍ በጣም አስደሳች ነው።",
                    englishTranslation = "The book that I bought yesterday is very interesting.",
                    phonetic = "Tənant yägäzzahut mäts'haf bät'am asdässach näw.",
                    breakdown = "yä- (relative prefix) + gäzzahut (I bought it) qualifying mäts'haf (book)"
                ),
                GrammarExample(
                    nativeSentence = "ዝናብ ሲዘንብ ወደ ቤት እንገባለን።",
                    englishTranslation = "When it rains, we go inside the house.",
                    phonetic = "Zənab sizänəb wädä bet əngäballän.",
                    breakdown = "si- (when prefix) + zänəb (rains) + wädä bet (into house) + əngäballän (we enter)"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Never place relative clauses after the noun like English (*መጽሐፍ የገዛሁት); the relative clause MUST precede the noun (የገዛሁት መጽሐፍ).",
                "When the head noun takes definite or accusative markers, they attach directly to the verb of the relative clause: e.g. የመጣ-ው-ን ሰው (the man who came [acc])."
            )
        ),
        GrammarTopic(
            id = "amh_g8",
            languageId = "amharic",
            title = "8. Honorific & Polite Registers in Ethiopian Etiquette",
            titleNative = "የአክብሮትና የትህትና ቋንቋ (Honorific Registers)",
            cefrLevel = "A2-B1",
            coreRuleSummary = "Amharic culture places supreme emphasis on respect (ክብር) and deference. When addressing elders, dignitaries, strangers, or respected figures, specific honorific 2nd person (እርስዎ ərswo) and 3rd person (እርሳቸው ərsachäw) grammatical forms are obligatory.",
            formulas = listOf(
                "2nd Person Honorific Pronoun: እርስዎ (ərswo = You, polite/respectful)",
                "2nd Person Honorific Verb: Conjugated identically to 3rd person plural with special prefixes (እርስዎ ይምጡ ərswo yəmt'u = Please come!; እርስዎ ያውቃሉ ərswo yawqallu = You know)",
                "3rd Person Honorific: እርሳቸው (ərsachäw = He/She, respected elder). Uses 3rd plural verb agreement: እርሳቸው መጡ (ərsachäw mät'u = He/She arrived)",
                "Polite Particles: እባክዎ (əbakwo = Please!), ይቅርታ (yəqərta = Excuse me / Forgive me)"
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "እርስዎ እንዴት ነዎት? ደህና ነዎት?",
                    englishTranslation = "How are you (polite/honorific)? Are you well?",
                    phonetic = "Ərswo əndemən näwot? Dähna näwot?",
                    breakdown = "Ərswo (polite you) + näwot (polite copula for እርስዎ)"
                ),
                GrammarExample(
                    nativeSentence = "አባቴ በሰላም ደረሱ።",
                    englishTranslation = "My father arrived safely (honorific plural agreement).",
                    phonetic = "Abbate bäsälam därräsu.",
                    breakdown = "Abbate (my father - singular individual) + därräsu (3p verb suffix -u used for filial respect)"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Addressing an elder or new acquaintance with the familiar pronouns 'አንተ' (antä - informal male) or 'አንቺ' (anchi - informal female) is considered extremely offensive; always default to 'እርስዎ' (ərswo).",
                "When speaking about a mother, father, teacher, or priest, always use the honorific plural verb agreement (መጡ, አሉ, ይባርኩ)."
            )
        ),
        GrammarTopic(
            id = "amh_g9",
            languageId = "amharic",
            title = "9. Pronominal Suffixes (Possessive & Verbal Object)",
            titleNative = "ባለቤትና ተሳቢ አመልካች ቅጥያዎች (Pronominal Suffixes)",
            cefrLevel = "A1-A2",
            coreRuleSummary = "Amharic attaches pronoun markers directly to nouns to denote possession, and to verbs to denote direct and indirect objects. This eliminates the need for separate standalone pronoun words.",
            formulas = listOf(
                "Possessive on Noun: ቤት (house) -> ቤቴ (-e my), ቤትህ (-əh your-m), ቤትሽ (-əsh your-f), ቤቱ (-u his), ቤቷ (-wa her), ቤታችን (-achən our), ቤታችሁ (-achəhu your-pl), ቤታቸው (-achäw their)",
                "Direct Object on Verb: አየ (he saw) -> አየኝ (-ñ saw me), አየህ (-h saw you-m), አየሽ (-sh saw you-f), አየው (-w saw him), አያት (-at saw her), አየን (-n saw us), አያችሁ (-achəhu saw you-pl), አያቸው (-achäw saw them)"
            ),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ስልክህን ሰጠኸኝ።",
                    englishTranslation = "You (m) gave me your phone.",
                    phonetic = "Səlkəhən sät't'ähäñ.",
                    breakdown = "Səlk-əh-ən (phone + your + acc -n) + sät't'ä-h-äñ (gave + you-subj + me-obj)"
                ),
                GrammarExample(
                    nativeSentence = "እባክሽ እርጂኝ!",
                    englishTranslation = "Please (female) help me!",
                    phonetic = "Əbakəsh ərjiñ!",
                    breakdown = "Əbak-əsh (please-fem) + ərji-ñ (help-fem-imperative + -ñ me)"
                )
            ),
            commonMistakesToAvoid = listOf(
                "Avoid redundant independent pronouns: say 'መጽሐፌ' (my book), never '*የእኔ መጽሐፍ' unless emphasizing 'MY book (and not yours)'.",
                "Be careful with vowel harmony when attaching possessive suffixes to nouns ending in vowels: e.g. ውሻ-ዬ (wəshsha-ye), not *ውሻ-ኤ."
            )
        )
    )

    // =========================================================================
    // 3. AFAAN OROMOO, TIGRINYA & SOMALI (Supporting Topics)
    // =========================================================================

    private fun getOromoGrammarTopics(): List<GrammarTopic> = listOf(
        GrammarTopic(
            id = "oro_g1",
            languageId = "oromifa",
            title = "1. SOV Structure & Subject Postposition -n",
            titleNative = "Caasaa Himaa fi Mallattoo Abbaa-Wantaa (-n)",
            cefrLevel = "A1-A2",
            coreRuleSummary = "Afaan Oromoo places verbs at the end (SOV). The subject takes a nominative case suffix (-ni, -ti, -n) differing from the base citation form.",
            formulas = listOf("Base noun: Namicha (the man) -> Subject case: Namichi dhufe (The man came)"),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "Tolasaan buna dhuga.",
                    englishTranslation = "Tolasa drinks coffee.",
                    phonetic = "Tolasaan buna dhuga.",
                    breakdown = "Tolasaa-n (Subject marked with -n) + buna (Object) + dhuga (Verb)"
                )
            ),
            commonMistakesToAvoid = listOf("Do not use citation form as the subject without appropriate nominative marking.")
        )
    )

    private fun getTigrinyaGrammarTopics(): List<GrammarTopic> = listOf(
        GrammarTopic(
            id = "tig_g1",
            languageId = "tigrinya",
            title = "1. Genitive Particle ናይ (Nay) & Direct Object ን (Nə-)",
            titleNative = "ስርዓተ ምትእስሳር ናይ (Nay) ወተሳቢ ን- (Nə-)",
            cefrLevel = "A1-A2",
            coreRuleSummary = "Tigrinya marks possession using ናይ (nay = of) and marks definite direct objects with the prefix ን- (nə-).",
            formulas = listOf("Possession: ናይ + Noun (ናይ ዮውሃንስ መጽሓፍ = John's book) | Object: ን- + Noun (ንሰብኣይ ርእየዮ = I saw the man)"),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "ናይ ሓወይ ገዛ ርሕቕቲ እያ።",
                    englishTranslation = "My brother's house is distant.",
                    phonetic = "Nay hawey gäza rəhəqti 'əyya.",
                    breakdown = "Nay (of) + hawey (my brother) + gäza (house) + rəhəqti (far) + 'əyya (is)"
                )
            ),
            commonMistakesToAvoid = listOf("In Amharic the genitive is የ- (yä-); in Tigrinya it is strictly ናይ (nay).")
        )
    )

    private fun getSomaliGrammarTopics(): List<GrammarTopic> = listOf(
        GrammarTopic(
            id = "som_g1",
            languageId = "somali",
            title = "1. Focus Particles (Baa, Ayaa, Waxaa)",
            titleNative = "Qurubyada Xoojinta (Baa, Ayaa, Waxaa)",
            cefrLevel = "A1-A2",
            coreRuleSummary = "Somali syntax is structured around information focus. Every main declarative sentence requires a focus particle highlighting either the noun or the verb predicate.",
            formulas = listOf("[Noun] + baa / ayaa + [Verb] (Noun Focus) | Waxaa + [Noun] + [Verb] (Verb/Object Focus)"),
            examples = listOf(
                GrammarExample(
                    nativeSentence = "Cali baa shaah cabaya.",
                    englishTranslation = "It is Ali who is drinking tea.",
                    phonetic = "'Ali baa shaah 'abaya.",
                    breakdown = "Cali (Ali) + baa (focus marker) + shaah (tea) + cabaya (is drinking)"
                )
            ),
            commonMistakesToAvoid = listOf("A main declarative sentence in Somali without a focus particle is grammatically incomplete.")
        )
    )
}
