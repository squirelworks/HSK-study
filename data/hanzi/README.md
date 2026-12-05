# hanzi

Shared readings and meanings for every character that appears in an HSK character list. The per-level lists stay `no,hanzi`. This directory is not a second copy of those lists.

`hanzi-info.csv` is built by `tools/build_hanzi_info.py` from Unicode Unihan 18.0.0 (`kMandarin`, extra `kHanyuPinyin` readings, `kTraditionalVariant`, a shortened `kDefinition`). The Unihan zip is not in git. The Unicode License V3 is `UNICODE-LICENSE.txt`.

`english/gloss.csv` is that shortened English gloss. The other folders use the same names as `vocabulary/<folder>/` and hold a translation of that gloss written for this project (CC BY 4.0). Simplified Chinese is a short explanation. Traditional Chinese is Taiwan wording. See `docs/provenance.md`.

Five characters have no Unihan definition: 扙, 潻, 腄, 鏍, 颲. 矽 is only an obsolete-form note. Those rows are flagged in `data/manifest.json` `uncertain_glosses`.
