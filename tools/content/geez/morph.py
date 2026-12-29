"""Ge'ez spelling and conjugation from the three forms dictionaries list: ገብረ ይገብር ይግበር."""
FAM=lambda c:(ord(c)-0x1200)//8
ORD=lambda c:(ord(c)-0x1200)%8
def o(c,n):
    # ቈ ኈ ኰ ጐ have no u or o letter of their own and borrow ቁ ቆ.
    if c and n in(1,6) and FAM(c)*8+0x1200 in(0x1248,0x1258,0x1288,0x12B0,0x1310): return chr(ord(c)-ORD(c)-8+n)
    return chr(ord(c)-ORD(c)+n)   # 0 ä,1 u,2 i,3 a,4 e,5 bare,6 o
LAR='ሀሐኀአዐ'
base=lambda c:o(c,0)
SAME={'ሐ':'ሀ','ኀ':'ሀ','ሠ':'ሰ','ዐ':'አ','ፀ':'ጸ'}
def fold(w):
    r=[]
    for c in w:
        if not 0x1200<=ord(c)<=0x135a: continue
        b=base(c); n=ORD(c)
        if b=='ኀ' and n==5: n=0
        b=SAME.get(b,b)
        if b in 'ሀአ' and n==3: n=0
        r.append(o(b,n))
    return ''.join(r)
def isl(c): return base(c) in LAR
PP=[('3ms','ውእቱ'),('3fs','ይእቲ'),('2ms','አንተ'),('2fs','አንቲ'),('1s','አነ'),('3mp','እሙንቱ'),('3fp','እማንቱ'),('2mp','አንትሙ'),('2fp','አንትን'),('1p','ንሕነ')]
def perfect(p,im=''):
    """3ms perfect -> ten forms"""
    s,l=p[:-1],p[-1]; b=base(l)
    r={'3ms':p,'3fs':p+'ት','3mp':s+o(l,1),'3fp':s+o(l,3)}
    # stem before a consonant ending
    st=s
    if len(p)>=3 and ORD(p[-2])==5 and (isl(l) or p[-2] not in 'ይው') and (isl(l) or not isl(p[-2])): st=s[:-1]+o(p[-2],3 if isl(l) else 0)
    elif len(p)>=3 and ORD(p[-2])==0 and isl(l): st=s[:-1]+o(p[-2],3)
    # ሐተ is ሐተተ written short: the letter comes back, ሐተትኩ.
    if len(p)==2 and len(im)>3 and base(im[-1])==base(im[-2])==b: st=s+o(l,0)
    if b=='የ' and len(p)>=3 and isl(p[-2]) and ORD(p[-2])==5: tail=s[:-1]+o(p[-2],2)
    elif b=='ወ' and len(p)>=3 and not (isl(p[-2]) and ORD(p[-2])==5): tail=st[:-1]+o(st[-1],6)
    else: tail=st+o(l,5)
    for k,e in(('2ms','ከ'),('2fs','ኪ'),('1s','ኩ'),('2mp','ክሙ'),('2fp','ክን')):
        r[k]=(tail[:-1]+o(l,{'ከ':0,'ኪ':2,'ኩ':1}[e]) if b=='ከ' and len(e)==1 else tail+e[1:] if b=='ከ' else tail+e)
    r['1p']=tail+'ነ' if b!='ነ' else tail[:-1]+'ነ'
    return r
def _pre(f,a):
    c=f[0]; n=ORD(c)
    if a=='a' and n==3: n=0
    return o({'y':'የ','t':'ተ','a':'አ','n':'ነ'}[a],n)+f[1:]
def _suf(f,v):
    """v: 1 u, 2 i, 3 a"""
    l=f[-1]; n=ORD(l)
    if n==2 and len(f)>1: return f[:-1]+o(l,5)+o('የ',v)
    if n==1 and len(f)>1: return f[:-1]+o(l,5)+o('ወ',v)
    f2=f[:-1]+o(l,v)
    # a before a guttural closes when a vowel follows: ይስማዕ, ይስምዑ
    if isl(l) and len(f)>3 and ORD(f[-2])==3 and ORD(l)==5: f2=f[:-2]+o(f[-2],5)+o(l,v)
    return f2
