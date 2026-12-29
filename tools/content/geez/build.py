import os
ROOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','..','..'))+os.sep; DATA=ROOT+'tools/content/data/geez/'
import pickle,re,json,collections,os
from morph import *
from verify import support,lem,L,cnt,ldf,A,vs,G,D,N,FN
E,hl=pickle.load(open(DATA+'lex.pkl','rb')); V,allw=pickle.load(open(DATA+'verses.pkl','rb'))
R=ROOT; AS=R+'app/src/main/assets/dictionary/'
G.pop('ከወነ',None)
for w,g in {'መድሎት':'weight, scale, balance','አዕጻድ':'villages, courtyards, fields','ጽንፍ':'end, edge, fringe','ምልእ':'fullness, filling','ከዊን':'being, becoming','ሄደ':'to rob, to take by force'}.items(): G[w]=(G.get(w,('',''))[0],g)
sp=collections.defaultdict(collections.Counter)
for w,n in allw.items(): sp[fold(w)][w]+=n
POS={'ቅ':'adjective','ባቅ':'adjective','ስ':'noun','ዘዘ':'noun','ሳዘ':'noun','ባዘ':'noun','ምዘ':'noun','ርግ':'verb','ኢግ':'verb','ግ':'verb','ተደአ':'verb','አስአ':'verb','አድአ':'verb','ተዳአ':'verb','ሥግ':'verb','ኢርግ':'verb'}
def spell(w):
    if allw.get(w): return w
    c=[(n,x) for x,n in sp.get(fold(w),{}).items() if x[-1]==w[-1] and len(x)==len(w)]
    if c: return max(c)[1]
    if w[0]=='ኅ' and len(w)>2 and ORD(w[-1])==0 and ORD(w[1])==0: return 'ኀ'+w[1:]
    return w
class W: pass
T=collections.OrderedDict()
def get(w):
    if w not in T: T[w]=dict(pos='',en=[],am=[],im='',sj='',pl=[],src=set())
    return T[w]
def clean_am(d): return re.sub(r'\s+',' ',re.sub('[|\t]',' ',d)).strip()
# 1 Kidane Wold Kifle
for e in E:
    if not e['d'] or len(e['lemma'])<2 or re.search('ፊደል|ፊድለ',e['full'][:25]): continue
    ws_=re.findall('[\u1200-\u135a]+',e['head'])
    w=spell(e['lemma'])
    if e['extra'] and len(ws_)==2 and ORD(e['lemma'][-1])==0 and e['kind']!='verb': w=e['lemma']+' '+ws_[1]
    t=get(w); t['src'].add('K')
    p='verb' if e['kind'] else POS.get(re.sub('[^\u1200-\u135a]','',hl.get(fold(e['lemma']),'')),'')
    if ' ' in w: p='noun'
    if not p: p='noun' if ORD(e['lemma'][-1])!=0 else 'verb'
    if re.match(r'\((..ት|.ት|ት) ..?ያ?ን',e['g']) or re.search(r'ን .?ያት|ን .ት\)',e['g'][:18]): p='adjective'
    t['pos']=t['pos'] or p
    d=clean_am(e['d'])
    if d not in t['am'] and len(t['am'])<3: t['am'].append(d)
    if e['im'] and not t['im']: t['im'],t['sj']=e['im'],e['sj']
    t['pl']=t['pl'] or [x for x in e['pl'] if fold(x)!=fold(w)]
print('Kidane',len(T))
# 2 Wiktionary
WP={'noun':'noun','verb':'verb','adj':'adjective','pron':'pronoun','adv':'adverb','num':'number','prep':'preposition','conj':'conjunction','name':'name'}
wk={}
for l in open(DATA+'kaikki.jsonl',encoding='utf8'):
    r=json.loads(l)
    if any('form_of' in s or 'alt_of' in s for s in r['senses']): continue
    gl=[]
    for s in r['senses']:
        for g in s.get('glosses',[])[:1]:
            g=re.sub(r'\([^)]*\)','',g).split(';')[0].split(' — ')[0].strip(' .,:'); g=re.sub(r'\s+',' ',g)
            if g and len(g)<60 and g not in gl: gl.append(g)
    w=r['word']
    if not gl or not re.fullmatch('[\u1200-\u135a ]+',w): continue
    wk.setdefault(w,[WP.get(r['pos'],''),[],[]]); wk[w][1]+=[g for g in gl if g not in wk[w][1]]
    wk[w][2]+=[f['form'] for f in r.get('forms',[]) if 'plural' in f.get('tags',[]) and re.fullmatch('[\u1200-\u135a]+',f['form'])]
def findw(w):
    if w in T: return w
    c=[x for x in (spell(w),) if x in T]
    return c[0] if c else w
for w,(p,gl,pl) in wk.items():
    t=get(findw(w)); t['src'].add('W'); t['pos']=p or t['pos']
    t['en']=[(g.lower() if p!='name' and g[:1].isupper() and g.split()[0] not in('God','Christian','Christ','Jesus','Sabbath','Bible') and not re.match(r'[A-Z][a-z]+(day|ber|ary)?$',g) else g,True) for g in gl[:3]]; t['pl']=pl or t['pl']
# 3 meanings written for this project
for w,(p,g) in {**D,**G}.items():
    x=findw(w); t=get(x)
    if p: t['pos']=p
    elif ' ' in x: t['pos']='noun'
    elif t['pos'] in('','verb') and not g.startswith('to '): t['pos']='noun'
    ok=support(fold(w),g) if ' ' not in w else False
    if not any(c for _,c in t['en']): t['en']=[(g,ok)]
    t['src'].add('H')
for n in N:
    t=get(n)
    if not t['en']: t['pos']='name'
# 4 bridge: the Amharic definition's first words, through the Amharic side of the dictionary, when the verses agree
rows=[l.rstrip('\n').split('\t') for l in open(AS+'words.tsv',encoding='utf8')]
a2e=collections.defaultdict(list)
for c in rows:
    for x in c[2].split('|'):
        if x: a2e[fold(x.strip('~'))].append(c[0])
auto=[]
for w,t in T.items():
    if t['en'] or ' ' in w: continue
    k=fold(w); top=[(x,s,c) for s,x,c in A.get(k,[])[:8]]
    if not top: continue
    br=set()
    for d in t['am'][:1]:
        for q in d.split()[:5]: br|=set(a2e.get(fold(q),[])[:6])
    for x,s,c in top[:5]:
        if s>12 and c>=2 and x in br:
            v=t['pos']=='verb'
            t['en']=[(('to '+x) if v else x,False)]; auto.append((w,x,t['am'][0][:30])); break
print('auto',len(auto)); import random; random.seed(3); print(random.sample(auto,min(60,len(auto))))
pickle.dump((T,sp),open(DATA+'T.pkl','wb'))
print(len(T),'with English',sum(bool(t['en']) for t in T.values()),'confirmed',sum(any(c for _,c in t['en']) for t in T.values()),collections.Counter(t['pos'] for t in T.values()))
