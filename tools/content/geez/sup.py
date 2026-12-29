import os
ROOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','..','..'))+os.sep; DATA=ROOT+'tools/content/data/geez/'
import pickle
from morph import *
# word | part of speech | English | forms that are not predictable, for counting
S='''መጽአ|verb|to come|ይመጽእ ይምጻእ ንዑ ነዓ ንዒ መጻእኩ
ይቤ|verb|he said (from ብህለ, to say)|ይቤ ይቤሎ ትቤ እቤ ይቤሉ ይቤላ ንቤ ትቤሎ እቤሎ ይቤልዎ ይቤልዎሙ ይቤለኒ ይበል በል በሉ በሊ በሎ ትቤሎሙ እቤሎሙ ይቤልዋ ይቤለከ ይቤለነ ብሂሎ ብሂሎሙ
ነበረ|verb|to sit, to stay, to live|ይነብር ይንበር ንበር ነበሩ ነበርኩ ነበረት
ነቢይ|noun|prophet|ነቢያት ነቢያን
ትእዛዝ|noun|command, commandment|ትእዛዛት
መዓልት|noun|day, daytime|መዋዕል መዓልታት መዋዕሊሁ መዋዕሊሆሙ
ምሥዋዕ|noun|altar|ምሥዋዓት
ጠቢብ|adjective|wise|ጠቢባን
ጥዑም|adjective|sweet, good to taste|ጥዕምት
ብሩህ|adjective|bright, shining|ብርህት ብሩሃን
መሪር|adjective|bitter|መራር መሪራን
ኀጢአት|noun|sin|ኀጣውእ ኃጣውእ
ኃጥእ|noun|sinner|ኃጥኣን ኀጥኣን ኃጥአን ኃጥእት
እኅው|noun|brother|እኁ እኁሁ እኁየ እኁከ እኁነ አኀው አኃው እኅወ እኁሃ አኀዊሁ
ሀገር|noun|city, country|አህጉር አህጉረ አህጉሪሆሙ
ደሴት|noun|island|ደሰያት
ወላዲት|noun|mother, she who gave birth|
ሕሊና|noun|mind, thought|ኅሊና ሕሊናሁ
ብዝኅ|noun|great number, abundance|ብዝኀ ብዝኆሙ
ኍልቍ|noun|number|ኍልቈ ኁልቈ ኍለቊሆሙ ኍልቆሙ
ዕሤት|noun|reward, wages|
ማዕዶት|noun|the far side, across|ማዕዶተ
ጥምቀት|noun|baptism|
መጥምቅ|noun|baptist, one who baptizes|
ጣዖት|noun|idol|ጣዖታት
ምሕዋር|noun|journey, path|
ማኅሌት|noun|song, sung praise|
ማሕየዊ|adjective|life-giving|
ሰራቂ|noun|thief|ሰረቅት
ምውት|adjective|dead|ምዉታን ምውታን
ቡሩክ|adjective|blessed|ቡርክት ቡሩካን ቡርክተ
ሠረገላ|noun|chariot, cart|ሠረገላት
መስፍን|noun|ruler, judge|መሳፍንት
ገዳም|noun|wilderness, field, monastery|ገዳማት
ዘይት|noun|olive, olive oil|
ይመስል|verb||
ኤጲስቆጶስ|noun|bishop|ኤጲስ ኤጲስቆጶሳት ቆጶስ
ቀሲስ|noun|priest, elder|ቀሳውስት ቀሲሳን
ሊቅ|noun|elder, scholar, chief|ሊቃን ሊቃውንት ሊቃናት
አፍቀረ|verb|to love|ያፈቅር ያፍቅር አፍቅር
አእመረ|verb|to know, to understand|ያአምር ያእምር ታአምር አአምር አእምር
ፈቀደ|verb|to want, to wish|ይፈቅድ ይፍቅድ
ለሊሁ|pronoun|he himself|ለሊከ ለሊየ ለሊሆሙ ለሊነ ለሊክሙ
ዝ|pronoun|this (masculine)|ዝንቱ ዘንተ ዝ ለዝ በዝ
ዛቲ|pronoun|this (feminine)|ዛተ ዛቲ
እሉ|pronoun|these|እሉ እላ እሎንቱ እሎንተ
ውእቱ|pronoun|he; that; is|ውእተ
ይእቲ|pronoun|she; that; is|ይእተ
እልክቱ|pronoun|those|እልክተ ዝክቱ ዝኩ ዝክተ እንታክቲ
ሎቱ|preposition|to him, he has (from ለ)|ላቲ ሎሙ ሊተ ለከ ለኪ ለነ ለክሙ ሎን ለክን
ቦቱ|preposition|in him, there is (from በ)|ቦ ባቲ ቦሙ ብየ ብከ ብነ ብክሙ
አልቦ|verb|there is not, he has not|አልቦቱ አልብየ አልብከ አልባቲ አልቦሙ አልብነ አልብክሙ
ቦ|verb|there is, he has|ቦ
በእንተ|preposition|about, because of|በእንቲአሁ በእንቲአየ በእንቲአከ በእንቲኣክሙ በእንቲአሆሙ በእንቲአሃ በእንቲአነ
ውስተ|preposition|in, into|ውስቴቱ ውስቴታ ውስቴቶሙ ውስቴትክሙ
እስመ|conjunction|because, for|
ከመ|conjunction|that, so that, like|ከማሁ ከማከ ከማየ ከማሆሙ ከማነ
እመ|conjunction|if|እመቦ እመሰ እመኒ
አመ|conjunction|when, on the day that|
ሶበ|conjunction|when, if|ሶበሰ
እንዘ|conjunction|while|
ወ|conjunction|and|
ዘ|pronoun|who, which, of|
እንተ|pronoun|who, which (feminine)|
እለ|pronoun|who, which (plural)|
ወሚመ|conjunction|or, or else|
አው|conjunction|or|
አላ|conjunction|but, rather|
ባሕቱ|conjunction|but, however|
ዳእሙ|conjunction|but, rather|
እንከ|adverb|then, so, from now on|
ኦሆ|adverb|yes, all right|
አሜን|adverb|amen, truly|
ህየንተ|preposition|instead of|
እምነ|preposition|from, than|እም እምኔሁ እምኔሆሙ እምኔየ እምኔከ እምኔነ
እስከ|preposition|until, as far as|
ኀበ|preposition|to, towards, where|ኀቤሁ ኀቤየ ኀቤከ ኀቤሆሙ ኀቤነ ኀቤክሙ ኀቤሃ
ዲበ|preposition|on, upon|ዲቤሁ ዲቤሃ ዲቤየ ዲቤሆሙ ዲቤከ
ላዕለ|preposition|on, over, against|ላዕሌሁ ላዕሌየ ላዕሌከ ላዕሌሆሙ ላዕሌክሙ ላዕሌነ ላዕሌሃ
ታሕተ|preposition|under|ታሕቴሁ ታሕቴየ
ቅድመ|preposition|before, in front of|ቅድሜሁ ቅድሜየ ቅድሜከ ቅድሜሆሙ
ድኅረ|preposition|after, behind|ድኅሬሁ ድኅሬየ እምድኅረ
ምስለ|preposition|with|ምስሌሁ ምስሌየ ምስሌከ ምስሌሆሙ ምስሌነ ምስሌሃ ምስሌክሙ
ማእከለ|preposition|between, among|ማእከሎሙ ማእከሌነ እማእከለ
እንበለ|preposition|without, except|እንበሌሁ
መንገለ|preposition|towards|መንገሌሁ እመንገለ
አንጻረ|preposition|opposite, facing|
በበይነ|preposition|about, among|በይናቲሆሙ
ኢ|adverb|not|
አኮ|adverb|not, it is not|
ኵሉ|pronoun|all, every|ኵሎ ኵላ ኵሎሙ ኵልነ ኵልክሙ ኵሎን ኵለ ኲሉ ኲሎ
ኵለሄ|adverb|everywhere|በኵለሄ
ማእዜ|adverb|when?|ማእዜኑ እስከማእዜኑ
እፎ|adverb|how?|እፎኑ
ምንት|pronoun|what?|ምንትኑ ምንተ ለምንት
መኑ|pronoun|who?|መነ ለመኑ
አይቴ|adverb|where?|አይቴኑ እምአይቴ
አይ|pronoun|which?|አያት አይኑ
ዮም|adverb|today|
ይእዜ|adverb|now|ይእዜኒ ይእዜሰ እምይእዜ
ጌሠም|adverb|tomorrow|
ትማልም|adverb|yesterday|
ዘልፈ|adverb|always|
ወትረ|adverb|always, constantly|
ፈድፋደ|adverb|very, much, more|
ጥቀ|adverb|very|
ሕቀ|adverb|a little|
ካዕበ|adverb|again|
ዓዲ|adverb|still, yet, again|
ኅቡረ|adverb|together|
ከመዝ|adverb|like this, thus|ከመዝኑ
ከማሁ|adverb|likewise|
ህየ|adverb|there|እምህየ በህየ
ዝየ|adverb|here|እምዝየ በዝየ
ነዋ|interjection|look! here is|ነያ ነየ ነዮሙ
ሃሌ|interjection|hallelu(jah), praise|ሃሌሉያ
አማን|adverb|truly|በአማን
ሐውርት|noun|region, province|በሐውርት በሐውርተ በሓውርት
መርሕ|noun|guide|መርሕ
ኵናት|noun|spear, war|ኲናት ኲናተ ኵናተ በኲናት
ኵሎ ጊዜ|adverb|always, at all times|
አሐዱ|number|one|አሐተ አሐቲ አሐደ
ክልኤቱ|number|two|ክልኤ ክልኤተ ክልኤሆሙ ክልኤቲ
ሠለስቱ|number|three|ሠላስ ሠለስተ
አርባዕቱ|number|four|አርባዕ አርባዕተ
ኀምስቱ|number|five|ኀምስ ኀምስተ ኃምስቱ ኀምስቲ
ስድስቱ|number|six|ስሱ ስድስተ
ሰብዐቱ|number|seven|ሰብዑ ሰብዐተ ሰባዕቱ ሰብዓቱ
ሰመንቱ|number|eight|ሰማኒ ሰመንተ ሰማንቱ
ተስዐቱ|number|nine|ተስዑ ተስዐተ ትስዐቱ
ዐሠርቱ|number|ten|ዐሥሩ ዐሠርተ ዓሠርቱ ዐሡሩ
ዕሥራ|number|twenty|
ሠላሳ|number|thirty|
አርብዓ|number|forty|
ኀምሳ|number|fifty|ኃምሳ
ስሳ|number|sixty|
ሰብዓ|number|seventy|
ሰማንያ|number|eighty|
ተስዓ|number|ninety|ተስዐ
ምእት|number|hundred|ምእተ
ዐሠርቱ ምእት|number|thousand|
እልፍ|number|ten thousand; in later use, thousand|አእላፍ አእላፋት'''
D={}; F={}
for l in S.split('\n'):
    w,p,e,f=l.split('|')
    if not e or ' ' in w and w not in('ኵሎ ጊዜ','ዐሠርቱ ምእት'): continue
    D[w]=(p,e); F[w]=f.split()+[w] if ' ' not in w else []
N='እስራኤል ይሁዳ ያዕቆብ ሙሴ ዮሐንስ አብርሃም ጊዮርጊስ ሰሎሞን ዮሴፍ ይስሐቅ ሳኦል ገብርኤል ሳሙኤል ኤፍሬም ዔሳው ኤርምያስ ዮርዳንስ ሕዝቅያስ ፊልጶስ ኤልሳዕ ኤልያስ ኢሳይያስ ብንያም ማርቆስ ማቴዎስ ሉቃስ እስጢፋኖስ ዮናታን ኢያሱ ጳውሎስ ጴጥሮስ ሚካኤል ማርያም ክርስቶስ ኢየሱስ ዳዊት ዳንኤል አሮን ዕብራውያን ጽዮን ኢየሩሳሌም ኢትዮጵያ ግብጽ ባቢሎን ሶርያ ሮሜ ኖኅ አዳም ሔዋን ሄኖክ'.split()
for n in N: F[n]=[n,n+'ሃ']
pickle.dump({k:v for k,v in F.items() if v},open(DATA+'sup.pkl','wb')); pickle.dump((D,N),open(DATA+'supd.pkl','wb'))
print(len(D))
