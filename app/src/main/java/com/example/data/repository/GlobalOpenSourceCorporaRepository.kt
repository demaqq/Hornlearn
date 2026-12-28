package com.example.data.repository

import com.example.data.models.GlobalRepositoryItem

/**
 * Global Open Source Linguistic Repositories & Archives Repository
 *
 * Curates authoritative open-source datasets, GitHub repositories, Hugging Face models,
 * speech audio corpora, syntax treebanks, and manuscript archives worldwide for:
 * - Amharic (አማርኛ)
 * - Classical Ge'ez (ግዕዝ)
 * - Afaan Oromoo (Oromifa)
 * - Tigrinya (ትግርኛ)
 * - Somali (Af-Soomaali)
 */
class GlobalOpenSourceCorporaRepository {

    fun getAllRepositories(): List<GlobalRepositoryItem> = repositoryList

    fun getRepositoriesForLanguage(languageId: String): List<GlobalRepositoryItem> {
        return repositoryList.filter { item ->
            item.languagesCovered.any { it.equals(languageId, ignoreCase = true) || it.equals("All", ignoreCase = true) }
        }
    }

    private val repositoryList: List<GlobalRepositoryItem> = listOf(
        // 1. THE AGE DATASET (LoResMT 2024 / GitHub & Hugging Face)
        GlobalRepositoryItem(
            id = "repo_age_corpus",
            title = "The AGE Parallel Corpus (Amharic-Ge'ez-English)",
            nativeName = "የሦስቱ ቋንቋዎች አቻ የመረጃ ቋት (AGE)",
            hostingPlatform = "GitHub & Hugging Face / ACL Anthology",
            languagesCovered = listOf("amharic", "geez"),
            primaryDomain = "Parallel Machine Translation & Linguistics",
            description = "The first large-scale tripartite parallel dataset aligning Classical Ge'ez with Modern Amharic and English. Curated by Henok Biadglign Ademtew & Mikiyas Girma Birbo (ACL LoResMT 2024). Contains 17,584 Amharic-Ge'ez and 18,722 English-Ge'ez sentence alignments across secular, news, and liturgical domains.",
            urlOrReference = "https://github.com/HenokB/AGE-Dataset | ACL Anthology 2024",
            linguisticValue = "Essential for tracking semantic evolution and training bidirectional NMT between Classical Ge'ez and Amharic.",
            licenseOrAccess = "Open Access / MIT License",
            iconEmoji = "🇪🇹"
        ),

        // 2. BETA MAṢĀḤƏFT (Hamburg University)
        GlobalRepositoryItem(
            id = "repo_beta_masaheft",
            title = "Beta maṣāḥəft: Manuscripts of Ethiopia and Eritrea",
            nativeName = "ቤተ መጻሕፍት (Beta maṣāḥəft - Hamburg)",
            hostingPlatform = "University of Hamburg & TEI-XML GitHub",
            languagesCovered = listOf("geez", "amharic", "tigrinya"),
            primaryDomain = "Liturgical Manuscripts & Clavis Aethiopica",
            description = "The definitive international digital humanities infrastructure for Ethiopian and Eritrean manuscript heritage. Encoded in rigorous TEI-XML, it catalogs over 15,000 Ge'ez codices, providing clavis numbers (CAe), morpho-syntactic annotations, prosopography, and full-text liturgical transcriptions.",
            urlOrReference = "https://betamasaheft.eu | https://github.com/BetaMasaheft",
            linguisticValue = "Unsurpassed authority for Classical Ge'ez grammar, paleography, and ecclesiastical text variants across Aksum, Lalibela, and Gondar.",
            licenseOrAccess = "CC-BY-SA 4.0 Open Source",
            iconEmoji = "📜"
        ),

        // 3. UNIVERSAL DEPENDENCIES: UD_Amharic-ATT (Universal Dependencies)
        GlobalRepositoryItem(
            id = "repo_ud_amharic",
            title = "Universal Dependencies Amharic Treebank (UD_Amharic-ATT)",
            nativeName = "ዓለም አቀፍ የሰዋስው ዛፍ (UD Amharic)",
            hostingPlatform = "Universal Dependencies & GitHub",
            languagesCovered = listOf("amharic"),
            primaryDomain = "Syntax Treebank & Morphosyntax",
            description = "The authoritative open-source syntactic dependency treebank for Amharic. Annotated with Universal POS (UPOS) tags, language-specific tags, lemmas, and CoNLL-U syntactic dependency relations. Documents strict SOV head-final structure, relative clause embedding, and pronominal affix attachments.",
            urlOrReference = "https://github.com/UniversalDependencies/UD_Amharic-ATT",
            linguisticValue = "Gold standard for syntactic parsing, dependency grammar validation, and sentence diagramming.",
            licenseOrAccess = "CC-BY-SA 4.0 Open Source",
            iconEmoji = "📐"
        ),

        // 4. MOZILLA COMMON VOICE & ETHIOPIAN SPEECH FLAT
        GlobalRepositoryItem(
            id = "repo_common_voice",
            title = "Mozilla Common Voice Ethiopian Speech & SpeechFlat",
            nativeName = "ክፍት የድምፅና ንግግር የመረጃ ቋት",
            hostingPlatform = "Mozilla Common Voice & Hugging Face",
            languagesCovered = listOf("amharic", "tigrinya"),
            primaryDomain = "Auditory Speech Audio & ASR",
            description = "Massive open crowdsourced speech audio dataset capturing thousands of native speakers pronouncing sentences in Amharic and Tigrinya. Encoded with phonetic transcriptions, speaker demographic metadata, and audio waveforms (MP3/WAV).",
            urlOrReference = "https://commonvoice.mozilla.org | HuggingFace: 'mozilla-foundation/common_voice'",
            linguisticValue = "Captures authentic auditory phonetics: ejective consonant bursts (ጠ, ጨ, ጰ, ጸ, ቀ), vowel length, and regional dialect intonations.",
            licenseOrAccess = "CC-0 (Public Domain)",
            iconEmoji = "🎙️"
        ),

        // 5. MASAKHANE NLP & AFROLM
        GlobalRepositoryItem(
            id = "repo_masakhane",
            title = "Masakhane NLP & AfroLM / MasakhaNER",
            nativeName = "ማሳካኔ የአፍሪካ ቋንቋዎች ፕሮጀክት",
            hostingPlatform = "Masakhane.io & GitHub / Hugging Face",
            languagesCovered = listOf("amharic", "oromifa", "tigrinya", "somali"),
            primaryDomain = "Multilingual NLP, NER & Language Models",
            description = "A grassroots pan-African open-source research initiative building state-of-the-art NLP models for African languages. Features MasakhaNER (Named Entity Recognition benchmarks), AfroLM (Self-active learning language model), and parallel translation datasets for Amharic, Oromo, Tigrinya, and Somali.",
            urlOrReference = "https://github.com/masakhane-io | https://masakhane.io",
            linguisticValue = "Demonstrates modern Cushitic and Semitic entity classification, tokenization benchmarks, and transfer learning.",
            licenseOrAccess = "Apache 2.0 Open Source",
            iconEmoji = "🌍"
        ),

        // 6. AMHARIC SENTENCES CORPUS V1.0 (Hugging Face)
        GlobalRepositoryItem(
            id = "repo_amharic_sentences",
            title = "Amharic Sentences Corpus V1.0 (1.6M Sentences)",
            nativeName = "የአማርኛ ዐረፍተ ነገሮች ስብስብ (1.6 ሚሊዮን)",
            hostingPlatform = "Hugging Face Datasets",
            languagesCovered = listOf("amharic"),
            primaryDomain = "Large-Scale Monolingual Text Corpus",
            description = "Over 1.6 million clean, deduplicated modern Amharic sentences written in Ethiopic Fidel script. Sourced from literature, journalism, encyclopedic entries, and civic publications. Used worldwide for training Amharic LLMs and linguistic frequency profiling.",
            urlOrReference = "https://huggingface.co/datasets/amharic_sentences",
            linguisticValue = "Ideal for n-gram frequency extraction, collocation discovery, and studying modern Amharic syntactic evolution.",
            licenseOrAccess = "Open Access / MIT",
            iconEmoji = "📰"
        ),

        // 7. OPENSLR (Open Speech and Language Resources - SLR25 & SLR36)
        GlobalRepositoryItem(
            id = "repo_openslr",
            title = "OpenSLR Ethiopian Speech Audio Resources",
            nativeName = "ኦፕን ኤስኤልአር የንግግር ድምፅ ማዕከል",
            hostingPlatform = "OpenSLR.org",
            languagesCovered = listOf("amharic"),
            primaryDomain = "Auditory Phonetics, ASR & TTS Waveforms",
            description = "High-quality, studio-grade recorded speech audio dataset of Ethiopian speakers reading phonetically balanced text corpora. Includes time-aligned phonetic transcriptions, acoustic phone models, and lexicon dictionaries.",
            urlOrReference = "https://www.openslr.org/25/ | OpenSLR-36",
            linguisticValue = "Essential for TTS (Text-to-Speech) development and analyzing consonant gemination acoustic durations.",
            licenseOrAccess = "Apache 2.0 / Open Access",
            iconEmoji = "🔊"
        ),

        // 8. GEEZ TOKENIZER & ETHIOPIC BPE
        GlobalRepositoryItem(
            id = "repo_geez_tokenizer",
            title = "Geez Tokenizer & Morphological Subword Segmenter",
            nativeName = "የግዕዝ ፊደል ቶከናይዘርና ሥርወ ቃል ከፋይ",
            hostingPlatform = "GitHub & Hugging Face",
            languagesCovered = listOf("geez", "amharic", "tigrinya"),
            primaryDomain = "Morphological Decomposition & Tokenization",
            description = "Open-source Byte-Pair Encoding (BPE) and SentencePiece tokenizers specially calibrated for Fidel orthography. Prevents character fragmentation and segments complex Ethio-Semitic prefixes (በ-, ለ-, ከ-, የ-) and suffix pronouns (-ው, -ዋ, -አቸው).",
            urlOrReference = "https://github.com/HenokB/geez-tokenizer | Hugging Face: 'Henok/geez-tokenizer'",
            linguisticValue = "Provides pristine morphological awareness of agglutinative Ethio-Semitic prefix-suffix boundaries.",
            licenseOrAccess = "MIT License",
            iconEmoji = "🧩"
        ),

        // 9. LEIPZIG CORPORA COLLECTION (Universität Leipzig)
        GlobalRepositoryItem(
            id = "repo_leipzig_corpora",
            title = "Leipzig Corpora Collection: Horn of Africa Languages",
            nativeName = "የላይፕዚግ ዩኒቨርሲቲ የቋንቋዎች ኮርፐስ",
            hostingPlatform = "Universität Leipzig (Institut für Informatik)",
            languagesCovered = listOf("amharic", "oromifa", "somali", "tigrinya"),
            primaryDomain = "Frequency Dictionaries, Concordances & Collocations",
            description = "Scientifically compiled sentence corpora for Amharic, Afaan Oromoo, Somali, and Tigrinya. Provides lemmatized frequency lists, co-occurrence statistics, and sample sentence concordances ranging from 100K to 1M sentences per language.",
            urlOrReference = "https://corpora.uni-leipzig.de",
            linguisticValue = "Standard reference for quantitative linguistics, zipfian vocabulary distribution, and semantic collocations.",
            licenseOrAccess = "Open Academic Access",
            iconEmoji = "📊"
        ),

        // 10. CRÚBADÁN PROJECT (Saint Louis University)
        GlobalRepositoryItem(
            id = "repo_crubadan",
            title = "The Crúbadán Project: Horn of Africa Web Corpora",
            nativeName = "ክሩባዳን ዓለም አቀፍ የቋንቋዎች ዳታቤዝ",
            hostingPlatform = "Saint Louis University & Indigenous Language Repositories",
            languagesCovered = listOf("amharic", "oromifa", "tigrinya", "somali"),
            primaryDomain = "Web Crawled Lexicon & Character N-Grams",
            description = "A global initiative by Kevin Scannell documenting web texts in over 2,000 languages. Provides character n-gram profiles, word lists, and spelling verification models for Ethiopic Fidel and Cushitic Latin orthographies.",
            urlOrReference = "https://crubadan.org",
            linguisticValue = "Crucial for spell-checking algorithms, language identification, and orthographic normalization.",
            licenseOrAccess = "Open Access / Academic License",
            iconEmoji = "🌐"
        ),

        // 11. HMML (Hill Museum & Manuscript Library - vHMML Reading Room)
        GlobalRepositoryItem(
            id = "repo_hmml_geez",
            title = "Hill Museum & Manuscript Library (vHMML) Ethiopian Collection",
            nativeName = "የቪ-ኤች ኤም ኤም ኤል የብራና መጻሕፍት ማዕከል",
            hostingPlatform = "Saint John's University (vHMML.org)",
            languagesCovered = listOf("geez", "amharic"),
            primaryDomain = "Digitized Parchment Codices & Microfilms",
            description = "The world's largest digital archive of photographic microfilms and high-resolution color scans of Ethiopian Ge'ez manuscripts. Preserves over 8,000 codices from church and monastic libraries in Gondar, Lake Tana, Debre Damo, and Lalibela.",
            urlOrReference = "https://www.vhmml.org",
            linguisticValue = "Preserves centuries of unpublished theological treatises, imperial chronicles, and Qəne poetic anthologies.",
            licenseOrAccess = "Free Online Reading Room (Open for Researchers)",
            iconEmoji = "🏛️"
        ),

        // 12. DILLMANN & LESLAU DIGITIZED PHILOLOGICAL LEXICONS
        GlobalRepositoryItem(
            id = "repo_dillmann_leslau",
            title = "Dillmann & Leslau Classical Ethiopic Philological Lexicons",
            nativeName = "የዲልማንና ሌስላው የግዕዝ ሥርወ ቃል መዝገበ ቃላት",
            hostingPlatform = "Bavarian State Library & Internet Archive Open Collections",
            languagesCovered = listOf("geez", "amharic"),
            primaryDomain = "Comparative Semitic Philology & Classical Dictionaries",
            description = "Digitized, searchable open-access editions of August Dillmann's 'Lexicon Linguae Aethiopicae' (1865) and Wolf Leslau's 'Comparative Dictionary of Ge'ez' (1987). Traces 10,000+ triliteral roots to Hebrew, Aramaic, Classical Arabic, and modern Amharic cognates.",
            urlOrReference = "https://archive.org | Munich Digitization Center (MDZ)",
            linguisticValue = "The foundational bedrock of all modern scientific Ethiopic linguistics and root etymology.",
            licenseOrAccess = "Public Domain & Open Scholarly Access",
            iconEmoji = "📚"
        ),

        // 13. FIDEL OCR DATASET (ResearchGate / Open Access)
        GlobalRepositoryItem(
            id = "repo_fidel_ocr",
            title = "Fidel: Large-Scale Ethiopic Script OCR Dataset",
            nativeName = "የፊደላት ምስልና የእጅ ጽሑፍ መለያ (Fidel OCR)",
            languagesCovered = listOf("amharic", "geez", "tigrinya"),
            hostingPlatform = "ResearchGate & Hugging Face",
            primaryDomain = "Optical Character Recognition & Computer Vision",
            description = "Comprehensive image dataset of Ethiopic characters encompassing handwritten vellum script, printed typewriter fonts, and synthetic digital glyphs across all 33 base consonants and 7 vowel orders.",
            urlOrReference = "https://huggingface.co/datasets/geez_characters | ResearchGate",
            linguisticValue = "Vital for automated digitization of historic parchment codices and mobile manuscript camera scanning.",
            licenseOrAccess = "Open Research Access",
            iconEmoji = "👁️"
        ),

        // 14. AMHARIC STORY QA (Hugging Face)
        GlobalRepositoryItem(
            id = "repo_amharic_story_qa",
            title = "AmharicStoryQA: Culturally Diverse Narrative QA Dataset",
            nativeName = "የአማርኛ ተረቶችና ጥያቄ-መልስ የመረጃ ቋት",
            hostingPlatform = "Hugging Face Datasets",
            languagesCovered = listOf("amharic"),
            primaryDomain = "Reading Comprehension & Narrative Semantics",
            description = "A reading comprehension dataset featuring authentic Ethiopian folk tales, historical narratives, and cultural fables paired with multi-turn questions and answers.",
            urlOrReference = "https://huggingface.co/datasets/AmharicStoryQA",
            linguisticValue = "Evaluates contextual reading comprehension, moral inference, and pragmatics in narrative discourse.",
            licenseOrAccess = "Open Access / MIT",
            iconEmoji = "📖"
        )
    )
}
