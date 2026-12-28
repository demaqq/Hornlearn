package com.example.i18n

import androidx.compose.runtime.staticCompositionLocalOf

/** Interface text. The app speaks the learner's own language, not only English. */
data class AppStrings(
    val learn: String, val practice: String, val dictionary: String, val profile: String, val letters: String,
    val start: String, val next: String, val check: String, val done: String, val cancel: String,
    val correct: String, val notQuite: String, val answerIs: String, val comesBack: String,
    val meaning: String, val word: String, val listen: String, val match: String, val spell: String,
    val build: String, val newWord: String, val sound: String, val letter: String,
    val unit: String, val checkpoint: String, val culture: String,
    val goal: String, val minutesOf: String, val streak: String, val wordsMet: String, val wordsStrong: String,
    val review: String, val reviewNow: String, val nothingDue: String, val wordsDue: String,
    val lessonDone: String, val perfect: String, val accuracy: String, val minutes: String,
    val iSpeak: String, val iLearn: String, val dailyTime: String,
    val freezes: String, val freezeInfo: String, val getFreeze: String,
    val stories: String, val storiesInfo: String, val games: String, val gamesInfo: String,
    val tutor: String, val tutorInfo: String, val rankings: String, val rankingsInfo: String, val lettersInfo: String,
    val theme: String, val system: String, val light: String, val dark: String,
    val leaveTitle: String, val leaveBody: String, val stay: String, val leave: String,
    val report: String, val relatives: String, val sameWord: String,
    val approxVoice: String, val noVoice: String, val badges: String, val languages: String,
    val timeUp: String, val score: String, val best: String, val playAgain: String
)

private val english = AppStrings(
    learn = "Learn", practice = "Practice", dictionary = "Dictionary", profile = "Profile", letters = "Fidel letters",
    start = "Start", next = "Continue", check = "Check", done = "Done", cancel = "Cancel",
    correct = "Correct", notQuite = "Not quite", answerIs = "Answer", comesBack = "You'll see this again before the lesson ends.",
    meaning = "What does this mean?", word = "How do you say this?", listen = "Tap what you hear",
    match = "Match the pairs", spell = "Spell it", build = "Build the sentence", newWord = "New word",
    sound = "Which sound is this?", letter = "Which letter makes this sound?",
    unit = "Unit", checkpoint = "Checkpoint", culture = "Grammar and culture",
    goal = "Today's goal", minutesOf = "%1\$d of %2\$d min", streak = "Day streak", wordsMet = "Words met", wordsStrong = "Strong words",
    review = "Review", reviewNow = "Review now", nothingDue = "Nothing to review right now. Words return just before you'd forget them.",
    wordsDue = "%d words ready to review",
    lessonDone = "Lesson complete", perfect = "No mistakes!", accuracy = "Right first time", minutes = "min",
    iSpeak = "I speak", iLearn = "I want to learn", dailyTime = "Time per day",
    freezes = "Streak freezes", freezeInfo = "A freeze keeps your streak safe on a day you miss.", getFreeze = "Get one for 50 gems",
    stories = "Stories and dialogues", storiesInfo = "Read, listen, and explore grammar and proverbs",
    games = "Quick games", gamesInfo = "One minute against the clock", tutor = "AI tutor", tutorInfo = "Ask about grammar or practise a chat",
    rankings = "Rankings", rankingsInfo = "Compare XP with other learners", lettersInfo = "Learn to read the script, three families at a time",
    theme = "Theme", system = "System", light = "Light", dark = "Dark",
    leaveTitle = "Leave this lesson?", leaveBody = "Your answers so far won't be saved.", stay = "Keep going", leave = "Leave",
    report = "Report a mistake", relatives = "Also in", sameWord = "Same word in your language",
    approxVoice = "This phone has no voice for this language, so a similar one is used.",
    noVoice = "This phone has no voice for this language. Add one in text-to-speech settings.",
    badges = "Badges", languages = "Languages", timeUp = "Time's up", score = "Score", best = "Best", playAgain = "Play again"
)

