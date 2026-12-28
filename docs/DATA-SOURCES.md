# Where the course content comes from

| Source | Used for | Licence |
|---|---|---|
| [GATITOS](https://huggingface.co/datasets/google/smol) (Google) | Checking Tigrinya and Oromo words | CC BY 4.0 |
| [SMOL](https://arxiv.org/abs/2502.12301) (Caswell et al., 2025, Google) | The 20 "Real talk" sentences, lightly trimmed and with Tigrinya spelling made consistent; checking words in context | CC BY 4.0 |
| [PanLex](https://huggingface.co/datasets/cointegrated/panlex-meanings) | Checking all languages, including Ge'ez | CC0 |
| Eng-Geez parallel text (Bedru, Hugging Face) | Confirming that Ge'ez words occur in real text. Nothing was copied from it | Not stated |
| Lexend, Noto Sans Ethiopic | Fonts, merged as HornSans | OFL 1.1, see FONT-LICENSES.txt |

`content-review.csv` lists every translation with the source that supports it. It opens in Excel or Google Sheets.
Cells marked **needs review** were written by an AI assistant and have no human source yet. That includes most of the 32 grammar sentences.
Having a source makes a word credible but does not replace a fluent reader: a word can be right and still be the wrong choice.

Not covered by this check: the interface text (`i18n/AppStrings.kt`), the grammar tips (`course/GrammarTips.kt`), and the older
stories, dialogues, proverbs and culture questions in `data/repository/`.

## Speech

OmniVoice and Meta's MMS can speak these languages, but both models are licensed for non-commercial use only, so the app does not use them.
