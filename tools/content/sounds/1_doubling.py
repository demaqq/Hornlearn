"""Marks doubled consonants in the Amharic words the app shows, and lists the choices a speaker should check."""
import csv,re,collections,glob
import os,sys
ROOT=os.path.join(os.path.dirname(os.path.abspath(__file__)),"..","..","..")+"/"
DATA=os.path.join(ROOT,"tools/content/data")
G='\u135f'
R=ROOT; A=R+'app/src/main/assets/'; K=R+'app/src/main/java/com/example/course/'
rx=re.compile('[\u1200-\u135a]+'); strip=lambda s:s.replace(G,'')
lex={r['word']:r for r in csv.DictReader(open(DATA+'/gemination_lexicon_v3.csv',encoding='utf8'))}
# Lesson words whose spelling has more than one reading: the one that fits the lesson's meaning.
PICK='''ትኖራለ፟ህ ማክሰኞ፟ ዓርብ ላም አንበሳ፟ ሠላሳ አርባ ስልሳ ሰባ ነጋ፟ዴ በሽ፟ታ ትኩ፟ሳት ደስ፟ታ ሰላም ነፋስ አበባ ሣር ጫካ፟ ደመ፟ና አጭ፟ር ደካ፟ማ ቀትር አገር ቀኝ፟ ታች፟ ውጭ፟ አያት መልስ ፈተና ረጅ፟ም በጣም ነበ፟ር
ለረጅ፟ም ፍጹ፟ም ትል፟ቅ ለውጥ አመጣ፟ አዲ፟ስ አለመኖር ብቻ፟ እነ፟ሱ፟ መጠየ፟ቅ ልብስ ቀሚስ ግማ፟ሽ ዓለም እንዴት እና፟ት አባ፟ት ወንድም፟ አለ፟ኝ ስድ፟ስት ሰባት፟ አሥ፟ር አሉ፟ኝ ከተማ ገበያ መኪና እሳት ጥርስ ነጭ፟ ቀይ፟ ለምን'''.split()
pick={strip(w):w for w in PICK}
# Verb tables, built from how each verb doubles. go/come/eat/work/know/buy double only in the past; drink, want and speak also in the present.
PAST={'go':'','come':'ጣጡጥ','eat':'ላሉል','drink':'ጣጡጥ','work':'ራሩር','know':'ወ','want':'ለ','buy':'ዛዙዝ','speak':'ገ'}
PRES={'drink':'ጣጡጫጪ','want':'ልሊ','speak':'ገጊግ'}
def markfirst(w,chars,start=0):
    for i,c in enumerate(w):
        if i>=start and c in chars: return w[:i+1]+G+w[i+1:]
    return w
forms={}
for l in open(A+'grammar/forms.tsv',encoding='utf8'):
    c=l.rstrip('\n').split('\t')
    if c[2]!='amharic': continue
    v,t=c[0].split('.')
    for i,cell in enumerate(c[3:]):
        w=cell.split('~')[1]; m=w
        if v in PAST:
            if t in('past','npast'):
                m=markfirst(w,PAST[v],2 if t=='npast' else 1) if PAST[v] else w
                m=re.sub('ችም$','ች'+G+'ም',m)
            else:
                if v in PRES: m=markfirst(w,PRES[v],2 if t=='npres' else 1)
                if v=='speak': m=markfirst(m,'ና',1)
                if t=='pres':  # the helper -all-: -alləhu, -alläh, -allačəhu
                    m=re.sub('([ለላሉ])(ሁ|ህ|ሽ|ች|ን|ችሁ)$',lambda k:k[1]+G+k[2],m); m=re.sub('ሉ$','ሉ'+G,m)
        elif t=='was': m=w.replace('በ','በ'+G,1) if 'ነበ' in w else w
        elif v=='have': m=re.sub('^(አ|የ)([ለላ])',lambda k:k[1]+k[2]+G,w)
        elif w=='ነኝ': m='ነኝ'+G
        elif c[0]=='be.not': m=re.sub('ደ([ለላሉ])',lambda k:'ደ'+k[1]+G,w)
        if i in(5,6,7): m=re.sub('([ችቸ])(?=ን|ሁ|ው)',lambda k:k[1]+G,m)
        m=m.replace(G+G,G); forms[w]=m
ok=bad=0; diff=[]
for w,m in forms.items():
    r=lex.get(w)
    if r and r['analyzed']=='1':
        if m in r['all_marked'].split('|'): ok+=1
        else: bad+=1; diff.append((m,r['all_marked']))
print('verb forms',len(forms),'found in list',ok+bad,'agree',ok,'differ',diff)
out={}
need=collections.Counter()
rows=[]
for f in glob.glob(K+'WordBank*.kt'):
    for l in open(f,encoding='utf8'):
        p=l.strip().split('|')
        if len(p)==7:
            for w in rx.findall(p[2]): need[w]|=1
for l in open(A+'dictionary/words.tsv',encoding='utf8'):
    for w in rx.findall(l.split('\t')[2]): need[w]|=2
stat=collections.Counter(); review=[]
for w in set(need)|set(forms):
    if w in forms: v=[forms[w]]; k='table'
    elif w in pick: v=[pick[w]]; k='chosen'
    elif w in lex and lex[w]['analyzed']=='1' and lex[w]['alignment_failed']=='0':
        a=lex[w]['all_marked'].split('|'); v=a[:1] if len(a)==1 or lex[w]['native_checked']=='1' else a[:2]; k='list' if len(v)==1 else 'two readings'
    else: stat['unknown']+=1; continue
    stat[k]+=1; out[w]='|'.join(v)
    if k in('table','chosen') and not (w in lex and lex[w]['analyzed']=='1' and lex[w]['ambiguous']=='0' and v[0]==lex[w]['top_marked']): review.append((w,v[0],'verb pattern' if k=='table' else 'chosen from: '+lex[w]['all_marked'].replace('|',', ') if w in lex and lex[w]['analyzed']=='1' else 'verb pattern'))
print(stat, 'lesson words unknown:',[w for w,k in need.items() if k&1 and w not in out])
os.makedirs(A+'pronunciation',exist_ok=True)
with open(A+'pronunciation/amharic.tsv','w',encoding='utf8') as f:
    for w in sorted(out): f.write(out[w]+'\n')
print(len(out),os.path.getsize(A+'pronunciation/amharic.tsv'))
with open(R+'docs/pronunciation-review.csv','w',encoding='utf-8-sig',newline='') as f:
    w=csv.writer(f); w.writerow(['word','doubled letters marked with ፟','why','correction'])
    for r in sorted(review): w.writerow([*r,''])
print('to review',len(review))