private val amharic = AppStrings(
    learn = "ተማር", practice = "ልምምድ", dictionary = "መዝገበ ቃላት", profile = "መገለጫ", letters = "ፊደላት",
    start = "ጀምር", next = "ቀጥል", check = "አረጋግጥ", done = "ጨርስ", cancel = "ተው",
    correct = "ትክክል", notQuite = "ትክክል አይደለም", answerIs = "መልሱ", comesBack = "ትምህርቱ ከማለቁ በፊት ይህ ጥያቄ ተመልሶ ይመጣል።",
    meaning = "ይህ ምን ማለት ነው?", word = "ይህ እንዴት ይባላል?", listen = "የሰማኸውን ምረጥ",
    match = "ጥንዶቹን አዛምድ", spell = "ቃሉን ጻፍ", build = "ዓረፍተ ነገሩን አስተካክል", newWord = "አዲስ ቃል",
    sound = "ይህ የየትኛው ድምፅ ነው?", letter = "ይህን ድምፅ የሚሰጠው ፊደል የቱ ነው?",
    unit = "ክፍል", checkpoint = "ፈተና", culture = "ሰዋስውና ባህል",
    goal = "የዛሬ ግብ", minutesOf = "%1\$d ከ%2\$d ደቂቃ", streak = "ተከታታይ ቀናት", wordsMet = "የተማርካቸው ቃላት", wordsStrong = "የጸኑ ቃላት",
    review = "ክለሳ", reviewNow = "አሁን ከልስ", nothingDue = "አሁን የሚከለስ ቃል የለም። ቃላት ልትረሳቸው ስትል ተመልሰው ይመጣሉ።",
    wordsDue = "%d ቃላት ለክለሳ ዝግጁ ናቸው",
    lessonDone = "ትምህርቱ ተጠናቋል", perfect = "ያለ ምንም ስህተት!", accuracy = "በመጀመሪያ ሙከራ ትክክል", minutes = "ደቂቃ",
    iSpeak = "የምናገረው", iLearn = "መማር የምፈልገው", dailyTime = "በቀን የምማርበት ጊዜ",
    freezes = "የቀን መጠበቂያ", freezeInfo = "አንድ ቀን ቢያመልጥህ ተከታታይ ቀናትህን ይጠብቃል።", getFreeze = "በ50 ዕንቁ አንድ ውሰድ",
    stories = "ታሪኮችና ንግግሮች", storiesInfo = "አንብብ፣ አዳምጥ፣ ሰዋስውና ምሳሌያዊ ንግግር ተማር",
    games = "ፈጣን ጨዋታዎች", gamesInfo = "አንድ ደቂቃ ከሰዓት ጋር", tutor = "የAI አስተማሪ", tutorInfo = "ስለ ሰዋስው ጠይቅ ወይም ውይይት ተለማመድ",
    rankings = "ደረጃ", rankingsInfo = "ነጥብህን ከሌሎች ተማሪዎች ጋር አወዳድር", lettersInfo = "ፊደል ማንበብ ተማር፣ ሦስት ሦስት ቤተሰብ በአንድ ጊዜ",
    theme = "ገጽታ", system = "እንደ ስልኩ", light = "ብሩህ", dark = "ጨለማ",
    leaveTitle = "ትምህርቱን ታቋርጣለህ?", leaveBody = "እስካሁን የመለስካቸው አይቀመጡም።", stay = "ቀጥል", leave = "አቋርጥ",
    report = "ስህተት ጠቁም", relatives = "በሌሎች ቋንቋዎች", sameWord = "በቋንቋህም ተመሳሳይ ቃል ነው",
    approxVoice = "ስልክህ የዚህ ቋንቋ ድምፅ ስለሌለው ተቀራራቢ ድምፅ ተጠቅመናል።",
    noVoice = "ስልክህ የዚህ ቋንቋ ድምፅ የለውም። በስልኩ የንባብ ድምፅ ቅንብር ውስጥ ጨምር።",
    badges = "ሽልማቶች", languages = "ቋንቋዎች", timeUp = "ጊዜው አልቋል", score = "ነጥብ", best = "ከፍተኛ", playAgain = "እንደገና ተጫወት"
)

