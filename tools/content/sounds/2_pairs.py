"""Look-alike word pairs. Meanings in other languages come from the dictionary; where it has none the pair is skipped for that speaker."""
import os,sys
ROOT=os.path.join(os.path.dirname(os.path.abspath(__file__)),"..","..","..")+"/"
DATA=os.path.join(ROOT,"tools/content/data")
A=ROOT+'app/src/main/assets/'
D={}
for l in open(A+'dictionary/words.tsv',encoding='utf8'):
    c=l.rstrip('\n').split('\t'); D[c[0]]=c
import glob
B={}
for f in glob.glob(ROOT+'app/src/main/java/com/example/course/WordBank*.kt'):
    for l in open(f,encoding='utf8'):
        p=l.strip().split('|')
        if len(p)==7: B.setdefault(p[1].lower(),p)
def gloss(h,i):
    if not h: return ''
    if h in B and B[h][i]: return B[h][i]
    if h in D:
        for w in D[h][i].split('|'):
            if w and w[0]!='~': return w
    return ''
# language, key, kind, then for each side: text, reading, English meaning, dictionary headword ('' = English only)
P='''amharic|ale|D|አለ|አለ|he said|say|አለ|አለ፟|there is|
amharic|gena|D|ገና|ገና|still, yet|yet|ገና|ገና፟|Christmas|christmas
amharic|wana|D|ዋና|ዋና|swimming|swimming|ዋና|ዋና፟|main|main
amharic|sefi|D|ሰፊ|ሰፊ|tailor|tailor|ሰፊ|ሰፊ፟|wide|wide
amharic|shifta|D|ሽፍታ|ሽፍታ|bandit|bandit|ሽፍታ|ሽፍ፟ታ|skin rash|rash
amharic|yigebal|D|ይገባል|ይገባል|he enters|enter|ይገባል|ይገ፟ባ፟ል|it is proper|
amharic|yimetal|D|ይመታል|ይመታል|he hits|hit|ይመታል|ይመ፟ታ፟ል|he is hit|
amharic|yisemal|D|ይሰማል|ይሰማል|he hears|hear|ይሰማል|ይሰ፟ማ፟ል|it is heard|
amharic|meta|E|መጣ||he came|come|መታ||he hit|hit
amharic|til|E|ጥል||quarrel, fight|fight|ትል||worm|worm
amharic|tilq|E|ጥልቅ||deep|deep|ትልቅ||big|big
amharic|qoda|E|ቆዳ||skin|skin|ኮዳ||water bottle|
amharic|tera|E|ጠራ||he called|call|ተራ||ordinary|common
amharic|qirs|E|ቅርጽ||shape|form|ቅርስ||heritage|legacy
tigrinya|qerebe|D|ቀረበ|ቀረበ|he came near|approach|ቀረበ|ቀረ፟በ|he offered|provide
tigrinya|qelbi|E|ቀልቢ||attention|attention|ከልቢ||dog|dog
tigrinya|hafti|E|ሓፍቲ||sister|sister|ሃፍቲ||wealth|wealth
tigrinya|saeri|E|ጻዕሪ||effort|effort|ሳዕሪ||grass|grass
tigrinya|qirsi|E|ቅርጺ||form, structure|structure|ቅርሲ||heritage|heritage
tigrinya|bahri|E|ባሕሪ||sea|sea|ባህሪ||character, nature|character
oromifa|lola|L|lola||war, fight|war|lolaa||flood|flood
oromifa|hara|L|hara||lake|lake|haaraa||new|new
oromifa|hadha|L|haadha||mother|mother|hadhaa||bitter|bitter
oromifa|bita|L|bitaa||left|left|bittaa||purchase, shopping|purchase
oromifa|bada|L|badaa||bad|bad|baddaa||highland|highland
oromifa|gara|L|garaa||belly|belly|gaara||mountain|mountain
oromifa|lafa|L|lafa||ground|ground|laafaa||soft|soft
oromifa|kenna|L|kenna||giving|give|kennaa||gift|gift
oromifa|erga|L|erga||since|since|ergaa||message|message
oromifa|dhabu|L|dhabuu||to lose|lose|dhaabuu||to stop|stop
oromifa|bira|L|biraa||other|other|birraa||autumn|autumn
oromifa|daldala|L|daldala||trade|trade|daldalaa||merchant|merchant
somali|inan|P|inan|ínan|boy|boy|inan|inán|girl|girl
somali|dameer|P|dameer|daméer|male donkey|donkey|dameer|dameér|female donkey|
somali|qor|L|qor||write|write|qoor||neck|neck
somali|jid|L|jid||road, way|way|jiid||pull|pull
somali|dal|L|dal||country|country|daal||tiredness|exhaustion
somali|bir|L|bir||iron|iron|biir||beer|beer
somali|xog|L|xog||information|data|xoog||strength, force|force
somali|deg|E|deg||settle|settle|dheg||ear|ear
somali|kari|E|kari||cook|cook|qari||hide|hidden
somali|bad|E|bad||sea|sea|badh||half|half
english|ship|V|ship||ship|ship|sheep||sheep|sheep
english|live|V|live||live|live|leave||leave|leave
english|bed|V|bed||bed|bed|bad||bad|bad
english|full|V|full||full|full|fool||fool|foolish
english|vote|V|boat||boat|boat|vote||vote|vote
english|tree|V|tree||tree|tree|three||three|three
english|pig|V|pig||pig|pig|big||big|big
english|work|V|walk||walk|walk|work||work|work'''
out=[]
# Dictionary words that name another sense of the English word. Left empty, so the pair is skipped for that speaker.
BAD='''ale:0:3 ale:0:4 ale:0:5 yigebal:0:3 yimetal:0:3 yimetal:0:4 yisemal:0:3 shifta:1:3 shifta:1:4 meta:1:3 meta:0:3 meta:0:4 meta:0:5 tera:0:3
qirs:0:3 qirs:1:3 qerebe:0:4 dhabu:0:3 deg:0:3 deg:0:4 kari:0:3 work:0:3 work:0:5 ship:0:4 jid:0:5 boat:0:2'''.split()
# Gaps filled from another headword of the same dictionary.
FILL={('vote',0,2):('ship',2)}
for l in P.split('\n'):
    g,k,kind,t1,s1,e1,h1,t2,s2,e2,h2=l.split('|')
    assert t1!=t2 or (s1 and s2),l
    row=[k,g,kind]
    for t,s,e,h in((t1,s1,e1,h1),(t2,s2,e2,h2)):
        row+=[t,s,e]+[gloss(h,i) for i in(2,3,4,5)]
    for x in BAD:
        kk,j,i=x.split(':')
        if kk==k: row[3+7*int(j)+3+int(i)-2]=''
    # A meaning that looks the same on both sides teaches nothing.
    for j in range(4):
        if row[6+j]==row[13+j]: row[6+j]=row[13+j]=''
    out.append('\t'.join(row)); print(' | '.join(row))
os.makedirs(A+'sounds',exist_ok=True); open(A+'sounds/pairs.tsv','w',encoding='utf8').write('\n'.join(out)+'\n')
