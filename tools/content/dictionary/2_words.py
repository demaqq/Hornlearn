"""Joins the word lists on their English side.

A translation counts as confirmed when professional translators gave it, when two lists agree, or when it appears in
professional translations of sentences that contain the English word. Everything else is marked with ~ in the app data.
extra_*.txt holds suggestions that are used only if the translated sentences confirm them."""
from common import *
import pickle,re,collections,sys,json
import nltk; nltk.data.path=[DATA+'/wordnet']
from nltk.corpus import wordnet as wn
from wordfreq import zipf_frequency as zf
lx,gat,S=pickle.load(open(DATA+'/lex.pkl','rb')); C=pickle.load(open(DATA+'/corp.pkl','rb'))
CN={}
for g in C:
    CN[g]=collections.Counter()
    for i in(0,1):
        for w,n in C[g][i].items(): CN[g][nz(w)]+=n
L=['amharic','tigrinya','oromifa','somali','geez']; ETH={'amharic','tigrinya','geez'}
BAD=set('fuck shit bitch penis vagina sex sexy sexual porn dick ass cunt whore slut anus breast breasts rape naked nude orgasm semen condom prostitute coitus copulate fart pussy tits erotic clitoris testicle testicles masturbate nigger faggot bastard buttocks genitals suicide'.split())
lem=lambda w: (wn.morphy(w) or w)
def ok(g,t):
    if g in ETH: return bool(re.fullmatch(r'[\u1200-\u135a\u1380-\u138f]+( [\u1200-\u135a]+){0,3}',t))
    return bool(re.fullmatch(r"[A-Za-z][A-Za-z']*( [A-Za-z']+){0,3}",t))
def clean(t): return re.sub(r'\s+',' ',(t or '').replace('’',"'").replace('‘',"'").replace('ʼ',"'").strip(' .,;!?።፣-')).strip()
# aligned sentences: english lemma -> set of sentence numbers, target token -> set
A={}
for g in S:
    e2=collections.defaultdict(set); t2=collections.defaultdict(set)
    for i,(e,t) in enumerate(S[g]):
        if not e or not t: continue
        for w in re.findall(r"[a-z']+",e.lower()): e2[lem(w)].add(i)
        for w in re.findall(r"[\u1200-\u135a]+" if g in ETH else r"[a-z']+",t.lower().replace('’',"'")): t2[nz(w)].add(i)
    A[g]=(e2,t2,sorted(t2))
NS={g:[nz(t or '') for _,t in S[g]] for g in S}
SHORT={'ku','ka','la','ey','il','af','sii'}
def stem(g,t):
    x=nz(t.split()[-1] if g in('amharic','tigrinya') else t.split()[0])
    if g=='oromifa': x=re.sub(r'(chuu|uu|aa|ee|oo|a|e|i|o|u)$','',x)
    if g=='somali': x=re.sub(r'(aa|o|a|i|e)$','',x)
    if g in('amharic','tigrinya') and len(x)>3: x=x[:-1]
    return x
def together(g,e,t):
    if g not in A: return 0
    e2,t2,keys=A[g]; st=stem(g,t)
    if len(st)<(1 if g in ETH and len(e)>3 and ' ' not in t and False else 2 if g in ETH else 2 if t in SHORT else 3): return 0
    se=set.intersection(*[e2.get(lem(w),set()) for w in e.split()])
    if not se: return 0
    hit=set()
    if ' ' in t:
        p=nz(t); hit={i for i in se if p in NS[g][i]}
        if not hit: return 0
        allp=sum(p in x for x in NS[g]); lift=len(hit)*len(S[g])/(allp*len(se))
        return len(hit) if lift>4 or len(hit)>=8 and lift>1.5 else 0
    for k in keys:
        if (st in k and len(k)<=len(st)+4) if g in ETH else k.startswith(st): hit|=t2[k]
    both=len(hit&se); 
    if not both: return 0
    lift=both*len(S[g])/(len(hit)*len(se))
    return both if lift>4 or both>=20 and lift>1.4 else 0
def att(g,t): return min(CN[g][nz(w)] for w in t.split())
heads=set(gat['tigrinya'])|set(gat['oromifa'])
for g in L:
    for k in lx[g]:
        if zf(k,'en')>=3.0: heads.add(k)
