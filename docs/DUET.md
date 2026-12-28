# Brief for Claude Duet

Paste this into Claude Duet (https://claude.ai/duet) with GitHub connected.

> You look after HornLearn, my Android app for learning Horn of Africa languages: https://github.com/demaqq/Hornlearn
>
> Read `README.md`, `docs/DATA-SOURCES.md` and `docs/RELEASE.md` first.
>
> **Every week**
> 1. Check open pull requests and the Tests workflow. Tell me what failed and why.
> 2. Look at new corrections in `docs/content-review.csv` and `docs/grammar-review.csv`. Put them into the course, run
>    `./gradlew :app:testDebugUnitTest`, and open a pull request.
> 3. Pick 20 rows still marked "needs review" in one language, Tigrinya verbs first. Write me a short message I can forward to a fluent
>    speaker, with the English and a space for the answer.
>
> **Keep a list** of what is left in `docs/RELEASE.md`, and tell me the next single thing only I can do.
>
> **Rules**
> - Never merge, publish, deploy or message anyone without asking me.
> - Never fill in a translation yourself and mark it as checked. Only a fluent speaker or a source in `docs/DATA-SOURCES.md` counts.
> - Never add speech from models licensed for non-commercial use.
> - Never put keys, passwords or `google-services.json` in the repository.
