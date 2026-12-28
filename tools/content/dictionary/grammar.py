"""Writes the verb tables and docs/grammar-review.csv. Amharic now and past come from UniMorph; the rest is written from
published grammars and every form is counted in real text."""
import pickle,re,collections,csv
from common import *
C=pickle.load(open(DATA+'/corp.pkl','rb'))
P=['1s','2m','2f','3m','3f','1p','2p','3p']
SUBJ={
'english':'I|you|you|he|she|we|you all|they',
'amharic':'እኔ|አንተ|አንቺ|እሱ|እሷ|እኛ|እናንተ|እነሱ',
'tigrinya':'ኣነ|ንስኻ|ንስኺ|ንሱ|ንሳ|ንሕና|ንስኻትኩም|ንሳቶም',
'oromifa':'Ani|Ati|Ati|Inni|Isheen|Nuti|Isin|Isaan',
'somali':'Anigu|Adigu|Adigu|Isagu|Iyadu|Annagu|Idinku|Iyagu',
'geez':'አነ|አንተ|አንቲ|ውእቱ|ይእቲ|ንሕነ|አንትሙ|እሙንቱ'}
SUBJ={k:v.split('|') for k,v in SUBJ.items()}
UM=collections.defaultdict(dict)
for l in open(DATA+'/amh',encoding='utf8'):
    p=l.rstrip('\n').split('\t')
    if len(p)==3: UM[p[0]].setdefault(p[2],[]).append(p[1])
TAG=['1;SG','2;SG;MASC','2;SG;FEM','3;SG;MASC','3;SG;FEM','1;PL','2;PL','3;PL']
def am(lemma):
    g=lambda t:[UM[lemma][f'{t};{x}'][0] for x in TAG]
    past,pres,nf=g('V;PFV'),g('V;IPFV'),g('V;IPFV;NFIN')
    def neg(f):
        for a,b in(('እና','አና'),('እን','አን'),('ት','አት'),('ታ','አታ'),('ይ','አይ'),('ያ','አያ'),('እ','አል'),('አ','አላ')):
            if f.startswith(a): return b+f[len(a):]+'ም'
    np=[('አላ'+f[1:] if f[0]=='አ' else 'አል'+f)+'ም' for f in past]
    return dict(pres=pres,past=past,npres=[neg(f) for f in nf],npast=np)
def neg_ti(fs):
    r=[]
    for f in fs:
        if f[0]=='እ': f=f[1:]
        # the feminine -i shortens before the negative -n: ከድኪ → ኣይከድክን
        r.append('ኣይ'+f+'ን')
    return r
GER={}
def ti(past,pres,npast2f,npres2f,npres=None):
    perf,pres=past.split(),pres.split()
    a,b=neg_ti(perf),[]
    for f in pres:
        f=f[1:] if f[0] in 'እይ' else f
        f={'ሰቲ':'ሰት','ትሰቲ':'ትሰት','ንሰቲ':'ንሰት','ደሊ':'ደል','ትደሊ':'ትደል','ንደሊ':'ንደል'}.get(f,f)
        b.append('ኣይ'+f+'ን')
    if perf[3]=='ከደ': b[0]=b[3]='ኣይከይድን'; b[7]='ኣይከዱን'
    a[2]=npast2f; b[2]=npres2f
    return dict(past=GER[perf[3]].split(),pres=pres,npast=a,npres=b)
def om(base,t,n,i=None):
    # base: stem before vowels for ani; t: stem+t ending cluster; n: stem+n cluster; i: stem for inni/isaan
    i=i or base
    pres=[base+'a',t+'a',t+'a',i+'a',t+'i',n+'a',t+'u',i+'u']
    past=[base+'e',t+'e',t+'e',i+'e',t+'e',n+'e',t+'an',i+'an']
    np=[(base if False else i)+'u',t+'u',t+'u',i+'u',t+'u',n+'u',t+'an',i+'an']
    return dict(pres=pres,past=past,npres=['hin^'+x for x in np],npast=['hin^'+n+'e']*8)
def so(pres,past,npres,npast):
    c=['waan','waad','waad','wuu','way','waannu','waad','way']
    f=lambda s:[a+'^'+b for a,b in zip(c,s.split())]
    return dict(pres=f(pres),past=f(past),npres=['ma^'+x for x in npres.split()],npast=['ma^'+npast]*8)
