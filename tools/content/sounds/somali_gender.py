"""Works out the gender of a Somali noun by counting which form with "the" people write."""
import pickle,re,glob
import os,sys
ROOT=os.path.join(os.path.dirname(os.path.abspath(__file__)),"..","..","..")+"/"
DATA=os.path.join(ROOT,"tools/content/data")
C=pickle.load(open(DATA+'/corp.pkl','rb')); cn=C['somali'][0]+C['somali'][1]
A=ROOT+'app/src/main/assets/'; K=ROOT+'app/src/main/java/com/example/course/'
def forms(w):
    l=w[-1]; b=w
    if w.endswith(('kh','q','x','h','c')) and not w.endswith(('sh','dh')): m=[b+v for v in('a','ii','u')]
    elif l in 'eo' or l=='a' : m=[b[:-1]+'a'+x for x in('ha','hii','hu')]
    elif l in 'iuwyg': m=[b+x for x in('ga','gii','gu')]
    else: m=[b+x for x in('ka','kii','ku')]
    if w.endswith('dh'): f=[b+x for x in('a','ii','u')]
    elif l=='l': f=[b[:-1]+x for x in('sha','shii','shu')]
    elif l in 'eo' or l=='a': f=[b[:-1]+'a'+x for x in('da','dii','du')]
    elif l in 'iudcxhqwy' : f=[b+x for x in('da','dii','du')]
    else: f=[b+x for x in('ta','tii','tu')]
    return m,f
def gender(w):
    m,f=forms(w); a=sum(cn[x] for x in m); b=sum(cn[x] for x in f)
    if a>=3 and a>=5*max(b,1): return 'm',m[0],a,b
    if b>=3 and b>=5*max(a,1): return 'f',f[0],a,b
    return None,None,a,b
