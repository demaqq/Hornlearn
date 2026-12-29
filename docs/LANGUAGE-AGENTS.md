# Test agents for every language

Two kinds of agent test HornLearn's languages. Learner agents check that every lesson works. Reviewer agents check that the words are right.

## Learner agents (automatic, in the tests)

`app/src/test/java/com/example/course/LearnerAgentsTest.kt` plays every lesson of every course pair, 30 pairs (5 languages learned from 5 others, plus Ge'ez), through the real lesson engine. Two learners play each lesson: a beginner who misses about a third of the time, and an intermediate learner who rarely misses. Then it reviews everything the course taught, at three memory strengths. It fails if a learner would trip on anything:

- an answer printed above its own options, or a spelling hint that is the answer
- two options, or two match pairs, that read the same
- tiles that can't build the answer, or a spare tile that looks like an answer tile
- text in the wrong script for its language
- a lesson that never ends or scores nothing

The end of `app/src/test/java/com/example/WalkthroughTest.kt` does the same through the real screens. It finishes a word lesson and a sentence lesson in seven more courses, and saves pictures to `build/screens/courses`. It runs inside the main walkthrough because the app keeps one database per process, and a second screen test would leave it behind for the first.

**What the learner agents found (December 29, 2026):** about one word in eight is spelled the same in Amharic and Tigrinya (ሰላም, ስም, ጨው), and many are the same in Ge'ez too. For learners between these languages, "What does ሰላም mean?" showed ሰላም among the answers: 2,102 giveaway questions. Such words are now tested by ear when the app has a voice for them, and are otherwise only introduced. The same fix covers verb tables (ቤቱ in Ge'ez and Amharic) and the look-alike sound lessons. A Somali quiz also offered "Wiil" and "wiil" as two different answers. Options are now compared without case.

## Reviewer agents (run by Claude, results in docs)

For each living language, one agent reviewed the course as a careful fluent speaker would. The review covered the word bank, sentences, interface text, verb tables, grammar tips, reading texts and 600 dictionary entries. A second agent then checked each proposed fix on its own. A fix went into the app only when both agreed and at least one was highly confident. Everything else is in `docs/language-agents-review.csv` for a native speaker, with both reviewers' notes and an empty column for the speaker's verdict.

| Language | Problems found | Fixed in the app | Left for a speaker |
|---|---|---|---|
| Amharic | 110 | 46 | 64 |
| Tigrinya | 119 | 59, plus 63 dictionary spellings | 60 |
| Afaan Oromoo | 102 | 39 | 63 |
| Somali | 163 | 67 | 97 |

The second round found the lessons themselves almost clean. What remains is mostly in the 6,625-entry dictionary, of which only 600 entries per language were reviewed.

The 63 extra Tigrinya fixes were mechanical. Dictionary entries that began with Amharic አ were rewritten with Tigrinya ኣ (አብ → ኣብ). If an entry already had a ኣ spelling, the አ one was dropped. Their list is in the pull request, not the review sheet.

**None of this replaces a fluent speaker.** The reviewers are AI models. Some of their fixes may be wrong, though each fix in the app was checked twice.

## Running the reviewers again

`tools/agents/` holds the reviewer brief, the checker brief and two scripts:

1. `python3 -I tools/agents/extract.py . /tmp/content` writes one file per language. Set `DOFF=600` to review the next 300 dictionary entries.
2. Give each file to a reviewer with `REVIEW-BRIEF.md`, then the high and medium findings to a checker with `VERIFY-BRIEF.md`.
3. `python3 -I tools/agents/apply.py . REVIEWDIR` applies what both agreed on. It rewrites `docs/language-agents-review.csv`, so merge the sheet's open rows back in afterwards.

The second round is in `AGENT-ROUND-2.md`.
