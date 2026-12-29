import os
ROOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','..','..'))+os.sep; DATA=ROOT+'tools/content/data/geez/'
import pickle,re,collections,os
from morph import *
from verify import lem,L,cnt,ldf,A,vs,support,FN,D
exec(open('build.py').read().split("pickle.dump((T,sp)")[0].replace("print('auto'","(lambda *a:0)('auto'"))
from matcher import look  # same matcher that made the counts

F='english amharic tigrinya oromifa somali'.split()
byen={}
for c in rows: byen.setdefault(c[0].lower(),c)
import glob
for f in glob.glob(R+'app/src/main/java/com/example/course/WordBank*.kt'):
    for l in open(f,encoding='utf8'):
        p=l.strip().split('|')
        if len(p)==7: byen['*'+p[1].lower()]=p
def native(g,i):
    """The other languages' word for the first meaning, from people's translations only."""
    k=g.split(',')[0].split('(')[0].strip(); k=re.sub('^(to |the )','',k).strip()
    c=byen.get('*'+k) or byen.get('*to '+k)
    if c and c[i]: return c[i]
    c=byen.get(k)
    return next((x for x in c[i].split('|') if x and x[0]!='~'),'') if c else ''
# example verses: short, and holding the meaning they are meant to show
toks=[re.findall('[\u1200-\u135a]+',g) for _,_,_,g,_ in V]
ok=[i for i,(b,ch,v,g,en) in enumerate(V) if 3<=len(toks[i])<=11 and 3<=len(en.split())<=20 and not re.search(r'[\[\]“”"*0-9]',en) and len(set(toks[i]))>2]
okset=set(ok); print('short verses',len(ok))
def clean(g):
    g=re.sub(r'\[([^\]]*)\]',r'\1',g)
    return re.sub(r'\s+',' ',re.sub(r'\s*[፡]\s*',' ',g)).replace(' ።','።').replace(' ፤','፤').replace(' ፣','፣').strip()
use=collections.OrderedDict(); used=collections.Counter()
PREF={'psalms':0,'genesis':0,'matthew':0,'john':0,'luke':0,'mark':0,'proverbs':1,'exodus':1,'isaiah':1,'job':2}
from functools import lru_cache
STOPE=set('say do make go come be have give take'.split())
@lru_cache(None)
def fit(i):
    # how much of the Ge'ez can be recognised in the English beside it
    en={y for x in re.findall('[a-z]+',V[i][4].lower()) for y in lem(x)}
    hit=n=0
    for x in toks[i]:
        ks=look(x) or ()
        n+=1
        if any({w for s_,w,_ in A.get(k,[])[:5] if s_>8}&en for k in ks): hit+=1
    return hit/max(n,1)
def examples(w,t):
    k=fold(w); ws=set()
    for g,c in t['en']:
        for x in re.findall('[a-z]+',g.lower()):
            if x not in FN: ws|=lem(x)
    out=[]
    for i in vs.get(k,[]):
        if i not in okset or fit(i)<.6: continue
        en={y for x in re.findall('[a-z]+',V[i][4].lower()) for y in lem(x)}
        if not ws&en: continue
        exact=any(fold(x)==k for x in toks[i])
        out.append((used[i]>3,not exact,PREF.get(V[i][0],3),len(toks[i]),i))
    out.sort(); r=[]
    for *_,i in out[:2]:
        used[i]+=1; use.setdefault(i,len(use)); r.append(use[i])
    return r
PERS=['1s','2ms','2fs','3ms','3fs','1p','2mp','2fp','3mp','3fp']
seen={}
for w,n in allw.items(): seen[w]=n
def attested(f):
    return any(seen.get(p+f,0) for p in('','ወ','ዘ','ኢ','ወኢ','እ','ከመ'))
NM=dict(zip('እስራኤል ይሁዳ ያዕቆብ ሙሴ ዮሐንስ አብርሃም ጊዮርጊስ ሰሎሞን ዮሴፍ ይስሐቅ ሳኦል ገብርኤል ሳሙኤል ኤፍሬም ዔሳው ኤርምያስ ዮርዳንስ ሕዝቅያስ ፊልጶስ ኤልሳዕ ኤልያስ ኢሳይያስ ብንያም ማርቆስ ማቴዎስ ሉቃስ እስጢፋኖስ ዮናታን ኢያሱ ጳውሎስ ጴጥሮስ ሚካኤል ማርያም ክርስቶስ ኢየሱስ ዳዊት ዳንኤል አሮን ዕብራውያን ጽዮን ኢየሩሳሌም ኢትዮጵያ ግብጽ ባቢሎን ሶርያ ሮሜ ኖኅ አዳም ሔዋን ሄኖክ'.split(),
 'Israel|Judah|Jacob|Moses|John|Abraham|George|Solomon|Joseph|Isaac|Saul|Gabriel|Samuel|Ephraim|Esau|Jeremiah|Jordan|Hezekiah|Philip|Elisha|Elijah|Isaiah|Benjamin|Mark|Matthew|Luke|Stephen|Jonathan|Joshua|Paul|Peter|Michael|Mary|Christ|Jesus|David|Daniel|Aaron|Hebrews|Zion|Jerusalem|Ethiopia|Egypt|Babylon|Syria|Rome|Noah|Adam|Eve|Enoch'.split('|')))
