"""Apply corrections both reviewers agreed on. Usage: python3 -I apply.py REPO REVIEWDIR"""
import json, sys, os, re, csv
repo, rd = sys.argv[1], sys.argv[2]
J = lambda *p: os.path.join(repo, "app/src/main", *p)
LANGS = ["english", "amharic", "tigrinya", "oromifa", "somali", "geez"]
WB = [J("java/com/example/course", f) for f in ("WordBank.kt", "WordBankExtra.kt", "WordBankMore.kt", "WordBankGeez.kt")]
STR = J("java/com/example/i18n/AppStrings.kt")
TIPS = [J("java/com/example/course/GrammarTips.kt"), J("java/com/example/course/GrammarNotes.kt")]
FORMS, STORIES, WORDS = J("assets/grammar/forms.tsv"), J("assets/reading/stories.tsv"), J("assets/dictionary/words.tsv")
SBLOCK = {"amharic": "amharic", "tigrinya": "tigrinya", "oromifa": "oromo", "somali": "somali"}
SCOL = {"amharic": 1, "tigrinya": 2, "oromifa": 3, "somali": 4}
DCOL = {"amharic": 2, "tigrinya": 3, "oromifa": 4, "somali": 5}
rd_ = lambda p: open(p, encoding="utf-8").read()
wr = lambda p, s: open(p, "w", encoding="utf-8").write(s)

def tsv_replace(path, col, cur, new, key=None):
    lines = rd_(path).split("\n"); hits = []
    for i, l in enumerate(lines):
        c = l.split("\t")
        if key and not key(c): continue
        if len(c) > col and c[col] == cur: hits.append(i)
    if len(hits) != 1: return len(hits)
    c = lines[hits[0]].split("\t"); c[col] = new; lines[hits[0]] = "\t".join(c); wr(path, "\n".join(lines)); return 1

def apply(lang, it, new):
    w, cur = it["where"], it["current"]
    sec = w.split()[0]
    li = LANGS.index(lang) + 1  # cell index in a word bank row (0 is emoji)
    if sec == "wordbank":
        hits = []
        for p in WB:
            for i, l in enumerate(rd_(p).split("\n")):
                c = [x.strip() for x in l.split("|")]
                if len(c) == 7 and c[li] == cur: hits.append((p, i))
                elif len(c) == 5 and "topic(" in l and cur in l: hits.append((p, i))  # unit title
        if len(hits) == 0:
            # Sentence-level: a whole row cell might contain current as substring of title line
            return "not found"
        if len(hits) > 1 and not it.get("_all"): return f"{len(hits)} rows"
        for p, i in hits:
            lines = rd_(p).split("\n"); l = lines[i]
            if "topic(" in l: lines[i] = l.replace(cur, new, 1)
            else:
                lead = l[:len(l) - len(l.lstrip())]
                c = [x.strip() for x in l.split("|")]; c[li] = new; lines[i] = lead + "|".join(c)
            wr(p, "\n".join(lines))
        return "ok"
    if sec == "strings":
        key = w.split()[1]; s = rd_(STR)
        m = re.search(r"private val %s = AppStrings\((.*?)\n\)" % SBLOCK[lang], s, re.S)
        block = m.group(1)
        old = f'{key} = "{cur}"'
        if block.count(old) != 1: return "string not found"
        s = s[:m.start(1)] + block.replace(old, f'{key} = "{new}"') + s[m.end(1):]; wr(STR, s); return "ok"
    if sec == "forms":
        table = w.split()[1]
        lines = rd_(FORMS).split("\n"); n = 0
        for i, l in enumerate(lines):
            c = l.split("\t")
            if len(c) > 3 and c[0] == table and c[2] == lang:
                n += sum(1 for x in c[3:] if x == cur)
                lines[i] = "\t".join(c[:3] + [new if x == cur else x for x in c[3:]])
        if n == 0: return "form not found"
        wr(FORMS, "\n".join(lines)); return "ok"
    if sec == "tip":
        for p in TIPS:
            s = rd_(p)
            if s.count(cur) == 1: wr(p, s.replace(cur, new)); return "ok"
        return "tip not found"
    if sec == "reading":
        r = tsv_replace(STORIES, SCOL[lang], cur, new)
        if r == 1: return "ok"
        # current may be part of a cell
        lines = rd_(STORIES).split("\n"); hits = [i for i, l in enumerate(lines) if len(l.split("\t")) > SCOL[lang] and cur in l.split("\t")[SCOL[lang]]]
        if len(hits) == 1:
            c = lines[hits[0]].split("\t"); c[SCOL[lang]] = c[SCOL[lang]].replace(cur, new); lines[hits[0]] = "\t".join(c); wr(STORIES, "\n".join(lines)); return "ok"
        return f"reading {len(hits)} hits"
    if sec == "dict":
        word = w[len("dict "):].strip()
        r = tsv_replace(WORDS, DCOL[lang], cur, new, key=lambda c: c[0] == word)
        return "ok" if r == 1 else f"dict {r} hits"
    return "unknown section"

