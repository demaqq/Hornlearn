#!/usr/bin/env python3
"""Applies the reviewer agents' findings to geez.tsv. Usage: apply_review.py REVIEWDIR DATADIR
Every English example comes from verses.pkl (World English Bible), never from a reviewer's own words."""
import collections, json, os, pickle, re, sys
HERE=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,HERE)
from morph import fold, table
REV,DATA=sys.argv[1],sys.argv[2]
A=os.path.join(HERE,'..','..','..','app/src/main/assets/dictionary/')
rd=lambda f:[l.rstrip('\n').split('\t') for l in open(A+f,encoding='utf8')]
G=rd('geez.tsv'); X=rd('geez_verses.tsv'); W=rd('words.tsv'); D={r[0]:r for r in G}
V=pickle.load(open(os.path.join(DATA,'verses.pkl'),'rb'))
TOK=collections.Counter()
for w_,n_ in V[1].items(): TOK[fold(w_)]+=n_
att=lambda f:any(TOK[p+fold(f)] for p in('','ወ','ዘ','ኢ','ወኢ','እ','ከመ'))
norm=lambda s:fold(re.sub('[^\u1200-\u135a]','',s))
SKIP={'ዐረገ:english','ነገሠ:english','ከዐወ:wish','አርስጣጣሉ:english','ገረመ:present','በርሐ:wish','ከለለ:wish','ሰክረ:wish','ቈስለ:wish','ጸልመ:wish'}
DROP={'አክብረ','ዜነው'}; RENAME={'አጽድቀ':'አጽደቀ'}
log=collections.Counter(); index={(r[1],r[0]):i for i,r in enumerate(X)}; before={r[0]:r[2] for r in G}
for f in('geez_dict1','geez_dict2'):
    for x in json.load(open(f'{REV}/{f}.json',encoding='utf8')):
        w,field=x['where'][9:].rsplit(':',1); new=x['suggested'].strip(); r=D.get(w)
        if w+':'+field in SKIP or w in DROP: log['skipped']+=1; continue
        if not r: log['no entry']+=1; continue
        if field=='english':
            if new and r[2]==x['current']: r[2]=new; log[field]+=1
        elif field=='pos': r[1]=new; log[field]+=1
        elif field=='plural': r[8]=new; log[field]+=1
        elif field in('present','wish'):
            p=r[7].split(' ')
            if not new: r[7]=''
            elif len(p)==3: p[0 if field=='present' else 1]=new; r[7]=' '.join(p)
            log[field]+=1
        elif field=='example':
            ids=r[10].split(',')
            bad=[i for i in ids if i and norm(X[int(i)][1]) in norm(x['current'])] or ids[:1]
            keep=[i for i in ids if i and i not in bad]
            m=re.search('[\u1200-\u135a][^=(]*',new); add=[]
            if m:
                for v in X:
                    if norm(v[1])==norm(m[0]): add=[str(X.index(v))]; break
                if not add and new:
                    log['suggested verse not in the app']+=1
            r[10]=','.join(add+keep); log['example replaced' if add else 'example removed']+=1
G=[r for r in G if r[0] not in DROP]
for r in G: r[0]=RENAME.get(r[0],r[0])
# Stored base forms the grammar reviewer corrected, and forms that belong to another verb.
for x in json.load(open(f'{REV}/geez_course.json',encoding='utf8')):
    m=re.fullmatch(r'conjugator (\S+) (present|wish) ውእቱ',x['where']); r=D.get(m[1]) if m else None
    if r and x['suggested'] and len(r[7].split(' '))==3:
        p=r[7].split(' '); p[0 if m[2]=='present' else 1]=x['suggested']; r[7]=' '.join(p); log['base form']+=1
for w,i,f in(('ሀለወ',1,'የሀሉ'),('ከልአ',1,'ይክላእ'),('ወጽአ',0,'ይወፅእ')):
    p=D[w][7].split(' '); p[i]=f; D[w][7]=' '.join(p)
for w in 'ኀበ በከ አፈገ መዕዐ ፈለፈ ጸበተ ቀብጸ ሌለ ተደረ ቀፈጸ ቀሰበ ኀደለ ፈፈተ ዘግመ ጸለቀ ረሰፀ ቀዐነ ይእወ ሐጾጸ አመመ ሐበለ'.split():
    if w in D: D[w][7]=''; log['foreign forms removed']+=1
for r in G: # የኀድግ, not የኅድግ
    if len(r[7])>2 and r[7][0]=='የ' and r[7][1] in 'ኅህሕ': r[7]='የ'+{'ኅ':'ኀ','ህ':'ሀ','ሕ':'ሐ'}[r[7][1]]+r[7][2:]; log['የኀ']+=1
# A verb's examples must contain the verb, not only a related noun.
gone=0
for r in G:
    if len(r[7].split(' '))!=3: continue
    im,sj,_=r[7].split(' ')
    fs=table(r[0],im,sj); r[7]=f"{im} {sj} "+''.join('1' if att(f) else '0' for f in fs)
    fo={fold(f) for f in fs}; stems={f[:-1] for f in fo if len(f)>2}
    def has(i):
        for t in re.findall('[\u1200-\u135a]+',X[int(i)][1]):
            t=fold(t)
            for p in('','ወ','ዘ','ኢ','ወኢ','ዘኢ','ለ','ወለ','እለ','ከመ','እ','ወዘ','በዘ','እስመ'):
                u=t[len(p):] if t.startswith(p) else ''
                if u in fo or any(u.startswith(s) and 0<len(u)-len(s)<=4 for s in stems): return True
        return False
    ids=[i for i in r[10].split(',') if i]; ok=[i for i in ids if has(i)]; gone+=len(ids)-len(ok); r[10]=','.join(ok)
# The English-headed list must not keep a Ge'ez word whose meaning was corrected.
cl=lambda s:{re.sub('^(to|a|an|the) ','',y.strip()) for y in re.split('[|,;]',s.replace('~','').lower())}
now={r[0]:r[2] for r in G}; rm=0
for c in W:
    keep=[]
    for g in filter(None,c[6].split('|')):
        b=g.strip('~'); h=c[0].lower()
        if b in before and h in cl(before[b]) and h not in cl(now.get(b,'')): rm+=1
        else: keep.append(g)
    c[6]='|'.join(keep)
for f,rows in(('geez.tsv',G),('words.tsv',W)): open(A+f,'w',encoding='utf8').writelines('\t'.join(r)+'\n' for r in rows)
print(dict(log)); print('verb examples without the verb, removed',gone,'; old meanings taken off the English list',rm)
print(len(G),'entries,',sum(bool(r[2]) for r in G),'English,',sum(any(y[0]!='~' for y in r[2].split('|') if y) for r in G),'confirmed,',sum(bool(r[10]) for r in G),'with verses,',sum(len(r[7].split(' '))==3 for r in G),'verbs,',sum(bool(r[8]) for r in G),'plurals')
