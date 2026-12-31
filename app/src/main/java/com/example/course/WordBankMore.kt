package com.example.course

/** Joining words, verbs, travel, shopping and more. Every cell was checked as docs/content-review.csv shows. */
internal val moreTopics: List<Topic> = listOf(
    WordBank.topic("linking", "🔗", "Joining words|ማያያዣ ቃላት|መተኣሳሰሪ ቃላት|Jechoota walqabsiisan|Erayada isku xira", """
        ➕|and|እና|ከምኡውን|fi|iyo|ወ
        ⚖️|but|ግን|ግን|garuu|laakiin|ባሕቱ
        🔀|or|ወይም|ወይ|yookaan|ama|አው
        🧷|because|ምክንያቱም|ምኽንያቱ|sababni isaas|sababtoo ah|እስመ
        🤝|with|ጋር|ምስ|waliin|la|ምስለ
        🚫|without|ያለ|ብዘይ|malee|la'aan|እንበለ
        🔁|also|ደግሞ|እውን|akkasumas|sidoo kale|ዓዲ
        🔥|very|በጣም|ብጣዕሚ|baay'ee|aad|ጥቀ
        ☝🏾|only|ብቻ|ጥራይ|qofa|kaliya|ባሕቲት
        ⏮️|before|በፊት|ቅድሚ|dura|ka hor|ቅድመ
        ⏭️|after|በኋላ|ድሕሪ|booda|kadib|እምድኅረ
    """),
    WordBank.topic("everyone", "👥", "More people words|ተጨማሪ የሰው ቃላት|ተወሳኺ ቃላት ሰብ|Jechoota namaa dabalataa|Erayo dad oo dheeri ah", """
        🧑🏾‍🤝‍🧑🏾|they|እነሱ|ንሳቶም|isaan|iyaga|እሙንቱ
        👨‍👩‍👧‍👦|people|ሰዎች|ሰባት|namoota|dad|ሰብእ
        👧🏾👦🏾|children|ልጆች|ቆልዑ|ijoollee|carruur|ደቂቅ
        👦🏾|boy|ወንድ ልጅ|ወዲ|gurbaa|wiil|ወልድ
        👧🏾|girl|ልጃገረድ|ጓል|intala|gabadh|ወለት
        🙋🏾|someone|አንድ ሰው|ሓደ ሰብ|nama tokko|qof|
        👐🏾|everyone|ሁሉም ሰው|ኩሉ ሰብ|nama hunda|qof kasta|ኵሉ
        👵🏾|parents|ወላጆች|ወለዲ|warra|waalidka|
    """),
    WordBank.topic("doing", "💪🏾", "Everyday verbs|የዕለት ግሦች|መዓልታዊ ግስታት|Xumuraalee guyyaa guyyaa|Falalka maalinlaha ah", """
        👀|to see|ማየት|ምርኣይ|arguu|arag|ርእየ
        👂🏾|to hear|መስማት|ምስማዕ|dhaga'uu|maqal|ሰምዐ
        🎁|to give|መስጠት|ምሃብ|kennuu|sii|ወሀበ
        🤲🏾|to take|መውሰድ|ምውሳድ|fudhachuu|qaado|ነሥአ
        📚|to learn|መማር|ምምሃር|barachuu|baro|ተምህረ
        🤝🏾|to help|መርዳት|ምሕጋዝ|gargaaruu|caawi|ረድአ
        🙋🏾|to ask|መጠየቅ|ምሕታት|gaafachuu|weydii|ሰአለ
        🔓|to open|መክፈት|ምኽፋት|banuu|fur|አርኀወ
        🔒|to close|መዝጋት|ምዕጻው|cufuu|xir|ዐጸወ
        🫧|to wash|ማጠብ|ምሕጻብ|dhiquu|dhaq|ኀፀበ
        💭|to think|ማሰብ|ምሕሳብ|yaaduu|fikir|ኀለየ
        🔎|to find|ማግኘት|ምርካብ|argachuu|hel|ረከበ
    """),
    WordBank.topic("clothes", "👕", "Clothes|ልብስ|ክዳውንቲ|Uffata|Dharka", """
        👚|clothes|ልብስ|ክዳን|uffata|dhar|አልባስ
        👟|shoes|ጫማ|ጫማ|kophee|kabo|አሣእን
        👔|shirt|ሸሚዝ|ከናቲራ|shamizii|shaati|
        👖|trousers|ሱሪ|ስረ|kofoo|surwaal|
        👗|dress|ቀሚስ|ቀሚሽ|wandaboo|dhar|
        🧢|hat|ኮፍያ|ቆቢዕ|kophii|koofi|
        👜|bag|ቦርሳ|ቦርሳ|boorsaa|boorso|
        💍|ring|ቀለበት|ቀለቤት|qubeelaa|giraanta|ሕልቀት
    """),
    WordBank.topic("trip", "✈️", "Travel|ጉዞ|ጉዕዞ|Imala|Safarka", """
        ✈️|airplane|አውሮፕላን|ነፋሪት|xiyyaara|diyaarad|
        🛫|airport|አየር ማረፊያ|መዕርፎ ነፈርቲ|buufata xiyyaaraa|garoon diyaaradeed|
        🚌|bus|አውቶቡስ|ኣውቶብስ|atoobisii|bas|
        🚆|train|ባቡር|ባቡር|baabura|tareen|
        ⛵|boat|ጀልባ|ጃልባ|bidiruu|doon|ሐመር
        🎫|ticket|ትኬት|ቲኬት|tikeetii|tigidh|
        🧳|journey|ጉዞ|ጉዕዞ|imala|safar|
        🗺️|map|ካርታ|ካርታ|kaartaa|khariidad|
    """),
    WordBank.topic("buying", "🛒", "Shopping|ግዢ|ዕድጊት|Bittaa|Adeegga", """
        🏷️|price|ዋጋ|ዋጋ|gatii|qiime|
        🪙|cheap|ርካሽ|ሕሳር|rakasa|jaban|
        💎|expensive|ውድ|ክባር|qaalii|qaali|
        💼|business|ንግድ|ንግዲ|daldala|ganacsi|
        🎁|gift|ስጦታ|ህያብ|kennaa|hadiyad|ጸጋ
        🔢|number|ቁጥር|ቁጽሪ|lakkoofsa|lambar|ኍልቍ
        📦|thing|ነገር|ነገር|waanta|shay|ነገር
        🧾|half|ግማሽ|ፍርቂ|walakkaa|nus|መንፈቅ
    """),
    WordBank.topic("world", "🌍", "Country and world|አገርና ዓለም|ሃገርን ዓለምን|Biyyaa fi addunyaa|Dalka iyo dunida", """
        🌍|world|ዓለም|ዓለም|addunyaa|dunida|ዓለም
        🏛️|government|መንግሥት|መንግስቲ|mootummaa|dawladda|መንግሥት
        👑|king|ንጉሥ|ንጉስ|mootii|boqor|ንጉሥ
        ⚖️|law|ሕግ|ሕጊ|seera|sharci|ሕግ
        📜|history|ታሪክ|ታሪኽ|seenaa|taariikh|
        🎭|culture|ባህል|ባህሊ|aadaa|dhaqan|
        🧭|north|ሰሜን|ሰሜን|kaaba|waqooyi|ሰሜን
        🧭|south|ደቡብ|ደቡብ|kibba|koonfur|
        🌅|east|ምሥራቅ|ምብራቕ|baha|bari|ምሥራቅ
        🌇|west|ምዕራብ|ምዕራብ|dhiha|galbeed|ምዕራብ
    """),
    WordBank.topic("more", "🧠", "Useful describing words|ጠቃሚ ቅጽሎች|ጠቐምቲ ቅጽላት|Maqibsoota barbaachisoo|Sifooyin muhiim ah", """
        ❗|important|አስፈላጊ|ኣገዳሲ|barbaachisaa|muhiim|
        😊|happy|ደስተኛ|ሕጉስ|gammadaa|faraxsan|ፍሡሕ
        😋|hungry|የተራበ|ዝጠመየ|beela'aa|gaajaysan|ርኁብ
        😴|tired|የደከመ|ድኹም|dadhabaa|daallan|
        🌑|dark|ጨለማ|ጸልማት|dukkana|mugdi|ጽልመት
        💡|light|ብርሃን|ብርሃን|ifa|iftiin|ብርሃን
        🏜️|dry|ደረቅ|ንቑጽ|gogaa|qalalan|ይቡስ
        🧱|full|ሙሉ|ምሉእ|guutuu|buuxa|ምሉእ
        🧓🏾|old|አሮጌ|ኣረጊት|moofaa|duug|ብሉይ
        🧒🏾|young|ወጣት|መንእሰይ|dargaggoo|dhallinyaro|
    """)
)
