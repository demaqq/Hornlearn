import os
ROOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','..','..'))+os.sep; DATA=ROOT+'tools/content/data/geez/'
import re
from morph import *
P=ROOT+'app/src/main/assets/grammar/forms.tsv'
L=[l.rstrip('\n') for l in open(P,encoding='utf8')]
PR=['አነ','አንተ','አንቲ','ውእቱ','ይእቲ','ንሕነ','አንትሙ','እሙንቱ']; K=['1s','2ms','2fs','3ms','3fs','1p','2mp','3mp']
emo={l.split('\t')[0]:l.split('\t')[1] for l in L}
def neg(f): return 'ኢ'+({'እ':'ይ','አ':'የ','ኣ':'ያ'}.get(f[0],f[0]))+f[1:]
def negp(f): return 'ኢ'+('ያ' if f[0]=='አ' else f[0])+f[1:]
T={}
V={'go':('ሖረ','የሐውር'),'come':('መጽአ','ይመጽእ'),'eat':('በልዐ','ይበልዕ'),'drink':('ሰትየ','ይሰቲ'),'work':('ገብረ','ይገብር'),'know':('አእመረ','የአምር'),'want':('ፈቀደ','ይፈቅድ'),'buy':('ተሣየጠ','ይሣየጥ'),'speak':('ተናገረ','ይትናገር')}
for v,(p,i) in V.items():
    pf=perfect(p) if p!='አእመረ' else {k:x for k,x in perfect(p).items()}
    im=prefixed(i)
    T[v+'.past']=[pf[k] for k in K]; T[v+'.pres']=[im[k] for k in K]; T[v+'.npres']=[neg(im[k]) if k=='1s' else 'ኢ'+im[k] for k in K]; T[v+'.npast']=[negp(pf[k]) for k in K]