def r1(v,c,cc=None,n=None):   # vowel stem, consonant (t) stem, na stem
    n=n or c
    return (f'{v}aa {c}aa {c}aa {v}aa {c}aa {n}aa {c}aan {v}aan', f'{v}ay {c}ay {c}ay {v}ay {c}ay {n}ay {c}een {v}een', f'{v}o {c}o {c}o {v}o {c}o {n}o {c}aan {v}aan')
def en(b,s,p): 
    pr=[b,b,b,s,s,b,b,b]
    return dict(pres=pr,past=[p]*8,npres=["don't "+b if x!=s or s==b else "doesn't "+b for x in pr],npast=["didn't "+b]*8)
def gz(perf,impf): 
    perf=perf.split(); return dict(past=perf,pres=impf.split(),npast=['ኢ'+x for x in perf])
GER.update({'ከደ':'ከይደ ከይድካ ከይድኪ ከይዱ ከይዳ ከይድና ከይድኩም ከይዶም','መጸ':'መጺአ መጺእካ መጺእኪ መጺኡ መጺኣ መጺእና መጺእኩም መጺኦም','በልዐ':'በሊዐ በሊዕካ በሊዕኪ በሊዑ በሊዓ በሊዕና በሊዕኩም በሊዖም',
'ሰተየ':'ሰትየ ሰቲኻ ሰቲኺ ሰትዩ ሰትያ ሰቲና ሰቲኹም ሰትዮም','ሰርሐ':'ሰሪሐ ሰሪሕካ ሰሪሕኪ ሰሪሑ ሰሪሓ ሰሪሕና ሰሪሕኩም ሰሪሖም','ፈለጠ':'ፈሊጠ ፈሊጥካ ፈሊጥኪ ፈሊጡ ፈሊጣ ፈሊጥና ፈሊጥኩም ፈሊጦም',
'ደለየ':'ደልየ ደሊኻ ደሊኺ ደልዩ ደልያ ደሊና ደሊኹም ደልዮም','ገዝአ':'ገዚአ ገዚእካ ገዚእኪ ገዚኡ ገዚኣ ገዚእና ገዚእኩም ገዚኦም','ተዛረበ':'ተዛሪበ ተዛሪብካ ተዛሪብኪ ተዛሪቡ ተዛሪባ ተዛሪብና ተዛሪብኩም ተዛሪቦም'})
V={}
V['go']=('🚶',en('go','goes','went'),am('ሄደ'),ti('ከድኩ ከድካ ከድኪ ከደ ከደት ከድና ከድኩም ከዱ','እኸይድ ትኸይድ ትኸዲ ይኸይድ ትኸይድ ንኸይድ ትኸዱ ይኸዱ','ኣይከድክን','ኣይትኸድን'),om('deem','deemt','deemn'),so(*r1('tag','tagt',n='tagn'),'tagin'),
  gz('ሖርኩ ሖርከ ሖርኪ ሖረ ሖረት ሖርነ ሖርክሙ ሖሩ','አሐውር ተሐውር ተሐውሪ የሐውር ተሐውር ነሐውር ተሐውሩ የሐውሩ'))
V['come']=('👋',en('come','comes','came'),am('መጣ'),ti('መጻእኩ መጻእካ መጻእኪ መጸ መጸት መጻእና መጻእኩም መጹ','እመጽእ ትመጽእ ትመጽኢ ይመጽእ ትመጽእ ንመጽእ ትመጽኡ ይመጽኡ','ኣይመጻእክን','ኣይትመጽእን'),om('dhuf','dhuft','dhufn'),
  so('imaadaa timaaddaa timaaddaa yimaadaa timaaddaa nimaadnaa timaaddaan yimaadaan','imid timid timid yimid timid nimid timaadeen yimaadeen','imaado timaaddo timaaddo yimaado timaaddo nimaadno timaaddaan yimaadaan','iman'),
  gz('መጻእኩ መጻእከ መጻእኪ መጽአ መጽአት መጻእነ መጻእክሙ መጽኡ','እመጽእ ትመጽእ ትመጽኢ ይመጽእ ትመጽእ ንመጽእ ትመጽኡ ይመጽኡ'))
