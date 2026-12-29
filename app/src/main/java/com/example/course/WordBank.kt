package com.example.course

/** One meaning, expressed in every language of the app. */
data class Concept(val id: String, val emoji: String, val text: Map<String, String>) {
    fun inLanguage(languageId: String): String? = text[languageId]?.let { Spelling.show(languageId, it) }
}

data class Topic(
    val id: String,
    val emoji: String,
    val title: Map<String, String>,
    val words: List<Concept>,
    val sentences: List<Concept>,
    /** Set when only learners of one language see the topic. */
    val only: String? = null
)

/**
 * The shared word bank. Any language can be learned from any other because every row holds all of them.
 * An empty column means the word is not taught in that language.
 *
 * docs/content-review.csv shows which human source supports each translation. Cells marked "needs review"
 * have none yet and should be signed off by a fluent speaker before release.
 * Gendered phrases use the form said to one man.
 */
object WordBank {
    private val COLUMNS = listOf("english", "amharic", "tigrinya", "oromifa", "somali", "geez")

    private fun row(topic: String, n: Int, line: String): Concept {
        val cells = line.split('|').map { it.trim() }
        require(cells.size == 7) { "Bad row in $topic: $line" }
        return Concept("$topic.$n", cells[0], COLUMNS.zip(cells.drop(1)).filter { it.second.isNotEmpty() }.toMap())
    }

    internal fun topic(id: String, emoji: String, title: String, words: String, sentences: String = "", only: String? = null): Topic {
        fun rows(kind: String, block: String) =
            block.trim().lines().filter { it.isNotBlank() }.mapIndexed { i, l -> row("$id$kind", i, l) }
        return Topic(id, emoji, COLUMNS.zip(title.split('|').map { it.trim() }).toMap(), rows("", words), rows("s", sentences), only)
    }

