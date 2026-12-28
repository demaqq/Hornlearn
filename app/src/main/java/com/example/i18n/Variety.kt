package com.example.i18n

/** Which form of the language a course teaches, so nobody is surprised when people nearby speak differently. */
object Variety {
    private val ORDER = listOf("english", "amharic", "tigrinya", "oromifa", "somali")
    private val lines = mapOf(
        "amharic" to "Standard Amharic, as spoken in Addis Ababa|በአዲስ አበባ የሚነገረው መደበኛ አማርኛ|ኣብ ኣዲስ ኣበባ ዝዝረብ መደበኛ ኣምሓርኛ|Amaariffa idilee, akka Finfinneetti dubbatamutti|Amxaariga caadiga ah, sida looga hadlo Addis Ababa",
        "tigrinya" to "Written Tigrinya of Eritrea and Tigray. You choose ጸ or ፀ in Profile|የኤርትራና የትግራይ የጽሑፍ ትግርኛ። ጸ ወይም ፀ በመገለጫ ይመረጣል|ናይ ኤርትራን ትግራይን ናይ ጽሑፍ ትግርኛ። ጸ ወይ ፀ ኣብ መገለጺ ይምረጽ|Tigriffa barreeffamaa Eertiraa fi Tigraay. ጸ yookaan ፀ Profaayilii keessatti filadhu|Tigrinyaga qoran ee Eritrea iyo Tigray. ጸ ama ፀ ka dooro Astaanta",
        "oromifa" to "Standard written Oromo of Ethiopia. Speech in Harar, Borana and Kenya differs|የኢትዮጵያ መደበኛ የጽሑፍ ኦሮምኛ። በሐረር፣ በቦረናና በኬንያ አነጋገሩ ይለያል|ናይ ኢትዮጵያ መደበኛ ናይ ጽሑፍ ኦሮምኛ። ኣብ ሓረር፣ ቦረናን ኬንያን ኣዘራርባኡ ይፍለ|Afaan Oromoo barreeffamaa idilee Itoophiyaa. Dubbiin Harar, Booranaa fi Keeniyaa adda|Oromada qoran ee caadiga ah ee Itoobiya. Harar, Booran iyo Kenya way ka duwan yihiin",
        "somali" to "Standard Somali, based on northern speech. Maay is a different variety|በሰሜን አነጋገር ላይ የተመሠረተ መደበኛ ሶማልኛ። ማይ የተለየ ነው|ኣብ ሰሜናዊ ኣዘራርባ ዝተመስረተ መደበኛ ሶማልኛ። ማይ ዝተፈልየ እዩ|Afaan Somaalee idilee, dubbii kaabaa irratti hundaa'e. Maay adda|Af-Soomaaliga caadiga ah ee ku salaysan lahjadda waqooyi. Maay way ka duwan tahay",
        "geez" to "Classical Ge'ez, for reading. Nobody speaks it at home today|ለንባብ የሚሆን ጥንታዊ ግዕዝ። ዛሬ በቤት የሚናገረው የለም|ንምንባብ ዝኸውን ጥንታዊ ግእዝ። ሎሚ ኣብ ገዛ ዝዛረቦ የለን|Gi'iizii durii, dubbisuuf. Har'a namni manatti dubbatu hin jiru|Gecez hore, akhris ahaan. Maanta qofna guriga kuma hadlo",
        "english" to "International English with American spelling|ዓለም አቀፍ እንግሊዝኛ|ዓለምለኻዊ እንግሊዝኛ|Afaan Ingilizii addunyaa|Ingiriisiga caalamiga ah"
    )

    fun of(languageId: String, nativeId: String): String =
        lines.getValue(languageId).split('|')[ORDER.indexOf(nativeId).coerceAtLeast(0)]
}
