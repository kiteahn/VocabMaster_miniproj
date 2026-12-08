# Collocation reference data

`app/src/main/res/raw/collocations.json` combines the original project seed
entries with a subset of **OpenSubtitles Collocations**, published by
**vladvlasov256**.

- Source: https://huggingface.co/datasets/vladvlasov256/opensubs-collocations
- Input: `data/en.jsonl`, revision `d051fef`.
- License: Creative Commons Attribution 4.0 International,
  https://creativecommons.org/licenses/by/4.0/
- Underlying corpus citation: Pierre Lison and Jörg Tiedemann (2016),
  *OpenSubtitles2016: Extracting Large Parallel Corpora from Movie and TV
  Subtitles*, Proceedings of the 10th LREC.

Changes made for VocabMaster: English entries selected in descending source
ranking score; duplicate phrases removed; relation types mapped to the app's
types; original seed entries retained in preference to corpus entries; output
limited to 5,000 unique phrases; converted from JSONL to JSON. Corpus entries
have no supplied definitions or examples. The app uses document context and
lets learners edit cards. A fixed internal ranking weight of 0.85 distinguishes
these entries from original seed matches; it is not a probability estimate.

The added subset remains available under CC BY 4.0. This notice applies to the
added data, not to the application's source code. No endorsement is implied.
