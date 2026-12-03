# Archive inventory

Recovered on 2026-12-02 from the Internet Archive's Wayback Machine.

## Seed

The crawl started from the capture supplied for this recovery, which is also the latest status-200 capture of that URL:

<https://web.archive.org/web/20260123192754/https://www.tanos.co.uk/hsk/hsk-advanced/>

Raw body (no Wayback banner): <https://web.archive.org/web/20260123192754id_/https://www.tanos.co.uk/hsk/hsk-advanced/>

That page is "HSK - Advanced Resources". It links the HSK 4 simplified and traditional lists, and the left navigation links the sibling bands (Basic, Elementary, Intermediate), Skills, Extras, the level checker and Feedback. Those links were followed. For every page, the capture used is the latest status-200 body that actually contains the page, preferring the same era as this seed (2025–2026) and falling back only when a newer body is empty or cut off.

## How the list was made

CDX prefix query, status 200:

`https://web.archive.org/cdx/search/cdx?url=www.tanos.co.uk/hsk&matchType=prefix&filter=statuscode:200&collapse=urlkey`

That returned 121 distinct URLs. The same paths without `www` are folded into `www.tanos.co.uk` by CDX. A query written as `tanos.co.uk/hsk*` (with an asterisk) returned an empty list; the prefix match without the asterisk is the one that found the section. For each content URL, a second query with `limit=-6` returned the six latest status-200 captures (`timestamp`, `original`, `mimetype`, `statuscode`, `digest`, `length`).

Some CDX calls came back HTTP 503 with the Internet Archive page titled "Temporarily Offline". Those calls were retried with pauses of a few seconds, doubling up to about a minute. The retries succeeded. Every capture cited here was then fetched.

The body that was read is the raw form, `https://web.archive.org/web/<timestamp>id_/<url>`. A few of those responses were gzip; they were decompressed before parsing. "View" links below omit `id_`.

A newer capture was rejected when the raw body had no list: digest `K4QYYMLLNE` is a UTF-8 BOM only (checked on the hanzi index, the hanzi list, the writing page and the level-checker index), and the level-checker quiz stubs stop in the HTML head before a title. The CDX `length` field is not the raw size (the empty hanzi-list capture is reported as a few hundred bytes and the raw body is 3 bytes), so completeness was judged from the body.

`data/sources.json` is the same inventory in JSON, including digests and the full fallback records. This file is the reading copy.

## What the site had

