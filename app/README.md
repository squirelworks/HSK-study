# app

The native study app for the lists in [`data/`](../data). It is a Kotlin and Compose Multiplatform project: a shared module, plus a thin Android app and a thin desktop app (Linux, Windows, macOS). It is not a WebView. It works offline, with no account and no network.

The first launch asks for a gloss language. All fourteen complete languages are offered, each in its own script, with English preselected. Home switches HSK 1.0, 2.0 and 3.0 (3.0 is the default) and lists that edition’s levels. HSK 1.0 levels use the Tanos names. HSK 3.0 also offers grammar, characters, syllables and handwriting bands (初等 / 中等 / 高等, not L1–L6). HSK 1.0 offers hanzi by school grade, a traditional-character reference list rather than an HSK syllabus. HSK 2.0 offers an unofficial character list derived from the vocabulary. Browse, detail, marks and flashcards work on every section. Search, filters, the known legend, and Flashcards scroll away with the rows. Only the top bar stays pinned. Known marks stay on the device and do not cross editions. `traditional/` is not a language. Desktop packaging is configured and is not run from a normal build. There is no release and nothing is published to Play.

Home and Settings open About, Privacy, and References. About credits the lists the same way as `ATTRIBUTION.txt` and `docs/provenance.md`, including the uncertain gloss for 罗, and shows `https://github.com/squirelworks/HSK-study/releases` as text you can copy. PDFs are not published yet and are not inside the app. Privacy shows [`PRIVACY.md`](PRIVACY.md) from that file, not a second copy. A public URL for the policy is still issue #27 and is not set up here. References lists linked-only sources from `data/references.json` and opens each one in the system browser. The app still requests no INTERNET permission. Android declares a `<queries>` block so a browser can handle `http` and `https` view intents.

Settings can show readings as pinyin, Bopomofo, or both. Bopomofo is generated from the tone-marked pinyin with the syllable table in `tools/bopomofo.py` and `Bopomofo.kt`. No Bopomofo font file is bundled; the reading uses the system font with a `zh-TW` locale when Zhuyin is on.

The application id `com.squirelworks.hsk`, the name “HSK Study”, and the launcher icon are the suggestions from the roadmap. Issue #30 is still the owner’s choice. The icon is a placeholder.

## Layout

```
app/native/          Gradle project (Kotlin DSL)
  shared/            vocabulary loader, marks, and Compose UI
  android/           Android activity
  desktop/           desktop window
```

`shared` is the program. `android` and `desktop` only open a window and hand the shared UI a place to read the study files.

## Data

The study files stay in [`data/`](../data). They are not copied into git. The `copyStudyData` task copies `manifest.json`, `references.json`, `hanzi/`, `hsk1.0/`, `hsk2.0/`, and `hsk3.0/`, plus `app/PRIVACY.md`, into `shared/build/generated/hsk-data`, which is gitignored, and the app reads those files as classpath resources. From `app/native` that directory is `../../data`.

Character lists stay a hanzi column. Readings, a traditional form when it differs, and a short meaning live once in [`data/hanzi/`](../data/hanzi). The meaning follows the selected gloss language. Search matches the reading and the meaning. Bopomofo still follows the reading setting.

`data/manifest.json` is the repository-wide manifest: three editions, their levels and sections, entry counts, and the fourteen languages. Arabic is `rtl`. HSK 1.0 `vocabulary/traditional/` is the Tanos traditional-character list, not a language. HSK 2.0 level 2 stays at 152 rows and level 3 at 302.

Fonts are not bundled. Android and desktop draw with the system font and set `TextStyle(localeList = ...)` on every text run: `zh-Hans`, `zh-Hant`, `en` for pinyin and chrome, `zh-TW` when Bopomofo is shown, and the gloss language, including Arabic, Hindi, Cyrillic (`ru`, `kk`, `mn`) and Greek. Arabic layout is right to left. Hanzi and pinyin stay left to right. See [`THIRD-PARTY.md`](THIRD-PARTY.md).

HSK 3.0 L7–9 row 2751, 罗, is flagged in `data/manifest.json` as an uncertain gloss in every language except Korean. The list and the detail screen show that note. The gloss text is left as written.