private val oromo = AppStrings(
    learn = "Baradhu", practice = "Shaakala", dictionary = "Galmee", profile = "Ibsa koo", letters = "Qubee Fidal",
    start = "Jalqabi", next = "Itti fufi", check = "Mirkaneessi", done = "Xumuri", cancel = "Dhiisi",
    correct = "Sirrii dha", notQuite = "Sirrii miti", answerIs = "Deebiin", comesBack = "Barnoonni osoo hin xumuramin gaaffiin kun deebi'ee dhufa.",
    meaning = "Kun maal jechuu dha?", word = "Kun akkamitti jedhama?", listen = "Waan dhageesse filadhu",
    match = "Walitti firoomsi", spell = "Jecha barreessi", build = "Hima ijaari", newWord = "Jecha haaraa",
    sound = "Kun sagalee kami?", letter = "Sagalee kana qubee kamtu kenna?",
    unit = "Boqonnaa", checkpoint = "Qormaata", culture = "Seerlugaa fi aadaa",
    goal = "Galma har'aa", minutesOf = "Daqiiqaa %2\$d keessaa %1\$d", streak = "Guyyoota walitti aanan", wordsMet = "Jechoota baratte", wordsStrong = "Jechoota cimoo",
    review = "Irra deebii", reviewNow = "Amma irra deebi'i", nothingDue = "Amma kan irra deebi'amu hin jiru. Jechoonni osoo ati hin dagatin deebi'u.",
    wordsDue = "Jechoonni %d irra deebiif qophaa'aniiru",
    lessonDone = "Barnoonni xumurameera", perfect = "Dogoggora tokko malee!", accuracy = "Yaalii jalqabaatiin sirrii", minutes = "daqiiqaa",
    iSpeak = "Afaan ani dubbadhu", iLearn = "Afaan barachuu barbaadu", dailyTime = "Yeroo guyyaatti",
    freezes = "Eegduu guyyaa", freezeInfo = "Yoo guyyaa tokko dabarsite lakkoofsa guyyootaa kee ni eega.", getFreeze = "Gemii 50n tokko fudhadhu",
    stories = "Seenaa fi haasaa", storiesInfo = "Dubbisi, dhaggeeffadhu, seerlugaa fi oduu durii baradhu",
    games = "Tapha saffisaa", gamesInfo = "Daqiiqaa tokko keessatti", tutor = "Barsiisaa AI", tutorInfo = "Waa'ee seerlugaa gaafadhu yookaan haasaa shaakali",
    rankings = "Sadarkaa", rankingsInfo = "XP kee barattoota biroo waliin wal bira qabi", lettersInfo = "Fidal dubbisuu baradhu, yeroo tokkotti maatii sadii",
    theme = "Bifa", system = "Akka bilbilaa", light = "Ifa", dark = "Dukkana",
    leaveTitle = "Barnoota kana dhiistaa?", leaveBody = "Deebiin kee hanga ammaa hin olka'amu.", stay = "Itti fufi", leave = "Dhiisi",
    report = "Dogoggora gabaasi", relatives = "Afaanota biroon", sameWord = "Afaan kee keessattis jecha wal fakkaata",
    approxVoice = "Bilbilli kee sagalee afaan kanaa hin qabu, kanaafuu sagalee itti dhihaatu fayyadamna.",
    noVoice = "Bilbilli kee sagalee afaan kanaa hin qabu. Qindaa'ina dubbisa barreeffamaa keessatti dabali.",
    badges = "Badhaasa", languages = "Afaanota", timeUp = "Yeroon dhumeera", score = "Qabxii", best = "Ol'aanaa", playAgain = "Irra deebi'ii taphadhu"
)

