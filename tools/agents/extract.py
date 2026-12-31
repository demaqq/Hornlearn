"""Dump HornLearn content per language for reviewer agents. Usage: python3 -I extract.py REPO OUTDIR"""
import re, sys, os, json, csv
repo, out = sys.argv[1], sys.argv[2]
src = os.path.join(repo, "app/src/main")
kt = lambda p: open(os.path.join(src, "java/com/example", p), encoding="utf-8").read()
LANGS = ["english", "amharic", "tigrinya", "oromifa", "somali", "geez"]
os.makedirs(out, exist_ok=True)

# Word bank: topic("id", "emoji", "titles", """rows""", """sentences""")
bank = []
for f in ["course/WordBank.kt", "course/WordBankExtra.kt", "course/WordBankMore.kt", "course/WordBankGeez.kt"]:
    text = kt(f)
    for m in re.finditer(r'topic\(\s*"([^"]+)",\s*"[^"]*",\s*"([^"]*)",\s*"""(.*?)"""(?:,\s*"""(.*?)""")?(?:,\s*only = "\w+")?\s*\)', text, re.S):
        tid, titles, words, sents = m.group(1), m.group(2), m.group(3), m.group(4) or ""
        tl = [t.strip() for t in titles.split("|")]
        bank.append({"topic": tid, "kind": "title", "n": 0, **dict(zip(LANGS, tl)), "file": f})
        for kind, block in (("w", words), ("s", sents)):
            for i, line in enumerate([l for l in block.strip().splitlines() if l.strip()]):
                cells = [c.strip() for c in line.split("|")]
                bank.append({"topic": tid, "kind": kind, "n": i, **dict(zip(LANGS, cells[1:])), "file": f})
json.dump(bank, open(os.path.join(out, "wordbank.json"), "w"), ensure_ascii=False, indent=0)

# Interface strings
s = kt("i18n/AppStrings.kt")
blocks = {}
for name in ["english", "amharic", "oromo", "tigrinya", "somali"]:
    m = re.search(r"private val %s = AppStrings\((.*?)\n\)" % name, s, re.S)
    if not m: continue
    blocks[name] = dict(re.findall(r'(\w+)\s*=\s*"((?:[^"\\]|\\.)*)"', m.group(1)))
json.dump(blocks, open(os.path.join(out, "strings.json"), "w"), ensure_ascii=False, indent=1)

def tsv(p): return [l.rstrip("\n").split("\t") for l in open(os.path.join(src, "assets", p), encoding="utf-8")]
forms = tsv("grammar/forms.tsv")
stories = tsv("reading/stories.tsv")
pairs = tsv("sounds/pairs.tsv")
nouns = tsv("grammar/somali_nouns.tsv")
words = tsv("dictionary/words.tsv")

for lang, sname in [("amharic","amharic"),("tigrinya","tigrinya"),("oromifa","oromo"),("somali","somali"),("geez",None)]:
    L = []
    L.append(f"# HornLearn content in {lang}, with English\n")
    L.append("## Word bank (topic.kind.n | english | " + lang + ")")
    for r in bank:
        if r.get(lang):
            L.append(f"{r['topic']}.{r['kind']}{r['n']} | {r.get('english','')} | {r[lang]}")
    if sname and sname in blocks:
        L.append("\n## Interface strings (key | english | " + lang + ")")
        for k, v in blocks["english"].items():
            L.append(f"{k} | {v} | {blocks[sname].get(k,'<MISSING>')}")
    L.append("\n## Verb tables (table | english row | " + lang + " row). Persons: I, you(m), you(f), he, she, we, you(pl), they")
    eng = {r[0]: r for r in forms if len(r) > 2 and r[2] == "english"}
    for r in forms:
        if len(r) > 2 and r[2] == lang:
            e = eng.get(r[0], [])
            L.append(f"{r[0]} | {' / '.join(e[3:])} | {' / '.join(r[3:])}")
    if lang == "somali":
        L.append("\n## Somali nouns (word | with 'the' | gender | wrong form shown as distractor)")
        L += [" | ".join(r) for r in nouns]
    L.append("\n## Sound pairs file rows containing this language (raw TSV)")
    L += ["\t".join(r) for r in pairs if lang in r or any(c for c in r)][:0]
    open(os.path.join(out, f"{lang}.md"), "w", encoding="utf-8").write("\n".join(L) + "\n")
print({k: len(v) for k, v in blocks.items()}, len(bank), len(forms), len(stories), len(pairs), len(words))
print(stories[0][:5], len(stories[1]))
print(pairs[0])

# Extras: tips and notes (claims about the language), stories sample, dictionary top entries
tips = kt("course/GrammarTips.kt") + kt("course/GrammarNotes.kt")
col = {"amharic":1,"tigrinya":2,"oromifa":3,"somali":4}
dcol = {"amharic":2,"tigrinya":3,"oromifa":4,"somali":5,"geez":6}
for lang in ["amharic","tigrinya","oromifa","somali","geez"]:
    L = ["\n## Grammar tips and notes about this language (claims to fact-check; second string is the Amharic-language version)"]
    for m in re.finditer(r'"(%s/[^"]+)" to (?:Tip\()?\(?\s*"((?:[^"\\]|\\.)*)"(?:,|\s*to)\s*"((?:[^"\\]|\\.)*)"' % lang, tips, re.S):
        L.append(f"- {m.group(1)}: {m.group(2)}" + (f"\n    AM: {m.group(3)}" if m.group(3) else ""))
    if lang in col:
        L.append("\n## Reading texts, first 40 lines (english | " + lang + ")")
        n = 0
        for r in stories:
            if r[0] == "#" or len(r) < 5: continue
            if r[col[lang]]: L.append(f"{r[0]} | {r[col[lang]]}"); n += 1
            if n >= 40: break
    L.append("\n## Dictionary, 300 entries (english | part of speech | " + lang + ")")
    def freq(r):
        try: return -sum(int(x) for x in r[-1].split(","))
        except: return 0
    rows = sorted([r for r in words if len(r) > dcol[lang] and r[dcol[lang]]], key=freq)[int(os.environ.get("DOFF","0")):int(os.environ.get("DOFF","0"))+300]
    L += [f"{r[0]} | {r[1]} | {r[dcol[lang]]}" for r in rows]
    open(os.path.join(out, f"{lang}.md"), "a", encoding="utf-8").write("\n".join(L) + "\n")
