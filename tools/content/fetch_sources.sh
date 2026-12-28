#!/bin/sh
# Downloads the open language data used by check_translations.py into tools/content/data (not committed).
set -e
cd "$(dirname "$0")"; mkdir -p data; cd data
for f in gatitos/en_ti gatitos/en_om smolsent/en_am smolsent/en_ti smolsent/en_om smolsent/en_so smoldoc/en_am smoldoc/en_ti smoldoc/en_om smoldoc/en_so; do
  curl -fsSL -o "$(echo $f | tr / _).jsonl" "https://huggingface.co/datasets/google/smol/resolve/main/$f.jsonl"
done
for l in amh tir orm gaz som gez eng; do
  curl -fsSL -o "px_$l.tsv" "https://huggingface.co/datasets/cointegrated/panlex-meanings/resolve/main/data/$l.tsv"
done