private val tigrinya = AppStrings(
    learn = "ተማሃር", practice = "ልምምድ", dictionary = "መዝገበ ቃላት", profile = "መግለጺ", letters = "ፊደላት",
    start = "ጀምር", next = "ቀጽል", check = "ኣረጋግጽ", done = "ወድእ", cancel = "ግደፍ",
    correct = "ቅኑዕ", notQuite = "ቅኑዕ ኣይኮነን", answerIs = "መልሲ", comesBack = "እቲ ትምህርቲ ቅድሚ ምውድኡ እዚ ሕቶ ተመሊሱ ክመጽእ እዩ።",
    meaning = "እዚ እንታይ ማለት እዩ?", word = "እዚ ከመይ ይበሃል?", listen = "ዝሰማዕካዮ ምረጽ",
    match = "መጻምድቲ ኣዛምድ", spell = "ነቲ ቃል ጽሓፎ", build = "ምሉእ ሓሳብ ስራሕ", newWord = "ሓድሽ ቃል",
    sound = "እዚ ኣየናይ ድምጺ እዩ?", letter = "ነዚ ድምጺ ዝህብ ፊደል ኣየናይ እዩ?",
    unit = "ክፍሊ", checkpoint = "ፈተና", culture = "ሰዋስውን ባህልን",
    goal = "ናይ ሎሚ ዕላማ", minutesOf = "%1\$d ካብ %2\$d ደቒቕ", streak = "ተኸታተልቲ መዓልታት", wordsMet = "ዝተማህርካዮም ቃላት", wordsStrong = "ዝጸንዑ ቃላት",
    review = "ክለሳ", reviewNow = "ሕጂ ከልስ", nothingDue = "ሕጂ ዝኽለስ ቃል የለን። ቃላት ቅድሚ ምርሳዕካ ተመሊሶም ይመጹ።",
    wordsDue = "%d ቃላት ንክለሳ ድሉዋት እዮም",
    lessonDone = "ትምህርቲ ተዛዚሙ", perfect = "ብዘይ ጌጋ!", accuracy = "ብቐዳማይ ፈተነ ቅኑዕ", minutes = "ደቒቕ",
    iSpeak = "ዝዛረቦ ቋንቋ", iLearn = "ክመሃሮ ዝደሊ", dailyTime = "ግዜ ኣብ መዓልቲ",
    freezes = "መከላኸሊ መዓልቲ", freezeInfo = "ሓንቲ መዓልቲ እንተሓሊፋትካ ተኸታታሊ መዓልታትካ ይሕልወልካ።", getFreeze = "ብ50 ዕንቊ ሓደ ውሰድ",
    stories = "ዛንታታትን ዝርርባትን", storiesInfo = "ኣንብብ፣ ስማዕ፣ ሰዋስውን ምሳሌታትን ተማሃር",
    games = "ቅልጡፍ ጸወታታት", gamesInfo = "ሓንቲ ደቒቕ ምስ ሰዓት", tutor = "ናይ AI መምህር", tutorInfo = "ብዛዕባ ሰዋስው ሕተት ወይ ዝርርብ ተለማመድ",
    rankings = "ደረጃ", rankingsInfo = "ነጥብኻ ምስ ካልኦት ተማሃሮ ኣወዳድር", lettersInfo = "ፊደል ምንባብ ተማሃር፣ ሰለስተ ስድራ ብሓደ ግዜ",
    theme = "መልክዕ", system = "ከም ተሌፎን", light = "ብሩህ", dark = "ጸልማት",
    leaveTitle = "ነዚ ትምህርቲ ተቋርጾ ዲኻ?", leaveBody = "ክሳብ ሕጂ ዝመለስካዮ ኣይክዕቀብን እዩ።", stay = "ቀጽል", leave = "ኣቋርጽ",
    report = "ጌጋ ሓብር", relatives = "ብኻልኦት ቋንቋታት", sameWord = "ኣብ ቋንቋኻ እውን ሓደ ዓይነት ቃል እዩ",
    approxVoice = "ተሌፎንካ ናይዚ ቋንቋ ድምጺ ስለዘይብሉ ዝቀራረብ ድምጺ ንጥቀም።",
    noVoice = "ተሌፎንካ ናይዚ ቋንቋ ድምጺ የብሉን። ኣብ ቅጥዒ ድምጺ ንባብ ወስኽ።",
    badges = "ሽልማታት", languages = "ቋንቋታት", timeUp = "ግዜ ተወዲኡ", score = "ነጥቢ", best = "ዝለዓለ", playAgain = "እንደገና ተጻወት"
)

