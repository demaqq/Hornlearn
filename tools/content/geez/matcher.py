import os
ROOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','..','..'))+os.sep; DATA=ROOT+'tools/content/data/geez/'
import pickle,re,collections,math
from morph import *
import nltk; nltk.data.path.append('/tmp/tdata/wordnet')
from nltk.stem import WordNetLemmatizer
wl=WordNetLemmatizer()
E,hl=pickle.load(open(DATA+'lex.pkl','rb'))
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
