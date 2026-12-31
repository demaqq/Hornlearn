package com.example.course

/** One short idea per unit, shown where the learner first needs it. English and Amharic; others see English. */
object GrammarTips {
    private data class Tip(val english: String, val amharic: String)

    private val tips: Map<String, Tip> = mapOf(
        "amharic/sounds" to Tip("Amharic doubles some consonants, and the spelling does not show it. አለ is alä, he said, or allä, there is. Hold a doubled sound a little longer. An apostrophe, as in t' and ts', marks a sharp sound made with a small pop.",
            ""),
        "tigrinya/sounds" to Tip("Tigrinya spelling hides doubled consonants: ቀረበ is qäräbä, he came near, or qärräbä, he offered. Also listen for the pop in ቀ and ጸ, and for ሓ, a strong breath from the throat, against the light ሃ.",
            "ትግርኛ እንደ አማርኛ የሚጠብቁ ድምፆች አሉት፣ ግን በጽሑፍ አይታዩም፦ ቀረበ ሲላላ «ተጠጋ»፣ ሲጠብቅ «አቀረበ» ነው። ሓ ከጉሮሮ ይነበባል፣ ሃ ግን ቀላል ነው።"),
        "oromifa/sounds" to Tip("In Oromo length changes the word, and the spelling always shows it. A double vowel is held about twice as long, a double consonant too: lola is war, lolaa is a flood, bitaa is left, bittaa is a purchase.",
            "በኦሮምኛ የድምፅ ርዝመት ትርጉም ይለውጣል፣ በጽሑፍም ይታያል፦ lola ጦርነት፣ lolaa ጎርፍ፤ bitaa ግራ፣ bittaa ግዢ።"),
        "somali/sounds" to Tip("Somali raises the voice on one part of a word, and the spelling does not show it: ínan is a boy, inán is a girl. Long vowels are written double: qor is write, qoor is neck.",
            "ሶማልኛ ድምፅን ከፍ በማድረግ ቃል ይለያል፣ በጽሑፍ ግን አይታይም፦ ínan ወንድ ልጅ፣ inán ሴት ልጅ። ረጅም አናባቢ በድርብ ይጻፋል፦ qor ጻፈ፣ qoor አንገት።"),
        "english/sounds" to Tip("English has vowels that sit very close together. In ship the vowel is short and loose. In sheep it is longer, with the lips spread. For th, put the tip of the tongue between the teeth.",
            "እንግሊዝኛ በጣም የሚቀራረቡ አናባቢዎች አሉት። በship አጭር ነው፣ በsheep ረዘም ይላል። ለth የምላስን ጫፍ በጥርሶች መካከል አድርግ።"),
        "somali/the" to Tip("\"The\" is an ending. Masculine nouns take -ka, -ga, -ha or -a: buugga, the book. Feminine ones take -ta, -da or -sha: magaalada, the city. Learn each noun with its ending. Many nouns change sides in the plural: buugga, the book, but buugaagta, the books.",
            "በሶማልኛ የታወቀ ነገር በቃሉ መጨረሻ ይታያል። ወንድ ጾታ -ka፣ -ga፣ -ha ወይም -a ይወስዳል፦ buugga መጽሐፉ። ሴት ጾታ -ta፣ -da ወይም -sha ይወስዳል፦ magaalada ከተማዋ። ቃሉን ከነመጨረሻው አጥና።"),
        "somali/focus" to Tip("Most Somali statements carry a small word that shows what is new or important. baa and ayaa come right after it: Biyo ayaan rabaa, it is water I want. waxaa points forward to what comes last. waa stresses no single thing: Buuggu waa cusub yahay.",
            "ሶማልኛ ትኩረት የሚሰጠውን ነገር በትንሽ ቃል ያሳያል። baa እና ayaa ከዚያ ቃል በኋላ ወዲያው ይመጣሉ፦ Biyo ayaan rabaa = የምፈልገው ውሃ ነው። waa ግን አንድን ነገር ለይቶ አያጎላም።"),
        "geez/object" to Tip("A Ge'ez noun changes its last letter when something is done to it: ቤት is a house, but ርእየ ቤተ means he saw a house. A final -i turns to -e: ብእሲ, ብእሴ. The verb usually comes first. The same ending also means \"of\": ቤተ ንጉሥ, the king's house.",
            "በግዕዝ ተሳቢ ስም የመጨረሻ ፊደሉን ይለውጣል፦ ቤት፣ ርእየ ቤተ = ቤት አየ። በ-ኢ የሚያልቅ ወደ -ኤ ይለወጣል፦ ብእሲ፣ ብእሴ። ግሱ ብዙ ጊዜ መጀመሪያ ይመጣል።"),

        "amharic/greet" to Tip(
            "Amharic changes with the person you greet: እንዴት ነህ? to a man, እንዴት ነሽ? to a woman, እንዴት ነዎት? to an elder. This course shows the form for one man.", ""),
        "amharic/people" to Tip("The verb comes last. ስሜ ሃና ነው is, word for word, \"my-name Hana is\".", ""),
        "amharic/family" to Tip("\"My\" is an ending, not a word: እናት mother, እናቴ my mother. Use ነው for \"he is\" and ናት for \"she is\".", ""),
        "amharic/food" to Tip("The verb already says who is doing it. እጠጣለሁ means \"I drink\" with no separate word for I. ትበላለች means \"she eats\".", ""),
        "amharic/home" to Tip("\"The\" is an ending: መጽሐፍ book, መጽሐፉ the book. ቤት house, ቤቱ the house.", ""),
        "amharic/city" to Tip("ወደ in front of a place means \"to\": ወደ ገበያ, to the market.", ""),

        "tigrinya/greet" to Tip("Greetings change with the person: ከመይ ኣለኻ? to a man, ከመይ ኣለኺ? to a woman.",
            "ሰላምታ እንደ ሰውየው ይለያል፦ ለወንድ ከመይ ኣለኻ?፣ ለሴት ከመይ ኣለኺ?"),
        "tigrinya/people" to Tip("The verb comes last. እየ is \"I am\", እዩ \"he is\", እያ \"she is\".",
            "እንደ አማርኛ ግሱ መጨረሻ ላይ ይመጣል። እየ = ነኝ፣ እዩ = ነው፣ እያ = ናት።"),
        "tigrinya/family" to Tip("\"My\" is the ending -ይ: ኣደ mother, ኣደይ my mother. ዓርኪ friend, ዓርከይ my friend.",
            "«የእኔ» የሚለው በ-ይ ይገለጻል፦ ኣደ እናት፣ ኣደይ እናቴ።"),
        "tigrinya/home" to Tip("\"The\" is a word before the noun: እቲ for masculine, እታ for feminine. እቲ መጽሓፍ, the book.",
            "በአማርኛ መጽሐፉ የሚባለው በትግርኛ እቲ መጽሓፍ ነው። ለሴት ጾታ እታ ይባላል።"),
        "tigrinya/city" to Tip("ናብ in front of a place means \"to\": ናብ ዕዳጋ, to the market.", "ናብ ማለት «ወደ» ነው፦ ናብ ዕዳጋ = ወደ ገበያ።"),

        "oromifa/greet" to Tip("Double letters matter. A double vowel is held longer and can change the word: lafa is ground, laafaa is soft.",
            "ድርብ አናባቢ ረዘም ተደርጎ ይነበባል፣ ትርጉምም ይለውጣል፦ lafa መሬት፣ laafaa ለስላሳ።"),
        "oromifa/people" to Tip("dha at the end means \"is\": Maqaan koo Hanaa dha. After koo (my), use ti: Inni hiriyaa koo ti.",
            "dha መጨረሻ ላይ ሲመጣ «ነው» ማለት ነው። ከkoo (የእኔ) በኋላ ti ይባላል።"),
        "oromifa/family" to Tip("koo (my) and kee (your) follow the noun: haadha koo, my mother.", "koo (የእኔ) እና kee (የአንተ) ከስሙ በኋላ ይመጣሉ፦ haadha koo = እናቴ።"),
        "oromifa/food" to Tip("The verb comes last, and nan just before it marks \"I\": Ani buna nan dhuga, I drink coffee.",
            "ግሱ መጨረሻ ላይ ይመጣል። ከግሱ በፊት ያለው nan «እኔ»ን ያሳያል።"),
        "oromifa/home" to Tip("A noun changes when it is the subject: mana house, Manni guddaa dha, the house is big.",
            "ስሙ ባለቤት ሲሆን መጨረሻው ይለወጣል፦ mana ቤት፣ Manni guddaa dha = ቤቱ ትልቅ ነው።"),
        "oromifa/city" to Tip("gara before a place means \"to\": gara gabaa, to the market.", "gara ማለት «ወደ» ነው፦ gara gabaa = ወደ ገበያ።"),

        "somali/greet" to Tip("Two letters have special sounds. x is a strong h from the throat, and c is a catch deep in the throat, like ع in Arabic.",
            "x እንደ ሐ በጉሮሮ ይነበባል። c ደግሞ እንደ ጥንታዊው ዐ ከጉሮሮ የሚወጣ ድምፅ ነው።"),
        "somali/people" to Tip("waa links two things, like \"is\": Isagu waa saaxiibkay, he is my friend.", "waa ሁለት ነገሮችን ያገናኛል፣ እንደ «ነው»፦ Isagu waa saaxiibkay = እሱ ጓደኛዬ ነው።"),
        "somali/family" to Tip("\"My\" is an ending: hooyo mother, hooyaday my mother. saaxiib friend, saaxiibkay my friend.",
            "«የእኔ» መጨረሻ ላይ ይጨመራል፦ hooyo እናት፣ hooyaday እናቴ።"),
        "somali/food" to Tip("ayaan points at the important word and also says \"I\": Biyo ayaan rabaa, it's water I want.",
            "ayaan ዋናውን ቃል ያጎላል፣ «እኔ»ንም ያሳያል፦ Biyo ayaan rabaa = ውሃ እፈልጋለሁ።"),
        "somali/home" to Tip("\"The\" is an ending, and it turns to -u when the noun is the subject: guri house, Gurigu waa weyn yahay, the house is big.",
            "«-ኡ» እንደሚለው በአማርኛ፣ በሶማሊኛም መጨረሻ ላይ ይጨመራል፦ guri ቤት፣ gurigu ቤቱ።"),

        "geez/people" to Tip("ውእቱ means \"he\" and can also do the work of \"is\". ይእቲ is the same for \"she\".", "ውእቱ «እሱ» ማለት ሲሆን «ነው» ለማለትም ያገለግላል። ይእቲ ለሴት ነው።"),
        "geez/numbers" to Tip("Many Ge'ez numbers live on in Amharic and Tigrinya. Compare ሠለስቱ with ሦስት and ሰለስተ.", "የግዕዝ ቁጥሮች በአማርኛ ውስጥ ይታያሉ፦ ሠለስቱ እና ሦስት፣ አርባዕቱ እና አራት።"),

        "english/greet" to Tip("English uses \"you\" for everyone: a man, a woman, an elder or a group.", "በእንግሊዝኛ you ለወንድ፣ ለሴት፣ ለአዛውንትና ለብዙ ሰዎች ያገለግላል።"),
        "english/people" to Tip("The verb sits in the middle: He is my friend. It does not go last.", "በአማርኛ ግስ መጨረሻ ላይ ነው፤ በእንግሊዝኛ ግን መሃል ላይ ይመጣል፦ He is my friend."),
        "english/food" to Tip("Add -s when one other person does it: I eat, she eats.", "ስለ አንድ ሌላ ሰው ሲነገር ግሱ ላይ -s ይጨመራል፦ I eat፣ she eats."),
        "english/home" to Tip("\"The\" is a separate word before the noun: the book, the house.", "«-ኡ» የሚለው በእንግሊዝኛ ለብቻው ከስሙ በፊት ይጻፋል፦ መጽሐፉ = the book."),
        "english/city" to Tip("Use \"to\" before a place you are going: I go to the market.", "ወደ ቦታ ስትሄድ to ከቦታው በፊት ይመጣል፦ I go to the market.")
    )

    /** Tips exist in English and Amharic. A lesson in another language goes on without one. */
    fun forTopic(languageId: String, topicId: String, nativeId: String): String? {
        if (nativeId != "english" && nativeId != "amharic") return null
        val tip = tips["$languageId/$topicId"] ?: return null
        return if (nativeId == "amharic" && tip.amharic.isNotEmpty()) tip.amharic else tip.english
    }
}