def prefixed(f):
    return {'3ms':f,'3fs':_pre(f,'t'),'2ms':_pre(f,'t'),'2fs':_suf(_pre(f,'t'),2),'1s':_pre(f,'a'),
            '3mp':_suf(f,1),'3fp':_suf(f,3),'2mp':_suf(_pre(f,'t'),1),'2fp':_suf(_pre(f,'t'),3),'1p':_pre(f,'n')}
def imperative(f,p='ተተተተ'):
    return {'2ms':_bare(f,p),'2fs':_bare(_suf(f,2),p),'2mp':_bare(_suf(f,1),p),'2fp':_bare(_suf(f,3),p)}
def _bare(f,p):
    s=f[1:]
    if p[0]=='አ' and f[0]=='ያ': s='አ'+s
    elif s[0]=='ት' and len(s)>2 and p[0]=='ተ' and len(p)>3: s='ተ'+s[1:]
    elif len(s)==3 and ORD(s[0])==5 and isl(s[1]) and ORD(s[1])==0: s=o(s[0],0)+s[1:]
    return s
ORDER=['1s','2ms','2fs','3ms','3fs','1p','2mp','2fp','3mp','3fp']
def table(pf,im,sj):
    """The 34 forms in the order geez.tsv marks them."""
    a,b,c,d=perfect(pf,im),prefixed(im),prefixed(sj),imperative(sj,pf)
    return [x[k] for x in(a,b,c) for k in ORDER]+[d[k] for k in('2ms','2fs','2mp','2fp')]
def derived(p):
    """Likely present and subjunctive of the built-up verbs, for counting only."""
    l=o(p[-1],5); r=[]
    if p.startswith('ተ') and len(p)>3: r=['ይት'+p[1:-1]+l]
    elif p.startswith('አስተ') and len(p)>4: r=['ያስተ'+p[3:-1]+l, 'ያስተ'+p[3:-2]+o(p[-2],5)+l]
    elif p.startswith('አ') and len(p)>3:
        m=p[1:-1]
        r=['ያ'+m+l,'ያ'+m[:-1]+o(m[-1],5)+l,'ያ'+o(m[0],0)+m[1:-1]+o(m[-1],5)+l]
        if len(p)==4 : r+=['ያ'+o(m[0],3 if isl(m[-1]) else 0)+o(m[-1],5)+l]
    out=[]
    for x in r:
        if base(p[-1])=='የ': x=x[:-2]+o(x[-2],2)
        if base(p[-1])=='ወ' : x=x[:-2]+o(x[-2],1)
        out.append(x)
    return out
def verb_forms(pf,im='',sj=''):
    f=set(perfect(pf,im).values())
    if len(pf)==3 and ORD(pf[0])==0:
        f|=set(perfect(pf[0]+o(pf[1],5)+pf[2]).values()); f|=set(perfect(pf[0]+o(pf[1],0)+pf[2]).values())
    if im: f|=set(prefixed(im).values())
    if sj: f|=set(prefixed(sj).values())|set(imperative(sj,pf).values())
    for x in derived(pf): f|=set(prefixed(x).values())|set(imperative(x).values())
    return f
if __name__=='__main__':
    for v in(('ገብረ','ይገብር','ይግበር'),('ሰምዐ','ይሰምዕ','ይስማዕ'),('ሖረ','የሐውር','ይሑር'),('ሰትየ','ይሰቲ','ይስተይ'),('ተለወ','ይተሉ','ይትሉ'),('ሰበከ','ይሰብክ','ይስብክ')):
        print(perfect(v[0]));print(prefixed(v[1]));print(prefixed(v[2]),imperative(v[2]))
