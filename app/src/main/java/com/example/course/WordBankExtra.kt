package com.example.course

/**
 * The larger half of the course. Every translation here was kept only if a human source supports it:
 * GATITOS and SMOL (professional translators, Google, CC BY 4.0) or PanLex (published dictionaries, CC0).
 * The "Real talk" sentences are SMOL translations, lightly trimmed. See docs/DATA-SOURCES.md.
 */
internal val extraTopics: List<Topic> = listOf(
    WordBank.topic("days", "📆", "Days of the week|የሳምንቱ ቀናት|መዓልታት ሰሙን|Guyyoota torbanii|Maalmaha toddobaadka", """
        1️⃣|Monday|ሰኞ|ሰኑይ|Wiixata|Isniin|ሰኑይ
        2️⃣|Tuesday|ማክሰኞ|ሰሉስ|Kibxata|Talaado|ሠሉስ
        3️⃣|Wednesday|ረቡዕ|ረቡዕ|Roobii|Arbaca|ረቡዕ
        4️⃣|Thursday|ሐሙስ|ሓሙስ|Kamisa|Khamiis|ኀሙስ
        5️⃣|Friday|ዓርብ|ዓርቢ|Jimaata|Jimco|ዓርብ
        6️⃣|Saturday|ቅዳሜ|ቀዳም|Sanbata|Sabti|ቀዳሚት
        7️⃣|Sunday|እሑድ|ሰንበት|Dilbata|Axad|እሑድ
    """),
    WordBank.topic("animals", "🐪", "Animals|እንስሳት|እንስሳታት|Bineensota|Xayawaanka", """
        🐄|cow|ላም|ላሕሚ|Sa'a|Sac|ላህም
        🐐|goat|ፍየል|ጤል|Re'ee|Ri|ጠሊ
        🐑|sheep|በግ|በጊዕ|Hoolaa|Ido|በግዕ
        🐎|horse|ፈረስ|ፈረስ|Farda|Faras|ፈረስ
        🫏|donkey|አህያ|ኣድጊ|Harree|Dameer|አድግ
        🐪|camel|ግመል|ገመል|Gaala|Geel|ገመል
        🐔|chicken|ዶሮ|ደርሆ|Lukkuu|Digaag|ዶርሆ
        🐈|cat|ድመት|ድሙ|Adurree|Bisad|
        🐕|dog|ውሻ|ከልቢ|Saree|Ey|ከልብ
        🦁|lion|አንበሳ|ኣንበሳ|Leenca|Libaax|አንበሳ
        🐦|bird|ወፍ|ዑፍ|Simbirroo|Shimbir|ዖፍ
        🐟|fish|ዓሣ|ዓሳ|Qurxummii|Kalluun|ዓሣ
    """),
    WordBank.topic("pantry", "🍯", "In the kitchen|በኩሽና|ኣብ ክሽነ|Kushiinaa keessa|Jikada", """
        🧅|onion|ሽንኩርት|ሽጉርቲ|Qullubbii|Basal|
        🍅|tomato|ቲማቲም|ኮሚደረ|Timaatima|Tamaandho|
        🥔|potato|ድንች|ድንሽ|Dinnicha|Baradho|
        🍌|banana|ሙዝ|ባናና|Muuzii|Muus|
        🍚|rice|ሩዝ|ሩዝ|Ruuzii|Bariis|
        🍬|sugar|ስኳር|ሽኮር|Shukkaara|Sonkor|
        🍯|honey|ማር|መዓር|Damma|Malab|መዓር
        🧈|butter|ቅቤ|ጠስሚ|Dhadhaa|Subag|ቅብዕ
        🫒|oil|ዘይት|ዘይቲ|Zayita|Saliid|ዘይት
        🍎|fruit|ፍራፍሬ|ፍረ|Muduraa|Miro|ፍሬ
        🥬|vegetables|አትክልት|ኣሕምልቲ|Kuduraa|Khudaar|ሐምል
    """),
    WordBank.topic("house2", "🪟", "Around the house|የቤት ክፍሎች|ክፍልታት ገዛ|Kutaalee manaa|Qaybaha guriga", """
        🛋️|room|ክፍል|ክፍሊ|Kutaa|Qol|
        🪟|window|መስኮት|መስኮት|Foddaa|Daaqad|መስኮት
        🍳|kitchen|ኩሽና|ክሽነ|Kushiinaa|Jiko|
        🔪|knife|ቢላ|ካራ|Haaduu|Mindi|መጥባሕት
        🍽️|plate|ሳህን|ሸሓኒ|Gabatee|Saxan|
        🥛|cup|ኩባያ|ኩባያ|Waancaa|Koob|ጽዋዕ
        🥄|spoon|ማንኪያ|ማንካ|Fal'aana|Malqacad|
        🧱|wall|ግድግዳ|መንደቕ|Keenyan|Gidaar|አረፍት
        🚽|toilet|ሽንት ቤት|ሽቓቕ|Mana fincaanii|Musqul|
    """),
    WordBank.topic("tens", "💯", "Bigger numbers|ትልልቅ ቁጥሮች|ዓበይቲ ቁጽርታት|Lakkoofsa gurguddaa|Tirooyin waaweyn", """
        2️⃣0️⃣|twenty|ሃያ|ዕስራ|Diigdama|Labaatan|ዕሥራ
        3️⃣0️⃣|thirty|ሠላሳ|ሰላሳ|Soddoma|Soddon|ሠላሳ
        4️⃣0️⃣|forty|አርባ|ኣርብዓ|Afurtama|Afartan|አርብዓ
        5️⃣0️⃣|fifty|ሃምሳ|ሓምሳ|Shantama|Konton|ኀምሳ
        6️⃣0️⃣|sixty|ስልሳ|ስሳ|Jaatama|Lixdan|ስሳ
        7️⃣0️⃣|seventy|ሰባ|ሰብዓ|Torbaatama|Toddobaatan|ሰብዓ
        8️⃣0️⃣|eighty|ሰማንያ|ሰማንያ|Saddeettama|Siddeetan|ሰማንያ
        9️⃣0️⃣|ninety|ዘጠና|ተስዓ|Sagaltama|Sagaashan|ተስዓ
        💯|hundred|መቶ|ሚእቲ|Dhibba|Boqol|ምእት
        🔢|thousand|ሺህ|ሽሕ|Kuma|Kun|
    """),
    WordBank.topic("jobs", "🧑🏾‍🌾", "Jobs|ሙያዎች|ሞያታት|Ogummaa|Shaqooyinka", """
        🧑🏾‍🏫|teacher|መምህር|መምህር|Barsiisaa|Macallin|መምህር
        🧑🏾‍⚕️|doctor|ሐኪም|ሓኪም|Doktora|Dhakhtar|
        🧑🏾‍🎓|student|ተማሪ|ተማሃራይ|Barataa|Arday|
        🧑🏾‍🌾|farmer|ገበሬ|ሓረስታይ|Qotee bulaa|Beeraley|
        🚕|driver|ሹፌር|ዘዋሪ|Konkolaachisaa|Darawal|
        🛍️|merchant|ነጋዴ|ነጋዳይ|Daldalaa||ነጋዲ
        👮🏾|police|ፖሊስ|ፖሊስ|Poolisii|Booliis|
        💉|nurse|ነርስ|ነርስ|Narsii|Kalkaaliye|
        👷🏾|worker|ሠራተኛ|ሰራሕተኛ|Hojjetaa|Shaqaale|
        🪖|soldier|ወታደር|ወተሃደር|Loltuu|Askari|ሐራ
    """),
    WordBank.topic("health", "🩺", "Health|ጤና|ጥዕና|Fayyaa|Caafimaadka", """
        💪🏾|health|ጤና|ጥዕና|Fayyaa|Caafimaad|
        🤒|illness|በሽታ|ሕማም|Dhukkuba|Cudur|ደዌ
        💊|medicine|መድኃኒት|መድሓኒት|Qoricha|Daawo|ፈውስ
        😣|pain|ሕመም|ቃንዛ|Dhukkubbii|Xanuun|ሕማም
        🌡️|fever|ትኩሳት|ረስኒ|Dhaqna gubaa|Qandho|
        😷|cough|ሳል|ሰዓል|Qufaa|Qufac|
        🩸|blood|ደም|ደም|Dhiiga|Dhiig|ደም
        🆘|help|እርዳታ|ሓገዝ|Gargaarsa|Caawimaad|ረድኤት
    """),
    WordBank.topic("feelings", "💛", "Feelings|ስሜቶች|ስምዒታት|Miira|Dareenka", """
        ❤️|love|ፍቅር|ፍቕሪ|Jaalala|Jacayl|ፍቅር
        😄|joy|ደስታ|ሓጎስ|Gammachuu|Farxad|ፍሥሓ
        😢|sadness|ሐዘን|ሓዘን|Gadda|Murugo|ኀዘን
        😨|fear|ፍርሃት|ፍርሒ|Sodaa|Cabsi|ፍርሀት
        😡|anger|ቁጣ|ቁጥዐ|Aarii|Cadho|መዓት
        🕊️|peace|ሰላም|ሰላም|Nagaa|Nabad|ሰላም
        🌅|hope|ተስፋ|ተስፋ|Abdii|Rajo|ተስፋ
        💭|dream|ሕልም|ሕልሚ|Abjuu|Riyo|ሕልም
        😴|sleep|እንቅልፍ|ድቃስ|Hirriba|Hurdo|ንዋም
        💎|truth|እውነት|ሓቂ|Dhugaa|Run|ጽድቅ
    """),
    WordBank.topic("land", "🌊", "Land and water|መሬትና ውሃ|መሬትን ማይን|Lafaa fi bishaan|Dhul iyo biyo", """
        🌬️|wind|ነፋስ|ንፋስ|Bubbee|Dabayl|ነፋስ
        🏞️|river|ወንዝ|ሩባ|Laga|Webi|ፈለግ
        🌊|sea|ባሕር|ባሕሪ|Galaana|Bad|ባሕር
        🛶|lake|ሐይቅ|ቀላይ|Haroo|Haro|ቀላይ
        🪨|stone|ድንጋይ|እምኒ|Dhagaa|Dhagax|እብን
        🌸|flower|አበባ|ዕምባባ|Abaaboo|Ubax|ጽጌ
        🌿|grass|ሣር|ሳዕሪ|Marga|Caws|ሣዕር
        🌲|forest|ጫካ|ጫካ|Bosona|Kayn|ዖም
        ⭐|star|ኮከብ|ኮኾብ|Urjii|Xiddig|ኮከብ
        ☁️|cloud|ደመና|ደበና|Duumessa|Daruur|ደመና
        🏖️|sand|አሸዋ|ሑጻ|Cirracha|Ciid|ኆጻ
    """),
    WordBank.topic("body2", "👃🏾", "More of the body|ተጨማሪ የአካል ክፍሎች|ተወሳኺ ክፍሊ ኣካል|Kutaalee qaamaa|Qaybaha jirka", """
        👃🏾|nose|አፍንጫ|ኣፍንጫ|Funyaan|San|አንፍ
        💇🏾|hair|ፀጉር|ጸጉሪ|Rifeensa|Timo|ሥዕርት
        🧣|neck|አንገት|ክሳድ|Morma|Qoor|ክሳድ
        🫃🏾|stomach|ሆድ|ከብዲ|Garaa|Calool|ከርሥ
        ☝🏾|finger|ጣት|ኣጻብዕ|Quba|Far|አጽባዕት
        🦵🏾|knee|ጉልበት|ብርኪ|Jilba|Jilib|ብርክ
        🔙|back|ጀርባ|ሕቖ|Dugda|Dhabar|ዘባን
        🙂|face|ፊት|ገጽ|Fuula|Weji|ገጽ
        🧴|skin|ቆዳ|ቆርበት|Gogaa|Maqaar|ማእስ
        🦴|bone|አጥንት|ዓጽሚ|Lafee|Laf|ዐጽም
        👅|tongue|ምላስ|መልሓስ|Arraba|Carrab|ልሳን
    """),
    WordBank.topic("describe2", "⚖️", "Opposites|ተቃራኒዎች|ኣንጻራት|Faallaa|Lidka", """
        📏|short|አጭር|ሓጺር|Gabaabaa|Gaaban|ኀጺር
        🏋🏾|heavy|ከባድ|ከቢድ|Ulfaataa|Culus|ክቡድ
        🪶|easy|ቀላል|ቀሊል|Salphaa|Fudud|ቀሊል
        🧗🏾|difficult|አስቸጋሪ|ኣጸጋሚ|Rakkisaa|Adag|ዕፁብ
        🧼|clean|ንጹህ|ጽሩይ|Qulqulluu|Nadiif|ንጹሕ
        🪣|dirty|ቆሻሻ|ረሳሕ|Xuraa'aa|Wasakh|ርኩስ
        🌺|beautiful|ቆንጆ|ጽብቕቲ|Bareedaa|Quruxsan|ሠናይት
        🏆|strong|ጠንካራ|ሓያል|Cimaa|Xoog|ጽኑዕ
        🥀|weak|ደካማ|ድኹም|Dadhabaa|Daciif|ድኩም
        👑|rich|ሀብታም|ሃብታም|Sooressa||ባዕል
        🪙|poor|ድሃ|ድኻ|Hiyyeessa|Sabool|ነዳይ
        🍭|sweet|ጣፋጭ|ጥዑም|Mi'aawaa|Macaan|ጥዑም
    """),
    WordBank.topic("clock", "⏰", "Telling the time|ሰዓት መናገር|ሰዓት ምንጋር|Sa'aatii himuu|Saacadda", """
        🌄|morning|ጥዋት|ንጉሆ|Ganama|Subax|ጽባሕ
        ☀️|noon|ቀትር|ቀትሪ|Waaree||ቀትር
        🌆|evening|ምሽት|ምሸት|Galgala|Fiid|ሰርክ
        ⌚|hour|ሰዓት|ሰዓት|Sa'aatii|Saacad|ሰዓት
        ⏱️|minute|ደቂቃ|ደቒቕ|Daqiiqaa|Daqiiqad|
        🌙|month|ወር|ወርሒ|Ji'a|Bil|ወርኅ
        ♾️|always|ሁልጊዜ|ኩሉ ግዜ|Yeroo hunda|Mar walba|ዘልፈ
        🔜|later|በኋላ|ደሓር|Booda|Dambe|
    """),
    WordBank.topic("places", "🏪", "Places|ቦታዎች|ቦታታት|Iddoowwan|Goobaha", """
        🏦|bank|ባንክ|ባንክ|Baankii|Bangi|
        ⛪|church|ቤተ ክርስቲያን|ቤተ ክርስቲያን|Waldaa||ቤተ ክርስቲያን
        🕌|mosque|መስጊድ|መስጊድ|Masgiida|Masaajid|
        🏪|shop|ሱቅ|ድኳን|Suuqii|Dukaan|
        🏨|hotel|ሆቴል|ሆቴል|Hoteela|Hoteel|
        🍴|restaurant|ምግብ ቤት|ቤት መግቢ|Mana nyaataa|Makhaayad|
        🌉|bridge|ድልድይ|ድልድል|Riqicha||
        🛖|village|መንደር|ዓዲ|Ganda|Tuulo|
        🌍|country|አገር|ሃገር|Biyya|Dal|ብሔር
        🏢|office|ቢሮ|ቤት ጽሕፈት|Waajjira|Xafiis|
    """),
    WordBank.topic("where", "🧭", "Finding the way|አቅጣጫ|ኣንፈት|Kallattii|Jihada", """
        ⬅️|left|ግራ|ጸጋም|Bitaa|Bidix|ፀጋም
        ➡️|right|ቀኝ|የማን|Mirga|Midig|የማን
        ⬆️|up|ላይ|ላዕሊ|Ol|Kor|ላዕለ
        ⬇️|down|ታች|ታሕቲ|Gadi|Hoos|ታሕተ
        🔙|behind|ኋላ|ድሕሪ|Duuba||ድኅረ
        🤏🏾|near|ቅርብ|ቀረባ|Dhiyoo|Dhow|ቅሩብ
        🔭|far|ሩቅ|ርሑቕ|Fagoo|Fog|ርሑቅ
        📥|inside|ውስጥ|ውሽጢ|Keessa|Gudaha|ውስጥ
        📤|outside|ውጭ|ደገ|Ala|Dibadda|አፍአ
        📍|here|እዚህ|ኣብዚ|As|Halkan|ዝየ
        👉🏾|there|እዚያ|ኣብኡ|Achi|Halkaas|ህየ
    """),
    WordBank.topic("relatives", "👵🏾", "Relatives and guests|ዘመዶችና እንግዶች|ኣዝማድን ኣጋይሽን|Firoottanii fi keessummoota|Qaraabada iyo martida", """
        👴🏾|grandfather|አያት||Akaakayyuu|Awoowe|
        👦🏾|son|ወንድ ልጅ|ወዲ|Ilma|Wiil|ወልድ
        👧🏾|daughter|ሴት ልጅ|ጓል|Intala|Gabadh|ወለት
        🤵🏾|husband|ባል|በዓል ቤት|Abbaa warraa|Nin|ምት
        👰🏾|wife|ሚስት|በዓልቲ ቤት|Haadha warraa|Xaas|ብእሲት
        👶🏾|baby|ሕፃን|ህጻን|Daa'ima|Ilmo|ሕፃን
        👨🏾|uncle|አጎት|ኣኮ|Eessuma|Adeer|
        👩🏾|aunt|አክስት|ሓትኖ|Adaadaa||
        🧳|guest|እንግዳ|ጋሻ|Keessummaa|Marti|ነግድ
        🏘️|neighbour|ጎረቤት|ጎረቤት|Ollaa|Deris|ጎር
    """),
    WordBank.topic("study", "📚", "Study and media|ትምህርትና ሚዲያ|ትምህርትን ሚድያን|Barumsa fi miidiyaa|Waxbarasho iyo warbaahin", """
        ❓|question|ጥያቄ|ሕቶ|Gaaffii|Su'aal|ተስእሎ
        💡|answer|መልስ|መልሲ|Deebii|Jawaab|
        📘|lesson|ትምህርት|ትምህርቲ|Barumsa|Cashar|
        📝|exam|ፈተና|ፈተና|Qormaata|Imtixaan|
        🗣️|language|ቋንቋ|ቋንቋ|Afaan|Luqad|
        🔤|word|ቃል|ቃል|Jecha|Eray|ቃል
        ✉️|letter|ደብዳቤ|ደብዳበ|Xalayaa|Warqad|መልእክት
        📄|paper|ወረቀት|ወረቐት|Waraqaa|Xaashi|
        🖊️|pen|እስክሪብቶ|ብርዒ|Biirii|Qalin|
        💻|computer|ኮምፒዩተር|ኮምፒዩተር|Kompiitara|Kombiyuutar|
        📰|news|ዜና|ዜና|Oduu|War|ዜና
        🎵|music|ሙዚቃ|ሙዚቃ|Muuziqaa|Muusig|
        📜|story|ታሪክ|ዛንታ|Seenaa|Sheeko|
    """),
    WordBank.topic("talk1", "💬", "Real talk: small talk|እውነተኛ ንግግር፦ ጨዋታ|ናይ ብሓቂ ዝርርብ፦ ዕላል|Haasaa dhugaa: oduu|Wadahadal dhab ah: sheeko", """
    """, """
        🙂|How are you feeling today?|ዛሬ ምን እየተሰማህ ነው?|ከመይ ይስመዐካሎ ሎማዓንቲ?|Har'a miira akkamiitu itti dhagahamaa jira?|Sidee dareemaysaa maanta?|
        😄|Just kidding!|የቀልዴን ነው!|ቀልዲ እዩ!|Nan baace!|Waan kaftamayaa!|
        💡|That's an interesting idea.|ይሄ ደስ የሚል ሐሳብ ነው።|ሰሓቢ ሓሳብ እዩ።|Yaada baayyee gaariidha.|Waa fikir xiiso leh.|
        📖|It's a long story.|ታሪኩ ረጅም ነው።|ነዊሕ እዩ ታሪኹ።|Seenaan isaa dheeraadha.|Waa sheeko dheer.|
        🙏|Thank you for your cooperation.|ለትብብርዎ እናመሰግናለን።|ንምትሕብባርኩም ብጣዕሚ ነመስግን።|Tumsa keessaniif galatoomaa.|Waad ku mahadsan tahay wada shaqayntaada.|
    """),
    WordBank.topic("talk2", "🤝🏾", "Real talk: people|እውነተኛ ንግግር፦ ሰዎች|ናይ ብሓቂ ዝርርብ፦ ሰባት|Haasaa dhugaa: namoota|Wadahadal dhab ah: dadka", """
    """, """
        ❤️|She loves you too.|እርሷም ትወድሃለች።|ንሳ እውን ትፈትወካ እያ።|Isheenis si jaallatti.|Iyadana sidoo kale way ku jeceshahay.|
        👧🏾|The little girl was so happy.|ትንሿ ልጅ በጣም ተደስታ ነበር።|እታ ቆልዓ ብጣዕሚ ተሓጎሰት።|Intalli xiqqoon baay'ee gammadde.|Gabadhii yarayd aad bay u faraxday.|
        🗣️|We talked for a long time.|ለረጅም ሰዓት አወራን።|ንብዙሕ ግዜ ኣዋጊዕና።|Yeroo dheeraaf haasofne.|Waan wadahadalnay in badan.|
        🔮|We talked about the future.|ስለ ወደፊቱ አወራን።|ብዛዕባ መጻኢ ኣዋጊዕና።|Waa'ee egeree haasofne.|Waxaan ka wada hadalnay mustaqbalka.|
        🆘|I really need your help.|እርዳታህን በብርቱ እፈልጋለሁ።|ሓገዝካ ብጣዕሚ እዩ ዘድልየኒ።|Deggersi kee baay'ee ana barbaachisa.|Runtii waxaan u baahanahay caawimaaddaada.|
    """),
    WordBank.topic("talk3", "🌳", "Real talk: every day|እውነተኛ ንግግር፦ በየቀኑ|ናይ ብሓቂ ዝርርብ፦ መዓልታዊ|Haasaa dhugaa: guyyaa guyyaan|Wadahadal dhab ah: maalin kasta", """
    """, """
        🌳|We can plant trees.|ዛፎችን መትከል እንችላለን።|ኣግራብ ክንተክል እውን ንኽእል።|Biqiloota dhaabuu dandeenya.|Waxaan beeri karnaa geedo.|
        🪑|I sat down and waited.|ተቀምጬ ጠበቅሁ።|ኮፍ ኢለ ድማ ተጸበኹ።|Anis taa'ee nan eege.|Waan fadhiistay oon sugay.|
        🌞|It was a perfect day.|ፍጹም ቀን ነበር።|ፍጹም መዓልቲ እያ ነይራ።|Guyyaan sun guyyaa baay'ee addaa ture.|Waxay ahayd maalin dhameystiran.|
        🧭|So, where are we headed today?|እሺ፣ ዛሬ ወዴት ነው የምንሄደው?|እሞ ሎሚ ናበይ ኢና ንኸይድ?|Kanaafuu, har'a eessa deemna?|Haddaba, xaggee maanta u jeednaa?|
        🌿|We can use a traditional remedy.|ባህላዊ መድኃኒት መጠቀም እንችላለን።|ብባህላዊ መድሓኒት ክንጥቀም ንኽእል ኢና።|Qoricha aadaa fayyadamuu dandeenya.|Waxaan isticmaali karnaa daawo dhaqameed.|
    """),
    WordBank.topic("talk4", "✨", "Real talk: big ideas|እውነተኛ ንግግር፦ ትልልቅ ሐሳቦች|ናይ ብሓቂ ዝርርብ፦ ዓበይቲ ሓሳባት|Haasaa dhugaa: yaada gurguddaa|Wadahadal dhab ah: fikrado waaweyn", """
    """, """
        💞|Love is hard work.|ፍቅር ከባድ ስራ ነው።|ፍቕሪ ከቢድ ስራሕ እዩ።|Jaalalli hojii jabaa dha.|Jacaylku waa shaqo adag.|
        🔄|This made a big difference!|ይህ ትልቅ ለውጥ አመጣ!|እዚ ዓብዪ ለውጢ ኣምጺኡ!|Kun jijjiirama guddaa uume!|Tani waa kala duwanan weyn!|
        👂🏾|But then I heard a voice.|ከዚያ አንድ ድምጽ ሰማሁ።|ካብኡ ግን ድምጺ ሰሚዐ።|Isa booda garuu sagaleen dhagahe.|Laakiin markaas waxaan maqlay cod.|
        🌱|You're a new person now.|አንተ አሁን አዲስ ሰው ነህ።|ሕጂ ሓድሽ ሰብ ኢኻ ዘለኻ።|Ati amma nama haaraa dha.|Waxaad tahay qof cusub hadda.|
        🌑|Darkness is the absence of light.|ጨለማ ማለት የብርሃን አለመኖር ነው።|ጸልማት ናይ ብርሃን ዘይምህላው ኩነታት እዩ።|Dukkanni hanqina ifaati.|Mugdigu waa iftiin la'aan.|
    """),
)
