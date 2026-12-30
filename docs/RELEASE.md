# Publishing HornLearn

## Before the first upload

- [ ] **App ID.** It is `com.aistudio.hornlearn.hlxqz` in `app/build.gradle.kts`. It can never change after the first upload, so change it
      now if you want your own name. Firebase must use the same ID.
- [ ] **Contact.** Google Play needs a contact email. Add it to `PRIVACY.md` too.
- [ ] **Privacy link.** The app opens `PRIVACY.md` on the `main` branch, so merge first and check that the link works.
- [ ] **Fluent readers.** `docs/content-review.csv` and `docs/grammar-review.csv`: rows marked "needs review". Tigrinya verbs first.
- [ ] **A real phone.** The tests cannot cover the microphone, speech, notifications, sign-in or the shrunk release build.
- [ ] **Firebase rules.** Run `firebase deploy --only firestore:rules`. The new rules reject impossible scores and unknown fields.

## Build

    keytool -genkeypair -v -keystore my-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
    export STORE_PASSWORD=... KEY_PASSWORD=...
    ./gradlew :app:bundleRelease

The file to upload is `app/build/outputs/bundle/release/app-release.aab`. Keep the key and its passwords safe and out of Git.
Without the passwords the build still works but is unsigned. Raise `versionCode` for every upload.

## Google Play

- New apps must target Android 16 (API 36). This one does. Native libraries are aligned for 16 KB pages.
- Personal developer accounts created after 13 November 2023 must run a closed test with at least 12 people for 14 days in a row.
- **Account deletion.** The app has it under Rankings. Give the privacy page as the web link.

Data safety answers, if the tutor and rankings are on:

| Data | Collected | Shared | Why | Optional |
|---|---|---|---|---|
| Name | Yes | No | Rankings | Yes |
| User ID | Yes | No | Rankings | Yes |
| App activity (XP, streak) | Yes | No | Rankings | Yes |
| Other user content (tutor messages) | Yes | No | Tutor | Yes |
| Audio | No: it stays on the phone | No | | |

Data is encrypted in transit and users can ask for deletion. If both features are off, the answer is that no data is collected.

## Store text

**Title (30 characters at most):** HornLearn: Amharic, Oromo +

**Short description (80 at most):** Learn Amharic, Tigrinya, Oromo, Somali and Ge'ez. Free, offline, no ads.

**Full description:**

Learn Amharic, Tigrinya, Afaan Oromoo, Somali and Ge'ez, the languages of Ethiopia, Eritrea and Somalia, from English or
from any of them.

- Short lessons with words, sentences and real conversation
- Grammar that makes sense: verbs in every person, now, past and negative
- An offline dictionary with thousands of words, searchable in fidel or Latin letters
- Short texts to read, translated line by line
- Learn to read and write fidel with your finger
- Words return for review just before you would forget them
- Mistakes never lock you out. No ads.

The app speaks your language too: Amharic, Tigrinya, Afaan Oromoo, Somali or English.

Screenshots: every test run saves them in `app/build/screens`.

Search on Google Play reads the title, the short description and the start of the full description most, so each names the
languages. People also search for "Afan Oromo", "Oromiffa", "Tigrigna" and "Ethiopian": add those spellings once, in the
full description, where they read naturally. Don't repeat words to stuff keywords; Play penalises it.
