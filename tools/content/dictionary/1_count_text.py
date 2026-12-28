"""Counts every word in real text, so later steps can tell a used spelling from an invented one. The text itself is not kept."""
from common import *
import pyarrow.parquet as pq,re,collections,pickle,sys
if not os.path.exists(DATA+'/lex.pkl'): pickle.dump((*load(),sents()),open(DATA+'/lex.pkl','wb'))
lx,gat,S=pickle.load(open(DATA+'/lex.pkl','rb'))
C={}
for g,l in(('amharic','am'),('tigrinya','ti'),('oromifa','om'),('somali','so')):
    t=pq.read_table(DATA+f'/wiki-{l}.parquet').column('text').to_pylist()
    c=collections.Counter(); d=collections.Counter()
    rx=re.compile(r"[\u1200-\u135a]+" if g in('amharic','tigrinya') else r"[a-z']+")
    for x in t:
        low=x.lower().replace('’',"'").replace('‘',"'"); c.update(rx.findall(low))
    for e,x in S[g]:
        if x: d.update(rx.findall(x.lower().replace('’',"'")))
    C[g]=(c,d); print(g,len(t),sum(c.values()),sum(d.values()))
gz=pq.read_table(DATA+'/gz.parquet').to_pylist() if os.path.exists(DATA+'/gz.parquet') else []
c=collections.Counter()
for r in gz:
    for v in r.values():
        for w in (v.values() if isinstance(v,dict) else [v]):
            if isinstance(w,str): c.update(re.findall(r"[\u1200-\u135a]+",w))
C['geez']=(c,collections.Counter()); print('gz',sum(c.values()))
pickle.dump(C,open(DATA+'/corp.pkl','wb'))
