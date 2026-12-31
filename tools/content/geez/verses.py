import os
ROOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','..','..'))+os.sep; DATA=ROOT+'tools/content/data/geez/'
import re,glob,json,pickle,html,collections
W=DATA+'works/'; J=DATA+'bib/package/json/'
B={'LIT1546Genesi':'genesis','LIT1367Exodus':'exodus','LIT1793Leviti':'leviticus','LIT2075Number':'numbers','LIT2637Deuteronomy':'deuteronomy','LIT1696Joshua':'joshua','LIT1700Judges':'judges','LIT2697Sam':'1samuel','LIT2698Sam':'2samuel','LIT2699Kings':'1kings','LIT2700Kings':'2kings','LIT3499Chroni':'1chronicles','LIT3500Chroni':'2chronicles','LIT2000Mazmur':'psalms','LIT3927Messale':'proverbs','LIT1320Eccles':'ecclesiastes','LIT1688Job':'job','LIT1672Isaiah':'isaiah','LIT1685Bookof':'jeremiah','LIT5802EzekII':'ezekiel','LIT3529Daniel':'daniel','LIT1362Esther':'esther','LIT2709Matthew':'matthew','LIT2711Mark':'mark','LIT2713Luke':'luke','LIT2715John':'john','LIT1019Actsof':'acts','LIT3515Epistle':'romans','LIT3516Epistle':'1corinthians','LIT3517Epistle':'2corinthians','LIT3524Epistle':'hebrews','LIT3179Revela':'revelation'}
paths={f.split('/')[-1][:-4]:f for f in glob.glob(W+'**/*.xml',recursive=True)}
def clean(x):
    x=re.sub(r'<(note|title|label|ref|rdg|foreign)[^>]*?/>','',x); x=re.sub(r'<(note|title|label|rdg)\b.*?</\1>',' ',x,flags=re.S)
    x=html.unescape(re.sub('<[^>]+>',' ',x)); return x
def words(x): return re.findall('[\u1200-\u135a]+',x)
def eng(b):
    d=collections.defaultdict(str)
    for o in json.load(open(J+b+'.json')):
        if 'verseNumber' in o and o.get('value'): d[o['chapterNumber'],o['verseNumber']]+=o['value']
    return {k:' '.join(v.split()) for k,v in d.items()}
V=[];miss=[]
allw=collections.Counter()
for f,p in paths.items():
    t=open(p,encoding='utf8').read()
    m=re.search(r'type="edition".*?</body>',t,re.S)
    if not m or 'NONCOMMERCIAL' in t.upper() and 'by-sa' not in t: continue
    e=m[0]
    if 'NONCOMMERCIAL' in t: print('skip',f); continue
    e=re.sub(r'<note\b.*?</note>',' ',e,flags=re.S); allw.update(words(clean(e)))
    if f in B:
        E=eng(B[f]); n=0
        parts=re.split(r'<div[^>]*type="textpart"[^>]*subtype="(?:chapter|Psalmus)"[^>]*?n="(\d+)"[^>]*>|<div[^>]*type="textpart"[^>]*n="(\d+)"[^>]*subtype="chapter"[^>]*>',e)
        for i in range(1,len(parts),3):
            ch=int(parts[i] or parts[i+1])
            for l in re.finditer(r'<l n="(\d+)"[^>]*>(.*?)</l>',parts[i+2],re.S):
                v=int(l[1]); g=' '.join(clean(l[2]).split())
                c=[(ch,v)]
                if B[f]=='psalms':  # Greek numbering, and headings that shift verses
                    c=[(ch if ch<9 or ch>147 else ch+1,v)]
                en=E.get(c[0])
                if en and words(g): V.append((B[f],ch,v,g,en)); n+=1
        if n<20: miss.append((f,n,len(parts)))
print(len(V),miss,sum(allw.values()),len(allw))
pickle.dump((V,allw),open(DATA+'verses.pkl','wb'))
for x in V[:3]+V[9000:9003]: print(x)