    private val core: List<Topic> = listOf(
        topic("greet", "👋", "Greetings|ሰላምታ|ሰላምታ|Nagaa gaafachuu|Salaanta", """
            👋|hello|ሰላም|ሰላም|Akkam|Nabad|ሰላም
            🙂|how are you?|እንዴት ነህ?|ከመይ ኣለኻ?|Akkam jirta?|Sidee tahay?|
            🌅|good morning|እንደምን አደርክ|ከመይ ሓዲርካ|Akkam bulte|Subax wanaagsan|
            🙏|thank you|አመሰግናለሁ|የቐንየለይ|Galatoomi|Mahadsanid|
            🤲|please|እባክህ|በጃኻ|Maaloo|Fadlan|
            😔|sorry|ይቅርታ|ይቕሬታ|Dhiifama|Raalli noqo|
            ✅|yes|አዎ|እወ|Eeyyee|Haa|እወ
            ❌|no|አይ|ኣይፋልን|Lakki|Maya|አልቦ
            🚶|goodbye|ደህና ሁን|ደሓን ኩን|Nagaatti|Nabad gelyo|
        """),
        topic("people", "🧑🏾", "People|ሰዎች|ሰባት|Namoota|Dadka", """
            🙋🏾|I|እኔ|ኣነ|Ani|Aniga|አነ
            🫵🏾|you|አንተ|ንስኻ|Ati|Adiga|አንተ
            👨🏾|he|እሱ|ንሱ|Inni|Isaga|ውእቱ
            👩🏾|she|እሷ|ንሳ|Isheen|Iyada|ይእቲ
            👥|we|እኛ|ንሕና|Nuti|Annaga|ንሕነ
            🏷️|name|ስም|ስም|Maqaa|Magac|ስም
            🤝🏾|friend|ጓደኛ|ዓርኪ|Hiriyaa|Saaxiib|ዐርክ
            🧍🏾|person|ሰው|ሰብ|Nama|Qof|ሰብእ
        """, """
            🏷️|What is your name?|ስምህ ማን ነው?|ስምካ መን እዩ?|Maqaan kee eenyu?|Magacaagu waa maxay?|
            🙋🏾|My name is Hana.|ስሜ ሃና ነው።|ስመይ ሃና እዩ።|Maqaan koo Hanaa dha.|Magacaygu waa Hana.|
            🤝🏾|He is my friend.|እሱ ጓደኛዬ ነው።|ንሱ ዓርከይ እዩ።|Inni hiriyaa koo ti.|Isagu waa saaxiibkay.|
        """),
        topic("family", "👨‍👩‍👧", "Family|ቤተሰብ|ስድራቤት|Maatii|Qoyska", """
            🤱🏾|mother|እናት|ኣደ|Haadha|Hooyo|እም
            👨🏾‍🦱|father|አባት|ኣቦ|Abbaa|Aabbe|አብ
            👦🏾|brother|ወንድም|ሓው|Obboleessa|Walaal|እኁ
            👧🏾|sister|እህት|ሓፍቲ|Obboleettii|Walaasha|እኅት
            🧒🏾|child|ልጅ|ቆልዓ|Mucaa|Cunug|ሕፃን
            🧔🏾|man|ወንድ|ሰብኣይ|Dhiira|Nin|ብእሲ
            👩🏾|woman|ሴት|ሰበይቲ|Dubartii|Naag|ብእሲት
            👨‍👩‍👧|family|ቤተሰብ|ስድራቤት|Maatii|Qoys|
        """, """
            🤱🏾|This is my mother.|ይህች እናቴ ናት።|እዚኣ ኣደይ እያ።|Tun haadha koo ti.|Tani waa hooyaday.|
            👦🏾|I have a brother.|ወንድም አለኝ።|ሓው ኣሎኒ።|Ani obboleessa qaba.|Walaal baan leeyahay.|
            👧🏾|She is my sister.|እሷ እህቴ ናት።|ንሳ ሓፍተይ እያ።|Isheen obboleettii koo ti.|Iyadu waa walaashay.|
        """),
        topic("food", "☕", "Food and drink|ምግብና መጠጥ|መግብን መስተን|Nyaataa fi dhugaatii|Cunto iyo cabitaan", """
            💧|water|ውሃ|ማይ|Bishaan|Biyo|ማይ
            ☕|coffee|ቡና|ቡን|Buna|Qaxwo|
            🫖|tea|ሻይ|ሻሂ|Shaayii|Shaah|
            🍞|bread|ዳቦ|ባኒ|Daabboo|Rooti|ኅብስት
            🥛|milk|ወተት|ጸባ|Aannan|Caano|ሐሊብ
            🥩|meat|ሥጋ|ስጋ|Foon|Hilib|ሥጋ
            🥚|egg|እንቁላል|እንቋቑሖ|Hanqaaquu|Ukun|አንቆቅሖ
            🧂|salt|ጨው|ጨው|Ashaboo|Cusbo|ጼው
        """, """
            💧|I want water.|ውሃ እፈልጋለሁ።|ማይ እደሊ ኣለኹ።|Ani bishaan nan barbaada.|Biyo ayaan rabaa.|
            ☕|I drink coffee.|ቡና እጠጣለሁ።|ቡን እሰቲ።|Ani buna nan dhuga.|Qaxwo ayaan cabbaa.|
            🍞|She eats bread.|እሷ ዳቦ ትበላለች።|ንሳ ባኒ ትበልዕ።|Isheen daabboo nyaatti.|Iyadu rooti ayay cuntaa.|
        """),
        topic("numbers", "🔢", "Numbers|ቁጥሮች|ቁጽርታት|Lakkoofsa|Tirooyinka", """
            1️⃣|one|አንድ|ሓደ|Tokko|Kow|አሐዱ
            2️⃣|two|ሁለት|ክልተ|Lama|Laba|ክልኤቱ
            3️⃣|three|ሦስት|ሰለስተ|Sadii|Saddex|ሠለስቱ
            4️⃣|four|አራት|ኣርባዕተ|Afur|Afar|አርባዕቱ
            5️⃣|five|አምስት|ሓሙሽተ|Shan|Shan|ኀምስቱ
            6️⃣|six|ስድስት|ሽዱሽተ|Jaha|Lix|ስድስቱ
            7️⃣|seven|ሰባት|ሸውዓተ|Torba|Toddoba|ሰብዐቱ
            8️⃣|eight|ስምንት|ሸሞንተ|Saddeet|Siddeed|ሰመንቱ
            9️⃣|nine|ዘጠኝ|ትሽዓተ|Sagal|Sagaal|ተስዐቱ
            🔟|ten|አሥር|ዓሰርተ|Kudhan|Toban|ዐሠርቱ
        """, """
            🧒🏾|I have two children.|ሁለት ልጆች አሉኝ።|ክልተ ደቂ ኣለዉኒ።|Ani ijoollee lama qaba.|Laba carruur ah baan leeyahay.|
            🏷️|How much is this?|ይህ ስንት ነው?|እዚ ክንደይ እዩ?|Kun meeqa?|Kani waa immisa?|
            ☕|Three coffees, please.|ሦስት ቡና እባክህ።|ሰለስተ ቡን በጃኻ።|Buna sadii maaloo.|Saddex qaxwo fadlan.|
        """),
        topic("home", "🏠", "At home|በቤት ውስጥ|ኣብ ገዛ|Mana keessa|Guriga", """
            🏠|house|ቤት|ገዛ|Mana|Guri|ቤት
            🚪|door|በር|ማዕጾ|Balbala|Albaab|ኆኅት
            📖|book|መጽሐፍ|መጽሓፍ|Kitaaba|Buug|መጽሐፍ
            🍽️|table|ጠረጴዛ|ጣውላ|Minjaala|Miis|ማእድ
            🪑|chair|ወንበር|መንበር|Teessoo|Kursi|መንበር
            🛏️|bed|አልጋ|ዓራት|Siree|Sariir|ዐራት
            🔑|key|ቁልፍ|መፍትሕ|Furtuu|Fure|መርኆ
            📱|phone|ስልክ|ስልኪ|Bilbila|Telefoon|
        """, """
            📖|The book is new.|መጽሐፉ አዲስ ነው።|እቲ መጽሓፍ ሓድሽ እዩ።|Kitaabni haaraa dha.|Buuggu waa cusub yahay.|
            🏠|The house is big.|ቤቱ ትልቅ ነው።|እታ ገዛ ዓባይ እያ።|Manni guddaa dha.|Gurigu waa weyn yahay.|
            🔑|Where is the key?|ቁልፉ የት ነው?|እቲ መፍትሕ ኣበይ ኣሎ?|Furtuun eessa jira?|Furuhu waa xaggee?|
        """),
        topic("city", "🚌", "In the city|በከተማ|ኣብ ከተማ|Magaalaa keessa|Magaalada", """
            🏙️|city|ከተማ|ከተማ|Magaalaa|Magaalo|ሀገር
            🛣️|road|መንገድ|መንገዲ|Karaa|Waddo|ፍኖት
            🧺|market|ገበያ|ዕዳጋ|Gabaa|Suuq|ምሥያጥ
            🏫|school|ትምህርት ቤት|ቤት ትምህርቲ|Mana barumsaa|Dugsi|
            🏥|hospital|ሆስፒታል|ሆስፒታል|Hospitaala|Isbitaal|
            💵|money|ገንዘብ|ገንዘብ|Maallaqa|Lacag|
            🚗|car|መኪና|መኪና|Konkolaataa|Baabuur|
            🛠️|work|ሥራ|ስራሕ|Hojii|Shaqo|ግብር
        """, """
            🧺|I go to the market.|ወደ ገበያ እሄዳለሁ።|ናብ ዕዳጋ እኸይድ።|Ani gara gabaa nan deema.|Suuqa ayaan tagaa.|
            🏥|Where is the hospital?|ሆስፒታሉ የት ነው?|ሆስፒታል ኣበይ ኣሎ?|Hospitaalli eessa jira?|Isbitaalku waa xaggee?|
            🏫|He goes to school.|እሱ ወደ ትምህርት ቤት ይሄዳል።|ንሱ ናብ ቤት ትምህርቲ ይኸይድ።|Inni gara mana barumsaa deema.|Isagu dugsiga ayuu tagaa.|
        """),
        topic("nature", "⛰️", "Nature|ተፈጥሮ|ተፈጥሮ|Uumama|Dabeecadda", """
            ☀️|sun|ፀሐይ|ጸሓይ|Aduu|Qorrax|ፀሐይ
            🌙|moon|ጨረቃ|ወርሒ|Ji'a|Dayax|ወርኅ
            🌧️|rain|ዝናብ|ዝናብ|Rooba|Roob|ዝናም
            🌌|sky|ሰማይ|ሰማይ|Samii|Cir|ሰማይ
            🌍|earth|መሬት|መሬት|Lafa|Dhul|ምድር
            ⛰️|mountain|ተራራ|እምባ|Tulluu|Buur|ደብር
            🌳|tree|ዛፍ|ኦም|Muka|Geed|ዕፅ
            🔥|fire|እሳት|ሓዊ|Ibidda|Dab|እሳት
        """, """
            🌧️|It is raining.|ዝናብ እየዘነበ ነው።|ዝናብ ይዘንብ ኣሎ።|Roobni roobaa jira.|Roob baa da'aya.|
            ⛰️|The mountain is big.|ተራራው ትልቅ ነው።|እቲ እምባ ዓቢ እዩ።|Tulluun guddaa dha.|Buurtu waa weyn tahay.|
        """),
        topic("body", "✋🏾", "The body|አካል|ኣካል|Qaama|Jirka", """
            🧠|head|ራስ|ርእሲ|Mataa|Madax|ርእስ
            👁️|eye|ዓይን|ዓይኒ|Ija|Il|ዐይን
            👂🏾|ear|ጆሮ|እዝኒ|Gurra|Dheg|እዝን
            👄|mouth|አፍ|ኣፍ|Afaan|Af|አፍ
            ✋🏾|hand|እጅ|ኢድ|Harka|Gacan|እድ
            🦶🏾|foot|እግር|እግሪ|Miila|Lug|እግር
            ❤️|heart|ልብ|ልቢ|Onnee|Wadne|ልብ
            🦷|tooth|ጥርስ|ስኒ|Ilkaan|Ilig|ስን
        """, """
            🤕|My head hurts.|ራሴን ያመኛል።|ርእሰይ የሕምመኒ ኣሎ።|Mataa na dhukkuba.|Madaxa ayaa i xanuunaya.|
        """),
        topic("describe", "✨", "Describing things|መግለጫዎች|መግለጺታት|Ibsa|Sifooyin", """
            🐘|big|ትልቅ|ዓቢ|Guddaa|Weyn|ዐቢይ
            🐁|small|ትንሽ|ንእሽቶ|Xiqqaa|Yar|ንኡስ
            👍🏾|good|ጥሩ|ጽቡቕ|Gaarii|Wanaagsan|ሠናይ
            👎🏾|bad|መጥፎ|ሕማቕ|Badaa|Xun|እኩይ
            🆕|new|አዲስ|ሓድሽ|Haaraa|Cusub|ሐዲስ
            ♨️|hot|ትኩስ|ውዑይ|Ho'aa|Kulul|
            🧊|cold|ቀዝቃዛ|ዝሑል|Qabbanaa'aa|Qabow|ቈሪር
            🦒|tall|ረጅም|ነዊሕ|Dheeraa|Dheer|ነዊኅ
        """, """
            ☕|The coffee is hot.|ቡናው ትኩስ ነው።|እቲ ቡን ውዑይ እዩ።|Bunni ho'aa dha.|Qaxwadu waa kulul tahay.|
            💧|The water is cold.|ውሃው ቀዝቃዛ ነው።|እቲ ማይ ዝሑል እዩ።|Bishaan qabbanaa'aa dha.|Biyuhu waa qabow yihiin.|
        """),
        topic("colours", "🎨", "Colours|ቀለሞች|ሕብርታት|Halluuwwan|Midabada", """
            ⚪|white|ነጭ|ጻዕዳ|Adii|Cad|ጸዐዳ
            ⚫|black|ጥቁር|ጸሊም|Gurraacha|Madow|ጸሊም
            🔴|red|ቀይ|ቀይሕ|Diimaa|Cas|ቀይሕ
            🟢|green|አረንጓዴ|ቀጠልያ|Magariisa|Cagaar|ሐመልሚል
            🟡|yellow|ቢጫ|ብጫ|Keelloo|Jaalle|
            🔵|blue|ሰማያዊ|ሰማያዊ|Cuquliisa|Buluug|
        """, """
            🚗|The car is red.|መኪናው ቀይ ነው።|እታ መኪና ቀያሕ እያ።|Konkolaataan diimaa dha.|Baabuurku waa cas yahay.|
            🚪|The door is white.|በሩ ነጭ ነው።|እቲ ማዕጾ ጻዕዳ እዩ።|Balballi adii dha.|Albaabku waa cad yahay.|
        """),
        topic("actions", "🏃🏾", "Do this!|ትእዛዞች|ትእዛዛት|Ajaja|Amarro", """
            🚶🏾|go!|ሂድ|ኪድ|Deemi|Tag|ሑር
            👋🏾|come!|ና|ንዓ|Kottu|Kaalay|ነዓ
            🍽️|eat!|ብላ|ብላዕ|Nyaadhu|Cun|ብላዕ
            🥤|drink!|ጠጣ|ስተ|Dhugi|Cab|ስተይ
            🪑|sit!|ተቀመጥ|ኮፍ በል|Taa'i|Fadhiiso|ንበር
            📖|read!|አንብብ|ኣንብብ|Dubbisi|Akhri|አንብብ
            ✍🏾|write!|ጻፍ|ጽሓፍ|Barreessi|Qor|ጽሐፍ
            👂🏾|listen!|ስማ|ስማዕ|Dhaggeeffadhu|Dhageyso|ስማዕ
        """, """
            👋🏾|Come here.|ወደዚህ ና።|ናብዚ ንዓ።|As kottu.|Halkan kaalay.|
            📖|Read the book.|መጽሐፉን አንብብ።|ነቲ መጽሓፍ ኣንብቦ።|Kitaaba dubbisi.|Buugga akhri.|
        """),
        topic("time", "🕰️", "Time|ጊዜ|ግዜ|Yeroo|Waqtiga", """
            📍|now|አሁን|ሕጂ|Amma|Hadda|ይእዜ
            📅|today|ዛሬ|ሎሚ|Har'a|Maanta|ዮም
            ⏭️|tomorrow|ነገ|ጽባሕ|Boru|Berri|ጌሠም
            ⏮️|yesterday|ትናንት|ትማሊ|Kaleessa|Shalay|ትማልም
            🌞|day|ቀን|መዓልቲ|Guyyaa|Maalin|ዕለት
            🌃|night|ሌሊት|ለይቲ|Halkan|Habeen|ሌሊት
            🗓️|week|ሳምንት|ሰሙን|Torban|Toddobaad|ሰሙን
            🎆|year|ዓመት|ዓመት|Waggaa|Sannad|ዓመት
        """, """
            🌞|Today is a good day.|ዛሬ ጥሩ ቀን ነው።|ሎሚ ጽቡቕ መዓልቲ እያ።|Har'i guyyaa gaarii dha.|Maanta waa maalin wanaagsan.|
            ⏭️|I will come tomorrow.|ነገ እመጣለሁ።|ጽባሕ ክመጽእ እየ።|Boru nan dhufa.|Berri ayaan imanayaa.|
        """),
        topic("questions", "❓", "Questions|ጥያቄዎች|ሕቶታት|Gaaffilee|Su'aalo", """
            ❔|what?|ምን|እንታይ|Maal|Maxay|ምንት
            🕵🏾|who?|ማን|መን|Eenyu|Ayo|መኑ
            🗺️|where?|የት|ኣበይ|Eessa|Xaggee|አይቴ
            ⏰|when?|መቼ|መዓስ|Yoom|Goorma|ማእዜ
            🤔|why?|ለምን|ስለምንታይ|Maaliif|Waayo|ለምንት
            🛠️|how?|እንዴት|ከመይ|Akkamitti|Sidee|እፎ
            🧮|how many?|ስንት|ክንደይ|Meeqa|Immisa|ስፍን
            👉🏾|which?|የትኛው|ኣየናይ|Kam|Kee|
        """, """
            🕵🏾|Who is he?|እሱ ማን ነው?|ንሱ መን እዩ?|Inni eenyu?|Isagu waa ayo?|
            🗺️|Where do you live?|የት ትኖራለህ?|ኣበይ ትነብር?|Eessa jiraatta?|Xaggee baad ku nooshahay?|
            ⏰|When will you come?|መቼ ትመጣለህ?|መዓስ ክትመጽእ ኢኻ?|Yoom dhufta?|Goorma ayaad imanaysaa?|
        """)
    )