T['be.not']=['ኢኮንኩ','ኢኮንከ','ኢኮንኪ','ኢኮነ','ኢኮነት','ኢኮነ','ኢኮንክሙ','ኢኮኑ']
T['be.was']=['ሀሎኩ','ሀሎከ','ሀሎኪ','ሀሎ','ሀለወት','ሀሎነ','ሀሎክሙ','ሀለዉ']
NOLEAD={'have.now':['ብየ','ብከ','ብኪ','ቦቱ','ባቲ','ብነ','ብክሙ','ቦሙ'],'have.not':['አልብየ','አልብከ','አልብኪ','አልቦቱ','አልባቲ','አልብነ','አልብክሙ','አልቦሙ'],
'to.me':['ሊተ','ለከ','ለኪ','ሎቱ','ላቲ','ለነ','ለክሙ','ሎሙ'],'with.me':['ምስሌየ','ምስሌከ','ምስሌኪ','ምስሌሁ','ምስሌሃ','ምስሌነ','ምስሌክሙ','ምስሌሆሙ'],
'father.my':['አቡየ','አቡከ','አቡኪ','አቡሁ','አቡሃ','አቡነ','አቡክሙ','አቡሆሙ'],'gave.me':['ወሀበኒ','ወሀበከ','ወሀበኪ','ወሀቦ','ወሀባ','ወሀበነ','ወሀበክሙ','ወሀቦሙ'],
'let.go':['እሑር','ሑር','ሑሪ','ይሑር','ትሑር','ንሑር','ሑሩ','ይሑሩ'],'let.hear':['እስማዕ','ስማዕ','ስምዒ','ይስማዕ','ትስማዕ','ንስማዕ','ስምዑ','ይስምዑ']}
O={'to.me':('🫴🏾',{'english':'to me|to you|to you|to him|to her|to us|to you all|to them','amharic':'ለእኔ|ለአንተ|ለአንቺ|ለእሱ|ለእሷ|ለእኛ|ለእናንተ|ለእነሱ','tigrinya':'ንዓይ|ንዓኻ|ንዓኺ|ንዕኡ|ንዕኣ|ንዓና|ንዓኻትኩም|ንዕኦም','oromifa':'anaaf|siif|siif|isaaf|isheef|nuuf|isiniif|isaaniif'}),
'with.me':('🤝🏾',{'english':'with me|with you|with you|with him|with her|with us|with you all|with them','amharic':'ከእኔ ጋር|ከአንተ ጋር|ከአንቺ ጋር|ከእሱ ጋር|ከእሷ ጋር|ከእኛ ጋር|ከእናንተ ጋር|ከእነሱ ጋር','tigrinya':'ምሳይ|ምሳኻ|ምሳኺ|ምስኡ|ምስኣ|ምሳና|ምሳኻትኩም|ምስኦም','oromifa':'na waliin|si waliin|si waliin|isa waliin|ishee waliin|nu waliin|isin waliin|isaan waliin'}),
'father.my':('👨🏾‍🦱',{'english':'my father|your father|your father|his father|her father|our father|the father of you all|their father','amharic':'አባቴ|አባትህ|አባትሽ|አባቱ|አባቷ|አባታችን|አባታችሁ|አባታቸው','tigrinya':'ኣቦይ|ኣቦኻ|ኣቦኺ|ኣቦኡ|ኣቦኣ|ኣቦና|ኣቦኹም|ኣቦኦም','oromifa':'abbaa koo|abbaa kee|abbaa kee|abbaa isaa|abbaa ishee|abbaa keenya|abbaa keessan|abbaa isaanii','somali':'aabbahay|aabbahaa|aabbahaa|aabbihiis|aabbaheed|aabbaheen|aabbihiin|aabbahood'}),
'gave.me':('🎁',{'english':'he gave me|he gave you|he gave you|he gave him|he gave her|he gave us|he gave you all|he gave them','amharic':'ሰጠኝ|ሰጠህ|ሰጠሽ|ሰጠው|ሰጣት|ሰጠን|ሰጣችሁ|ሰጣቸው','tigrinya':'ሂቡኒ|ሂቡካ|ሂቡኪ|ሂብዎ|ሂብዋ|ሂቡና|ሂቡኩም|ሂብዎም','oromifa':'naaf kenne|siif kenne|siif kenne|isaaf kenne|isheef kenne|nuuf kenne|isiniif kenne|isaaniif kenne'}),
'let.go':('🚶🏾',{'english':'let me go|go!|go!|let him go|let her go|let us go|go, all of you!|let them go','amharic':'ልሂድ|ሂድ|ሂጂ|ይሂድ|ትሂድ|እንሂድ|ሂዱ|ይሂዱ','tigrinya':'ክኸይድ|ኪድ|ኪዲ|ይኺድ|ትኺድ|ንኺድ|ኪዱ|ይኺዱ','oromifa':'ani haa deemu|deemi|deemi|inni haa deemu|isheen haa deemtu|haa deemnu|deemaa|haa deeman','somali':'aan tago|tag|tag|ha tago|ha tagto|aan tagno|taga|ha tageen'}),
'let.hear':('👂🏾',{'english':'let me hear|listen!|listen!|let him hear|let her hear|let us hear|listen, all of you!|let them hear','amharic':'ልስማ|ስማ|ስሚ|ይስማ|ትስማ|እንስማ|ስሙ|ይስሙ','tigrinya':'ክሰምዕ|ስማዕ|ስምዒ|ይስማዕ|ትስማዕ|ንስማዕ|ስምዑ|ይስምዑ'})}
L=[l for l in L if l.split('\t')[2]!='geez' or l.startswith('my.')]; L=[l for l in L if l.split('\t')[0] not in O]
def add(id,e,lang,cells):
    assert len(cells)==8,(id,lang); row='\t'.join([id,e,lang]+cells)
    k=max((n for n,l in enumerate(L) if l.split('\t')[0]==id),default=len(L)-1); L.insert(k+1,row)
for id,(e,d) in O.items():
    for lang,c in d.items(): add(id,e,lang,['~'+x for x in c.split('|')])
for id,f in T.items(): add(id,emo[id],'geez',[a+'~'+b for a,b in zip(PR,f)])
for id,f in NOLEAD.items(): add(id,emo.get(id) or O[id][0],'geez',['~'+x for x in f])
open(P,'w',encoding='utf8').write('\n'.join(L)+'\n')
import pickle; _,allw=pickle.load(open(DATA+'verses.pkl','rb')); tot={}
for w,n in allw.items(): tot[fold(w)]=tot.get(fold(w),0)+n
import csv; R=ROOT+'docs/grammar-review.csv'
old=[r for r in csv.reader(open(R,encoding='utf-8-sig'))]; old=[r for r in old if r[2]!='geez' and r[0] not in O]
seen=n=0; miss=[]
PN='I,you (man),you (woman),he,she,we,you (many),they'.split(','); 
for l in L:
    c=l.split('\t')
    if c[2]=='geez' or c[0] in O:
        for i,x in enumerate(c[3:]):
            f=x.split('~')[1]; k=sum(tot.get(p+fold(f),0) for p in('','ወ','ዘ')) if c[2]=='geez' else 0
            if c[2]=='geez': n+=1; seen+=k>0; k or miss.append(f)
            old.append([c[0],PN[i],c[2],x.replace('~',' ').strip(),str(k),'' if k else 'needs review',''])
csv.writer(open(R,'w',encoding='utf-8-sig',newline='')).writerows(old)
print('Geez forms',n,'seen',seen,'unseen',miss); print(old[1][1],len(old),sum(r[5]!='needs review' for r in old[1:]))
