package com.example.course

/**
 * What to notice in each grammar unit, by language being learned. English and Amharic; other learners see English.
 * The tables these notes describe are in assets/grammar/forms.tsv.
 */
object GrammarNotes {
    fun forUnit(languageId: String, unitId: String, nativeId: String): String? =
        notes["$languageId/$unitId"]?.let { (en, am) -> if (nativeId == "amharic" && am.isNotEmpty()) am else en }

    private val notes: Map<String, Pair<String, String>> = mapOf(
        "amharic/be" to ("\"To be\" comes last and changes with the person: ነኝ I am, ነህ you are (to a man), ነሽ (to a woman), ነው he is, ናት she is. For \"not\", use አይደለ- with an ending: አይደለሁም, I am not." to ""),
        "amharic/my" to ("Endings do the work of my, your and his. ቤት house: ቤቴ my house, ቤትህ yours (a man's), ቤትሽ yours (a woman's), ቤቱ his, ቤቷ hers. The same endings fit almost any noun." to ""),
        "amharic/have" to ("Amharic has no verb \"to have\". You say \"there is to me\": አለኝ. Only the ending changes: አለህ you have, አለው he has, አላት she has. Without: የለኝም, I don't have." to ""),
        "amharic/now" to ("One form covers \"I go\", \"I am going to\" and \"I will go\". The start shows the person (እ- I, ት- you or she, ይ- he, እን- we) and so does the end (-አለሁ, -አለህ, -አል)." to ""),
        "amharic/past" to ("For something finished, only the end changes: ሄድኩ I went, ሄደ he went, ሄደች she went, ሄዱ they went. \"He\" is the shortest form, and dictionaries list verbs that way." to ""),
        "amharic/not" to ("Wrap the verb: አ- in front and -ም at the end. ይሄዳል he goes, አይሄድም he doesn't go. With \"I\" the front becomes አል-: አልሄድም." to ""),
        "amharic/before" to ("ነበር is \"was\". To say something did not happen, put አል- before the past form and -ም after it: ሄደ he went, አልሄደም he didn't go." to ""),
        "amharic/work" to ("Every verb takes the endings you know. Compare እሠራለሁ I work with ሠራሁ I worked, and እገዛለሁ I buy with ገዛሁ I bought." to ""),
        "amharic/know" to ("አውቃለሁ means \"I know\", and አላውቅም \"I don't know\" is worth learning by heart. After ቅ or ግ, \"I\" in the past is written -ሁ: አወቅሁ, I knew." to ""),

        "tigrinya/be" to ("\"To be\" comes last: እየ I am, ኢኻ you are (a man), ኢኺ (a woman), እዩ he is, እያ she is. For \"not\", ኣይኮነን he is not. Negatives begin with ኣይ- and end with -ን." to
            "እንደ አማርኛ «ነኝ/ነህ» መጨረሻ ላይ ይመጣል፦ እየ ነኝ፣ ኢኻ ነህ፣ ኢኺ ነሽ፣ እዩ ነው፣ እያ ናት። አሉታዊው በኣይ- ይጀምርና በ-ን ያልቃል፦ ኣይኮነን አይደለም።"),
        "tigrinya/my" to ("Endings show the owner: ገዛይ my house, ገዛኻ yours (a man's), ገዛኺ (a woman's), ገዛኡ his, ገዛኣ hers, ገዛና ours." to
            "ባለቤቱ በመጨረሻው ይታወቃል፦ ገዛይ ቤቴ፣ ገዛኻ ቤትህ፣ ገዛኺ ቤትሽ፣ ገዛኡ ቤቱ፣ ገዛኣ ቤቷ፣ ገዛና ቤታችን።"),
        "tigrinya/have" to ("ኣለኒ is \"there is to me\", I have. The ending changes: ኣለካ you have, ኣለዎ he has, ኣለዋ she has. The negative is a different word: የብለይን, I don't have." to
            "ኣለኒ = አለኝ፣ ኣለካ = አለህ፣ ኣለዎ = አለው። አሉታዊው ሌላ ቃል ነው፦ የብለይን = የለኝም።"),
        "tigrinya/now" to ("The start shows who: እ- I, ት- you or she, ይ- he, ን- we. With \"you all\" and \"they\" the end becomes -ኡ: ይኸዱ, they go." to
            "የግሱ መጀመሪያ ማን እንደሆነ ያሳያል፦ እ- እኔ፣ ት- አንተ ወይም እሷ፣ ይ- እሱ፣ ን- እኛ። ለብዙ ሰዎች መጨረሻው -ኡ ይሆናል፦ ይኸዱ = ይሄዳሉ።"),
        "tigrinya/past" to ("In everyday speech the past uses this form: ከይደ I went, ከይዱ he went, ከይዳ she went. Take care: ከይዱ ends in -ኡ but means \"he\", not \"they\"." to
            "በዕለት ንግግር ያለፈ ነገር እንዲህ ይባላል፦ ከይደ ሄድኩ፣ ከይዱ ሄደ፣ ከይዳ ሄደች። ልብ በል፦ ከይዱ «ሄደ» ማለት ነው እንጂ «ሄዱ» አይደለም።"),
        "tigrinya/not" to ("Wrap the verb in ኣይ- … -ን. ይበልዕ he eats, ኣይበልዕን he doesn't eat. \"I\" and \"he\" usually come out the same, so the pronoun helps. Verbs that start with a k sound differ: ኣይከይድን I don't go, ኣይኸይድን he doesn't go." to
            "ግሱን በኣይ- እና በ-ን መካከል አስገባ፦ ይበልዕ ይበላል፣ ኣይበልዕን አይበላም። ለ«እኔ» እና ለ«እሱ» ብዙ ጊዜ አንድ ዓይነት ነው፤ በክ የሚጀምሩ ግሦች ግን ይለያሉ፦ ኣይከይድን አልሄድም፣ ኣይኸይድን አይሄድም።"),
        "tigrinya/before" to ("ነይሩ is \"he was\". For \"didn't\", an older past form comes back between ኣይ- and -ን: ኣይከድኩን I didn't go, ኣይከደን he didn't go." to
            "ነይሩ = ነበር። ያልሆነ ነገር ለመናገር ሌላው የኃላፊ ግሥ ይመለሳል፦ ኣይከድኩን አልሄድኩም፣ ኣይከደን አልሄደም።"),
        "tigrinya/work" to ("ሰርሐ is work or make, and ገዝአ is buy. Compare እሰርሕ I work with ሰሪሐ I worked." to "ሰርሐ = ሠራ፣ ገዝአ = ገዛ። አወዳድር፦ እሰርሕ እሠራለሁ፣ ሰሪሐ ሠራሁ።"),
        "tigrinya/know" to ("ኣይፈልጥን, I don't know, is one of the most useful things you can say. ተዛረበ is speak." to "ኣይፈልጥን = አላውቅም፤ በጣም ጠቃሚ ነው። ተዛረበ = ተናገረ።"),

        "oromifa/be" to ("dha means \"is\", \"am\" and \"are\". It never changes. What changes is the noun: barataa a male student, barattuu a female student, barattoota students. For \"not\", swap dha for miti." to
            "dha ለሁሉም ሰው አንድ ነው፦ ነኝ፣ ነህ፣ ነው። የሚለወጠው ስሙ ነው፦ barataa ተማሪ (ወንድ)፣ barattuu (ሴት)፣ barattoota ተማሪዎች። አሉታዊው miti ነው።"),
        "oromifa/my" to ("The owner follows the noun as its own word: mana koo my house, mana kee your house, mana isaa his, mana ishee hers, mana keenya ours." to
            "ባለቤቱ ከስሙ በኋላ ለብቻው ይጻፋል፦ mana koo ቤቴ፣ mana kee ቤትህ፣ mana isaa ቤቱ፣ mana ishee ቤቷ፣ mana keenya ቤታችን።"),
        "oromifa/have" to ("qabuu is \"to have\". qaba I have, qabda you have, qabdi she has, qabna we have. Put hin before it for \"not\", and the last vowel changes: hin qabu." to
            "qabuu «መኖር/መያዝ» ነው፦ qaba አለኝ፣ qabda አለህ፣ qabdi አላት፣ qabna አለን። hin ሲቀድም አሉታዊ ይሆናል፦ hin qabu የለኝም።"),
        "oromifa/now" to ("Drop -uu from the dictionary form and add the ending: deemuu, deema I go, deemta you go, deemti she goes, deemna we go. Verbs ending in -chuu shift: nyaachuu gives nyaadha I eat, nyaatta you eat." to
            "ከመዝገበ ቃላቱ ቅርጽ -uu ን አውጥተህ መጨረሻውን ጨምር፦ deema እሄዳለሁ፣ deemta ትሄዳለህ፣ deemti ትሄዳለች፣ deemna እንሄዳለን።"),
        "oromifa/past" to ("Take the present and change the last vowel to -e: deema I go, deeme I went. deemna we go, deemne we went. \"They\" ends in -an: deeman." to
            "የአሁኑን ግሥ መጨረሻ አናባቢ ወደ -e ቀይር፦ deema እሄዳለሁ፣ deeme ሄድኩ፤ deemna እንሄዳለን፣ deemne ሄድን። ለ«እነሱ» -an ነው፦ deeman።"),
        "oromifa/not" to ("hin goes before the verb and the last vowel becomes -u: deema I go, hin deemu I don't go. \"They\" and \"you all\" end in -an: hin deeman." to
            "hin ከግሱ በፊት ይመጣል፣ መጨረሻው አናባቢ -u ይሆናል፦ deema እሄዳለሁ፣ hin deemu አልሄድም። ለብዙ ሰዎች -an ነው፦ hin deeman።"),
        "oromifa/before" to ("ture is \"was\". For \"didn't\" one form fits everyone: hin deemne means I, you, he or they didn't go. Only the pronoun tells you who." to
            "ture = ነበር። «አልሄደም» ለማለት አንድ ቅርጽ ለሁሉም ይሠራል፦ hin deemne። ማን እንደሆነ የሚነግርህ ተውላጠ ስሙ ብቻ ነው።"),
        "oromifa/work" to ("hojjechuu, to work, follows the -chuu pattern: hojjedha I work, hojjetta you work. In bituu, to buy, the t joins the ending: bitta you buy, binna we buy." to
            "hojjechuu መሥራት፦ hojjedha እሠራለሁ፣ hojjetta ትሠራለህ። bituu መግዛት፦ bita እገዛለሁ፣ binna እንገዛለን።"),
        "oromifa/know" to ("hin beeku, I don't know, will help you often. dubbachuu, to speak, works like nyaachuu: dubbadha I speak, dubbatta you speak." to
            "hin beeku = አላውቅም። dubbachuu መናገር እንደ nyaachuu ይሠራል፦ dubbadha እናገራለሁ፣ dubbatta ትናገራለህ።"),

        "somali/be" to ("ahay I am, tahay you are or she is, yahay he is, nahay we are. A small word points at the noun first: arday baan ahay, I am a student. For \"not\", ma … ihi, and ma … aha for he or she." to
            "ahay ነኝ፣ tahay ነህ ወይም ናት፣ yahay ነው፣ nahay ነን። አሉታዊ፦ ma ihi አይደለሁም፣ ma aha አይደለም።"),
        "somali/my" to ("The owner is an ending: guri house, gurigayga my house, gurigaaga yours, gurigiisa his, gurigeeda hers. After c the g drops out: magac name, magacayga my name." to
            "ባለቤቱ መጨረሻ ላይ ይጨመራል፦ guri ቤት፣ gurigayga ቤቴ፣ gurigaaga ቤትህ፣ gurigiisa ቤቱ፣ gurigeeda ቤቷ።"),
        "somali/have" to ("leeyahay is lee plus \"to be\", so the endings are ones you know: leeyahay, leedahay, leenahay. The negative is short: ma lihi, I don't have, ma laha, he or she doesn't have." to
            "leeyahay አለኝ፣ leedahay አለህ፣ leenahay አለን። አሉታዊ፦ ma lihi የለኝም፣ ma laha የለውም።"),
        "somali/now" to ("The verb ends in -aa, with -t- for \"you\" and \"she\" and -n- for \"we\": tagaa, tagtaa, tagnaa. waan, waad, wuu and way repeat who is acting, right before the verb." to
            "ግሱ በ-aa ያልቃል፦ tagaa እሄዳለሁ፣ tagtaa ትሄዳለህ ወይም ትሄዳለች፣ tagnaa እንሄዳለን። waan፣ waad፣ wuu፣ way ማን እንደሆነ ከግሱ በፊት ይናገራሉ።"),
        "somali/past" to ("Change -aa to -ay: tagaa I go, tagay I went. tagtaa becomes tagtay. \"They\" ends in -een: tageen. \"Come\" is irregular and changes at the front: imid, timid, yimid." to
            "-aa ወደ -ay ይለወጣል፦ tagaa እሄዳለሁ፣ tagay ሄድኩ። ለ«እነሱ» -een ነው፦ tageen። «መጣ» ግን ከፊት ይለወጣል፦ imid፣ timid፣ yimid።"),
        "somali/not" to ("Put ma before the verb and end it in -o: tagaa I go, ma tago I don't go. waan and waad disappear. \"They\" keeps -aan: ma tagaan." to
            "ma ከግሱ በፊት ይመጣል፣ መጨረሻው -o ይሆናል፦ tagaa እሄዳለሁ፣ ma tago አልሄድም። waan እና waad ይጠፋሉ።"),
        "somali/before" to ("joogay is \"was there\" or \"stayed\". For \"didn't\" one form fits everyone: ma tagin means I, you, he or they didn't go." to
            "joogay = ነበርኩ/ቆየሁ (በቦታ)። «አልሄደም» ለማለት አንድ ቅርጽ ለሁሉም ይሠራል፦ ma tagin።"),
        "somali/work" to ("Some verbs shift their middle: shaqeeyaa I work but shaqaysaa you work. iibsadaa I buy, iibsataa you buy, iibsannaa we buy." to
            "አንዳንድ ግሦች መሃላቸው ይለወጣል፦ shaqeeyaa እሠራለሁ፣ shaqaysaa ትሠራለህ። iibsadaa እገዛለሁ፣ iibsataa ትገዛለህ።"),
        "somali/know" to ("\"Know\" changes at the front, not the end: aqaan I know, taqaan you know, yaqaan he knows, naqaan we know. ma aqaan means \"I don't know\"." to
            "«ማወቅ» ከፊት ይለወጣል፦ aqaan አውቃለሁ፣ taqaan ታውቃለህ፣ yaqaan ያውቃል፣ naqaan እናውቃለን። ma aqaan = አላውቅም።"),

        "geez/be" to ("Ge'ez often needs no word for \"is\". For weight it adds ውእቱ: አነ ውእቱ, I am he. \"Am not\" is a verb: ኢኮንኩ I am not, ኢኮነ he is not, ኢኮነት she is not." to
            "ግዕዝ ብዙ ጊዜ «ነው» የሚል ቃል አያስፈልገውም። ለማጉላት ውእቱ ይጨመራል፦ አነ ውእቱ = እኔ ነኝ። አሉታዊው ግስ ነው፦ ኢኮንኩ አይደለሁም፣ ኢኮነ አይደለም፣ ኢኮነት አይደለችም።"),
        "geez/have" to ("There is no verb \"to have\". You say \"in me there is\": ብየ I have, ብከ you have, ቦቱ he has, ባቲ she has. Put አል- in front for \"not\": አልብየ I have none, አልቦ there is none." to
            "«አለኝ» የሚባለው በመስተዋድድ ነው፦ ብየ አለኝ፣ ብከ አለህ፣ ቦቱ አለው፣ ባቲ አላት። አል- ሲቀድም አሉታዊ ይሆናል፦ አልብየ የለኝም፣ አልቦ የለም።"),
        "geez/not" to ("Put ኢ- before the verb: ይበልዕ he eats, ኢይበልዕ he does not eat. With \"I\" the እ- turns to ይ-, so ኢይክል can mean \"I cannot\" or \"he cannot\". The pronoun tells you which." to
            "ኢ- ከግሱ በፊት ይመጣል፦ ይበልዕ ይበላል፣ ኢይበልዕ አይበላም። ለ«እኔ» እ- ወደ ይ- ይለወጣል፣ ስለዚህ ኢይክል «አልችልም» ወይም «አይችልም» ሊሆን ይችላል።"),
        "geez/work" to ("ገብረ is to do or make: እገብር I do, ገበርኩ I did. ተሣየጠ, to buy, begins with ተ-, the sign of doing something for oneself. In the present that ተ- melts into the ሣ: ይሣየጥ, he buys. Before most letters it stays as ት: ይትናገር, he speaks." to
            "ገብረ = ሠራ፣ አደረገ፦ እገብር እሠራለሁ፣ ገበርኩ ሠራሁ። ተሣየጠ = ገዛ። በአሁን ጊዜ ተ- በ ሣ ይዋጣል፦ ይሣየጥ ይገዛል። በብዙ ፊደላት ፊት ግን ት ሆኖ ይቀራል፦ ይትናገር ይናገራል።"),
        "geez/know" to ("አእመረ, to know, starts with አ-, so its present starts with ያ- or የ-: የአምር he knows, ኢየአምር he does not know. ተናገረ is to speak: እትናገር I speak." to
            "አእመረ = አወቀ። በአ- ስለሚጀምር የአሁኑ ጊዜ በየ- ይጀምራል፦ የአምር ያውቃል፣ ኢየአምር አያውቅም። ተናገረ = ተናገረ፦ እትናገር እናገራለሁ።"),
        "geez/kin" to ("አብ father, እኅው brother and ሐም father-in-law put -ኡ- before the ending: አቡየ my father, አቡከ your father, አቡሁ his father, አቡነ our father. That is why a bishop is called አቡነ." to
            "አብ፣ እኅው እና ሐም ከመጨረሻው በፊት -ኡ- ይጨምራሉ፦ አቡየ አባቴ፣ አቡከ አባትህ፣ አቡሁ አባቱ፣ አቡነ አባታችን። ለጳጳስ «አቡነ» የሚባለው ከዚህ ነው።"),
        "geez/to" to ("ለ to and ምስለ with take endings: ሊተ to me, ለከ to you, ሎቱ to him, ላቲ to her. ምስሌየ with me, ምስሌከ with you, ምስሌሁ with him. ዲበ, ኀበ and ላዕለ work like ምስለ: ዲቤሁ, ኀቤየ, ላዕሌነ." to
            "ለ እና ምስለ መጨረሻ ይቀበላሉ፦ ሊተ ለእኔ፣ ለከ ለአንተ፣ ሎቱ ለእሱ፣ ላቲ ለእሷ። ምስሌየ ከእኔ ጋር፣ ምስሌከ ከአንተ ጋር። ዲበ፣ ኀበ እና ላዕለ እንደ ምስለ ይሠራሉ።"),
        "geez/let" to ("To order someone, drop the first letter of the wish form: ይሑር let him go, ሑር go! Verbs with ተ- or አ- keep it: ተዘከር, remember! For a woman add -ኢ: ሑሪ. For several people add -ኡ: ሑሩ. For \"don't\", use ኢት-: ኢትፍራህ, do not be afraid." to
            "ለትእዛዝ የ«ይሑር» የመጀመሪያ ፊደል ይወድቃል፦ ይሑር ይሂድ፣ ሑር ሂድ፣ ሑሪ ሂጂ፣ ሑሩ ሂዱ። ለክልከላ ኢት- ይጨመራል፦ ኢትፍራህ አትፍራ።"),
        "geez/me" to ("Who receives the action is added to the end of the verb: ወሀበ he gave, ወሀበኒ he gave me, ወሀበከ he gave you, ወሀቦ he gave him, ወሀባ he gave her, ወሀበነ he gave us, ወሀቦሙ he gave them." to
            "ድርጊቱን የሚቀበለው በግሱ መጨረሻ ይጨመራል፦ ወሀበ ሰጠ፣ ወሀበኒ ሰጠኝ፣ ወሀበከ ሰጠህ፣ ወሀቦ ሰጠው፣ ወሀባ ሰጣት፣ ወሀበነ ሰጠን፣ ወሀቦሙ ሰጣቸው።"),
        "geez/my" to ("Endings show the owner, much as in Amharic and Tigrinya: ቤትየ my house, ቤትከ yours (a man's), ቤትኪ (a woman's), ቤቱ his, ቤታ hers, ቤትነ ours." to
            "ባለቤቱ በመጨረሻው ይታወቃል፦ ቤትየ ቤቴ፣ ቤትከ ቤትህ፣ ቤትኪ ቤትሽ፣ ቤቱ ቤቱ፣ ቤታ ቤቷ፣ ቤትነ ቤታችን።"),
        "geez/now" to ("The start shows who: እ- or አ- I, ት- you or she, ይ- he, ን- we. With \"you all\" and \"they\" the end becomes -ኡ: ይበልዑ, they eat." to
            "የግሱ መጀመሪያ ማን እንደሆነ ያሳያል፦ እ- ወይም አ- እኔ፣ ት- አንተ ወይም እሷ፣ ይ- እሱ፣ ን- እኛ። ይበልዑ = ይበላሉ።"),
        "geez/past" to ("The end shows who, and nothing is added in front: መጻእኩ I came, መጻእከ you came, መጽአ he came, መጽአት she came, መጻእነ we came. Tigrinya and Amharic endings grew from the same source." to
            "ማን እንደሆነ መጨረሻው ያሳያል፦ መጻእኩ መጣሁ፣ መጻእከ መጣህ፣ መጽአ መጣ፣ መጽአት መጣች፣ መጻእነ መጣን።"),
        "geez/before" to ("Put ኢ- before the verb for \"not\": መጽአ he came, ኢመጽአ he did not come. Nothing is added at the end." to
            "ለአሉታዊ ኢ- ከግሱ በፊት ይጨመራል፦ መጽአ መጣ፣ ኢመጽአ አልመጣም። መጨረሻው አይለወጥም።"),

        "english/be" to ("Use am with I, is with he and she, and are with everyone else. Add not, or the short -n't: isn't, aren't." to "I ከሆነ am፣ he ወይም she ከሆነ is፣ ለሌሎች ሁሉ are። ለአሉታዊ not ጨምር፦ isn't፣ aren't።"),
        "english/my" to ("The owner comes before the noun: my house, his house, her house. Nothing changes in the noun." to "ባለቤቱ ከስሙ በፊት ይመጣል፦ my house ቤቴ፣ his house ቤቱ፣ her house ቤቷ። ስሙ አይለወጥም።"),
        "english/have" to ("Have for everyone, but has with he and she. In the negative it is doesn't have, not doesn't has." to "ለሁሉም have፣ ለhe እና she ግን has። አሉታዊው doesn't have ነው እንጂ doesn't has አይደለም።"),
        "english/now" to ("Only he and she change the verb: I go, he goes. I eat, she eats. Always say the pronoun." to "ግሱ የሚለወጠው ለhe እና ለshe ብቻ ነው፦ I go፣ he goes። ተውላጠ ስሙን ሁልጊዜ ተናገር።"),
        "english/past" to ("The past is the same for everyone: I went, he went, they went. Common verbs have their own past form, so learn them as pairs: go went, eat ate, come came." to "ያለፈው ለሁሉም አንድ ነው፦ I went፣ he went። እንደ ጥንድ ያዛቸው፦ go went፣ eat ate፣ come came።"),
        "english/not" to ("Put don't before the verb, or doesn't with he and she. The verb then loses its -s: he goes, he doesn't go." to "don't ከግሱ በፊት፣ ለhe እና she doesn't። ግሱ -s ያጣል፦ he goes፣ he doesn't go።"),
        "english/before" to ("Was with I, he and she, were with the rest. For \"not\", didn't plus the plain verb: he went, he didn't go." to "was ለI፣ he፣ she፤ were ለሌሎች። አሉታዊ፦ didn't እና መሠረታዊው ግሥ፦ he didn't go።"),
        "english/work" to ("Many verbs add -ed for the past: work, worked. Buy is different: bought." to "ብዙ ግሦች -ed ይጨምራሉ፦ work፣ worked። buy ግን bought ይሆናል።"),
        "english/know" to ("Know and speak have their own past forms: knew and spoke. \"I don't know\" is a very useful sentence." to "ያለፈ ጊዜያቸው የተለየ ነው፦ knew፣ spoke። I don't know = አላውቅም።")
    )
}
