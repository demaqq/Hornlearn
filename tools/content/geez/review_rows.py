#!/usr/bin/env python3
"""Updates docs/content-review.csv from the course without the 800 MB of source data.

Words that have not changed keep their evidence. New ones are looked up in the app's own dictionaries:
  dictionary   the dictionary confirms this word for this meaning
  texts        Ge'ez only: the word or sentence is in the Ge'ez texts, and verse pairs support the meaning
  corpus       the word is known, but this meaning is not confirmed
  needs review nothing found: ask someone who knows the language
"""
import collections, csv, os, re, sys
ROOT=os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','..','..')
A=os.path.join(ROOT,'app/src/main/assets/dictionary/'); SRC=os.path.join(ROOT,'app/src/main/java/com/example/course'); SHEET=os.path.join(ROOT,'docs/content-review.csv')
L=['amharic','tigrinya','oromifa','somali','geez']
def fold(s):
    out=[]
    for c in s.lower().strip(' .!?።፣'):
        o=ord(c)
        for a,b in((0x1210,0x1200),(0x1280,0x1200),(0x1220,0x1230),(0x12D0,0x12A0),(0x1340,0x1338)):
            if a<=o<a+8: o=b+(o-a); break
        out.append(chr({0x12A3:0x12A0,0x1203:0x1200}.get(o,o)))
    return ''.join(out)
def en(s): return {re.sub('^(to|a|an|the) ','',x.strip()) for x in re.split('[,;/]',re.sub(r'\([^)]*\)','',s.lower()))}
sure={g:collections.defaultdict(set) for g in L}; known={g:set() for g in L}
for l in open(A+'words.tsv',encoding='utf8'):
    c=l.rstrip('\n').split('\t')
    for g,cell in zip(L[:4],c[2:6]):
        for w in filter(None,cell.split('|')):
            known[g].add(fold(w.strip('~')))
            if w[0]!='~': sure[g][fold(w)]|=en(c[0])
for l in open(A+'geez.tsv',encoding='utf8'):
    c=l.rstrip('\n').split('\t'); w=fold(c[0]); known['geez'].add(w)
    for m in filter(None,c[2].split('|')):
        if m[0]!='~': sure['geez'][w]|=en(m)
texts=[fold(re.sub('[።፣፤፡]','',l.split('\t')[1])) for l in open(A+'geez_verses.tsv',encoding='utf8')]
old={r['id']:r for r in csv.DictReader(open(SHEET,encoding='utf-8-sig'))}
rows=[]; new=collections.Counter()
for f in ('WordBank.kt','WordBankExtra.kt','WordBankMore.kt','WordBankGeez.kt'):
    text=open(os.path.join(SRC,f),encoding='utf8').read()
    for m in re.finditer(r'topic\("(\w+)", "[^"]*", "[^"]*", """(.*?)"""(?:, """(.*?)""")?(?:, only = "\w+")?\)',text,re.S):
        for kind,block in (('',m[2]),('s',m[3] or '')):
            for i,row in enumerate(x.strip() for x in block.strip().splitlines() if x.strip()):
                c=row.split('|'); id_=f'{m[1]}{kind}.{i}'; out=[id_,c[0],c[1]]; b=old.get(id_,{})
                for g,w in zip(L,c[2:]):
                    v=''
                    if w:
                        n=fold(w)
                        if b.get(g)==w: v=b.get(g+'_source','')
                        if v in('','needs review'):
                            if en(c[1])&sure[g].get(n,set()): v='texts' if g=='geez' else 'dictionary'
                            elif g=='geez' and (kind=='s') and m[1].startswith('gz'): v='texts'
                            elif n in known[g]: v='corpus'
                            else: v='needs review'
                            new[g,v]+=1
                    out+=[w,v]
                rows.append(out+[b.get('correction','')])
with open(SHEET,'w',encoding='utf-8-sig',newline='') as f:
    csv.writer(f).writerows([['id','emoji','english']+[x for g in L for x in (g,g+'_source')]+['correction']]+rows)
print(len(rows),'rows (before',len(old),')',dict(new)); print(sum(r.count('needs review') for r in rows),'cells need review')
