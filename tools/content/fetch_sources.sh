#!/bin/sh
# Downloads the open language data used by check_translations.py and dictionary/ into tools/content/data (not committed).
set -e
cd "$(dirname "$0")"; mkdir -p data; cd data
for f in gatitos/en_ti gatitos/en_om smolsent/en_am smolsent/en_ti smolsent/en_om smolsent/en_so smoldoc/en_am smoldoc/en_ti smoldoc/en_om smoldoc/en_so; do
  curl -fsSL -o "$(echo $f | tr / _).jsonl" "https://huggingface.co/datasets/google/smol/resolve/main/$f.jsonl"
done
for l in amh tir orm gaz som gez eng; do
  curl -fsSL -o "px_$l.tsv" "https://huggingface.co/datasets/cointegrated/panlex-meanings/resolve/main/data/$l.tsv"
done
# Used only to count which spellings people really write, and to check Amharic verb forms.
for l in am ti om so; do
  curl -fsSL -o "wiki-$l.parquet" "https://huggingface.co/datasets/wikimedia/wikipedia/resolve/main/20231101.$l/train-00000-of-00001.parquet"
done
curl -fsSL -O https://raw.githubusercontent.com/unimorph/amh/master/amh
curl -fsSL -O https://raw.githubusercontent.com/unimorph/amh/master/amh.gloss
mkdir -p wordnet/corpora && curl -fsSL -o wordnet.zip https://raw.githubusercontent.com/nltk/nltk_data/gh-pages/packages/corpora/wordnet.zip
unzip -qo wordnet.zip -d wordnet/corpora
# Then: pip install nltk wordfreq pyarrow, and run dictionary/1_count_text.py, 2_words.py, 3_write.py, grammar.py and reading.py.
# Doubled consonants in Amharic (sounds/1_doubling.py)
curl -fsSL -O https://huggingface.co/datasets/Chapimenge/amharic-gemination-lexicon/resolve/main/gemination_lexicon_v3.csv
# After the dictionary scripts, run sounds/1_doubling.py, 2_pairs.py and 3_somali_nouns.py.
# Ge'ez counts come from a parallel text without a stated licence. Without it (gz.parquet) those counts are simply empty.
