# Third-party notices

No font files are bundled on Android or desktop. Both use the system font. Every text run sets `TextStyle(localeList = ...)`: `zh-Hans` for simplified hanzi, `zh-Hant` for traditional hanzi, `en` for pinyin and English chrome, `zh-TW` when Bopomofo is shown, and the gloss language tag for glosses (`ja`, `ko`, `ar`, `hi`, `ru`, `kk`, `mn`, `el`, and the other language codes). Arabic layout is right to left; hanzi, pinyin, and Bopomofo stay left to right. No extra font licence is recorded because no font file was added. Bopomofo is generated in the app from the tone-marked pinyin.

The study lists are credited in [`ATTRIBUTION.txt`](../ATTRIBUTION.txt) and [`docs/provenance.md`](../docs/provenance.md):

- HSK 1.0 headwords and English glosses: Jonathan Waller, Tanos.co.uk, under the Creative Commons "BY" wording recorded there.
- HSK 2.0 and HSK 3.0 headwords: republished from the MIT transcriptions named in that attribution. The HSK 3.0 standard carries the ministry copyright notice.
- Glosses in all fourteen languages, and the HSK 3.0 grammar explainers, were written for this project and are CC BY 4.0.

The app does not download study data or fonts at runtime. Study files are copied from `data/` into the build, and that copy is not committed.
