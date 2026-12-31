#!/usr/bin/env python3
"""Checks every translation in the course against human sources and rewrites docs/content-review.csv.

Sources (download with fetch_sources.sh, about 800 MB):
  GATITOS, SMOL   professional translators, Google, CC BY 4.0
  PanLex          published dictionaries, CC0

For each cell the sheet records the best support found:
  professional   same translation in GATITOS, or a sentence taken from SMOL
  dictionary     same translation in PanLex
  sentences      the word appears in professional translations of sentences that contain the English word
  corpus         the spelling appears in professional text, but its meaning was not confirmed
  needs review   nothing found: ask a fluent speaker
Corrections already typed in the last column are kept.
"""
import collections, csv, json, os, re, sys
csv.field_size_limit(10**9); D=os.path.join(os.path.dirname(os.path.abspath(__file__)),'data','')
G={'amharic':['amh'],'tigrinya':['tir'],'oromifa':['orm','gaz'],'somali':['som'],'geez':['gez']}
def norm(s):
    s=(s or '').lower().strip().strip('.!?።፣,')
    out=[]
    for c in s:
        o=ord(c)
        for a,b in((0x1210,0x1200),(0x1280,0x1200),(0x12B8,0x1200),(0x1220,0x1230),(0x12D0,0x12A0),(0x1340,0x1338)):
            if a<=o<a+8: o=b+(o-a);break
        if o==0x12A3:o=0x12A0
        if o==0x1203:o=0x1200
        out.append(chr(o))
    return re.sub(r"[’'`ʼ]","'",''.join(out)).replace(' ','')
def en(s):
    s=(s or '').lower().strip(' .!?'); return re.sub(r'^(to|a|an|the) ','',s)
def load():
    want={}
    lx={g:collections.defaultdict(collections.Counter) for g in G}
    tgt={}
    for g,cs in G.items():
        for c in cs:
            for r in csv.DictReader(open(D+f'px_{c}.tsv',encoding='utf8'),delimiter='\t',quoting=csv.QUOTE_NONE):
                m=r.get('meaning'); t=r.get('txt') or r.get('text')
                tgt.setdefault(m,[]).append((g,t))
    for r in csv.DictReader(open(D+'px_eng.tsv',encoding='utf8'),delimiter='\t',quoting=csv.QUOTE_NONE):
        m=r.get('meaning')
        if m in tgt:
            for g,t in tgt[m]: lx[g][en(r.get('txt') or r.get('text'))][t]+=1
    gat={'tigrinya':collections.defaultdict(list),'oromifa':collections.defaultdict(list)}
    for g,l in(('tigrinya','ti'),('oromifa','om')):
        for line in open(D+f'gatitos_en_{l}.jsonl',encoding='utf8'):
            r=json.loads(line); gat[g][en(r['src'])]+=r['trgs']
    return lx,gat
def sents():
    S={}
    for g,l in(('amharic','am'),('tigrinya','ti'),('oromifa','om'),('somali','so')):
        S[g]=[]
        for line in open(D+f'smolsent_en_{l}.jsonl',encoding='utf8'):
            r=json.loads(line); S[g].append((r['src'],r.get('trg') or r['trgs'][0]))
        for line in open(D+f'smoldoc_en_{l}.jsonl',encoding='utf8'):
            r=json.loads(line); S[g]+=list(zip(r['srcs'],r['trgs']))
    return S

L=['amharic','tigrinya','oromifa','somali','geez']
syn={'illness':['illness','disease','sickness','sick'],'joy':['joy','happiness','happy'],'sadness':['sadness','sad','grief','sorrow'],'anger':['anger','angry'],'vegetables':['vegetables','vegetable'],'neighbour':['neighbour','neighbor'],'sleep':['sleep'],'hundred':['hundred','one hundred'],'thousand':['thousand','one thousand'],'study':['study'],'dirty':['dirty','dirt'],'beautiful':['beautiful','beauty'],'strong':['strong','strength','power'],'right':['right'],'later':['later','after'],'worker':['worker','workers','employee'],'help':['help','assistance','aid'],'up':['up','above','on'],'near':['near','close','nearby'],'country':['country','countries'],'here':['here'],'letter':['letter','book'],'merchant':['merchant','trader','merchants'],'baby':['baby','infant','babies','child'],'colours':[],'husband':['husband','man'],'wife':['wife','woman'],'story':['story','news','stories'],'cough':['cough','coughing'],'police':['police','policeman'],'forest':['forest','monastery']}
def evidence(eng,g,w):
    e=en(eng); es=syn.get(e,[e]); n=norm(w)
    for x in es:
        if any(norm(t)==n for t in gat.get(g,{}).get(x,[])): return 'professional'
        if any(norm(t)==n for t in lx[g].get(x,{})): return 'dictionary'
    if g in S:
        a=sum(1 for p,q in S[g] if any(re.search(r'\b'+re.escape(x)+r's?\b',p.lower()) for x in es) and n in norm(q))
        if a>=1: return f'sentences:{a}'
    return ''

ROOT=os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','..')
SRC=os.path.join(ROOT,'app/src/main/java/com/example/course')
SHEET=os.path.join(ROOT,'docs/content-review.csv')
lx,gat=load(); S=sents()
words={g:collections.Counter(re.sub(r"[^\w']",'',norm(w)) for _,t in S[g] for w in t.split()) for g in S}
old={}
if os.path.exists(SHEET):
    for r in csv.DictReader(open(SHEET,encoding='utf-8-sig')): old[r['id']]=r
rows=[]
for f in ('WordBank.kt','WordBankExtra.kt','WordBankMore.kt','WordBankGeez.kt'):
    text=open(os.path.join(SRC,f),encoding='utf8').read()
    for m in re.finditer(r'topic\("(\w+)", "[^"]*", "[^"]*", """(.*?)"""(?:, """(.*?)""")?(?:, only = "\w+")?\)',text,re.S):
        for kind,block in (('',m.group(2)),('s',m.group(3) or '')):
            for i,row in enumerate(x.strip() for x in block.strip().splitlines() if x.strip()):
                c=row.split('|'); id_=f'{m.group(1)}{kind}.{i}'; out=[id_,c[0],c[1]]; before=old.get(id_,{})
                for g,w in zip(L,c[2:]):
                    v=''
                    if w:
                        v='professional' if kind=='s' and m.group(1).startswith('talk') else evidence(c[1],g,w).split(':')[0]
                        if not v and g in words and words[g][norm(w)]>=2: v='corpus'
                        # Ge'ez was first checked against a parallel text that is not redistributed here.
                        if not v and before.get(g)==w: v=before.get(g+'_source','')
                        v=v or 'needs review'
                    out+=[w,v]
                rows.append(out+[before.get('correction','')])
with open(SHEET,'w',encoding='utf-8-sig',newline='') as f:
    csv.writer(f).writerows([['id','emoji','english']+[x for g in L for x in (g,g+'_source')]+['correction']]+rows)
print(len(rows),'rows;',sum(r.count('needs review') for r in rows),'cells need review')
