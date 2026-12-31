"""Picks example sentences and writes the files the app reads."""
from common import *
import re
src=open(os.path.join(HERE,'2_words.py')).read(); exec(src.split('ENT={}; SRC')[0])
ENT=pickle.load(open(DATA+'/ent.pkl','rb')); X,SRC=pickle.load(open(DATA+'/src.pkl','rb'))
D={g:{e:t for e,t in S[g] if e and t} for g in S}
NO=re.compile(r'\b(kill|killed|killing|murder|sex|sexual|rape|suicide|dead|death|died|die|corpse|drug|drugs|alcohol|beer|wine|drunk|gun|guns|weapon|bomb|blood|terror|genocide|trump|biden|putin|hell|damn|naked|cancer|abuse|torture|war|attack|slave|slavery|slaves|hitler|nazi|cigarette|smok\w*|gay|lesbian|porn|abortion|execut\w+|assassin\w*|prostitut\w*)\b',re.I)
com=[e for e in D['amharic'] if all(e in D[g] for g in D) and 3<=len(e.split())<=13 and e[-1] in '.?!' and not NO.search(e) and not re.search(r'\d{3}|[\[\]{}<>@#/|\t]|http|\b[A-Z]:|^[-–"]',e)]
# drop rows whose translations are wildly long or still in English
def fine(e):
    n=len(e)
    for g in D:
        t=D[g][e]
        if '\t' in t or '|' in t or '\n' in t or not .3*n<=len(t)<=2.4*n: return False
        if g in ETH and re.search('[A-Za-z]{4,}',t): return False
    return True
com=[e for e in com if fine(e)]; print('sentences',len(com))
by=collections.defaultdict(list)
for i,e in enumerate(com):
    for w in set(re.findall(r"[a-z']+",e.lower())): by[lem(w)].append(i)
NZ=[{g:nz(D[g][e]) for g in D} for e in com]
def hits(g,i,t):
    if ' ' in t: return nz(t) in NZ[i][g]
    st=stem(g,t)
    if len(st)<2: return False
    return any(w.startswith(st) or (g in ETH and st in w and len(w)<=len(st)+4) for w in re.findall(r"[\u1200-\u135a]+|[a-z']+",NZ[i][g]))
use=collections.Counter(); ex={}
order=sorted(ENT,key=lambda h:(zf(h,'en'),h))
for h in ('republic of china',): ENT.pop(h,None)
for h in order:
    if h not in ENT: continue
    ids=set.intersection(*[set(by.get(lem(w),())) for w in h.split()])
    sc=[]
    for i in ids:
        ls=[g for g in D if g in ENT[h] and any(hits(g,i,t) for t,_ in ENT[h][g])]
        if ls: sc.append((len(ls)*4-len(com[i].split())/5-use[i]*1.5,i))
    sc.sort(reverse=True); ex[h]=[i for _,i in sc[:2]]
    for i in ex[h]: use[i]+=1
print('entries with example',sum(bool(v) for v in ex.values()),'sentences used',len(use))
FN=dict(was='verb',are='verb',am='verb',were='verb',been='verb',has='verb',i='pronoun',you='pronoun',he='pronoun',she='pronoun',it='pronoun',we='pronoun',they='pronoun',me='pronoun',him='pronoun',us='pronoun',them='pronoun',who='pronoun',what='pronoun',**{w:'other' for w in 'the a an and or but if because in on at to from with without of for by about over under after before between until during than as so while although though since'.split()})
P={'n':'noun','v':'verb','a':'adjective','s':'adjective','r':'adverb'}
def pos(h):
    if h in FN: return FN[h]
    ss=wn.synsets(h.replace(' ','_')); c=collections.Counter()
    base=lem(h)
    for s in ss:
        for l in s.lemmas():
            if l.name().lower().replace('_',' ') in(h,base): c[P[s.pos()]]+=l.count()+.2
    if not c: return ''
    top=c.most_common(1)[0]; return top[0] if top[1]>=.75*sum(c.values()) else ''
U={i:n for n,i in enumerate(sorted(use))}
import os
out=ASSETS+'/dictionary'; os.makedirs(out,exist_ok=True)
ti=lambda t:t.replace('አ','ኣ') if False else t
n=0
with open(out+'/words.tsv','w',encoding='utf8') as f:
    for h in sorted(ENT,key=lambda h:(-round(zf(h,'en'),2),h)):
        def cell(g):
            return '|'.join(('~' if l<2 else '')+t for t,l in ENT[h].get(g,[]))
        eng='I' if h=='i' else h
        f.write('\t'.join([eng,pos(h)]+[cell(g) for g in('amharic','tigrinya','oromifa','somali','geez')]+[','.join(str(U[i]) for i in ex[h])])+'\n'); n+=1
with open(out+'/sentences.tsv','w',encoding='utf8') as f:
    for i in sorted(use): f.write('\t'.join([com[i]]+[D[g][com[i]].strip() for g in('amharic','tigrinya','oromifa','somali')])+'\n')
print(n,os.path.getsize(out+'/words.tsv'),os.path.getsize(out+'/sentences.tsv'))