log, review = [], []
for lang in ["amharic", "tigrinya", "oromifa", "somali"]:
    first = json.load(open(os.path.join(rd, f"{lang}.json")))
    ver = {v["i"]: v for v in json.load(open(os.path.join(rd, f"{lang}.verify.json")))}
    for i, it in enumerate(first):
        v = ver.get(i)
        agree = v and v["verdict"] == "agree"
        sure = agree and (it["confidence"] == "high" or v["confidence"] == "high")
        cells = lambda s: {x.strip("~ ") for x in s.split("|") if x.strip()}
        # Taking a doubtful word away is safe at medium confidence. Putting a new one in needs one "high".
        only_removes = agree and it["where"].startswith("dict ") and cells(v.get("final") or "") < cells(it["current"])
        drop = only_removes and not v.get("final") and "remove" in v.get("note", "").lower()
        ok = (sure and v.get("final")) or (only_removes and v.get("final")) or drop
        if ok:
            res = apply(lang, it, v["final"])
            log.append((lang, it["where"], it["current"], v["final"], res))
            if res != "ok": review.append((lang, it["where"], it["current"], v["final"], it["confidence"], v["verdict"] if v else "", "could not place automatically: " + res, it["reason"]))
        else:
            review.append((lang, it["where"], it["current"], (v or {}).get("final") or it.get("suggested", ""), it["confidence"],
                           (v["verdict"] + "/" + v["confidence"]) if v else "not checked", (v or {}).get("note", ""), it["reason"]))
# Open questions from earlier rounds stay in the sheet, with any answers people have written.
sheet = os.path.join(repo, "docs/language-agents-review.csv"); new = {(r[0], r[1]) for r in review} | {(l[0], l[1]) for l in log if l[4] == "ok"}
old = [r for r in list(csv.reader(open(sheet, encoding="utf-8")))[1:] if (r[0], r[1]) not in new or r[-1].strip()] if os.path.exists(sheet) else []
with open(os.path.join(repo, "docs/language-agents-review.csv"), "w", newline="", encoding="utf-8") as f:
    wcsv = csv.writer(f)
    wcsv.writerow(["language", "where", "now in the app", "suggested", "first reviewer", "second reviewer", "second reviewer's note", "why", "speaker's verdict"])
    for r in old: wcsv.writerow(r)
    for r in review: wcsv.writerow(list(r) + [""])
with open(os.path.join(rd, "applied.tsv"), "w", encoding="utf-8") as f:
    for r in log: f.write("\t".join(r) + "\n")
from collections import Counter
print("applied", Counter((l[0], l[4] == "ok") for l in log)); print("for speakers", len(review))
for l in log:
    if l[4] != "ok": print("  NOT PLACED", l[0], l[1], "|", l[2][:50], "|", l[4])