Flashcards: the front is the simplified hanzi. The reading is on the back, together with the traditional form, the part of speech, and the gloss. The reading follows the pinyin / Bopomofo / both setting. Tap the card to flip. Known and unknown use the same marks as the list. The deck is the filtered list at the moment Flashcards was opened.

List rows, settings, flashcards, and the level screen scroll, and buttons are at least 48 dp tall, so a large system font does not pin the primary actions off the screen. Number badges expose a stable description such as “Level L3, number 12”.

## Build

JDK 17 or newer. The Android module also needs an Android SDK (compile SDK 37, minimum 24, target 36). Desktop compilation and the unit tests do not need the SDK to run, but configuring the project does, because the Android plugin is applied.

```bash
cd app/native
./gradlew :shared:jvmTest
./gradlew :desktop:run
```

`:desktop:run` opens the app on this computer. `packageDistributionForCurrentOS` is set up for a dmg, msi, or deb and is not part of the commands above. Do not commit anything under `build/`, and do not commit the APK.

### Android test APK

The release build is signed with the committed debug keystore at `app/native/android/debug.keystore` (`storePassword` `android`, `keyAlias` `androiddebugkey`, `keyPassword` `android`). The file is a byte-for-byte copy of the JLPT app-dev debug keystore, which is the shared LanguageStudentDesk debug key, so a test build can be installed over another build signed with that key. It is not a Play upload key. The application id is `com.squirelworks.hsk` and `versionName` is `1.0.0`. Minify is off. The source manifest requests no permissions. It does declare `<queries>` for `http` and `https` VIEW intents so References can open the system browser on Android 11 and newer. That is not a permission. Packaging adds AndroidX's signature-level `com.squirelworks.hsk.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (pulled in with Activity Compose). The APK does not request INTERNET.

```bash
cd app/native
./gradlew :android:assembleRelease
```

The APK is `app/native/android/build/outputs/apk/release/`. That directory is gitignored.

A local `assembleRelease` was checked with `apksigner verify --print-certs` and `aapt dump badging`. The signing certificate SHA-256 is `cdec9f5cd92ed1608c0c9457699a25ad2101bd1e52accd11197beaf672ddb369`. The package is `com.squirelworks.hsk`, `versionName` is `1.0.0`, and `minSdk` is 24. Bundled study data (the generated resource directory, 384 files, before APK compression) is 25,886,123 bytes, about 24.7 MiB. The release APK is 18,775,211 bytes, about 17.9 MiB. Fonts are not in that size. The study files (`manifest.json` and the three edition trees) are inside the APK. It has not been installed or launched on a device or an emulator.

GitHub Actions workflow [`.github/workflows/app-apk.yml`](../.github/workflows/app-apk.yml) builds the same APK when someone starts it by hand (`workflow_dispatch` only: Actions → HSK study test APK → Run workflow). It does not run on push, pull request, or a schedule. It runs the unit tests, then `assembleRelease`, names the file `hsk-study-test-<short sha>.apk`, prints the SHA-256 in the job summary, and uploads the APK as an artifact kept for 7 days. It does not create a release and it uses no secrets. A `workflow_dispatch` workflow can be started only after this file is on the default branch.

Pull requests that touch `app/` or the app workflows run `:shared:jvmTest` from [`.github/workflows/app.yml`](../.github/workflows/app.yml). Data-only pull requests stay on the validators in `ci.yml`.

Settings and known marks are saved on desktop in `~/.hsk-study/settings.json`, and on Android in the app's private preferences (`hsk-study`). Changing the gloss language does not clear marks. Settings can clear every mark after confirmation. Keys look like `hsk3.0/L1/vocabulary/1`, so an HSK 3.0 mark is not an HSK 2.0 mark.

Privacy is [`PRIVACY.md`](PRIVACY.md). The app shows that file. A public URL for it is still issue #27 and needs the owner.

## Later milestones

The application name, id, and icon (#30), the Play listing (#31), and Thai and Indonesian (#35) are still the owner’s. See [`docs/app-roadmap.md`](../docs/app-roadmap.md).
