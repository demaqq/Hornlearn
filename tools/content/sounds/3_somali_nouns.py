"""Writes the Somali nouns whose gender is clear from real text, or from the course sentences for the few in `fixed`."""
import glob,re
from somali_gender import *
R=ROOT
NOUN=set('people family everyone food numbers home city nature body animals pantry house2 clothes buying health jobs places trip clock land body2 study world feelings relatives'.split())
SKIP={'buying.1','buying.2','everyone.0','everyone.5','everyone.6','numbers'}
t=None; got={}; cur=None
for f in sorted(glob.glob(K+'WordBank*.kt')):
    for l in open(f,encoding='utf8'):
        m=re.search(r'topic\("(\w+)"',l)
        if m: t=m.group(1); n=0; sent=False
        if l.strip().startswith('""", """'): sent=True
        p=l.strip().split('|')
        if len(p)==7 and t in NOUN and t!='numbers' and not sent:
            w=p[5].lower()
            if re.fullmatch("[a-z']+",w): got[w]=(p[1],gender(w))
dic={}
for l in open(R+'app/src/main/assets/dictionary/words.tsv',encoding='utf8'):
    c=l.rstrip('\n').split('\t')
    if c[1]=='noun':
        for w in c[5].split('|'):
            w=w.lower()
            if re.fullmatch("[a-z']{3,}",w) and w not in got: dic[w]=(c[0],gender(w))
print('lesson nouns',len(got),'gender found',sum(bool(g[1][0]) for g in got.values()))
print(' '.join(f"{e}:{w}>{g[1]}({g[0]})" for w,(e,g) in got.items() if g[0]))
print('NO',' '.join(f"{e}:{w}{g[2:]}" for w,(e,g) in got.items() if not g[0]))
print('dictionary nouns',len(dic),sum(bool(g[1][0]) for g in dic.values()))

drop={'arday','beeraley','dawladda','qaali','marti','xaas','muhiim','gaajo','daal','iftiin','dhallinyaro','mugdi','dal'}
fixed={'buug':('m','buugga'),'baabuur':('m','baabuurka'),'madax':('m','madaxa'),'gacan':('f','gacanta')}
o=[]
for w,(e,g) in got.items():
    if w in drop: continue
    G=fixed.get(w) or ((g[0],g[1]) if g[0] else None)
    if not G: continue
    m,f=forms(w); wrong=f[0] if G[0]=='m' else m[0]
    if wrong==G[1]: continue
    o.append('\t'.join((w,G[1],G[0],wrong)))
open(R+'app/src/main/assets/grammar/somali_nouns.tsv','w').write('\n'.join(o)+'\n'); print(len(o),o[:40])
