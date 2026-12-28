# Where the course content comes from

| Source | Used for | Licence |
|---|---|---|
| [GATITOS](https://huggingface.co/datasets/google/smol) (Google) | Tigrinya and Oromo words in the dictionary; checking course words | CC BY 4.0 |
| [SMOL](https://arxiv.org/abs/2502.12301) (Caswell et al., 2025, Google) | The 20 "Real talk" sentences, lightly trimmed and with Tigrinya spelling made consistent; dictionary examples; the 13 reading texts, unchanged apart from spacing; checking words in context | CC BY 4.0 |
| [PanLex](https://huggingface.co/datasets/cointegrated/panlex-meanings) | Amharic, Somali and Ge'ez words in the dictionary, and extra Tigrinya and Oromo ones; checking course words | CC0 |
| [UniMorph Amharic](https://github.com/unimorph/amh) (Gasser, HornMorpho) | Amharic glosses in the dictionary; Amharic verb forms, now and past | CC BY-SA 3.0 |
| [WordNet](https://wordnet.princeton.edu/) | Choosing "noun", "verb" and so on | WordNet licence |
| Wikipedia in Amharic, Tigrinya, Oromo and Somali | Counting which spellings and verb forms people write. Nothing was copied | CC BY-SA |
| Wikipedia: Tigrinya verbs, Somali grammar. Wikibooks: Afaan Oromo | Reference for verb tables | CC BY-SA |
| Eng-Geez parallel text (Bedru, Hugging Face) | Confirming that Ge'ez words occur in real text. Four verses of Genesis 1 in the reading section use its Ge'ez, an old church text whose author's rights ended long ago. Its modern English translation was not used | Not stated |
| King James Bible | English for those four verses | Public domain in most countries |
| [Amharic Gemination Lexicon](https://huggingface.co/datasets/Chapimenge/amharic-gemination-lexicon) (Dataset.ET) | Which Amharic consonants are doubled | CC BY 4.0 |
| Lexend, Noto Sans Ethiopic | Fonts, merged as HornSans | OFL 1.1, see FONT-LICENSES.txt |

`content-review.csv` lists every translation with the source that supports it. It opens in Excel or Google Sheets.
Cells marked **needs review** were written by an AI assistant and have no human source yet. That includes most of the 32 grammar sentences.
Having a source makes a word credible but does not replace a fluent reader: a word can be right and still be the wrong choice.

## Dictionary

`app/src/main/assets/dictionary/words.tsv` has 6,625 English headwords, built by `tools/content/dictionary`. Coverage differs a lot:

| | Entries | Confirmed |
|---|---|---|
| Tigrinya | 5,001 | 4,618 |
| Amharic | 4,268 | 4,003 |
| Afaan Oromoo | 3,891 | 3,833 |
| Somali | 1,610 | 1,198 |
| Ge'ez | 371 | 9 |

"Confirmed" means professional translators gave the word, two lists agree, or it appears in professional translations of sentences
containing the English word. The rest are marked with `~` in the file and with a note in the app. The file includes UniMorph glosses,
so share changes to it under CC BY-SA 3.0. The app's code is not affected.

## Grammar

`grammar-review.csv` lists every form in `assets/grammar/forms.tsv`. 1,087 of 1,480 were found in real text or in a published table.
The other 393 follow the regular pattern but were not seen, mostly Tigrinya (194) because little Tigrinya text is openly available.
A Tigrinya teacher should read those first. The explanations in `course/GrammarNotes.kt` were written by an AI assistant.

1,088 are covered since "I don't speak" was corrected from አናገርም to አልናገርም, which real text does use.

## Sounds

**Doubled consonants (Amharic).** `assets/pronunciation/amharic.tsv` marks 2,418 words with the sign ፟, which the app turns into double letters
in the reading aid. 1,723 come straight from the lexicon and 304 have two readings, both shown. 330 verb forms follow the pattern of
each verb: 120 of those are in the lexicon and 118 agree. For 61 lesson words with several readings an AI assistant chose the one that fits the lesson.
`pronunciation-review.csv` lists the 309 that a speaker should check. Another 1,292 words, 31 of them in lessons, are not in the lexicon and show no doubling
even if they have it. Tigrinya doubling is shown only for ቀረበ, from a published paper.

**Look-alike pairs.** `assets/sounds/pairs.tsv` has 50 pairs. Meanings in other languages come from the dictionary. Where it has none, that speaker does not
get the pair. The readings of the Amharic pairs come from the lexicon, Oromo and Somali spellings were all seen in real text, and Somali pitch
marks follow published grammars. When a spelling has two readings the app plays only a person's recording, never a synthetic voice.

**Somali nouns.** `assets/grammar/somali_nouns.tsv` has 163 nouns with "the". Gender was taken from which form people write in Wikipedia and SMOL,
at least five times more often than the other. Four (buug, baabuur, madax, gacan) were set by hand.

**Ge'ez object forms.** Six nouns, all seen in the Ge'ez Bible text with this ending.

## Removed

Ten Ge'ez "proverbs" and poems were deleted because their origins looked invented and some mixed in Amharic. Page numbers attributed to
Leslau's dictionary were deleted because nobody had checked them.

Not covered by this check: the interface text (`i18n/AppStrings.kt`), the lines about language varieties (`i18n/Variety.kt`), the grammar tips and notes (`course/GrammarTips.kt`, `course/GrammarNotes.kt`), and the older
stories, dialogues, proverbs and culture questions in `data/repository/`.

## Speech

OmniVoice and Meta's MMS can speak these languages, but both models are licensed for non-commercial use only, so the app does not use them.
