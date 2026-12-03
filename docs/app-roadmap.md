# HSK study app roadmap

This is a plan only. It does not add application code, and it does not merge or release anything. Implementation starts when the owner says to implement it.

The app would be a Kotlin and Compose Multiplatform study tool for the lists already in this repository, following the draft native app on `app-dev` in [JLPT-study](https://github.com/squirelworks/JLPT-study/tree/app-dev/app/native) and tracking issue [JLPT-study #34](https://github.com/squirelworks/JLPT-study/issues/34). It works offline, with no account and no network.

GitHub work for this plan lives in the tracking issue [#32 HSK app](https://github.com/squirelworks/HSK-study/issues/32) and in milestones M0–M4. The issue list is at the end of this file.

## Product shape: separate app or shared engine

Two options. This plan recommends one. It does not decide for the owner.

**Option A — a separate HSK app in this repository (recommended).** The code lives under `app/`, next to `data/`, the same way the JLPT draft lives in JLPT-study. It is a close copy of that project: modules `shared`, `android` and `desktop`, Compose UI, study files bundled at build time, local settings, no `INTERNET` permission. The package and Play listing are HSK-only. HSK-specific work (three editions, characters, syllables, handwriting, grammar only on 3.0) stays in this repo. The shared module should be written so a library can be extracted later if the owner wants one.

**Option B — a shared engine used by both JLPT and HSK.** Parsers, settings, browse/flashcard UI and the Android/desktop shells move into a shared module or a small third repository. Each study repo keeps its data, branding, application id and store listing, or one combined app switches dataset. Less code to maintain in the long run, and behaviour stays aligned (for example the scrolling list header). It costs more coordination up front, and the JLPT app is still a draft on `app-dev`, not on `main`.

Recommendation: start with Option A in this repository, keep the seams clean, and revisit Option B after an HSK MVP exists. If the owner chooses B before implementation, M0 should extract the engine first instead of copying the project.

Related owner choices (name, application id, icon, Play listing) are listed under [What the owner decides](#what-the-owner-decides).

## What the data already supports

Main is `544150b`. Three editions sit side by side. Glosses and HSK 3.0 grammar explainers are complete in all fourteen languages. Validators and CI already run on every push. PDFs are generated outside the repository and are not committed. There is no app release and no tag.

| Edition | Path | Levels | Vocabulary rows | Other sections |
| --- | --- | --- | --- | --- |
| HSK 1.0 (pre-2009, Tanos) | `data/hsk1.0/` | Basic, Elementary, Intermediate, Advanced (`hsk1`–`hsk4`) | 1,034 / 2,021 / 2,202 / 3,571 (8,828) | `hanzi-by-grade/` (5,568 traditional characters, grades 1–9, no readings or glosses) |
| HSK 2.0 (2012 six-level) | `data/hsk2.0/` | L1–L6 | 150 / 152 / 302 / 600 / 1,300 / 2,500 (5,004 file rows) | None. No official character list or grammar syllabus was imported. |
| HSK 3.0 (GF 0025-2021) | `data/hsk3.0/` | L1–L6 and the combined L7–9 band | 500 / 772 / 973 / 1,000 / 1,071 / 1,140 / 5,636 (11,092) | Per-level characters (3,000), syllables (1,110), 572 grammar points, handwriting 300 / 400 / 500 by band (初等, 中等, 高等) |

The usual published HSK 2.0 totals are 150 / 150 / 300 / 600 / 1,300 / 2,500. The extra rows are in the files and should be kept: L2 lists 对 twice, L3 lists 花 and 只 twice. Each row has its own `no` and is a separate study entry.

`data/hsk3.0/manifest.json` already records edition, levels, section counts, handwriting bands, and the fourteen languages (code, folder, native name, direction, completeness). There is no repository-wide manifest yet that covers 1.0 and 2.0. M0 should add `data/manifest.json` (or extend a single top-level manifest) so the app does not hard-code edition layout.

Vocabulary files:

- HSK 3.0 and 2.0 headword files: `no,hanzi,traditional,pinyin,pos`. Language copies add `gloss`. HSK 2.0 `pos` is empty.
- HSK 1.0 headword file: `no,hanzi,pinyin,english` (Tanos English). Language copies use `no,hanzi,traditional,pinyin,pos,gloss`. The folder `traditional/` is the Tanos traditional-character list, not a fifteenth language. The app must not offer it in the language picker.
- The same `no` restarts at 1 in each level. Known/unknown keys must include edition, section and level, for example `hsk3.0/L1/vocabulary/1`.

Grammar (HSK 3.0 only) is JSON, with stable ids such as `hsk1-001`, a pattern, meaning, formation, notes, examples (`zh`, `pinyin`, `translation`) and related ids. Language copies follow the JLPT convention: same ids and non-explainer fields, translated meaning, notes and example translations. HSK 1.0 and 2.0 have no grammar syllabus (`docs/hsk10-grammar.md`, `docs/hsk20-grammar.md`). The app should hide Grammar on those editions rather than invent points.

One vocabulary gloss is uncertain in every language except Korean: HSK 3.0 L7–9 row 2751, 罗. The browse and detail views should mark that row.

The root `README.md` still describes the earlier recovery in places (documents-only, translations “not here yet”, open choices that are now settled). Implementation should update it when the app work starts. This plan is the source of truth until then.

## Architecture

Suggested layout, matching the JLPT draft:

```
app/
  README.md
  PRIVACY.md
  THIRD-PARTY.md
  native/          Gradle project (Kotlin DSL)
    shared/        parsers, settings, Compose UI
    android/       Android activity
    desktop/       desktop window
    licenses/      font licences
```

`shared` is the program. `android` and `desktop` only open a window and give the shared UI a way to read the bundled study files and to save settings. It is not a WebView.

Recommended starting stack, copied from the JLPT draft unless the owner says otherwise:

- Kotlin 2.2.x, Compose Multiplatform, JDK 17
- Android `minSdk` 24, `targetSdk` 36, `compileSdk` 37
- Suggested application id `com.squirelworks.hsk`, version `1.0.0`, starting name “HSK Study”
- No `INTERNET` permission, no analytics, no accounts, no ads
- Settings on desktop in `~/.hsk-study/settings.json`, and on Android in the app's private preferences
- Test release APKs signed with a committed debug keystore used only for sideload builds, not a Play upload key. Do not copy LanguageStudentDesk Play upload material, and do not generate a Play upload key. The owner may later choose to reuse the same *debug* certificate as the JLPT test APK so both test builds share an install lineage, or to use a new debug keystore for this app.

iPhone is out of scope until the owner asks for it. Desktop packaging can be configured, as in JLPT, and need not run in the ordinary test build.

## Data loading

Study files stay in `data/` and are not copied into git under `app/`. A Gradle `copyStudyData` task copies `data/manifest.json` (once it exists) and the edition trees `data/hsk1.0`, `data/hsk2.0` and `data/hsk3.0` into a gitignored generated resource directory, the same way JLPT copies `manifest.json`, `errata/` and `N5`–`N1`. The app reads those files as classpath resources.

Parsers should consume the CSV and grammar JSON as they are. A packed or database form is optional later if size or startup becomes a problem. If one is added, a script in `tools/` builds it, and it is generated and never committed, like the PDFs.

The lists plus fourteen language copies are not small, and the Noto fonts already dominate the JLPT test APK (about 125 MB). M0 should measure the bundled size. If the APK is too large, the first lever is a compact generated pack, not dropping languages from the source tree.

## Edition switcher

The current official syllabus is HSK 3.0, and that should be the default edition. The home screen (or a control always reachable from it) switches between HSK 1.0, HSK 2.0 and HSK 3.0. The choice is saved locally.

Changing edition updates the level list and the sections on offer:

- 1.0: Vocabulary, plus Hanzi by grade. Level labels should show both the Tanos name (Basic, Elementary, Intermediate, Advanced) and the folder (HSK 1–4).
- 2.0: Vocabulary only, levels 1–6.
- 3.0: Vocabulary, Characters, Syllables, Grammar, and Handwriting. Levels 1–6 and the 7–9 band.

Known/unknown marks do not carry across editions, because the lists are different syllabuses. Cumulative “this level and below” is the union of the chosen level and the easier ones in that edition, as in the JLPT app. Default order is the chosen level first, then easier levels, each in file order. An “easiest first” switch reverses that. Numbers are not renumbered; the level is shown next to the entry number (for example `L3 · 12`).

## Screens

1. **Language start page.** Each language in its own script. Default recommendation: English (the usual first language for this material; JLPT defaults to Japanese). The choice is saved and can be changed later. Incomplete languages are hidden; today all fourteen are complete.
2. **Home.** Edition switcher, then the levels for that edition, then the sections that exist for it.
3. **Browse list** for the current section. Filters All / Unknown / Known, “this level and below”, easiest-first, search, and a Flashcards action. Search, filters, the legend and the Flashcards control scroll away with the rows. Only the top bar stays pinned. This is the fix already made on the JLPT `app-dev` branch and must be the starting behaviour here.
4. **Detail.** Headword (simplified and traditional), pinyin, part of speech when present, gloss, and marks. Grammar detail shows pattern, meaning, formation, notes, examples and links to related points. Characters and syllables show the fields those files actually have.
5. **Flashcards.** Drawn from the current filtered list. Mark known or unknown; the mark persists.
6. **Settings.** Language, edition, cumulative default, easiest-first, theme, and a way to clear local marks.
7. **About / licence / privacy.** Attribution for Tanos, the HSK 2.0 and 3.0 headword sources, ministry notices, and this project’s CC BY 4.0 glosses and explainers. A short disclaimer that the official lists have no open ministry licence and are republished on the basis recorded in `ATTRIBUTION.txt` and `docs/provenance.md`. The uncertain L7–9 gloss is mentioned where it appears, not only in About.

## Gloss languages and RTL

The fourteen languages, from `data/hsk3.0/manifest.json`:

| Code | Folder | Name | Direction |
| --- | --- | --- | --- |
| en | english | English | ltr |
| ja | japanese | 日本語 | ltr |
| de | german | Deutsch | ltr |
| la | latin | Latina | ltr |
| zh-Hans | chinese | 中文 | ltr |
| zh-Hant | chinese-traditional | 繁體中文 | ltr |
| ko | korean | 한국어 | ltr |
| ru | russian | Русский | ltr |
| vi | vietnamese | Tiếng Việt | ltr |
| el | greek | Ελληνικά | ltr |
| hi | hindi | हिन्दी | ltr |
| ar | arabic | العربية | rtl |
| kk | kazakh | Қазақша | ltr |
| mn | mongolian | Монгол | ltr |

Arabic must set layout direction to RTL, use an Arabic-capable font, and keep Chinese headwords and pinyin left-to-right inside the row. Bundle Noto (or equivalent) coverage for Latin, CJK (simplified and traditional), Arabic, Devanagari, Cyrillic (Russian, Kazakh, Mongolian) and Greek, with licences in `app/THIRD-PARTY.md`. UI chrome can start in English; the study text follows the chosen gloss language.

## Known and unknown marks

Marks are stored only on the device, in the settings store, as a set of stable keys (`edition/level/section/no`, or the grammar id plus edition). There is no account and no sync. Uninstalling the app deletes them. Android backup may include them if the user has device backup on; the privacy policy should say so, as the JLPT draft does.

## Flashcards

M1 ships vocabulary flashcards for HSK 3.0: front is hanzi (and optionally pinyin), back is the gloss in the chosen language. The deck is the current list after filters. Later phases add characters and grammar, and all three editions. Spaced repetition is a later idea, not part of M1–M4.

## Grammar explainer browser

HSK 3.0 only. A list grouped by the data’s own group/category fields, plus a detail page with examples and related points. Language fallback, if a field is blank, should follow the JLPT rule: selected language, then English. Do not invent explainers for HSK 1.0 or 2.0.

## Hanzi and handwriting

- HSK 3.0 characters: per-level lists (`characters.csv`, `no,hanzi`). Offer “this level and below”.
- HSK 3.0 syllables: `syllable` plus example character.
- HSK 3.0 handwriting: one list, `band,no,hanzi`, with filters for 初等 / 中等 / 高等.
- HSK 1.0 hanzi-by-grade: grade, number, traditional character only. Present it as a reference list, not as a substitute for an HSK-level character syllabus.
- Stroke-order diagrams and audio are out of scope unless a licence-compatible source is found later.

## PDF links

The APK should not bundle generated PDFs. `tools/generate_pdfs.py` and `tools/make_release.py` already build them outside the repo, and they are not committed. This repository still has no document release. When language PDF releases exist, the About screen can show the GitHub Releases URL as copyable text. The app itself keeps no `INTERNET` permission. Opening a system browser is optional and not required for M4.

## Accessibility

TalkBack (and desktop screen-reader labels) on every control, including mark-known and flashcard face buttons. Dynamic type should not clip list rows or details. Contrast must hold in light and dark themes. Arabic RTL is part of this work, not an afterthought. Cumulative numbers and level labels should be read in a stable, understandable order. Follow the same bar as the JLPT draft, and keep the `accessibility` label on the issue.

## Privacy

The app is offline. No accounts, ads, analytics, crash reporting or tracking. No `INTERNET` permission. Settings and known/unknown marks stay on the device. Contact for the policy: brianhack@hackingcovfefe.com, the same address as the JLPT draft (`app/PRIVACY.md` on `app-dev`).

A policy file should be added under `app/PRIVACY.md` during M4 (or earlier if a store listing needs it). A stable public URL is required for Play and needs the owner: the file has to land on `main` (or GitHub Pages), which is a merge the owner has to approve.

## CI and test APKs

Mirror the JLPT workflow [`.github/workflows/app-apk.yml`](https://github.com/squirelworks/JLPT-study/blob/app-dev/.github/workflows/app-apk.yml):

- `workflow_dispatch` only for the APK job (not on push or schedule)
- Run `:shared:jvmTest`, then `:android:assembleRelease`
- Sign with the committed debug keystore, no secrets
- Upload `hsk-study-test-<short sha>.apk` as an artifact kept for 7 days
- Do not create a tag or a GitHub Release

A `workflow_dispatch` workflow can only be started once it exists on the default branch. After M0, the workflow file has to be on `main` before anyone can dispatch it; that merge still needs the owner’s word.

Existing data validators in `.github/workflows/ci.yml` stay as they are. App unit tests should run on pull requests that touch `app/` or the app workflow, without building PDFs and without a full Android assemble on every data-only change.

## Play Store, and what only the owner can provide

The Play route is last, in M4. Nothing about Play is started until the owner is ready. In particular:

- Only the owner creates or supplies a Play upload keystore. Agents must not generate one, and must not copy or reference LanguageStudentDesk Play upload secrets.
- Only the owner adds repository secrets (upload keystore, passwords, Play API service account) when they want a release workflow.
- Only the owner creates the Play Console listing, content rating, target audience, store graphics, short and full description, and the privacy-policy URL.
- The owner chooses the public app name and icon. “HSK Study” and `com.squirelworks.hsk` are suggestions.

A later Play-signed bundle workflow can follow the same shape as other squirelworks apps, but it is not part of the test APK workflow, and it must not be copied from LanguageStudentDesk’s private Play workflow or secrets.

## Phases

### M0 — Scaffold and build

Project skeleton, data manifest for all three editions, `copyStudyData`, empty Android and desktop shells, unit-test wiring, debug-keystore test APK workflow. No study screens yet. Measure APK or resource size.

### M1 — MVP: HSK 3.0 vocabulary browse and flashcards

Language picker (English is enough to ship the MVP, but loading the chosen language through the real folders is better if it is cheap), HSK 3.0 levels, vocabulary browse with All / Unknown / Known, “this level and below”, easiest-first, scrolling chrome, detail, local marks, and flashcards. One edition, vocabulary only.

### M2 — All editions and fourteen languages

Edition switcher, HSK 1.0 and 2.0 vocabulary (including the Tanos `traditional/` pitfall and the extra 2.0 rows), all fourteen gloss languages, RTL Arabic and fonts, search, and the uncertain L7–9 gloss mark.

### M3 — Grammar and hanzi

HSK 3.0 grammar browser, character and syllable lists, handwriting bands, HSK 1.0 hanzi-by-grade, and marks/flashcards for the new sections.

### M4 — Polish and Play

About, attribution, disclaimer, privacy file, accessibility pass, PDF release URL once it exists, test-APK polish. Play listing, upload key, secrets and a stable privacy URL wait on the owner. No store upload happens without an explicit owner instruction.

## What the owner decides

| Topic | Suggestion | Who acts |
| --- | --- | --- |
| Separate HSK app vs shared engine with JLPT | Option A, separate app, extract later if useful | Owner |
| Public app name | “HSK Study” | Owner |
| Application id | `com.squirelworks.hsk` | Owner |
| Icon | A new icon, not the JLPT mark | Owner |
| Default edition / default gloss language | HSK 3.0 / English | Owner may change |
| Test APK debug certificate | New committed debug keystore, or the same debug cert as the JLPT test APK | Owner may choose; no Play key is created |
| Privacy policy public URL | `app/PRIVACY.md` on `main`, or GitHub Pages | Owner must approve the merge or Pages site |
| Play upload key and repo secrets | None until the owner supplies them | Owner only |
| Store listing, graphics, rating, countries, price | — | Owner only |
| iOS | Not in M0–M4 | Owner, later |
| Merging this plan, and later merging app PRs | This PR stays open until the owner says to merge | Owner |

Implementation of the issues themselves waits for the owner to say that usage credits have reset and that work should start.

## Issue index

Tracking issue: [#32 HSK app](https://github.com/squirelworks/HSK-study/issues/32). Plan pull request: [#8](https://github.com/squirelworks/HSK-study/pull/8).

### M0 Scaffold
- [#9](https://github.com/squirelworks/HSK-study/issues/9) Decide: separate HSK app or shared engine with JLPT (`needs-owner`)
- [#10](https://github.com/squirelworks/HSK-study/issues/10) Add a repository-wide app manifest for HSK 1.0, 2.0 and 3.0
- [#11](https://github.com/squirelworks/HSK-study/issues/11) Scaffold the Kotlin/Compose Multiplatform project and bundle study data
- [#12](https://github.com/squirelworks/HSK-study/issues/12) Add app unit tests on pull requests and a workflow_dispatch test APK job

### M1 MVP
- [#13](https://github.com/squirelworks/HSK-study/issues/13) Parse and load HSK 3.0 vocabulary
- [#14](https://github.com/squirelworks/HSK-study/issues/14) Language start page and HSK 3.0 level home
- [#15](https://github.com/squirelworks/HSK-study/issues/15) Vocabulary browse and detail, with scrolling list chrome
- [#16](https://github.com/squirelworks/HSK-study/issues/16) Persist known and unknown marks on the device
- [#17](https://github.com/squirelworks/HSK-study/issues/17) Vocabulary flashcards for HSK 3.0

### M2 Editions and languages
- [#18](https://github.com/squirelworks/HSK-study/issues/18) Edition switcher and HSK 1.0 / 2.0 vocabulary
- [#19](https://github.com/squirelworks/HSK-study/issues/19) Fourteen-language gloss picker, fonts, and RTL Arabic
- [#20](https://github.com/squirelworks/HSK-study/issues/20) Search the current edition lists
- [#21](https://github.com/squirelworks/HSK-study/issues/21) Mark the uncertain HSK 3.0 L7–9 gloss for 罗

### M3 Grammar and hanzi
- [#22](https://github.com/squirelworks/HSK-study/issues/22) HSK 3.0 grammar explainer browser
- [#23](https://github.com/squirelworks/HSK-study/issues/23) HSK 3.0 character, syllable and handwriting lists
- [#24](https://github.com/squirelworks/HSK-study/issues/24) HSK 1.0 hanzi-by-grade reference list
- [#25](https://github.com/squirelworks/HSK-study/issues/25) Known marks and flashcards for grammar and characters

### M4 Polish and Play
- [#26](https://github.com/squirelworks/HSK-study/issues/26) About, attribution and disclaimer screens
- [#27](https://github.com/squirelworks/HSK-study/issues/27) Privacy policy file and a stable public URL (`needs-owner` for the public URL)
- [#28](https://github.com/squirelworks/HSK-study/issues/28) Accessibility pass
- [#29](https://github.com/squirelworks/HSK-study/issues/29) PDF release links on the About screen
- [#30](https://github.com/squirelworks/HSK-study/issues/30) Choose the app name, application id and icon (`needs-owner`)
- [#31](https://github.com/squirelworks/HSK-study/issues/31) Play Store listing, upload key and repository secrets (`needs-owner`)

