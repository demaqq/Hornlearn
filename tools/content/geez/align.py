import os
ROOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','..','..'))+os.sep; DATA=ROOT+'tools/content/data/geez/'
import pickle,re,collections,math
from morph import *
import nltk; nltk.data.path.append('/tmp/tdata/wordnet')
from nltk.stem import WordNetLemmatizer
wl=WordNetLemmatizer()
V,allw=pickle.load(open(DATA+'verses.pkl','rb')); E,hl=pickle.load(open(DATA+'lex.pkl','rb'))
ex=collections.defaultdict(set); rel=collections.defaultdict(set)
key=lambda f:f[:-1]+base(f[-1])
def verbforms(e):
    f=verb_forms(e['pf'] or e['lemma'],e['im'],e['sj'])
    return {fold(x) for x in f if len(x)>1}
L=collections.OrderedDict()
for i,e in enumerate(E):
    k=fold(e['lemma'])
    if len(k)<1: continue
    L.setdefault(k,[]).append(i)
for k,ids in L.items():
    ex[k].add(k)
    if len(k)>1 and ORD(k[-1])!=0: rel[key(k)].add(k)
    elif len(k)>2: rel[key(k)].add(k)   # past tense with an object: ገብሮ
    for i in ids:
        if E[i]['kind']:
            for f in verbforms(E[i]):
                ex[f].add(k)
                if len(f)>2: rel[key(f)].add(k)
        for p in E[i]['pl']:
            f=fold(p); ex[f].add(k); rel[key(f)].add(k)
PRE=['','ወ','ዘ','በ','ለ','እም','እምነ','ወዘ','ወበ','ወለ','ወእም','ዘበ','ዘለ','ዘእም','ኢ','ወኢ','ዘኢ','ከመኢ','ወዘኢ','እንበለ','ከመ','አ']
PRE=[fold(p) for p in PRE]
SUF=['','ት','ያን','ያት','ቲሁ','ቲሆሙ','ቲከ','ቲየ','ቲነ','ቲክሙ','ኒሁ','ሰ','ኒ','ሂ','መ','ሁ','ሃ','ከ','ኪ','የ','ነ','ሙ','ን','ክሙ','ክን','ሆሙ','ሆን','ኮሙ','ዎ','ዋ','ዎሙ','ዮ','ያ','ዮሙ','ኮ','ካ','ኬ','አ','ኒሰ','ሁኒ','ከሰ','ክሙሰ','ሁሰ','ነሰ','የሰ','ሁሂ','ከኒ','ክሙኒ','ሆሙኒ','ሆሙሰ','ኦ','ኦሙ','ኬ']
SUF=[fold(p) for p in SUF]
memo={}
try: SUP=pickle.load(open(DATA+'sup.pkl','rb'))
except Exception: SUP={}
for k,fs in SUP.items():
    k=fold(k); L.setdefault(k,[])
    for f in fs: f=fold(f); ex[f].add(k); len(f)>1 and rel[key(f)].add(k)
def look(tok):
    t=fold(tok)
    if t in memo: return memo[t]
    best=None
    for pi,p in enumerate(PRE):
        if not t.startswith(p) or len(t)<=len(p): continue
        a=t[len(p):]
        for si,s in enumerate(SUF):
            if s and (not a.endswith(s) or len(a)<=len(s)): continue
            b=a[:-len(s)] if s else a
            c0=len(p)+(1.2*len(s) if s else 0)
            if len(b)<2 and (p or s) : continue
            if b in ex: c=c0; h=ex[b]
            elif len(b)>1 and key(b) in rel: c=c0+.6; h=rel[key(b)]
            else: continue
            if best is None or c<best[0]: best=(c,h)
            elif c==best[0]: best=(c,best[1]|h)
    memo[t]=best and best[1]; return memo[t]
cnt=collections.Counter(); un=collections.Counter()
for w,n in allw.items():
    h=look(w)
    if h:
        for x in h: cnt[x]+=n
    else: un[w]+=n
print('tokens',sum(allw.values()),'unmatched',sum(un.values()),len(un))
STOP=set("the a an of and to in that he him his they them their it its i you your my me we us our be is was were are have has had with for on from by who whom which this these those will shall not as at all so then when out up there said say one if but or into o let do did don't doesn't didn't her she no what nor because before upon also may".split())
D=collections.Counter(); W_=collections.defaultdict(collections.Counter); ldf=collections.Counter(); vs=collections.defaultdict(list)
for vi,(b,ch,v,g,en) in enumerate(V):
    ge=set()
    for t in re.findall('[\u1200-\u135a]+',g): ge|=look(t) or set()
    ew=set()
    for t in re.findall("[a-z]+",en.lower().replace('’s','')):
        if t in STOP or len(t)<2: continue
        a=wl.lemmatize(t,'n'); b2=wl.lemmatize(t,'v'); ew.add(b2 if b2!=t else a)
    for x in ew: D[x]+=1
    for x in ge:
        ldf[x]+=1; W_[x].update(ew); vs[x].append(vi)
N=len(V)
def llr(a,b,c,d):
    f=lambda k,n,p:k*math.log(max(p,1e-12))+(n-k)*math.log(max(1-p,1e-12))
    p=(a+c)/(a+b+c+d);p1=a/(a+b);p2=c/(c+d)
    return 2*(f(a,a+b,p1)+f(c,c+d,p2)-f(a,a+b,p)-f(c,c+d,p))
A={}
for x in ldf:
    r=[]
    for w,a in W_[x].items():
        n1=ldf[x]; c=D[w]-a
        if a>=1 and a/n1>D[w]/N: r.append((llr(a,n1-a,c,N-n1-c),w,a))
    A[x]=sorted(r,reverse=True)[:12]
pickle.dump(un,open(DATA+'un.pkl','wb'))
pickle.dump((L,cnt,ldf,A,dict(vs)),open(DATA+'align.pkl','wb'))
print('lemmas seen',len(cnt),'>=5',sum(v>=5 for v in cnt.values()),'>=20',sum(v>=20 for v in cnt.values()))
for w in 'ቤት ንጉሥ ገብረ ርእየ ሰማይ አብ ሖረ ሰምዐ መጽሐፍ ምድር ልብ ቃል ሰትየ በልዐ ኀጢአት ጸሎት'.split():
    k=fold(w); print(w,cnt[k],[(b,c) for a,b,c in A.get(k,[])[:5]])
