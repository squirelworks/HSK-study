# Third-party notices

No third-party fonts are bundled. On Android the app uses the system font and sets a locale on each Chinese run (`zh-Hans` for simplified, `zh-Hant` for traditional, and the gloss language on gloss text) so Han characters stay in Chinese forms. Desktop uses the system font as well. Bundled Noto files, if they are added, belong with issue #19.

The study lists are credited in [`ATTRIBUTION.txt`](../ATTRIBUTION.txt) and [`docs/provenance.md`](../docs/provenance.md):

- HSK 1.0 headwords and English glosses: Jonathan Waller, Tanos.co.uk, under the Creative Commons "BY" wording recorded there.
- HSK 2.0 and HSK 3.0 headwords: republished from the MIT transcriptions named in that attribution. The HSK 3.0 standard carries the ministry copyright notice.
- Glosses in all fourteen languages, and the HSK 3.0 grammar explainers, were written for this project and are CC BY 4.0.

The app does not download study data or fonts at runtime. Study files are copied from `data/` into the build, and that copy is not committed.