V['eat']=('🍽️',en('eat','eats','ate'),am('በላ'),ti('በላዕኩ በላዕካ በላዕኪ በልዐ በልዐት በላዕና በላዕኩም በልዑ','እበልዕ ትበልዕ ትበልዒ ይበልዕ ትበልዕ ንበልዕ ትበልዑ ይበልዑ','ኣይበላዕክን','ኣይትበልዕን'),om('nyaadh','nyaatt','nyaann','nyaat'),so(*r1('cun','cunt',n='cunn'),'cunin'),
  gz('በላዕኩ በላዕከ በላዕኪ በልዐ በልዐት በላዕነ በላዕክሙ በልዑ','እበልዕ ትበልዕ ትበልዒ ይበልዕ ትበልዕ ንበልዕ ትበልዑ ይበልዑ'))
V['drink']=('🥤',en('drink','drinks','drank'),am('ጠጣ'),ti('ሰተኹ ሰተኻ ሰተኺ ሰተየ ሰተየት ሰተና ሰተኹም ሰተዩ','እሰቲ ትሰቲ ትሰትዪ ይሰቲ ትሰቲ ንሰቲ ትሰትዩ ይሰትዩ','ኣይሰተኽን','ኣይትሰትይን'),om('dhug','dhugd','dhugn'),so(*r1('cabb','cabt',n='cabn'),'cabbin'),
  gz('ሰተይኩ ሰተይከ ሰተይኪ ሰትየ ሰትየት ሰተይነ ሰተይክሙ ሰትዩ','እሰቲ ትሰቲ ትሰትዪ ይሰቲ ትሰቲ ንሰቲ ትሰትዩ ይሰትዩ'))
V['work']=('🛠️',en('work','works','worked'),am('ሠራ' if 'ሠራ' in UM else 'ሰራ'),ti('ሰራሕኩ ሰራሕካ ሰራሕኪ ሰርሐ ሰርሐት ሰራሕና ሰራሕኩም ሰርሑ','እሰርሕ ትሰርሕ ትሰርሒ ይሰርሕ ትሰርሕ ንሰርሕ ትሰርሑ ይሰርሑ','ኣይሰራሕክን','ኣይትሰርሕን'),om('hojjedh','hojjett','hojjenn','hojjet'),
  so('shaqeeyaa shaqaysaa shaqaysaa shaqeeyaa shaqaysaa shaqaynaa shaqaysaan shaqeeyaan','shaqeeyay shaqaysay shaqaysay shaqeeyay shaqaysay shaqaynay shaqayseen shaqeeyeen','shaqeeyo shaqayso shaqayso shaqeeyo shaqayso shaqayno shaqaysaan shaqeeyaan','shaqayn'),None)
V['know']=('🧠',en('know','knows','knew'),am('አወቀ'),ti('ፈለጥኩ ፈለጥካ ፈለጥኪ ፈለጠ ፈለጠት ፈለጥና ፈለጥኩም ፈለጡ','እፈልጥ ትፈልጥ ትፈልጢ ይፈልጥ ትፈልጥ ንፈልጥ ትፈልጡ ይፈልጡ','ኣይፈለጥክን','ኣይትፈልጥን'),om('beek','beekt','beekn'),
  so('aqaan taqaan taqaan yaqaan taqaan naqaan taqaanaan yaqaanaan','aqaanay taqaanay taqaanay yaqaanay taqaanay naqaanay taqaaneen yaqaaneen','aqaan taqaan taqaan yaqaan taqaan naqaan taqaanaan yaqaanaan','aqoon'),None)
