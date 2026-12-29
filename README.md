# HornLearn

An Android app for learning Amharic, Tigrinya, Afaan Oromoo, Somali, Ge'ez and English. Any of them can be learned from any of the
five living languages, and the app speaks the learner's language throughout the main screens.

## Run it

Open the folder in Android Studio and press Run, or:

    ./gradlew :app:assembleDebug
    ./gradlew :app:testDebugUnitTest      # also saves pictures of every screen to app/build/screens

The course works offline and needs no keys. To switch on the AI tutor, Google sign-in and rankings:

1. Add `google-services.json` from the Firebase console to `app/`.
2. In the console, open **AI Logic** and choose the Gemini Developer API. The key stays on Google's servers.
3. Open **App Check** and register the app with Play Integrity. For debug builds, register the token printed in Logcat.

## Add voices

1. In the app: Profile, Voice studio. Record, then **Share recordings**.
2. `tools/add_voices.sh hornlearn-voices-tigrinya.zip` puts them in the app for everyone.

Recordings are used first. Words without one use the phone's own voice, or stay silent if it has none.

## Change the course

Words and sentences are plain rows in `course/WordBank.kt`, `WordBankExtra.kt`, `WordBankMore.kt` and `WordBankGeez.kt`. After an edit, run
`tools/content/fetch_sources.sh` once and then `tools/content/check_translations.py` to refresh `docs/content-review.csv`.

Verb tables, the dictionary and reading texts are plain text files in `app/src/main/assets`. `tools/content/dictionary` rebuilds them, and `tools/content/geez` the Ge'ez ones.
To publish the app, follow [docs/RELEASE.md](docs/RELEASE.md).

| Folder | What it does |
|---|---|
| `course/` | Words, sounds, lesson generation, review schedule (FSRS-5), Fidel, streaks, verb tables, reading. No Android code |
| `dictionary/` | The offline dictionary and its search |
| `data/` | Database and progress |
| `ui/` | Screens |
| `i18n/` | Interface text in five languages |
| `ai/` | Tutor |
