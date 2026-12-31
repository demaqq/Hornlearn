import os
ROOT=os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','..','..'))+os.sep; DATA=ROOT+'tools/content/data/geez/'
import pickle,re,json
from morph import *
import nltk; nltk.data.path.append('/tmp/tdata/wordnet')
from nltk.stem import WordNetLemmatizer
wl=WordNetLemmatizer()
L,cnt,ldf,A,vs=pickle.load(open(DATA+'align.pkl','rb')); G=pickle.load(open(DATA+'gl.pkl','rb')); D,N=pickle.load(open(DATA+'supd.pkl','rb'))
from nltk.corpus import wordnet as wn
def lem(w):
    a=wl.lemmatize(w,'n'); b=wl.lemmatize(w,'v'); return {w,a,b}
FN=set('to be a the of or in with for from up out off down away it one oneself who thing make cause take have get not and do time something'.split())
def support(k,g):
    top=[w for s,w,c in A.get(k,[]) if s>8]
    ws=set()
    for w in re.findall('[a-z]+',g.lower()):
        if w not in FN: ws|=lem(w)
    if ws&set(top): return True
    # a near synonym counts too: "kindness" for "mercy"
    syn=set()
    for w in ws:
        for s in wn.synsets(w)[:4]: syn|={x.lower() for x in s.lemma_names()}
    return bool(syn&set(top[:6]))
if __name__=='__main__':
    ok=0;bad=[];rare=0
    for w,(p,g) in {**D,**G}.items():
        k=fold(w)
        if support(k,g): ok+=1
        elif ldf.get(k,0)>=6: bad.append((ldf[k],w,g,[x for _,x,_c in A.get(k,[])[:6]]))
        else: rare+=1
    print(ok,'supported',len(bad),'to look at',rare,'too rare in the verses')
    for b in sorted(bad,reverse=True): print(b[0],b[1],'=',b[2],'|',','.join(b[3]))