The latest HSK index ([2026-09-27](https://web.archive.org/web/20260927074449id_/https://www.tanos.co.uk/hsk/)) still calls the section the Hanyu Shuiping Kaoshi and offers Elementary, Intermediate and Advanced, plus skills. The left navigation, on that capture and on the seed, is:

- Basic (Old. Was HSK 1) — `/hsk/hsk-basic/`
- Elementary (HSK 2) — `/hsk/hsk-elementary/`
- Intermediate (HSK 3) — `/hsk/hsk-intermediate/`
- Advanced (HSK 4) — `/hsk/hsk-advanced/`

The about page ([2026-02-08](https://web.archive.org/web/20260208024517id_/https://www.tanos.co.uk/hsk/abouthsk/)) says the exam is offered at Elementary, Intermediate and Advanced, and that Basic had been removed. Its table of test content is the large pre-2010 style totals (vocabulary 3052 / 5257 / 8840), not the six-level totals 150 / 300 / 600 / 1200 / 2500 / 5000, and not a nine-level HSK 3.0 syllabus.

Vocabulary downloads exist for HSK 1–4 only, simplified and traditional. CDX for `/hsk/skills/vocab/hsk5/simp` is HTTP 404 and nothing else. There is no status-200 HSK 5–9 list. There is no PDF under the `/hsk/` prefix, and an `audio/mpeg` filter returned no rows. Page titles still say "Free vocabulary lists and MP3 sound files"; the level pages that were read do not link to an audio file.

So the edition the site last had is Waller's four-band HSK (Basic / Elementary / Intermediate / Advanced, numbered HSK 1–4 on the lists). It is not the 2010 six-level HSK and not HSK 3.0.

## Captures

Timestamps are `YYYYMMDDHHMMSS`. "Rejected_newer" means a later status-200 capture was empty or truncated, and the timestamp in the third column is the one that was read. Fallback timestamps are the other recent status-200 captures from the six-capture CDX window, newest first, not an exhaustive history of the URL.

| Original | Kind | Capture used | Wayback | Data file | Other recent captures |
| --- | --- | --- | --- | --- | --- |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk1/simp/csv/` | vocabulary-csv | 20251110192807 | [view](https://web.archive.org/web/20251110192807/https://www.tanos.co.uk/hsk/skills/vocab/hsk1/simp/csv/) | data/hsk1/vocabulary/vocabulary.csv | 20250817014105 (fallback), 20250120115128 (fallback), 20240518161745 (fallback), 20231120123525 (fallback), 20220626163705 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk1/trad/csv/` | vocabulary-csv | 20251110195829 | [view](https://web.archive.org/web/20251110195829/https://www.tanos.co.uk/hsk/skills/vocab/hsk1/trad/csv/) | data/hsk1/vocabulary/traditional/vocabulary.csv | 20250817103104 (fallback), 20250213024421 (fallback), 20240518165326 (fallback), 20231123121955 (fallback), 20220626163708 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk2/simp/csv/` | vocabulary-csv | 20250817021210 | [view](https://web.archive.org/web/20250817021210/https://www.tanos.co.uk/hsk/skills/vocab/hsk2/simp/csv/) | data/hsk2/vocabulary/vocabulary.csv | 20231225163907 (fallback), 20220626163707 (fallback), 20200223102519 (fallback), 20200124054111 (fallback), 20191225031958 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk2/trad/csv/` | vocabulary-csv | 20250817015229 | [view](https://web.archive.org/web/20250817015229/https://www.tanos.co.uk/hsk/skills/vocab/hsk2/trad/csv/) | data/hsk2/vocabulary/traditional/vocabulary.csv | 20240518160758 (fallback), 20231120174434 (fallback), 20220626163706 (fallback), 20200223102931 (fallback), 20200124053817 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk3/simp/csv/` | vocabulary-csv | 20250817132734 | [view](https://web.archive.org/web/20250817132734/https://www.tanos.co.uk/hsk/skills/vocab/hsk3/simp/csv/) | data/hsk3/vocabulary/vocabulary.csv | 20240910045606 (fallback), 20231225144934 (fallback), 20220626163710 (fallback), 20200223105024 (fallback), 20200124052122 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk3/trad/csv/` | vocabulary-csv | 20250817015212 | [view](https://web.archive.org/web/20250817015212/https://www.tanos.co.uk/hsk/skills/vocab/hsk3/trad/csv/) | data/hsk3/vocabulary/traditional/vocabulary.csv | 20240910051812 (fallback), 20231120115617 (fallback), 20220626163706 (fallback), 20200124185301 (fallback), 20191125144034 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk4/simp/csv/` | vocabulary-csv | 20260618050202 | [view](https://web.archive.org/web/20260618050202/https://www.tanos.co.uk/hsk/skills/vocab/hsk4/simp/csv/) | data/hsk4/vocabulary/vocabulary.csv | 20260208020645 (fallback), 20250817013230 (fallback), 20240910041843 (fallback), 20240518165850 (fallback), 20231120143204 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk4/trad/csv/` | vocabulary-csv | 20260208024416 | [view](https://web.archive.org/web/20260208024416/https://www.tanos.co.uk/hsk/skills/vocab/hsk4/trad/csv/) | data/hsk4/vocabulary/traditional/vocabulary.csv | 20250817014143 (fallback), 20240910044619 (fallback), 20231224132202 (fallback), 20220626163707 (fallback), 20200124190000 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/hanzi/hanzilist/` | hanzi-by-grade | 20211223065250 | [view](https://web.archive.org/web/20211223065250/https://www.tanos.co.uk/hsk/skills/hanzi/hanzilist/) | data/hanzi-by-grade/hanzi.csv | 20231128195759 (rejected_newer), 20210420023026 (fallback), 20210413165649 (fallback), 20200223104544 (fallback), 20200124053547 (fallback) |
| `https://www.tanos.co.uk/hsk/` | section-index | 20260927074449 | [view](https://web.archive.org/web/20260927074449/https://www.tanos.co.uk/hsk/) |  | 20260311214046 (fallback), 20260219044117 (fallback), 20251117001056 (fallback), 20250827105408 (fallback), 20250612113132 (fallback) |
| `https://www.tanos.co.uk/hsk/abouthsk/` | about | 20260208024517 | [view](https://web.archive.org/web/20260208024517/https://www.tanos.co.uk/hsk/abouthsk/) |  | 20260208024437 (fallback), 20240710100551 (fallback), 20240421183132 (fallback), 20231128202149 (fallback), 20220626163645 (fallback) |
| `https://www.tanos.co.uk/hsk/extras/` | extras | 20260208012818 | [view](https://web.archive.org/web/20260208012818/https://www.tanos.co.uk/hsk/extras/) |  | 20250512060725 (fallback), 20240621022642 (fallback), 20231128203842 (fallback), 20220626163645 (fallback), 20210515183753 (fallback) |
| `https://www.tanos.co.uk/hsk/feedback/` | feedback | 20260208024529 | [view](https://web.archive.org/web/20260208024529/https://www.tanos.co.uk/hsk/feedback/) |  | 20260208024406 (fallback), 20240621020004 (fallback), 20231128201336 (fallback), 20220626163645 (fallback), 20210515181241 (fallback) |
| `https://www.tanos.co.uk/hsk/hsk-advanced/` | level-page | 20260123192754 | [view](https://web.archive.org/web/20260123192754/https://www.tanos.co.uk/hsk/hsk-advanced/) |  | 20250512050552 (fallback), 20240518165810 (fallback), 20231128193809 (fallback), 20220626163646 (fallback), 20210515173711 (fallback) |
| `https://www.tanos.co.uk/hsk/hsk-basic/` | level-page | 20260208013049 | [view](https://web.archive.org/web/20260208013049/https://www.tanos.co.uk/hsk/hsk-basic/) |  | 20251017083130 (fallback), 20240621022716 (fallback), 20231128203920 (fallback), 20220626163646 (fallback), 20210923130307 (fallback) |
| `https://www.tanos.co.uk/hsk/hsk-elementary/` | level-page | 20260208024636 | [view](https://web.archive.org/web/20260208024636/https://www.tanos.co.uk/hsk/hsk-elementary/) |  | 20250809161026 (fallback), 20240421173134 (fallback), 20231128192402 (fallback), 20220626163909 (fallback), 20220626163645 (fallback) |
| `https://www.tanos.co.uk/hsk/hsk-intermediate/` | level-page | 20260208005814 | [view](https://web.archive.org/web/20260208005814/https://www.tanos.co.uk/hsk/hsk-intermediate/) |  | 20250512045618 (fallback), 20240421164430 (fallback), 20231128183916 (fallback), 20220626163645 (fallback), 20211025154531 (fallback) |
| `https://www.tanos.co.uk/hsk/levelcheck/` | level-checker | 20210923104833 | [view](https://web.archive.org/web/20210923104833/https://www.tanos.co.uk/hsk/levelcheck/) |  | 20250512044432 (rejected_newer), 20231128183639 (rejected_newer), 20200501195905 (fallback), 20200223105006 (fallback), 20200124051848 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/` | skills-index | 20260208024446 | [view](https://web.archive.org/web/20260208024446/https://www.tanos.co.uk/hsk/skills/) |  | 20260208013900 (fallback), 20240421173055 (fallback), 20231128192244 (fallback), 20220626163645 (fallback), 20210515172302 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/grammar/` | grammar-links | 20251017073542 | [view](https://web.archive.org/web/20251017073542/https://www.tanos.co.uk/hsk/skills/grammar/) |  | 20240518165738 (fallback), 20231128193658 (fallback), 20220626163645 (fallback), 20210515173632 (fallback), 20200702071611 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/hanzi/` | hanzi-index | 20220626163645 | [view](https://web.archive.org/web/20220626163645/https://www.tanos.co.uk/hsk/skills/hanzi/) |  | 20250512053706 (rejected_newer), 20231128195554 (rejected_newer), 20210923121519 (fallback), 20200701025943 (fallback), 20200501203114 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/hanzi/flashcardmaker/` | tool-page | 20211025174011 | [view](https://web.archive.org/web/20211025174011/https://www.tanos.co.uk/hsk/skills/hanzi/flashcardmaker/) |  | 20200223104352 (fallback), 20200124052118 (fallback), 20191225025643 (fallback), 20191124231951 (fallback), 20190927014442 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/hanzi/hanziquiz/` | tool-page | 20211025165303 | [view](https://web.archive.org/web/20211025165303/https://www.tanos.co.uk/hsk/skills/hanzi/hanziquiz/) |  | 20200124141657 (fallback), 20191125093748 (fallback), 20181118113149 (fallback), 20160823084938 (fallback), 20160616151254 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/listening/` | listening-links | 20260208010733 | [view](https://web.archive.org/web/20260208010733/https://www.tanos.co.uk/hsk/skills/listening/) |  | 20250512051417 (fallback), 20240518161238 (fallback), 20231128185658 (fallback), 20220626163645 (fallback), 20211207021421 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/reading/` | reading-links | 20260208012749 | [view](https://web.archive.org/web/20260208012749/https://www.tanos.co.uk/hsk/skills/reading/) |  | 20250512054118 (fallback), 20240621020531 (fallback), 20231128201915 (fallback), 20220626163646 (fallback), 20210515181814 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/speaking/` | speaking-links | 20250915162219 | [view](https://web.archive.org/web/20250915162219/https://www.tanos.co.uk/hsk/skills/speaking/) |  | 20240421180939 (fallback), 20231128200142 (fallback), 20220626163646 (fallback), 20211207032139 (fallback), 20200701025958 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/writing/` | writing-links | 20220626163646 | [view](https://web.archive.org/web/20220626163646/https://www.tanos.co.uk/hsk/skills/writing/) |  | 20260516050913 (rejected_newer), 20250512051135 (rejected_newer), 20231128192829 (rejected_newer), 20210923114830 (fallback), 20200701030009 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/vocab/` | vocabulary-index | 20250817010039 | [view](https://web.archive.org/web/20250817010039/https://www.tanos.co.uk/hsk/skills/vocab/) |  | 20250710081317 (fallback), 20240421182225 (fallback), 20231128201254 (fallback), 20231120114749 (fallback), 20220626163646 (fallback) |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/` | product-page | 20110722025845 | [view](https://web.archive.org/web/20110722025845/https://www.tanos.co.uk/hsk/vocabulary-builders/) |  | 20110616154228 (fallback), 20101230012258 (fallback), 20101113201518 (fallback), 20100421024507 (fallback) |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/faq/` | product-page | 20110722071628 | [view](https://web.archive.org/web/20110722071628/https://www.tanos.co.uk/hsk/vocabulary-builders/faq/) |  | — |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/list/` | product-page | 20110722071652 | [view](https://web.archive.org/web/20110722071652/https://www.tanos.co.uk/hsk/vocabulary-builders/list/) |  | — |
| `https://www.tanos.co.uk/sitemap/` | sitemap | 20260228032217 | [view](https://web.archive.org/web/20260228032217/https://www.tanos.co.uk/sitemap/) |  | 20260208024510 (fallback), 20251116043526 (fallback), 20251001093715 (fallback), 20250930025224 (fallback), 20250827053140 (fallback) |
| `https://www.tanos.co.uk/jlpt/sharing/` | licence | 20260809155544 | [view](https://web.archive.org/web/20260809155544/https://www.tanos.co.uk/jlpt/sharing/) |  | 20251114165345 (fallback), 20250922134058 (fallback), 20250816092203 (fallback), 20250716122253 (fallback), 20250405063255 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk1/simp/` | vocabulary-html | 20251203201451 | [view](https://web.archive.org/web/20251203201451/https://www.tanos.co.uk/hsk/skills/vocab/hsk1/simp/) |  | 20250823185806 (fallback), 20250812180728 (fallback), 20250327172100 (fallback), 20250303191542 (fallback), 20240810203943 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk1/trad/` | vocabulary-html | 20250824124225 | [view](https://web.archive.org/web/20250824124225/https://www.tanos.co.uk/hsk/skills/vocab/hsk1/trad/) |  | 20240910051424 (fallback), 20220626163631 (fallback), 20200223104409 (fallback), 20200124052443 (fallback), 20191225032906 (fallback) |
| `https://www.tanos.co.uk/hsk/levelcheck/vocab/hsk1/` | level-checker-quiz | 20200223105012 | [view](https://web.archive.org/web/20200223105012/https://www.tanos.co.uk/hsk/levelcheck/vocab/hsk1/) |  | 20220620082746 (rejected_newer), 20200124053142 (fallback), 20191225033132 (fallback), 20191124214746 (fallback), 20190927051749 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk2/simp/` | vocabulary-html | 20241111234359 | [view](https://web.archive.org/web/20241111234359/https://www.tanos.co.uk/hsk/skills/vocab/hsk2/simp/) |  | 20240518165644 (fallback), 20220626163708 (fallback), 20200223103312 (fallback), 20200124054718 (fallback), 20191225025844 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk2/trad/` | vocabulary-html | 20250428160402 | [view](https://web.archive.org/web/20250428160402/https://www.tanos.co.uk/hsk/skills/vocab/hsk2/trad/) |  | 20240810202207 (fallback), 20220626163706 (fallback), 20200223103323 (fallback), 20200124055536 (fallback), 20191225030144 (fallback) |
| `https://www.tanos.co.uk/hsk/levelcheck/vocab/hsk2/` | level-checker-quiz | 20200223102926 | [view](https://web.archive.org/web/20200223102926/https://www.tanos.co.uk/hsk/levelcheck/vocab/hsk2/) |  | 20240910050206 (rejected_newer), 20200124055016 (fallback), 20191225030358 (fallback), 20191124223834 (fallback), 20190927031008 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk3/simp/` | vocabulary-html | 20250512053440 | [view](https://web.archive.org/web/20250512053440/https://www.tanos.co.uk/hsk/skills/vocab/hsk3/simp/) |  | 20240518161903 (fallback), 20220626163707 (fallback), 20200223102840 (fallback), 20200124054419 (fallback), 20191225024050 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk3/trad/` | vocabulary-html | 20250213024804 | [view](https://web.archive.org/web/20250213024804/https://www.tanos.co.uk/hsk/skills/vocab/hsk3/trad/) |  | 20240518165441 (fallback), 20220626163709 (fallback), 20200223105651 (fallback), 20200124052020 (fallback), 20191225030242 (fallback) |
| `https://www.tanos.co.uk/hsk/levelcheck/vocab/hsk3/` | level-checker-quiz | 20200223103920 | [view](https://web.archive.org/web/20200223103920/https://www.tanos.co.uk/hsk/levelcheck/vocab/hsk3/) |  | 20240518153008 (rejected_newer), 20200124053148 (fallback), 20191225032100 (fallback), 20191124215243 (fallback), 20190927023449 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk4/simp/` | vocabulary-html | 20260208024536 | [view](https://web.archive.org/web/20260208024536/https://www.tanos.co.uk/hsk/skills/vocab/hsk4/simp/) |  | 20250622062103 (fallback), 20241011095156 (fallback), 20220626163706 (fallback), 20200223103423 (fallback), 20200124051857 (fallback) |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk4/trad/` | vocabulary-html | 20260208010509 | [view](https://web.archive.org/web/20260208010509/https://www.tanos.co.uk/hsk/skills/vocab/hsk4/trad/) |  | 20250512051311 (fallback), 20240518161041 (fallback), 20220611184404 (fallback), 20200124184959 (fallback), 20191125144040 (fallback) |
| `https://www.tanos.co.uk/hsk/levelcheck/vocab/hsk4/` | level-checker-quiz | 20200223105238 | [view](https://web.archive.org/web/20200223105238/https://www.tanos.co.uk/hsk/levelcheck/vocab/hsk4/) |  | 20260208013928 (rejected_newer), 20250428150708 (rejected_newer), 20240621003912 (rejected_newer), 20200124053015 (fallback), 20191225022849 (fallback) |
| https://www.tanos.co.uk/hsk/skills/vocab/vocabbubble/vocabbubble-chinese.zip | historical zip, not used | 20110722163548 | [wayback](https://web.archive.org/web/20110722163548/http://www.tanos.co.uk/hsk/skills/vocab/vocabbubble/vocabbubble-chinese.zip) | Older than the CSV downloads. One status-200 capture, 2011-07-22. The zip contai |

## Not parsed

- Level checker and its vocabulary quizzes: the last full pages are 2021-09-23 (the index) and 2020-02-23 (the quizzes). Later captures are the truncated ones above. They are interactive checkers, not the published lists.
- Hanzi and grammar checker URLs are linked from the 2021 level-checker page. A CDX prefix search of `/hsk/levelcheck/hanzi` returned no rows. The grammar-checker query returned no rows after a 503 and a retry. On the 2026 level pages those links are inside HTML comments.
- Grammar, listening, reading, speaking, writing and extras are link pages. Writing's "Hanzi pad" and the hanzi flashcard maker and quiz are tools, not word lists. Their later index captures are empty, so the 2021–2022 captures were read.
- `/hsk/vocabulary-builders/` product pages, last captured in July 2011. Not extracted.
- `vocabbubble-chinese.zip`, one capture, 2011-07-22. Older lists plus a Windows executable. Not used for `data/`. See the provenance.