V['want']=('🙏',en('want','wants','wanted'),am('ፈለገ'),ti('ደለኹ ደለኻ ደለኺ ደለየ ደለየት ደለና ደለኹም ደለዩ','እደሊ ትደሊ ትደልዪ ይደሊ ትደሊ ንደሊ ትደልዩ ይደልዩ','ኣይደለኽን','ኣይትደልይን'),om('barbaad','barbaadd','barbaann'),so(*r1('rab','rabt',n='rabn'),'rabin'),None)
V['buy']=('🛍️',en('buy','buys','bought'),am('ገዛ'),ti('ገዛእኩ ገዛእካ ገዛእኪ ገዝአ ገዝአት ገዛእና ገዛእኩም ገዝኡ','እገዝእ ትገዝእ ትገዝኢ ይገዝእ ትገዝእ ንገዝእ ትገዝኡ ይገዝኡ','ኣይገዛእክን','ኣይትገዝእን'),om('bit','bitt','binn'),so(*r1('iibsad','iibsat',n='iibsann'),'iibsan'),None)
V['speak']=('🗣️',en('speak','speaks','spoke'),am('ተናገረ'),ti('ተዛረብኩ ተዛረብካ ተዛረብኪ ተዛረበ ተዛረበት ተዛረብና ተዛረብኩም ተዛረቡ','እዛረብ ትዛረብ ትዛረቢ ይዛረብ ትዛረብ ንዛረብ ትዛረቡ ይዛረቡ','ኣይተዛረብክን','ኣይትዛረብን'),om('dubbadh','dubbatt','dubbann','dubbat'),so(*r1('hadl','hadash',n='hadaln'),'hadlin'),None)
LG=['english','amharic','tigrinya','oromifa','somali','geez']
CN={g:(collections.Counter(),collections.Counter()) for g in C}
for g in C:
    for i in(0,1):
        for w,n in C[g][i].items(): CN[g][i][nz(w)]+=n
def cnt(g,f):
    w=nz(f.split()[-1]); return CN[g][0][w]+CN[g][1][w]

T={}  # table id -> language -> 8 cells "lead~form"
def lead(g,fs,mid=None,subj=None):
    subj=subj or SUBJ[g]; mid=mid or ['']*8
    return [(a+(' '+m if m else '')+(' '+f.split('^')[0] if '^' in f else ''))+'~'+f.split('^')[-1] for a,m,f in zip(subj,mid,fs)]
for v,row in V.items():
    for k in('pres','past','npres','npast'):
        t={}
        for g,x in zip(LG,row[1:]):
            if x and k in x: t[g]=lead(g,x[k],subj=['Ani nan']+SUBJ[g][1:] if g=='oromifa' and k in('pres','past') else [q.lower() if 0 else q for q in SUBJ[g]])
        if v=='drink' and k=='npast': t.pop('somali')
        T[f'{v}.{k}']=t