for w,g in NM.items():
    if w in T and not T[w]['en']: T[w]['en']=[(g,support(fold(w),g))]; T[w]['pos']='name'
for t in T.values(): t['en']=[('I' if g=='i' else g,c) for g,c in t['en']]
# Plurals: keep those the texts have. Endings -na and -kmu are possessives the source gave as examples.
TOK=collections.Counter(fold(x) for v in V for x in re.findall('[\u1200-\u135a]+',' '.join(y for y in v if isinstance(y,str))))
def seen_pl(p):
    p=fold(p); return sum(TOK[x+p] for x in('','ወ','በ','ለ','ዘ','እም','ወለ','ወበ'))
FIXPL={'መልአክ':['መላእክት'],'ንጉሥ':['ነገሥት'],'እድ':['እደው'],'አብ':['አበው'],'እም':['እማት'],'ቤት':['አብያት'],'ሕዝብ':['አሕዛብ'],'እኅው':['አኀው'],'ነቢይ':['ነቢያት'],'ሀገር':['አህጉር'],'ብሔር':['በሓውርት'],'አፍ':['አፈው'],'ዕድ':['ዕደው'],'ግብር':['ግብራት']}
npl=[0,0]
for w,t in T.items():
    if t['pos'] not in('noun','adjective','name',''): t['pl']=[]; continue
    if not t['pl'] and w not in FIXPL: continue
    npl[0]+=1
    t['pl']=[p[:-1]+chr(ord(p[-1])+5) if (ord(p[-1])-0x1200)%8==0 else p for p in t['pl'] if p not in('ኖብያት','አፈዋተ','ግበር','ዕደዉ')]
    c=[p for p in dict.fromkeys(FIXPL.get(w,[])+t['pl']) if fold(p)!=fold(w) and not p.endswith(('ነ','ክሙ','ሆሙ','ከ','ኪ')) and not (len(p)>2 and fold(p)[:-1]==fold(w)[:-1] and p[-1] in 'ተወየረለ')]
    c=[p for p in c if seen_pl(p)>=2] ; c.sort(key=lambda p:-seen_pl(p))
    # an accusative of a plural already listed
    c=[p for p in c if not any(q!=p and fold(q)[:-1]==fold(p)[:-1] and seen_pl(q)>=seen_pl(p) for q in c)]
    t['pl']=c; npl[1]+=bool(c)
print('plurals before',npl[0],'kept',npl[1])
out=[]
for w,t in T.items():
    if not t['en'] and not t['am']: continue
    n=sum(sp.get(fold(w),{}).values()); n2=cnt.get(fold(w),0)
    en=t['en'][:3]
    if en and not en[0][1] and any(c for _,c in en): en=sorted(en,key=lambda x:not x[1])
    lead=en[0][0] if en else ''
    nat=[native(lead,i) if lead and ' ' not in w and t['pos'] in('noun','verb','adjective','number') else '' for i in(3,4,5)]
    parts=''
    if t['im'] and ORD(w[-1])==0:
        P,I,S,M=perfect(w),prefixed(t['im']),prefixed(t['sj']),imperative(t['sj'])
        fs=[P[p] for p in PERS]+[I[p] for p in PERS]+[S[p] for p in PERS]+[M[p] for p in('2ms','2fs','2mp','2fp')]
        parts=t['im']+' '+t['sj']+' '+''.join('1' if attested(f) else '0' for f in fs)
    rank=n2 if n else n2*.3
    if en and not any(c for _,c in en) and t['pos'] in('noun','verb','adjective',''): rank*=.1
    out.append((bool(en),rank,[w,t['pos'],'|'.join(('' if c else '~')+g for g,c in en),'|'.join(t['am']),*nat,parts,' '.join(t['pl'][:2]),str(n2),examples(w,t) if en else [],''.join(sorted(t['src']))]))
