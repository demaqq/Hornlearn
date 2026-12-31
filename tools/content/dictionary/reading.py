"""Copies the reading texts from SMOL."""
import os
from common import *
import json,re
D={}
for l in('am','ti','om','so'):
    D[l]={}
    for x in open(DATA+f'/smoldoc_en_{l}.jsonl',encoding='utf8'):
        r=json.loads(x); D[l][r.get('id') or r.get('doc_id')]=r
P='331:🧺 507:🎒 12:🚗 96:🔭 162:🥩 51:🧥 319:🦷 306:📚 246:🌱 414:🐘 132:🏺 165:🍲 179:🐈'.split()

import os
B=ASSETS+'/reading'; os.makedirs(B,exist_ok=True)
out=[]
for p in P:
    n,e=p.split(':'); k=next(i for i in D['am'] if i.startswith(f'topic_{n}__')); r=D['am'][k]
    rows=[[s]+[D[l][k]['trgs'][i] for l in('am','ti','om','so')] for i,s in enumerate(r['srcs'])]
    out.append((sum(len(x[0].split()) for x in rows)/len(rows),len(rows),n,e,rows))
out.sort(key=lambda x:x[0])
with open(B+'/stories.tsv','w',encoding='utf8') as f:
    for _,_,n,e,rows in out:
        f.write(f'#\t{n}\t{e}\n')
        for r in rows: f.write('\t'.join(re.sub(r'\s+',' ',c.replace('’',"'")).strip() for c in r)+'\n')
print(len(out),os.path.getsize(B+'/stories.tsv'))