w=lambda s:s.split('|')
T['be.now']={
'english':lead('english',w('am a student|are a student|are a student|is a student|is a student|are students|are students|are students')),
'amharic':lead('amharic',w('ነኝ|ነህ|ነሽ|ነው|ናት|ነን|ናችሁ|ናቸው'),w('ተማሪ|ተማሪ|ተማሪ|ተማሪ|ተማሪ|ተማሪዎች|ተማሪዎች|ተማሪዎች')),
'tigrinya':lead('tigrinya',w('እየ|ኢኻ|ኢኺ|እዩ|እያ|ኢና|ኢኹም|እዮም'),w('ተማሃራይ|ተማሃራይ|ተማሃሪት|ተማሃራይ|ተማሃሪት|ተማሃሮ|ተማሃሮ|ተማሃሮ')),
'oromifa':lead('oromifa',w('barataa dha|barataa dha|barattuu dha|barataa dha|barattuu dha|barattoota dha|barattoota dha|barattoota dha')),
'somali':[a+'~'+b for a,b in zip(w('Anigu arday baan|Adigu arday baad|Adigu arday baad|Isagu arday buu|Iyadu arday bay|Annagu arday baan|Idinku arday baad|Iyagu arday bay'),w('ahay|tahay|tahay|yahay|tahay|nahay|tihiin|yihiin'))]}
T['be.not']={
'english':lead('english',w("am not a student|aren't a student|aren't a student|isn't a student|isn't a student|aren't students|aren't students|aren't students")),
'amharic':lead('amharic',w('አይደለሁም|አይደለህም|አይደለሽም|አይደለም|አይደለችም|አይደለንም|አይደላችሁም|አይደሉም'),w('ተማሪ|ተማሪ|ተማሪ|ተማሪ|ተማሪ|ተማሪዎች|ተማሪዎች|ተማሪዎች')),
'tigrinya':lead('tigrinya',w('ኣይኮንኩን|ኣይኮንካን|ኣይኮንክን|ኣይኮነን|ኣይኮነትን|ኣይኮንናን|ኣይኮንኩምን|ኣይኮኑን'),w('ተማሃራይ|ተማሃራይ|ተማሃሪት|ተማሃራይ|ተማሃሪት|ተማሃሮ|ተማሃሮ|ተማሃሮ')),
'oromifa':lead('oromifa',w('barataa miti|barataa miti|barattuu miti|barataa miti|barattuu miti|barattoota miti|barattoota miti|barattoota miti')),
'somali':[a+'~'+b for a,b in zip(w('Anigu arday ma|Adigu arday ma|Adigu arday ma|Isagu arday ma|Iyadu arday ma|Annagu arday ma|Idinku arday ma|Iyagu arday ma'),w('ihi|tihid|tihid|aha|aha|nihin|tihidiin|aha'))]}
T['be.was']={
'english':lead('english',w('was here|were here|were here|was here|was here|were here|were here|were here')),
'amharic':lead('amharic',w('ነበርኩ|ነበርክ|ነበርሽ|ነበር|ነበረች|ነበርን|ነበራችሁ|ነበሩ'),['እዚህ']*8),
'tigrinya':lead('tigrinya',w('ነይረ|ነይርካ|ነይርኪ|ነይሩ|ነይራ|ነይርና|ነይርኩም|ነይሮም'),['ኣብዚ']*8),
'oromifa':lead('oromifa',w('ture|turte|turte|ture|turte|turre|turtan|turan'),['as']*8),
'somali':[a+'~'+b for a,b in zip(w('Anigu halkan baan|Adigu halkan baad|Adigu halkan baad|Isagu halkan buu|Iyadu halkan bay|Annagu halkan baan|Idinku halkan baad|Iyagu halkan bay'),w('joogay|joogtay|joogtay|joogay|joogtay|joognay|joogteen|joogeen'))]}
T['have.now']={
'english':lead('english',w('have a book|have a book|have a book|has a book|has a book|have a book|have a book|have a book')),
'amharic':lead('amharic',w('አለኝ|አለህ|አለሽ|አለው|አላት|አለን|አላችሁ|አላቸው'),['መጽሐፍ']*8),
'tigrinya':lead('tigrinya',w('ኣለኒ|ኣለካ|ኣለኪ|ኣለዎ|ኣለዋ|ኣለና|ኣለኩም|ኣለዎም'),['መጽሓፍ']*8),
'oromifa':lead('oromifa',w('qaba|qabda|qabda|qaba|qabdi|qabna|qabdu|qabu'),['kitaaba']*8),
'somali':[a+'~'+b for a,b in zip(w('Anigu buug baan|Adigu buug baad|Adigu buug baad|Isagu buug buu|Iyadu buug bay|Annagu buug baan|Idinku buug baad|Iyagu buug bay'),w('leeyahay|leedahay|leedahay|leeyahay|leedahay|leenahay|leedihiin|leeyihiin'))]}
T['have.not']={
'english':lead('english',w("don't have a book|don't have a book|don't have a book|doesn't have a book|doesn't have a book|don't have a book|don't have a book|don't have a book")),
'amharic':lead('amharic',w('የለኝም|የለህም|የለሽም|የለውም|የላትም|የለንም|የላችሁም|የላቸውም'),['መጽሐፍ']*8),
'tigrinya':lead('tigrinya',w('የብለይን|የብልካን|የብልክን|የብሉን|የብላን|የብልናን|የብልኩምን|የብሎምን'),['መጽሓፍ']*8),
'oromifa':lead('oromifa',w('hin^qabu|hin^qabdu|hin^qabdu|hin^qabu|hin^qabdu|hin^qabnu|hin^qabdan|hin^qaban'),['kitaaba']*8),
'somali':[a+'~'+b for a,b in zip(['Anigu buug ma','Adigu buug ma','Adigu buug ma','Isagu buug ma','Iyadu buug ma','Annagu buug ma','Idinku buug ma','Iyagu buug ma'],w('lihi|lihid|lihid|laha|laha|lihin|lihidiin|laha'))]}
T['my.house']={
'english':['~'+x for x in w('my house|your house|your house|his house|her house|our house|your house|their house')],
'amharic':['~'+x for x in w('ቤቴ|ቤትህ|ቤትሽ|ቤቱ|ቤቷ|ቤታችን|ቤታችሁ|ቤታቸው')],
'tigrinya':['~'+x for x in w('ገዛይ|ገዛኻ|ገዛኺ|ገዛኡ|ገዛኣ|ገዛና|ገዛኹም|ገዛኦም')],
'oromifa':['~'+x for x in w('mana koo|mana kee|mana kee|mana isaa|mana ishee|mana keenya|mana keessan|mana isaanii')],
'somali':['~'+x for x in w('gurigayga|gurigaaga|gurigaaga|gurigiisa|gurigeeda|gurigeenna|gurigiinna|gurigooda')],
'geez':['~'+x for x in w('ቤትየ|ቤትከ|ቤትኪ|ቤቱ|ቤታ|ቤትነ|ቤትክሙ|ቤቶሙ')]}
T['my.name']={
'english':['~'+x for x in w('my name|your name|your name|his name|her name|our name|your name|their name')],
'amharic':['~'+x for x in w('ስሜ|ስምህ|ስምሽ|ስሙ|ስሟ|ስማችን|ስማችሁ|ስማቸው')],
'tigrinya':['~'+x for x in w('ስመይ|ስምካ|ስምኪ|ስሙ|ስማ|ስምና|ስምኩም|ስሞም')],
'oromifa':['~'+x for x in w('maqaa koo|maqaa kee|maqaa kee|maqaa isaa|maqaa ishee|maqaa keenya|maqaa keessan|maqaa isaanii')],
'somali':['~'+x for x in w('magacayga|magacaaga|magacaaga|magaciisa|magaceeda|magaceenna|magaciinna|magacooda')],
'geez':['~'+x for x in w('ስምየ|ስምከ|ስምኪ|ስሙ|ስማ|ስምነ|ስምክሙ|ስሞሙ')]}
if __name__=='__main__':
    tot=collections.Counter(); hit=collections.Counter(); zero=collections.defaultdict(list)
    for t,r in T.items():
        for g,cs in r.items():
            assert len(cs)==8,(t,g,len(cs))
            if g=='english': continue
            for i,c in enumerate(cs):
                f=c.split('~')[1]; n=cnt(g,f)
                if f.endswith((' dha',' miti',' koo',' kee')): n=cnt(g,f.split()[0])
                tot[g]+=1; hit[g]+=n>0
                if not n: zero[g].append(f)
    for g in tot: print(g,hit[g],'/',tot[g],'seen;',' '.join(dict.fromkeys(zero[g])) if g in('somali','oromifa') else '')
    import csv
    with open(ROOT+'/docs/grammar-review.csv','w',encoding='utf-8-sig',newline='') as o:
        wr=csv.writer(o); wr.writerow(['table','person','language','sentence','times this form appears in checked text','source','correction'])
        for t,r in T.items():
            for g,cs in r.items():
                if g=='english': continue
                for p,c in zip(['I','you (man)','you (woman)','he','she','we','you (many)','they'],cs):
                    n=cnt(g,c.split('~')[1]) if not c.endswith((' dha',' miti',' koo',' kee')) else cnt(g,c.split('~')[1].split()[0])
                    um=g=='amharic' and t.split('.')[0] in V and t.split('.')[1] in('pres','past')
                    wiki=g=='tigrinya' and (t.startswith(('be.now','be.not')) or t=='have.not' or t.startswith('know.p'))
                    wr.writerow([t,p,g,c.replace('~',' '),n,'UniMorph' if um else 'Wikipedia: Tigrinya verbs' if wiki else 'seen in text' if n else 'needs review',''])
    with open(ASSETS+'/grammar/forms.tsv','w',encoding='utf8') as o:
        for t,r in T.items():
            e=V[t.split('.')[0]][0] if t.split('.')[0] in V else {'be':'🧑🏾‍🎓','have':'📖','my':'🏠'}[t.split('.')[0]]
            for g,cs in r.items(): o.write('\t'.join([t,e,g]+cs)+'\n')
