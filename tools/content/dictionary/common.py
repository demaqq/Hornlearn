"""Shared by the scripts here: where the downloaded sources are, and spelling that ignores letters that sound alike."""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.join(HERE, '..', '..', '..')
DATA = os.path.join(HERE, '..', 'data')          # filled by ../fetch_sources.sh, never committed
ASSETS = os.path.join(ROOT, 'app/src/main/assets')
sys.path.insert(0, os.path.join(HERE, '..'))

def nz(s):
    o=[]
    for c in s.lower().replace('’',"'").replace('‘',"'").replace('`',"'").replace('ʼ',"'"):
        x=ord(c)
        for a,b in((0x1210,0x1200),(0x1280,0x1200),(0x12B8,0x1200),(0x1220,0x1230),(0x12D0,0x12A0),(0x1340,0x1338)):
            if a<=x<a+8: x=b+x-a;break
        o.append(chr({0x12A3:0x12A0,0x1203:0x1200}.get(x,x)))
    return ''.join(o)


# --- word lists and translated sentences, as published
import collections, csv, json, re
csv.field_size_limit(10**9); D=DATA+'/'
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
