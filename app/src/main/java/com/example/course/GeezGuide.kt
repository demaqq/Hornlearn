package com.example.course

/** A short chapter of the Ge'ez reference: what to know, then real examples. */
data class GuideChapter(val id: String, val emoji: String, val title: String, val titleAmharic: String, val text: String, val textAmharic: String, val examples: List<GuideLine>)

data class GuideLine(val geez: String, val english: String, val amharic: String) {
    fun meaning(nativeId: String) = if (nativeId == "amharic") amharic else english
}

/**
 * The grammar a reader of Ge'ez needs, in the order it becomes useful.
 *
 * Every Ge'ez form here was found in the Ge'ez texts listed in docs/DATA-SOURCES.md. The explanations follow the usual
 * description in the standard grammars (Dillmann and Kidane Wold Kifle) and were written by an AI assistant.
 */
object GeezGuide {
    private fun chapter(id: String, emoji: String, titles: String, text: String, amharic: String, examples: String): GuideChapter {
        val (en, am) = titles.split('|')
        return GuideChapter(id, emoji, en, am, text, amharic, examples.trim().lines().map { l -> l.trim().split('|').let { GuideLine(it[0], it[1], it[2]) } })
    }

    val chapters: List<GuideChapter> = listOf(
        chapter("order", "🧱", "Word order|የቃላት ቅደም ተከተል",
            "The verb usually opens the sentence, then comes the doer, then the rest. This is the opposite of Amharic and Tigrinya, which put the verb last. ወ- (and) is joined to the front of the first word.",
            "ግዕዝ ብዙ ጊዜ በግስ ይጀምራል፣ ከዚያ ባለቤቱ ይከተላል። አማርኛ ግን ግሱን መጨረሻ ላይ ያስቀምጣል። ወ- (እና) ከመጀመሪያው ቃል ጋር ይጣበቃል።",
            """ርእየ እግዚአብሔር ከመ ሠናይ|God saw that it was good|እግዚአብሔር መልካም እንደ ሆነ አየ
               ወነበረ ይስሐቅ ውስተ ጌራራ|and Isaac lived in Gerar|ይስሐቅም በጌራራ ኖረ"""),
        chapter("object", "🎯", "The object ending -ä|ተሳቢ",
            "When something is done to a noun, its last letter opens to -ä: ቤት becomes ቤተ, ሰማይ becomes ሰማየ. A final -i becomes -e: ብእሲ, ብእሴ. A final -a, -e or -o stays. Names may take -ሃ. Another way is an ending on the verb plus ለ-: ርእዮ ለብርሃን, he saw the light.",
            "ድርጊት የሚያርፍበት ስም የመጨረሻ ፊደሉ ወደ ግዕዝ ይለወጣል፦ ቤት፣ ቤተ። በ-ኢ የሚያልቅ ወደ -ኤ ይለወጣል፦ ብእሲ፣ ብእሴ። ሌላው መንገድ በግሱ መጨረሻ እና በ ለ- ነው፦ ርእዮ ለብርሃን።",
            """በቀዳሚ ገብረ እግዚአብሔር ሰማየ ወምድረ|in the beginning God made heaven and earth|በመጀመሪያ እግዚአብሔር ሰማይንና ምድርን ፈጠረ
               ሰሎሞን ሐነጸ ሎቱ ቤተ|Solomon built him a house|ሰሎሞን ቤት ሠራለት"""),
        chapter("of", "🔗", "\"Of\": the king's house|ዘርፍ፦ ቤተ ንጉሥ",
            "To say \"of\", put the owned thing first and open its last letter to -ä: ቤት + ንጉሥ gives ቤተ ንጉሥ, the king's house. Nothing may stand between the two. The other way uses ዘ: ቤት ዘንጉሥ.",
            "ባለቤትነትን ለማሳየት የተያዘው ነገር ይቀድማል፣ የመጨረሻ ፊደሉም ወደ ግዕዝ ይለወጣል፦ ቤት + ንጉሥ = ቤተ ንጉሥ (የንጉሥ ቤት)። በሌላ መንገድ ዘ ይገባል፦ ቤት ዘንጉሥ።",
            """ቤተ ንጉሥ|the king's house|የንጉሥ ቤት
               ደቂቀ እስራኤል|the children of Israel|የእስራኤል ልጆች
               ነገሥተ ምድር|the kings of the earth|የምድር ነገሥታት"""),
        chapter("plural", "👥", "Plurals|ብዙ ቁጥር",
            "Describing words and many names for people take -ān: ጻድቅ, ጻድቃን. Women, many things and some titles of men take -āt: ዓመት, ዓመታት; ነቢይ, ነቢያት. Many common nouns change inside instead, and each has to be learned: ቤት, አብያት; ሀገር, አህጉር; መጽሐፍ, መጻሕፍት; ንጉሥ, ነገሥት. The dictionary shows these plurals.",
            "ብዙ ቃላት በ-ኣን ወይም በ-ኣት ይበዛሉ፦ ጻድቅ፣ ጻድቃን፤ ነቢይ፣ ነቢያት። ሌሎች ግን ውስጣቸው ይለወጣል፦ ቤት፣ አብያት፤ ሀገር፣ አህጉር፤ መጽሐፍ፣ መጻሕፍት፤ ንጉሥ፣ ነገሥት።",
            """አህጉር|cities (one: ሀገር)|ከተሞች (ነጠላ፦ ሀገር)
               መላእክት|angels (one: መልአክ)|መላእክት (ነጠላ፦ መልአክ)
               ከዋክብት|stars (one: ኮከብ)|ከዋክብት (ነጠላ፦ ኮከብ)
               አዕይንት|eyes (one: ዐይን)|ዐይኖች (ነጠላ፦ ዐይን)
               ቅዱሳን|holy ones (one: ቅዱስ)|ቅዱሳን (ነጠላ፦ ቅዱስ)"""),
        chapter("gender", "⚖️", "Describing words and gender|ቅጽልና ጾታ",
            "A describing word agrees with its noun and may stand before or after it. The feminine is made by -t or by a change of vowel: ቅዱስ, ቅድስት; ሠናይ, ሠናይት; ዐቢይ, ዐባይ; ሐዲስ, ሐዳስ. Things have no fixed gender, so texts vary.",
            "ቅጽል ከስሙ ጋር በጾታና በቁጥር ይስማማል፤ ከስሙ በፊት ወይም በኋላ ሊመጣ ይችላል፦ ቅዱስ፣ ቅድስት፤ ሠናይ፣ ሠናይት፤ ዐቢይ፣ ዐባይ፤ ሐዲስ፣ ሐዳስ።",
            """ብእሲ ጻድቅ|a righteous man|ጻድቅ ሰው
               ሀገር ዐባይ|a great city|ታላቅ ከተማ"""),
        chapter("three", "🌳", "Three letters, many words|ሥርና ቅርንጫፍ",
            "Most words grow from three consonants. From ነ-ገ-ሠ (rule): ነግሠ he reigned, ንጉሥ king, ንግሥት queen, መንግሥት kingdom, አንገሠ he crowned. From ጸ-ሐ-ፈ (write): ጸሐፈ he wrote, ጸሐፊ writer, መጽሐፍ book, ጽሑፍ written.",
            "አብዛኞቹ ቃላት ከሦስት ፊደላት ይወጣሉ። ከነ-ገ-ሠ፦ ነግሠ ነገሠ፣ ንጉሥ፣ ንግሥት፣ መንግሥት፣ አንገሠ አነገሠ። ከጸ-ሐ-ፈ፦ ጸሐፈ ጻፈ፣ ጸሐፊ፣ መጽሐፍ፣ ጽሑፍ።",
            """መንግሥት|kingdom, from ነ-ገ-ሠ|መንግሥት
               መጽሐፍ|book, from ጸ-ሐ-ፈ|መጽሐፍ"""),
        chapter("tenses", "🕰️", "The four verb forms|አራቱ የግስ ቅርጾች",
            "Dictionaries give three forms. ገብረ, he did, is finished action. ይገብር, he does or will do, is unfinished. ይግበር is a wish or purpose: let him do, so that he does. The order ግበር, do!, is the wish form without its first letter.",
            "መዝገበ ቃላት ሦስት ቅርጾችን ይሰጣል፦ ገብረ (አደረገ፣ ያለፈ)፣ ይገብር (ያደርጋል፣ ያላለቀ)፣ ይግበር (ያድርግ፣ ምኞት ወይም ዓላማ)። ትእዛዙ ግበር (አድርግ) ከይግበር የመጀመሪያው ፊደል ሲወድቅ ይገኛል።",
            """ምንተ ንግበር|what should we do?|ምን እናድርግ?
               ዘቦ እዝን ሰሚዐ ለይስማዕ|he who has ears to hear, let him hear|የሚሰማ ጆሮ ያለው ይስማ
               ይትቀደስ ስምከ|may your name be made holy|ስምህ ይቀደስ"""),
        chapter("stems", "🧬", "Building verbs: አ-, ተ-, አስተ-|አዕማድ ግስ",
            "A beginning changes who acts. አ- makes someone do it: ወፅአ he went out, አውፅአ he brought out. ተ- turns it round or makes it mutual: ወለደ he fathered, ተወልደ he was born; ቀተለ he killed, ተቃተለ he fought. አስተ- joins አ- and ተ-, often for bringing together or asking: አስተጋብአ he gathered, አስተብቍዐ he begged; also አስተርአየ he appeared.",
            "በግሱ መጀመሪያ የሚጨመረው አድራጊውን ይለውጣል። አ- ማስደረግ፦ ወፅአ ወጣ፣ አውፅአ አወጣ። ተ- መደረግ ወይም መደራረግ፦ ወለደ ወለደ፣ ተወልደ ተወለደ፤ ቀተለ ገደለ፣ ተቃተለ ተዋጋ። አስተ-፦ አስተርአየ ታየ።",
            """አውፅአ|he brought out (from ወፅአ, go out)|አወጣ (ከወፅአ)
               ተወልደ|he was born (from ወለደ)|ተወለደ (ከወለደ)
               አስተርአየ|he appeared (from ርእየ, see)|ታየ (ከርእየ)"""),
        chapter("having", "⏳", "\"Having done\"|ቦዝ፦ ሰሚዖ",
            "To say what someone did first, Ge'ez uses a form with a long -ī- and an owner's ending: ሰሚዖ, having heard; ተንሢኦ, having got up; ርእዮ, having seen; ብሂሎ, having said. Tigrinya built its everyday past from this form.",
            "ከዋናው ድርጊት በፊት የሆነውን ለመናገር ይህ ቅርጽ ይውላል፦ ሰሚዖ ሰምቶ፣ ተንሢኦ ተነሥቶ፣ ርእዮ አይቶ፣ ብሂሎ ብሎ።",
            """ዘንተ ብሂሎ|having said this|ይህን ብሎ
               ሰሚዖ ዘንተ|having heard this|ይህን ሰምቶ"""),
        chapter("who", "🪢", "Who, which: ዘ, እንተ, እለ|ዘ፣ እንተ፣ እለ",
            "ዘ joins a description to a man or thing, እንተ to a woman, እለ to several people. They also mean \"of\". ዘ is written together with the next word. ዘ is often used for all three.",
            "ዘ ለወንድና ለነገር፣ እንተ ለሴት፣ እለ ለብዙዎች ይሆናል፤ «የ» ማለት ነው። ዘ ከሚቀጥለው ቃል ጋር ይጻፋል።",
            """ወልድየ ዘአፈቅር|my son, whom I love|የምወደው ልጄ
               እለ ያፈቅሩ|those who love|የሚወድዱ
               አቡነ ዘበሰማያት|our Father who is in heaven|በሰማያት ያለህ አባታችን"""),
        chapter("ask", "❓", "Asking: -ኑ and -ሁ|ጥያቄ",
            "Add -ኑ to the word you are asking about: አንተኑ, is it you?; ሀሎኑ, is he there? -ሁ does the same work and is rarer. Question words may take -ኑ too: ምንትኑ what?, እፎኑ how?, ማእዜኑ when?",
            "ጥያቄ ለማቅረብ -ኑ በሚጠየቀው ቃል ላይ ይጨመራል፦ አንተኑ አንተ ነህን?፣ ሀሎኑ አለን? የጥያቄ ቃላትም ይቀበሉታል፦ ምንትኑ፣ እፎኑ፣ ማእዜኑ።",
            """አንተኑ ውእቱ|are you he?|አንተ ነህን?
               መኑ ውእቱ ዝንቱ|who is this?|ይህ ማን ነው?
               አይቴ ሀሎ|where is he?|የት አለ?"""),
        chapter("no", "🚫", "Saying no: ኢ, አኮ, አልቦ|አሉታ",
            "ኢ- goes on verbs: ኢመጽአ, he did not come. አኮ goes before nouns and whole ideas: not this, but… አልቦ means there is none, and also simply \"no\". ኢት- with the wish form forbids: ኢትፍራህ, do not be afraid.",
            "ኢ- በግስ ላይ ይጨመራል፦ ኢመጽአ አልመጣም። አኮ በስም ፊት ይመጣል፦ … አይደለም። አልቦ «የለም» ማለት ነው። ኢት- ይከለክላል፦ ኢትፍራህ አትፍራ።",
            """ኢትፍራህ|do not be afraid (to a man)|አትፍራ
               ኢትፍርሁ|do not be afraid (to several)|አትፍሩ
               አልቦ ነገር ዘይሰአኖ ለእግዚአብሔር|nothing is impossible for God|ለእግዚአብሔር የሚሳነው የለም"""),
        chapter("small", "🧷", "Small endings: -ሰ, -ኒ, -ሂ|ምዕላድ፦ -ሰ፣ -ኒ፣ -ሂ",
            "Three little endings shade a word. -ሰ sets it apart: አንትሙሰ, but as for you. -ኒ and -ሂ add it: ውእቱኒ, he too. They are easy to miss when you look a word up, so take them off first. The dictionary does this for you when it can.",
            "ሦስት ትንንሽ መጨረሻዎች ትርጉም ያክላሉ። -ሰ ይለያል፦ አንትሙሰ እናንተ ግን። -ኒ እና -ሂ ይጨምራሉ፦ ውእቱኒ እሱም። ቃሉን በመዝገበ ቃላት ስትፈልግ መጀመሪያ አስወግዳቸው።",
            """አንትሙሰ|but you (several)|እናንተ ግን
               ውእቱኒ|he too|እሱም"""),
        chapter("numbers", "🔢", "Numbers|ቁጥር",
            "From three to ten, the longer form in -ቱ goes with men and most things, and the short form with women: ሠለስቱ and ሠላስ, ሰብዐቱ and ሰብዑ. The counted noun may stay singular or go plural. Written numbers use their own signs: ፩ ፪ ፫ ፬ ፭ ፮ ፯ ፰ ፱ ፲, then ፳ 20, ፴ 30, ፵ 40, ፶ 50, ፷ 60, ፸ 70, ፹ 80, ፺ 90, ፻ 100.",
            "ከሦስት እስከ ዐሥር በ-ቱ የሚያልቀው ለወንድና ለብዙ ነገሮች፣ አጭሩ ለሴት ነው፦ ሠለስቱና ሠላስ፣ ሰብዐቱና ሰብዑ። አሃዞቹ፦ ፩ ፪ ፫ ፬ ፭ ፮ ፯ ፰ ፱ ፲፣ ፳ 20፣ ፴ 30፣ ፵ 40፣ ፶ 50፣ ፷ 60፣ ፸ 70፣ ፹ 80፣ ፺ 90፣ ፻ 100።",
            """ሠለስቱ ዕደው|three men|ሦስት ሰዎች
               ክልኤቱ አኀው|two brothers|ሁለት ወንድሞች
               ሠለስቱ መዋዕል|three days|ሦስት ቀናት"""),
        chapter("letters", "🔤", "Letters that once sounded different|የሚመሳሰሉ ፊደላት",
            "Church readers today say ሀ, ሐ and ኀ alike, and ሠ like ሰ, ዐ like አ, ፀ like ጸ. In Ge'ez they were separate sounds and still separate words: ሰረቀ he stole, but ሠረቀ it rose; ሐለየ he sang, but ኀለየ he thought. Copyists mixed them, so the search box treats them as one.",
            "ዛሬ ሀ፣ ሐ እና ኀ አንድ ዓይነት ይነበባሉ፤ ሠ እንደ ሰ፣ ዐ እንደ አ፣ ፀ እንደ ጸ። በግዕዝ ግን የተለያዩ ድምፆች ነበሩ፣ ትርጉምም ይለያሉ፦ ሰረቀ ሰረቀ (የሰው ገንዘብ ወሰደ)፣ ሠረቀ ወጣ (ፀሐይ)፤ ሐለየ ዘፈነ፣ ኀለየ አሰበ።",
            """ሠረቀ|it rose (the sun)|ወጣ (ፀሐይ)
               ሰረቀ|he stole|ሰረቀ
               ኀለየ|he thought|አሰበ""")
    )
}
