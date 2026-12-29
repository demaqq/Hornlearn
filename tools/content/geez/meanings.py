#!/usr/bin/env python3
"""Packs meanings-1.txt and meanings-2.txt (word=meaning; a: adjective, d: adverb, "to ..." verb) into gl.pkl."""
import os, pickle
H=os.path.dirname(os.path.abspath(__file__)); D=os.path.join(H,'..','data','geez',''); out={}
for f in('meanings-1.txt','meanings-2.txt'):
    for e in open(os.path.join(H,f),encoding='utf8').read().replace('\n',';').split(';'):
        if '=' not in e: continue
        w,m=(x.strip() for x in e.split('=',1))
        p='adjective' if m[:2]=='a:' else 'adverb' if m[:2]=='d:' else 'verb' if m[:3]=='to ' else ''
        out.setdefault(w,(p,m.replace('a:','').replace('d:','')))
pickle.dump(out,open(D+'gl.pkl','wb')); print(len(out))
