# Second agent round, December 30, 2026

Ten agents tested the app: seven the languages, one the library, one the screens and one the code. Four more checked the language fixes again. This lists what is still open.

## Code

- **LessonViewModel.kt:43-51**: If Android closes the app in the background, a lesson in progress starts again from the first card. Fix: Save the random seed, the lesson id and the answers given in SavedStateHandle, then rebuild the lesson and replay them.
- **Fsrs.kt:35,48,67-70**: Words reviewed while the phone's date was years ahead do not come back after the date is corrected. Fix: When loading reviews, treat lastReview later than now as now and set due from the stability.
- **Exercise.kt:391-395**: Words spelled the same in both languages are never put into review on a phone without a voice for the language. Fix: Record such words as met when their card is shown, with a GOOD first review.

## Screens

- Lesson tips and grammar notes are in English for Oromo, Somali and Tigrinya speakers. Fix: Add oromifa, somali and tigrinya text to Tip and to the notes map; look it up by nativeId in forTopic/forUnit. Until translated, return null for those languages so ExerciseFactory adds no Exercise.Tip and GrammarScreen shows no note.
- The whole 'Grammar and culture' unit is English whatever language the learner speaks. Fix: Give cultureLessons a nativeId parameter and return emptyList() unless it is 'english'; update both callers (MainViewModel.culture, combined with _nativeLanguage, and LessonViewModel.load). LearnScreen already hides an empty culture unit. Translate later.
- 'Dialogues and proverbs' and 'Ge'ez library' are almost entirely hard-coded English for every non-English speaker. Fix: In MainActivity's PracticeScreen call, pass showStories only when native.id == 'english', and gate the open_library row in PracticeScreen the same way. Then move the literals in both files into AppStrings.
- At 200% font size the dialogue card breaks: the '+35 XP' label is squeezed to one character per line and leaves a large blank area. Fix: Wrap the location chip in Modifier.weight(1f, fill = false) and set maxLines = 1, softWrap = false on the XP text, or use a FlowRow.
- Dark theme: green text in the two legacy screens is dim because the light-theme green is hard-coded. Fix: Replace HornEmerald used as text or icon colour with MaterialTheme.colorScheme.primary.
- Language colours used for headings are unreadable on white for three courses. Fix: Use MaterialTheme.colorScheme.primary for text and buttons in this file; keep langColor for decoration.
- Badges are English for Oromo, Somali and Tigrinya speakers, and Amharic speakers are never told how to earn one. Fix: Move badge titles and descriptions into AppStrings keyed by badge id and always show the description.
- A learner who cannot draw on the screen cannot get past a letter-tracing exercise. Fix: Add a 'Skip' TextButton in TraceBody. Handle it as ungraded in LessonSession so it neither fails the learner nor repeats.
- A failed tracing gets 'Not quite' with no reason. Matching has the same gap. Fix: In Footer add a hint for Trace ('Cover the whole grey shape') and, for Match, 'All matched, with a few slips'.
- Whole sentences are introduced as 'New word'. Fix: Add AppStrings.newSentence and choose it when the concept is a sentence.
- Gems, lesson stars and week marks have no spoken meaning. Fix: Add a gems label to the icon, a stateDescription '3 of 3 stars' on the star Row and one contentDescription on WeekDots.
- Two of four tab names are cut at 200% font size. Fix: Cap the label's font scale at about 1.3 in BottomTabs, or let it wrap to two lines.
- The picture for 'To me, with me' shows as a blank plus a brown square. Fix: Use the plain handshake without the skin tone, here and in the WordBank files.
- The setup note sends Oromo speakers to a tab name that does not exist. Fix: Build the sentence with the profile string from AppStrings instead of a typed name.

## Ge'ez, for a teacher

- conjugator ብህለ past አነ: ብሀልኩ → እቤ. Besides the ክህለ fault (regular would be ብህልኩ), this verb's past is really supplied by ይቤ: እቤ ትቤ ትቤሊ ይቤ ትቤ ንቤ ትቤሉ ትቤላ ይቤሉ ይቤላ; a learner should be given those.
- wordbank describe2.w6 geez: ሠናይት → ላሕይ. ሠናይት is only the feminine of ሠናይ, already taught as 'good'; every other describing word in the list is masculine, and ላሕይ says 'beautiful' itself.
- wordbank more.w4 geez: ጽልመት → ጽሉም. ጽልመት is the noun 'darkness' (so glossed in the app's dictionary); the describing word is ጽሉም. Leave it if the noun is meant, as in the Amharic column.
- forms be.not row all persons: አነ~ኢኮንኩ / አንተ~ኢኮንከ / አንቲ~ኢኮንኪ / ውእቱ~ኢኮነ / ይእቲ~ኢኮነት / ንሕነ~ኢኮነ / አንትሙ~ኢኮንክሙ / እሙንቱ~ኢኮኑ → ?. The English says 'am not a student' but the Ge'ez only 'am not': no word for student. Add one, or show Ge'ez learners 'I am not'.

## Library, for a speaker

- IdiomsAndProverbsRepository.kt:60: ባቄላ ጠብሱ አጃውንም ቆሉ / እንግዲህ ወዲያማ በወፍጮ አትማሉ። → ?. No source found; the 'corrupt magistrates' reading needs a speaker's confirmation.
- IdiomsAndProverbsRepository.kt:123: ካለፈው አይቆጩም ካለው አይሰስቱም። → ላለፈው አይቆጩም፣ ያለውን አይሰስቱም።. ከ- looks wrong with both verbs; ask a speaker for the usual wording.
- IdiomsAndProverbsRepository.kt:246: እግሩ ቀለለ → ?. I could not confirm this means 'a frequent visitor'.
- IdiomsAndProverbsRepository.kt:417: Far kaliya fool ma dhaqdo. → Far keliya fool ma dhaqdo.. Both spellings occur in the app's own data; keliya is common in print. Line 418 repeats it.
- IdiomsAndProverbsRepository.kt:428: Nin geel ku jira geel baa lagu yaqaan. → ?. Not found in the sources I checked; ask a speaker.

Open points for Amharic, Tigrinya, Afaan Oromoo and Somali are in `language-agents-review.csv`.