heads={h for h in heads if h and re.fullmatch(r"[a-z][a-z' -]*",h) and len(h.split())<=3 and len(h)>1 or h=='i'}
heads={h for h in heads if not (set(h.split())&BAD)}
import os
X={g:collections.defaultdict(list) for g in L}
for g,f in(('somali','extra_somali.txt'),('amharic','extra_amharic.txt')):
    for kv in re.split(r'[;\n]+',open(os.path.join(HERE,f),encoding='utf8').read()):
        if '=' in kv:
            k,v=kv.split('='); X[g][k.strip()]+= [t.strip() for t in v.split(',') if t.strip()]
UM=collections.defaultdict(list)
for l in open(DATA+'/amh.gloss',encoding='utf8'):
    p=l.rstrip('\n').split('\t')
    if len(p)>1:
        for e in p[1].split(','):
            e=re.sub(r'^(be|to|a|the) ','',e.strip().lower()); UM[e].append(p[0])
ENT={}; SRC=collections.defaultdict(dict); miss=collections.defaultdict(list)
heads|={h for h in UM if re.fullmatch(r"[a-z][a-z' -]*",h) and len(h.split())<=3 and not set(h.split())&BAD}
for h in heads:
    row={}
    for g in L:
        cand=collections.OrderedDict()
        for t in (gat.get(g,{}).get(h) or []):
            t=clean(t)
            if t and ok(g,t): cand[t.lower() if g not in ETH and h[0].islower() else t]=(3,9)
        for t,v in (lx[g].get(h) or {}).items():
            t=clean(t)
            if not t or not ok(g,t): continue
            if g not in ETH: t=t.lower()
            if t in cand: continue
            if any(nz(t)==nz(c) for c in cand): continue
            a=att(g,t); c=together(g,h,t)
            if g=='oromifa' and a<3: continue
            if g=='somali' and a<2 and v<2: continue
            if g=='amharic' and a<1 and v<2: continue
            if g=='tigrinya' and a<1 and v<2 : continue
            lvl=2 if v>=2 and a>=1 or c>=1 else 1
            cand[t]=(lvl,c*3+v+min(a,50)/50)
        if g=='amharic':
            for t in UM.get(h,[]):
                if not ok(g,t): continue
                same=[c for c in cand if nz(c)==nz(t)]
                sc=(2,together(g,h,t)*3+3+min(att(g,t),50)/50)
                if same: cand[same[0]]=(max(2,cand[same[0]][0]),cand[same[0]][1]+3)
                else: cand[t]=sc; SRC[h].setdefault('um',set()).add(t)
        for t in X[g].get(h,[]):
            c=together(g,h,t); same=[k for k in cand if nz(k)==nz(t)]
            if c<1 and not same: miss[g].append(h+'='+t); continue
            if same: cand[same[0]]=(max(2,cand[same[0]][0]),cand[same[0]][1]+3)
            else: cand[t]=(2,c*3+1)
        if cand:
            best=sorted(cand.items(),key=lambda x:(-x[1][0],-x[1][1]))[:3]
            # single-source extras are noise when a confirmed word exists
            if best[0][1][0]>=2: best=[best[0]]+[b for b in best[1:] if b[1][0]>=3 or together(g,h,b[0])>=1 or b[0] in SRC[h].get('um',())]
            row[g]=[(t,l) for t,(l,_) in best]
    multi=' ' in h; cur=h in gat['tigrinya'] or h in gat['oromifa']
    if not cur:
        good=[g for g in row if row[g][0][1]>=2]
        if multi and not wn.synsets(h.replace(' ','_')): continue
        if not good and len(row)<2: continue
    if row: ENT[h]=row
print(len(heads),len(ENT),'')
print({g:(sum(g in r for r in ENT.values()),sum(g in r and r[g][0][1]>=2 for r in ENT.values())) for g in L})
print('n langs',collections.Counter(len([g for g in r if g!='geez']) for r in ENT.values()))
for g in miss: print('NOT CONFIRMED',g,len(miss[g]),' '.join(miss[g][:200]))
pickle.dump(ENT,open(DATA+'/ent.pkl','wb'))
import random
pickle.dump((X,dict(SRC)),open(DATA+'/src.pkl','wb'))
for h in random.Random(9).sample(sorted(ENT),30): print(h,ENT[h])