out.sort(key=lambda x:(not x[0],-x[1]))
with open(AS+'geez.tsv','w',encoding='utf8') as f:
    for _,_,r in out:
        r[10]=','.join(map(str,r[10])); f.write('\t'.join(r)+'\n')
NAME={'psalms':'Psalm','songofsolomon':'Song of Songs'}
with open(AS+'geez_verses.tsv','w',encoding='utf8') as f:
    for i in use:
        b,ch,v,g,en=V[i]; b2=NAME.get(b,b[0].upper()+b[1:] if not b[0].isdigit() else b[0]+' '+b[1:].capitalize())
        f.write('\t'.join((en,clean(g),f'{b2} {ch}:{v}'))+'\n')
print(len(out),'entries',os.path.getsize(AS+'geez.tsv'),'verses',len(use),os.path.getsize(AS+'geez_verses.tsv'),'with examples',sum(bool(r[2][10]) for r in out),'with full forms',sum(bool(r[2][7]) for r in out),[sum(bool(r[2][i]) for r in out) for i in(4,5,6)])
att=[r[2][7].split()[-1] for r in out if r[2][7]]; print('forms',sum(len(a) for a in att),'seen',sum(a.count('1') for a in att))
# the English-first dictionary: replace the old column
g4=collections.defaultdict(list)
for _,_,r in out:
    for g in r[2].split('|')[:2]:
        for j,x in enumerate(g.strip('~').split(',')[:2]):
            k=re.sub('^to ','',x.split('(')[0].strip()).lower()
            if k: g4[k].append((g.startswith('~'),j,-int(r[9]),r[0]))
old=sum(bool(c[6]) for c in rows)
for c in rows:
    v=sorted(set(g4.get(c[0].lower(),[])))
    c[6]='|'.join(dict.fromkeys(('~' if u else '')+w for u,_,_,w in v[:3]))
# --- Wiktionary for the other languages: short meanings only, matched to English headwords
from wordfreq import zipf_frequency as zf
have={c[0].lower():c for c in rows}; added=collections.Counter(); newrows=0
LAT=re.compile("[a-z' -]+$")
for lang,i in(('Amharic',2),('Tigrinya',3),('Oromo',4),('Somali',5)):
    for l in open(DATA+f'k_{lang}.jsonl',encoding='utf8'):
        q=json.loads(l); w=q['word'].strip()
        if q['pos'] not in('noun','verb','adj','adv','pron','num','prep','conj') or len(w)<2 or len(w.split())>2: continue
        if (i in(2,3))!=bool(re.fullmatch('[\u1200-\u135a ]+',w)) or (i>3 and not LAT.match(w.lower())): continue
        for sn in q['senses'][:3]:
            if 'form_of' in sn or 'alt_of' in sn or not sn.get('glosses') or {'obsolete','archaic'}&set(sn.get('tags',[])): continue
            g=re.sub(r'\([^)]*\)','',sn['glosses'][-1]).strip(' .')
            for part in re.split('[,;]',g)[:2]:
                k=re.sub('^(to|a|an|the) ','',part.strip().lower()).strip()
                if not re.fullmatch('[a-z]+( [a-z]+)?',k) or zf(k,'en')<2.7: continue
                c=have.get(k)
                pos={'adj':'adjective','adv':'adverb','pron':'pronoun','num':'number'}.get(q['pos'],q['pos'])
                if not c:
                    c=[k,pos if pos in('noun','verb','adjective','adverb','pronoun') else '','','','','','','']; have[k]=c; rows.append(c); newrows+=1
                cur=[x for x in c[i].split('|') if x]; bare_=[x.strip('~') for x in cur]
                fw=w if i in(2,3) else w.lower()
                if fw in bare_: 
                    n_=bare_.index(fw)
                    if cur[n_][0]=='~': cur[n_]=fw; added['confirmed '+lang]+=1
                elif len(cur)<4: cur.append(fw); added[lang]+=1
                c[i]='|'.join(cur)
for c in rows: # confirmed words lead
    for i in(2,3,4,5): c[i]='|'.join(sorted([x for x in c[i].split('|') if x],key=lambda x:x[0]=='~'))
rows.sort(key=lambda c:-zf(c[0],'en'))
print('Wiktionary',dict(added),'new headwords',newrows)
open(AS+'words.tsv','w',encoding='utf8').write(''.join('\t'.join(c)+'\n' for c in rows if any(c[2:7])))
print('english headwords with Geez',old,'->',sum(bool(c[6]) for c in rows),'rows left',sum(any(c[2:7]) for c in rows),len(rows))
