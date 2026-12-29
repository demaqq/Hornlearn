import os
ROOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','..','..'))+os.sep; DATA=ROOT+'tools/content/data/geez/'
import openpyxl,re,collections,pickle,json
from morph import *
ws=openpyxl.load_workbook(DATA+'gff/geez/kidane-wolde-kifle/kidane-wolde-kifle-glosses.xlsx',read_only=True)['Sheet1']
R=[tuple((re.sub(r'[ \t\xa0]+',' ',str(x)).strip() if x else '') for x in r[:3]) for r in ws.iter_rows(values_only=True)]
W=re.compile('[\u1200-\u135a]+')
IDEM=('ዝኒ ከማሁ','ዝኒከማሁ','ዝኒ፡ ከማሁ')
def short(d):
    d=d.replace('\n',' '); d=re.sub(r'\s*-\s*',' ',d) if d.startswith('-') else d
    parts=[re.sub(r'\([^)]*\)?','',x).strip(' ፡፤-') for x in re.split('፡፡|።|፤|::',d)]
    out=''
    for x in parts:
        for i in IDEM: x=x.replace(i,'').strip()
        x=re.sub('^(በቁሙ|ቁሙ) ?','',x).strip()
        if len(x)<3: continue
        out=x; break
    if len(out)>90:
        out=out[:90].rsplit(' ',1)[0]
    return out
E=[]
for h,g,d in R:
    h=re.sub(r'\([^)]*\)','',h).strip(' ፡-'); ws_=W.findall(h)
    if not ws_: continue
    head=ws_[0]; pf=im=sj=''; kind=''
    inner=re.split('፡፡|።|፤',g.strip('() '))[0]; toks=W.findall(inner)
    for i,t in enumerate(toks):
        if t[0] in 'ይየያ' and len(t)>=2 and i+1<len(toks) and toks[i+1][0] in 'ይየያ' and ORD(t[-1]) in(1,2,4,5) and (i>0 or ORD(head[-1])==0):
            pf=toks[i-1] if i>0 and ORD(toks[i-1][-1])==0 else (toks[0] if i>0 and ORD(toks[0][-1])==0 else head)
            if ORD(pf[-1])==5 and pf==toks[0] and len(ws_)>1: pf=pf[:-1]+o(pf[-1],0)
            if ORD(pf[-1])==0: im,sj=t,toks[i+1]; kind='verb'
            else: pf=''
            break
    lemma=pf or head
    pl=[]
    m=re.search(r'(?:^|[( ])ብ ([^፡።)]+)',g)
    if m: pl=[x for x in W.findall(m[1]) if len(x)>2 and x!='ወይም'][:3]
    if not kind and ORD(lemma[-1])==0 and len(lemma)>2 and re.search('[ረለበተነመሰገደከጨቀፈየወዘጠዐአሐ]$|አለ$|ኾነ$',(short(d).split(' ') or [''])[0]): kind='verb?'
    extra=' '.join(ws_[1:]) if len(ws_)>1 and not kind and len(ws_[1])>1 and not re.match('.ት$|.ታት$|.ን$',ws_[1]) else ''
    E.append(dict(lemma=lemma,head=h,extra=extra,g=g,pf=pf,im=im,sj=sj,kind=kind,d=short(d),full=d,pl=pl))
hl={}
for l in open(DATA+'gff/geez/Hiyaw-Lisan-20070905.txt',encoding='utf-8-sig'):
    p=l.rstrip('\n').split('\t'); w=W.findall(p[0])
    if len(w)==1 and len(p)>1 and p[1].strip(): hl.setdefault(fold(w[0]),p[1].strip())
print(len(E),'verbs',sum(e['kind']=='verb' for e in E),sum(e['kind']=='verb?' for e in E),'plurals',sum(bool(e['pl']) for e in E),[(e['lemma'],e['pl']) for e in E if e['pl']][:40],'pos list',len(hl),collections.Counter(re.sub(r'[^\u1200-\u135a]','',v) for v in hl.values()).most_common(25))
print(sum(not e['d'] for e in E),'without a definition')
pickle.dump((E,hl),open(DATA+'lex.pkl','wb'))
import random; random.seed(1)
for e in random.sample([e for e in E if e['kind']],25): print(e['lemma'],e['im'],e['sj'],'|',e['d'],'|',e['g'][:60])
for e in random.sample([e for e in E if not e['kind']],25): print(e['lemma'],'/',e['extra'],'|',e['d'],'|',hl.get(fold(e['lemma'])))
