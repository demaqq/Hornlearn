package com.example.course

/**
 * Topics only Ge'ez learners see. The Ge'ez comes from Kidane Wold Kifle's dictionary and the Ge'ez Bible, and every sentence
 * is a verse or part of one. docs/content-review.csv marks the translations a speaker still has to check.
 */
internal val geezTopics: List<Topic> = listOf(
    WordBank.topic("gzchurch", "⛪", "In church|በቤተ ክርስቲያን|ኣብ ቤተ ክርስቲያን|Mana sagadaa keessa|Kaniisadda", """
        ⛪|priest|ካህን|ካህን|luba||ካህን
        🕯️|deacon|ዲያቆን|ዲያቆን|||ዲያቆን
        🧎🏾|monk|መነኩሴ|ፈላሲ|||መነኮስ
        😇|saint|ቅዱስ|ቅዱስ|||ቅዱስ
        🙏🏾|prayer|ጸሎት|ጸሎት|kadhata||ጸሎት
        🍽️|fasting|ጾም|ጾም||soon|ጾም
        🎉|feast day|በዓል|በዓል|||በዓል
        ✝️|cross|መስቀል|መስቀል|||መስቀል
        🔥|altar|መሠዊያ|መሰውኢ|||ምሥዋዕ
        💨|incense|ዕጣን|ዕጣን|||ዕጣን
        💧|baptism|ጥምቀት|ጥምቀት|||ጥምቀት
        👼🏾|angel|መልአክ|መልኣኽ|ergamaa||መልአክ
    """, """
        🙏🏾|Our Father in heaven, may your name be kept holy.|በሰማያት የምትኖር አባታችን ሆይ፣ ስምህ ይቀደስ።|ኣብ ሰማያት እትነብር ኣቦና፣ ስምካ ይቀደስ።|||አቡነ ዘበሰማያት ይትቀደስ ስምከ።
        🕊️|Peace be with you.|ሰላም ለእናንተ ይሁን።|ሰላም ንዓኻትኩም ይኹን።|||ሰላም ለክሙ።
        🍞|Give us today our daily bread.|የዕለት እንጀራችንን ዛሬ ስጠን።|ናይ ዕለት እንጌራና ሎሚ ሃበና።|||ሲሳየነ ዘለለ ዕለትነ ሀበነ ዮም።
    """, only = "geez"),
    WordBank.topic("gzfaith", "🕊️", "Faith|እምነት|እምነት|Amantii|Iimaanka", """
        ✨|God|እግዚአብሔር|እግዚኣብሄር|waaqa|Ilaah|እግዚአብሔር
        🌬️|spirit|መንፈስ|መንፈስ|hafuura||መንፈስ
        🫀|soul|ነፍስ|ነፍሲ|lubbuu||ነፍስ
        📿|faith|ሃይማኖት|እምነት|amantii||ሃይማኖት
        🤲🏾|mercy|ምሕረት|ምሕረት|araara|naxariis|ምሕረት
        ⚠️|sin|ኃጢአት|ሓጢኣት|cubbuu||ኀጢአት
        🌿|blessing|በረከት|በረኸት|eebba||በረከት
        🎶|praise|ምስጋና|ምስጋና|galata||ስብሐት
        🤝🏾|covenant|ቃል ኪዳን|ኪዳን|||ኪዳን
        🌅|resurrection|ትንሣኤ|ትንሳኤ|||ትንሣኤ
        🫶🏾|salvation|ድኅነት|ድሕነት|||መድኀኒት
        👑|glory|ክብር|ክብሪ|||ክብር
    """, """
        ☀️|I am the light of the world.|እኔ የዓለም ብርሃን ነኝ።|ኣነ ብርሃን ዓለም እየ።|||አነ ውእቱ ብርሃኑ ለዓለም።
        💪🏾|Nothing is impossible for God.|ለእግዚአብሔር የሚሳነው ነገር የለም።|ንእግዚኣብሄር ዝሰኣኖ ነገር የልቦን።|||አልቦ ነገር ዘይሰአኖ ለእግዚአብሔር።
        🫶🏾|Do everything in love.|ሁሉን በፍቅር አድርጉ።|ንዅሉ ብፍቕሪ ግበርዎ።|||ወኵሎ በተፋቅሮ ግበሩ።
    """, only = "geez"),
    WordBank.topic("gzking", "👑", "Kings and kingdoms|ነገሥታትና መንግሥታት|ነገስታትን መንግስታትን|Moototaa fi mootummaa|Boqorro iyo boqortooyo", """
        🏛️|kingdom|መንግሥት|መንግስቲ|mootummaa||መንግሥት
        👸🏾|queen|ንግሥት|ንግስቲ|mootittii|boqorad|ንግሥት
        🪑|throne|ዙፋን|ዝፋን|||መንበር
        👑|crown|ዘውድ|ዘውዲ|gonfoo||አክሊል
        ⚖️|judge|ዳኛ|ፈራዲ|abbaa murtii|garsoore|መኰንን
        ⚔️|sword|ሰይፍ|ሰይፊ|billaa|seef|ሰይፍ
        🛡️|shield|ጋሻ|ዋልታ|gaachana||ወልታ
        🔱|spear|ጦር|ኩናት||waran|ኵናት
        🧎🏾|servant|አገልጋይ|ኣገልጋሊ|||ገብር
        👥|nation|ሕዝብ|ህዝቢ|||ሕዝብ
        📜|command|ትእዛዝ|ትእዛዝ|ajaja|amar|ትእዛዝ
        🥇|gold|ወርቅ|ወርቂ|warqee|dahab|ወርቅ
    """, """
        🏠|Solomon built him a house.|ሰሎሞን ቤት ሠራለት።|ሰሎሞን ቤት ሰርሓሉ።|||ሰሎሞን ሐነጸ ሎቱ ቤተ።
        🎉|There was great joy in that city.|በዚያች ከተማ ታላቅ ደስታ ሆነ።|ኣብታ ከተማ ዓቢ ሓጐስ ኮነ።|||ወኮነ ዐቢይ ፍሥሓ በይእቲ ሀገር።
        🙋🏾|I am Abraham's servant.|እኔ የአብርሃም አገልጋይ ነኝ።|ኣነ ኣገልጋሊ ኣብርሃም እየ።|||ገብረ አብርሃም አነ።
    """, only = "geez"),
    WordBank.topic("gzworld", "🌌", "Creation|ፍጥረት|ፍጥረት|Uumama Waaqaa|Abuurka", """
        🌱|creation|ፍጥረት|ፍጥረት|||ፍጥረት
        ⚡|lightning|መብረቅ|በርቂ|balaqqeessa||መብረቅ
        ⛈️|thunder|ነጎድጓድ|ነጐዳ|guungummii balaqqeessaa||ነጐድጓድ
        🏝️|island|ደሴት|ደሴት|odola|jasiirad|ደሴት
        🌾|field|እርሻ|ግራት|dirree|beer|ገራህት
        🏜️|wilderness|ምድረ በዳ|በረኻ|||ገዳም
        🍃|leaf|ቅጠል|ቆጽሊ|baala|caleen|ቈጽል
        🪴|root|ሥር|ሱር|hundee||ሥርው
        🌰|seed|ዘር|ዘርኢ|sanyii||ዘርእ
        💨|dust|አቧራ|ሓመድ|awwaara||መሬት
        🌊|flood|ጎርፍ|ውሕጅ|lolaa||አይኅ
        🐚|depth|ጥልቀት|ዕምቆት|gadi fageenya||ዕመቅ
    """, """
        🌍|In the beginning God made heaven and earth.|በመጀመሪያ እግዚአብሔር ሰማይንና ምድርን ፈጠረ።|ብመጀመርታ እግዚኣብሄር ሰማይን ምድርን ፈጠረ።|||በቀዳሚ ገብረ እግዚአብሔር ሰማየ ወምድረ።
        👍🏾|God saw that it was good.|እግዚአብሔርም መልካም እንደ ሆነ አየ።|እግዚኣብሄር ጽቡቕ ምዃኑ ረኣየ።|||ርእየ እግዚአብሔር ከመ ሠናይ።
    """, only = "geez"),
    WordBank.topic("gzverbs1", "🏃🏾", "First verbs|የመጀመሪያ ግሦች|ናይ መጀመርታ ግስታት|Xumuraalee jalqabaa|Falalka koowaad", """
        🚶🏾|to go|መሄድ|ምኻድ|deemuu|tag|ሖረ
        👋🏾|to come|መምጣት|ምምጻእ|dhufuu|kaalay|መጽአ
        🪑|to sit|መቀመጥ|ኮፍ ምባል|taa'uu|fadhiiso|ነበረ
        🧍🏾|to stand|መቆም|ደው ምባል|dhaabachuu|istaag|ቆመ
        🚪|to enter|መግባት|ምእታው|seenuu|gal|ቦአ
        🌤️|to go out|መውጣት|ምውጻእ|ba'uu|bax|ወፅአ
        ↩️|to return|መመለስ|ምምላስ|deebi'uu|noqo|ገብአ
        📨|to send|መላክ|ምልኣኽ|erguu|dir|ፈነወ
        🍽️|to eat|መብላት|ምብላዕ|nyaachuu|cun|በልዐ
        🥤|to drink|መጠጣት|ምስታይ|dhuguu|cab|ሰትየ
        💬|to speak|መናገር|ምዝራብ|dubbachuu|hadal|ተናገረ
        🛠️|to do|ማድረግ|ምግባር|hojjechuu|samee|ገብረ
    """, """
        👣|He left everything and followed him.|ሁሉን ትቶ ተከተለው።|ንዅሉ ሓዲጉ ሰዓቦ።|||ወኀደገ ኵሎ ወተለዎ።
        ✍🏾|He wrote him a letter.|ደብዳቤ ጻፈለት።|ደብዳበ ጸሓፈሉ።|||ወጸሐፈ ሎቱ መጽሐፈ።
        👋🏾|Come, follow me.|ና፣ ተከተለኝ።|ንዓ፣ ሰዓበኒ።|||ነዓ ትልወኒ።
    """, only = "geez"),
    WordBank.topic("gzverbs2", "📖", "Verbs of prayer and study|የጸሎትና የትምህርት ግሦች|ግስታት ጸሎትን ትምህርትን|Xumuraalee kadhataa fi barnootaa|Falalka tukashada iyo waxbarashada", """
        🙏🏾|to pray|መጸለይ|ምጽላይ|kadhachuu|tuko|ጸለየ
        📿|to believe|ማመን|ምእማን|amanuu|rumayso|አምነ
        🎶|to praise|ማመስገን|ምምስጋን|galateeffachuu||ሰብሐ
        🌿|to bless|መባረክ|ምብራኽ|eebbisuu||ባረከ
        👩🏾‍🏫|to teach|ማስተማር|ምምሃር|barsiisuu|bar|መሀረ
        📖|to read|ማንበብ|ምንባብ|dubbisuu|akhri|አንበበ
        ✍🏾|to write|መጻፍ|ምጽሓፍ|barreessuu|qor|ጸሐፈ
        🏗️|to build|መገንባት|ምህናጽ|ijaaruu|dhis|ሐነጸ
        🌱|to plant|መትከል|ምትካል||dhir|ተከለ
        🛡️|to keep|መጠበቅ|ምሕላው|eeguu|hay|ዐቀበ
        🫶🏾|to save|ማዳን|ምድሓን|fayyisuu|badbaadi|አድኀነ
        🧠|to know|ማወቅ|ምፍላጥ|beekuu|garo|አእመረ
    """, """
        👂🏾|Hear the word of God.|የእግዚአብሔርን ቃል ስሙ።|ቃል እግዚኣብሄር ስምዑ።|||ስምዑ ቃለ እግዚአብሔር።
        📅|Remember the Sabbath day.|የሰንበትን ቀን አስብ።|መዓልቲ ሰንበት ዘክር።|||ተዘከር ዕለተ ሰንበት።
        ⚖️|Do not judge, so that you are not judged.|እንዳይፈረድባችሁ አትፍረዱ።|ከይፍረደኩም ኣይትፍረዱ።|||ኢትኰንኑ ከመ ኢትትኰነኑ።
    """, only = "geez"),
    WordBank.topic("gzverbs3", "🌅", "Life and feelings|ሕይወትና ስሜት|ህይወትን ስምዒትን|Jireenyaa fi miira|Nolol iyo dareen", """
        👶🏾|to be born|መወለድ|ምውላድ|dhalachuu||ተወልደ
        🌱|to live|መኖር|ምንባር|jiraachuu|nool|ሐይወ
        🪦|to die|መሞት|ምሟት|du'uu|dhinto|ሞተ
        🧍🏾|to rise|መነሣት|ምትንሳእ|ol ka'uu|kac|ተንሥአ
        🍂|to fall|መውደቅ|ምውዳቕ|kufuu|dhac|ወድቀ
        😢|to weep|ማልቀስ|ምብካይ|boo'uu|ooy|በከየ
        😄|to rejoice|መደሰት|ምሕጓስ|||ተፈሥሐ
        😨|to be afraid|መፍራት|ምፍራህ|||ፈርሀ
        🌫️|to forget|መርሳት|ምርሳዕ|irraanfachuu|illow|ረሥዐ
        💭|to remember|ማስታወስ|ምዝካር|yaadachuu|xasuuso|ተዘከረ
        😴|to sleep|መተኛት|ምድቃስ|rafuu|hurdo|ኖመ
        ❤️|to love|መውደድ|ምፍቃር|||አፍቀረ
    """, """
        🫂|Do not be afraid.|አትፍራ።|ኣይትፍራህ።|||ኢትፍራህ።
        🍽️|He ate and drank.|በላ ጠጣም።|በልዐን ሰተየን።|||በልዐ ወሰትየ።
        🌾|The famine was severe in the land.|በምድሩ ረሃብ ጸና።|ኣብታ ሃገር ጥሜት ጸንዐ።|||ጸንዐ ረኃብ ውስተ ብሔር።
    """, only = "geez"),
    WordBank.topic("gzpeople", "🧔🏾", "What people are like|የሰው ጠባይ|ጠባይ ሰብ|Amala namaa|Dabeecadda dadka", """
        ⚖️|righteous|ጻድቅ|ጻድቕ|||ጻድቅ
        🦉|wise|ጥበበኛ|ለባም|ogeessa||ጠቢብ
        💪🏾|mighty|ኃያል|ሓያል|||ኀያል
        🙇🏾|humble|ትሑት|ትሑት|gadi of deebisaa||ትሑት
        🤲🏾|merciful|መሐሪ|መሓሪ|||መሐሪ
        😊|blessed|ብፁዕ|ብጹእ|eebbifamaa||ብፁዕ
        🦯|blind|ዕውር|ዕዉር|jaamaa|indhoole|ዕዉር
        🤒|sick|ሕመምተኛ|ሕሙም|dhibamaa|buka|ሕሙም
        💎|precious|ክቡር|ክቡር||qaali|ክቡር
        🫥|hidden|ድብቅ|ሕቡእ|dhokataa||ኅቡእ
        🌟|pure|ንጹሕ|ንጹህ|||ንጹሕ
        🧓🏾|old man|ሽማግሌ|ሽማግለ|||አረጋዊ
    """, """
        🕵🏾|Who is this?|ይህ ማን ነው?|እዚ መን እዩ?|||መኑ ውእቱ ዝንቱ?
        👂🏾|He who has ears to hear, let him hear.|የሚሰማ ጆሮ ያለው ይስማ።|ዚሰምዕ እዝኒ ዘለዎ ይስማዕ።|||ዘቦ እዝን ሰሚዐ ለይስማዕ።
    """, only = "geez"),
    WordBank.topic("gzwords", "🔗", "Little words|ትንንሽ ቃላት|ንኣሽቱ ቃላት|Jechoota xixiqqoo|Erayo yaryar", """
        🧩|that, so that|ዘንድ|ከም|||ከመ
        ⏰|when|በ… ጊዜ|ምስ|yeroo|marka|ሶበ
        ❔|if|ከሆነ|እንተ|yoo|haddii|እመ
        ➡️|until|እስከ|ክሳብ|hamma|ilaa|እስከ
        📍|on, upon|ላይ|ኣብ ልዕሊ|||ዲበ
        📥|in, into|ውስጥ|ኣብ ውሽጢ|||ውስተ
        🧲|towards|ወደ|ናብ|||ኀበ
        💬|about, because of|ስለ|ብዛዕባ|||በእንተ
        🔁|again|እንደገና|እንደገና|irra deebiin|mar kale|ካዕበ
        ♾️|forever|ለዘለዓለም|ንዘለኣለም|barabaraan||ለዓለም
        ✅|truly|በእውነት|ብሓቂ|||አማን
        👉🏾|look!|እነሆ|እንሆ|||ናሁ
    """, """
        🛠️|What shall we do?|ምን እናድርግ?|እንታይ ንግበር?|||ምንተ ንግበር?
        🗺️|Where is he?|የት አለ?|ኣበይ ኣሎ?|||አይቴ ሀሎ?
        📣|See, I have told you beforehand.|እነሆ፣ አስቀድሜ ነገርኋችሁ።|እንሆ፣ ኣቐዲመ ነገርኩኹም።|||ናሁ አቅደምኩ ነጊሮተክሙ።
    """, only = "geez"),
    WordBank.topic("gzfarm", "🌾", "Animals and crops|እንስሳትና እህል|እንስሳትን እኽልን|Bineensotaa fi midhaan|Xoolaha iyo dalagga", """
        🦅|eagle|ንስር|ንስሪ|joobira|gorgor|ንስር
        🕊️|dove|ርግብ|ርግቢ|||ርግብ
        🐍|snake|እባብ|ተመን|bofa|mas|አርዌ ምድር
        🐆|leopard|ነብር|ነብሪ||shabeel|ነምር
        🐺|wolf|ተኩላ|ተኹላ|yeeyyii|yey|ተኵላ
        🐂|ox|በሬ|ብዕራይ|sangaa|dibi|ሶር
        🌾|wheat|ስንዴ|ስርናይ|qamadii|qamadi|ሥርናይ
        🌱|barley|ገብስ|ስገም|garbuu||ስገም
        🍇|vine, wine|ወይን|ወይኒ|||ወይን
        🫐|fig|በለስ|በለስ|||በለስ
    """, only = "geez"),
    WordBank.topic("gzbook", "📜", "Books and learning|መጻሕፍትና ትምህርት|መጻሕፍትን ትምህርትን|Kitaabotaa fi barnoota|Buugaag iyo aqoon", """
        🧑🏾‍🎓|disciple|ደቀ መዝሙር|ወደ መዝሙር|barataa||ረድእ
        🔤|letter of the alphabet|ፊደል|ፊደል|||ፊደል
        📑|chapter|ምዕራፍ|ምዕራፍ|||ምዕራፍ
        🪜|grammar|ሰዋስው|ሰዋስው|||ሰዋስው
        🎼|church poetry|ቅኔ|ቅኔ|||ቅኔ
        📜|parchment|ብራና|ብራና|||ብራና
        ✍🏾|scribe|ጸሐፊ|ጸሓፊ|||ጸሐፊ
        🦉|wisdom|ጥበብ|ጥበብ|ogummaa||ጥበብ
        🧠|knowledge|እውቀት|ፍልጠት|beekumsa|aqoon|አእምሮ
        🗣️|translation|ትርጉም|ትርጉም||turjumaad|ትርጓሜ
        🏛️|history|ታሪክ|ታሪኽ|seenaa|taariikh|ታሪክ
        📚|teaching|ትምህርት|ትምህርቲ|||ትምህርት
    """, only = "geez")
)
