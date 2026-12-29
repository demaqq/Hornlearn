# The Ge'ez dictionary and grammar tables

Run in this order, from this folder. Downloads and in-between files go to `../data/geez` (not committed).

1. Downloads: `geezorg/data` from GitHub into `gff/`, `BetaMasaheft/Works` into `works/`, the npm package
   `world-english-bible` into `bib/`, and the kaikki.org Wiktionary extracts for Ge'ez (`kaikki.jsonl`) and for Amharic,
   Tigrinya, Oromo and Somali (`k_<Language>.jsonl`).
2. `verses.py` pairs Ge'ez Bible verses with English ones. Files marked non-commercial are skipped.
3. `lex.py` reads Kidane Wold Kifle's Amharic explanations. `sup.py` adds small and irregular words. `meanings.py` packs the
   English meanings in `meanings-1.txt` and `meanings-2.txt`.
4. `align.py` finds which English words keep turning up beside each Ge'ez word. `build.py` joins everything and marks a
   meaning as confirmed when the verses or Wiktionary support it. `verify.py` lists meanings the verses do not support.
5. `emit.py` writes `geez.tsv`, `geez_verses.tsv` and the Ge'ez and Wiktionary words in `words.tsv`.
6. `forms_gz.py` writes the Ge'ez grammar tables. `review_rows.py` updates `docs/content-review.csv`.

`morph.py` conjugates verbs. `dictionary/GeezVerb.kt` does the same in the app, so change both together.