private val somali = AppStrings(
    learn = "Baro", practice = "Tababar", dictionary = "Qaamuus", profile = "Astaanta", letters = "Xarfaha Fidel",
    start = "Bilow", next = "Sii wad", check = "Hubi", done = "Dhammee", cancel = "Jooji",
    correct = "Waa sax", notQuite = "Sax ma aha", answerIs = "Jawaabtu waa", comesBack = "Su'aashani way soo noqon doontaa ka hor inta casharku dhammaan.",
    meaning = "Maxay tani ka dhigan tahay?", word = "Sidee loo yiraahdaa?", listen = "Dooro waxaad maqasho",
    match = "Isku aadi lammaanaha", spell = "Qor erayga", build = "Dhis weedha", newWord = "Eray cusub",
    sound = "Waa codkee?", letter = "Xarafkee ayaa codkan leh?",
    unit = "Qaybta", checkpoint = "Imtixaan", culture = "Naxwe iyo dhaqan",
    goal = "Hadafka maanta", minutesOf = "%1\$d ka mid ah %2\$d daqiiqo", streak = "Maalmo isku xiga", wordsMet = "Erayada aad baratay", wordsStrong = "Erayo adag",
    review = "Dib u eegis", reviewNow = "Hadda dib u eeg", nothingDue = "Hadda wax dib loo eego ma jiraan. Erayadu way soo noqdaan ka hor intaadan hilmaamin.",
    wordsDue = "%d eray ayaa diyaar u ah dib u eegis",
    lessonDone = "Casharka waa dhammaaday", perfect = "Khalad la'aan!", accuracy = "Sax markii ugu horreysay", minutes = "daqiiqo",
    iSpeak = "Waxaan ku hadlaa", iLearn = "Waxaan rabaa inaan barto", dailyTime = "Waqtiga maalintii",
    freezes = "Badbaadada maalmaha", freezeInfo = "Haddii maalin kaa dhaafto, tirada maalmahaaga way ilaalisaa.", getFreeze = "Mid ku qaado 50 dheeman",
    stories = "Sheekooyin iyo wadahadal", storiesInfo = "Akhri, dhageyso, baro naxwaha iyo maahmaahyada",
    games = "Ciyaaro degdeg ah", gamesInfo = "Hal daqiiqo oo tartan ah", tutor = "Macallinka AI", tutorInfo = "Weydii naxwaha ama ku tababar wadahadal",
    rankings = "Kala horreynta", rankingsInfo = "XP-gaaga la barbar dhig ardayda kale", lettersInfo = "Baro akhrinta Fidel, saddex qoys markiiba",
    theme = "Muuqaalka", system = "Sida taleefanka", light = "Iftiin", dark = "Mugdi",
    leaveTitle = "Ma ka baxaysaa casharkan?", leaveBody = "Jawaabahaaga ilaa hadda lama kaydin doono.", stay = "Sii wad", leave = "Ka bax",
    report = "Soo sheeg khalad", relatives = "Luqadaha kale", sameWord = "Waa isla erayga luqaddaada",
    approxVoice = "Taleefankaagu ma laha codka luqaddan, sidaa darteed cod u dhow ayaa la isticmaalay.",
    noVoice = "Taleefankaagu ma laha codka luqaddan. Ku dar dejinta akhriska qoraalka.",
    badges = "Abaalmarino", languages = "Luqado", timeUp = "Waqtigu waa dhammaaday", score = "Dhibco", best = "Ugu sarreysay", playAgain = "Mar kale ciyaar"
)

fun stringsFor(languageId: String): AppStrings = when (languageId) {
    "amharic", "geez" -> amharic
    "oromifa" -> oromo
    "tigrinya" -> tigrinya
    "somali" -> somali
    else -> english
}

val LocalStrings = staticCompositionLocalOf { english }