    /** Teaching order: everyday words first, with real conversation spread through the course. */
    private val ORDER = ("greet people everyone family food numbers home talk1 describe colours animals actions linking time days body city " +
        "doing pantry questions talk2 nature house2 clothes tens buying feelings relatives health talk3 more jobs places where trip clock land describe2 body2 study world talk4").split(' ').let { all ->
        // Ge'ez is learned for reading, so its own topics start early and sit between the everyday ones.
        val geez = mapOf("family" to "gzverbs1", "home" to "gzchurch", "describe" to "gzwords", "actions" to "gzfaith", "days" to "gzverbs2", "city" to "gzking",
            "doing" to "gzverbs3", "nature" to "gzworld", "feelings" to "gzpeople", "jobs" to "gzbook", "land" to "gzfarm")
        all.flatMap { listOfNotNull(it, geez[it]) }
    }

    val topics: List<Topic> = (core + extraTopics + moreTopics + geezTopics).associateBy { it.id }.let { all ->
        check(all.keys == ORDER.toSet()) { "Topics missing from ORDER: ${all.keys - ORDER.toSet()}" }
        ORDER.map(all::getValue)
    }

    val concepts: Map<String, Concept> = topics.flatMap { it.words + it.sentences }.associateBy { it.id }
    private val only: Map<String, String> = topics.filter { it.only != null }.flatMap { t -> (t.words + t.sentences).map { it.id to t.only!! } }.toMap()

    /** False for a word that is only in another language's course. */
    fun taughtIn(languageId: String, conceptId: String) = only[conceptId].let { it == null || it == languageId }

    /** Words of the course every language shares. */
    val words: List<Concept> = topics.filter { it.only == null }.flatMap { it.words }

    fun wordsFor(languageId: String, nativeId: String) =
        topics.flatMap { it.words }.filter { taughtIn(languageId, it.id) && it.inLanguage(languageId) != null && it.inLanguage(nativeId) != null }

    fun toCsv(): String = buildString {
        append("id,emoji,${COLUMNS.joinToString(",")},reviewer_note\n")
        topics.forEach { t ->
            (t.words + t.sentences).forEach { c ->
                append(c.id).append(',').append(c.emoji)
                COLUMNS.forEach { append(",\"").append((c.text[it] ?: "").replace("\"", "\"\"")).append('"') }
                append(",\n")
            }
        }
    }
}
