# Archive inventory

Inventory of Jonathan Waller's HSK pages on Tanos.co.uk as held by the Internet Archive Wayback Machine. The machine-readable copy, including every distinct HTTP 200 digest as a fallback, is [`data/sources.json`](../data/sources.json).

## How this was collected

Queried `https://web.archive.org/cdx/search/cdx` with `url=www.tanos.co.uk/hsk`, `matchType=prefix`, fields `timestamp,original,mimetype,statuscode,digest,length`, paged with `showResumeKey` and `limit=2000`. The same prefix was checked for the bare host `tanos.co.uk`. The availability API (`https://archive.org/wayback/available`) was used for the HSK root, the sitemap, the JLPT sharing page, and for level-check URLs that the CDX prefix does not contain.

CDX rows: 3543. HTTP 200 rows: 2565. Normalized URLs from the prefix: 170. Retrieved 2026-12-02.

The first CDX calls timed out or returned HTTP 503. The same query succeeded after waits of about 8, 16 and 32 seconds. The Wayback homepage itself answered HTTP 200. This run did not finish on a Temporarily Offline page.

A capture counts as good when CDX records HTTP 200. For the lists, the raw body was also fetched with the `id_` form (`/web/<timestamp>id_/<url>`), which omits the Wayback banner. A latest HTTP 200 whose raw body was empty (a UTF-8 BOM and nothing else) was treated as incomplete, and the next capture whose body still contained the page was used. That fallback is named in the table below and in [`provenance.md`](provenance.md).

## Edition on the site

The latest capture of `https://www.tanos.co.uk/hsk/` is **2026-09-27 07:44:49 UTC**.
Its left-hand navigation is Basic (Old. Was HSK 1), Elementary (HSK 2), Intermediate (HSK 3), Advanced (HSK 4), plus Skills, Extras, a level checker and feedback. The footer says Updated: November 21, 2010.

The latest capture of the about page is **2026-02-08 02:45:17 UTC**. It says: "The HSK is offered at three levels; Elementary, Intermediate and Advanced. Previously the exam had a Basic level, but this has been removed." The HSK 1 (Basic) vocabulary lists were still published, and the navigation still links to them.

The vocabulary URLs stop at HSK 4. `.../vocab/hsk5/simp` and `.../vocab/hsk6/simp` exist in the index only as HTTP 404 (last captures in 2016). There is no HSK 7, 8 or 9 vocabulary URL. There is no HSK 3.0 section. The hanzi grades 1–9 are a separate list; the list page's description is "List of hanzi. Sorted by grade. This is not divided by HSK level."

The about page's test-content table gives hanzi and vocabulary figures for Elementary, Intermediate and Advanced (1603 / 3052, 2194 / 5257, 2865 / 8840). Those figures are what that page prints. They describe the exam on that page. `python3 tools/validate_csv.py` prints the row counts of the files in this repository.

## Lists

| URL | Latest HTTP 200 | Used for the data | Raw URL of the capture used |
| --- | --- | --- | --- |
| `https://www.tanos.co.uk/hsk/skills/hanzi/hanzilist/` | 2023-11-28 19:57:59 UTC | 2021-12-23 06:52:50 UTC | https://web.archive.org/web/20211223065250id_/http://www.tanos.co.uk/hsk/skills/hanzi/hanzilist/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk1/simp/csv/` | 2025-11-10 19:28:07 UTC | 2025-11-10 19:28:07 UTC | https://web.archive.org/web/20251110192807id_/http://www.tanos.co.uk/hsk/skills/vocab/hsk1/simp/csv/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk1/trad/csv/` | 2025-11-10 19:58:29 UTC | 2025-11-10 19:58:29 UTC | https://web.archive.org/web/20251110195829id_/http://www.tanos.co.uk/hsk/skills/vocab/hsk1/trad/csv/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk2/simp/csv/` | 2025-08-17 02:12:10 UTC | 2025-08-17 02:12:10 UTC | https://web.archive.org/web/20250817021210id_/http://www.tanos.co.uk/hsk/skills/vocab/hsk2/simp/csv/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk2/trad/csv/` | 2025-08-17 01:52:29 UTC | 2025-08-17 01:52:29 UTC | https://web.archive.org/web/20250817015229id_/http://www.tanos.co.uk/hsk/skills/vocab/hsk2/trad/csv/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk3/simp/csv/` | 2025-08-17 13:27:34 UTC | 2025-08-17 13:27:34 UTC | https://web.archive.org/web/20250817132734id_/http://www.tanos.co.uk/hsk/skills/vocab/hsk3/simp/csv/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk3/trad/csv/` | 2025-08-17 01:52:12 UTC | 2025-08-17 01:52:12 UTC | https://web.archive.org/web/20250817015212id_/http://www.tanos.co.uk/hsk/skills/vocab/hsk3/trad/csv/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk4/simp/csv/` | 2026-06-18 05:02:02 UTC | 2026-06-18 05:02:02 UTC | https://web.archive.org/web/20260618050202id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk4/simp/csv/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk4/trad/csv/` | 2026-02-08 02:44:16 UTC | 2026-02-08 02:44:16 UTC | https://web.archive.org/web/20260208024416id_/https://www.tanos.co.uk/hsk/skills/vocab/hsk4/trad/csv/ |

Each vocabulary file was read from the CSV URL. The HTML table at the sibling URL was checked against it and agreed on every field. Those HTML captures are in `sources.json` (`kind` `vocabulary-html`).

The hanzi grades were all read from the single list-page capture in the table. The latest HTTP 200 of that URL, 2023-11-28 19:57:59 UTC, downloads as a 3-byte BOM. The capture used is 2021-12-23 06:52:50 UTC. Earlier captures with the same digest go back to 2018-04-23, and the 2011-07-22 capture has the same characters.

Fallbacks for every URL are `distinct_200_digests_newest_first` in `sources.json`: newest distinct content first, so the first entry is the latest HTTP 200 and the rest are the fallback list.

## Pages whose latest HTTP 200 body was empty

Fetched with `id_` during this recovery. The CDX length of these captures is a few hundred bytes; the raw body is a BOM.

| URL | Latest HTTP 200 | Complete capture used to read the page |
| --- | --- | --- |
| `https://www.tanos.co.uk/hsk/skills/hanzi/hanzilist/` | 2023-11-28 19:57:59 UTC | 2021-12-23 06:52:50 UTC |
| `https://www.tanos.co.uk/hsk/skills/hanzi/` | 2025-05-12 05:37:06 UTC | 2022-06-26 16:36:45 UTC |
| `https://www.tanos.co.uk/hsk/skills/writing/` | 2026-05-16 05:09:13 UTC | 2022-06-26 16:36:46 UTC |
| `https://www.tanos.co.uk/hsk/levelcheck/` | 2025-05-12 04:44:32 UTC | 2021-09-23 10:48:33 UTC |

## Other pages

Section pages, the level checker, the writing pad, the commercial flashcard catalogue and the free VocabBubble page. Latest HTTP 200 only; digests and older copies are in `sources.json`.

| URL | Kind | Latest HTTP 200 | Wayback |
| --- | --- | --- | --- |
| `https://www.tanos.co.uk/hsk/` | section | 2026-09-27 07:44:49 UTC | https://web.archive.org/web/20260927074449/https://www.tanos.co.uk/hsk/ |
| `https://www.tanos.co.uk/hsk/abouthsk/` | page | 2026-02-08 02:45:17 UTC | https://web.archive.org/web/20260208024517/https://www.tanos.co.uk/hsk/abouthsk/ |
| `https://www.tanos.co.uk/hsk/extras/` | page | 2026-02-08 01:28:18 UTC | https://web.archive.org/web/20260208012818/https://www.tanos.co.uk/hsk/extras/ |
| `https://www.tanos.co.uk/hsk/feedback/` | page | 2026-02-08 02:45:29 UTC | https://web.archive.org/web/20260208024529/https://www.tanos.co.uk/hsk/feedback/ |
| `https://www.tanos.co.uk/hsk/hsk-advanced/` | page | 2026-01-23 19:27:54 UTC | https://web.archive.org/web/20260123192754/https://www.tanos.co.uk/hsk/hsk-advanced/ |
| `https://www.tanos.co.uk/hsk/hsk-basic/` | page | 2026-02-08 01:30:49 UTC | https://web.archive.org/web/20260208013049/https://www.tanos.co.uk/hsk/hsk-basic/ |
| `https://www.tanos.co.uk/hsk/hsk-elementary/` | page | 2026-02-08 02:46:36 UTC | https://web.archive.org/web/20260208024636/https://www.tanos.co.uk/hsk/hsk-elementary/ |
| `https://www.tanos.co.uk/hsk/hsk-intermediate/` | page | 2026-02-08 00:58:14 UTC | https://web.archive.org/web/20260208005814/https://www.tanos.co.uk/hsk/hsk-intermediate/ |
| `https://www.tanos.co.uk/hsk/levelcheck/` | page | 2025-05-12 04:44:32 UTC | https://web.archive.org/web/20250512044432/https://www.tanos.co.uk/hsk/levelcheck/ |
| `https://www.tanos.co.uk/hsk/levelcheck/vocab/hsk1/` | page | 2022-06-20 08:27:46 UTC | https://web.archive.org/web/20220620082746/http://www.tanos.co.uk/hsk/levelcheck/vocab/hsk1/ |
| `https://www.tanos.co.uk/hsk/levelcheck/vocab/hsk2/` | page | 2024-09-10 05:02:06 UTC | https://web.archive.org/web/20240910050206/http://www.tanos.co.uk/hsk/levelcheck/vocab/hsk2/ |
| `https://www.tanos.co.uk/hsk/levelcheck/vocab/hsk3/` | page | 2024-05-18 15:30:08 UTC | https://web.archive.org/web/20240518153008/http://www.tanos.co.uk/hsk/levelcheck/vocab/hsk3/ |
| `https://www.tanos.co.uk/hsk/levelcheck/vocab/hsk4/` | page | 2026-02-08 01:39:28 UTC | https://web.archive.org/web/20260208013928/https://www.tanos.co.uk/hsk/levelcheck/vocab/hsk4/ |
| `https://www.tanos.co.uk/hsk/skills/` | page | 2026-02-08 02:44:46 UTC | https://web.archive.org/web/20260208024446/https://www.tanos.co.uk/hsk/skills/ |
| `https://www.tanos.co.uk/hsk/skills/grammar/` | page | 2025-10-17 07:35:42 UTC | https://web.archive.org/web/20251017073542/http://www.tanos.co.uk/hsk/skills/grammar/ |
| `https://www.tanos.co.uk/hsk/skills/hanzi/` | page | 2025-05-12 05:37:06 UTC | https://web.archive.org/web/20250512053706/https://www.tanos.co.uk/hsk/skills/hanzi/ |
| `https://www.tanos.co.uk/hsk/skills/hanzi/flashcardmaker/` | page | 2021-10-25 17:40:11 UTC | https://web.archive.org/web/20211025174011/http://www.tanos.co.uk/hsk/skills/hanzi/flashcardmaker/ |
| `https://www.tanos.co.uk/hsk/skills/hanzi/hanziquiz/` | page | 2021-10-25 16:53:03 UTC | https://web.archive.org/web/20211025165303/http://www.tanos.co.uk/hsk/skills/hanzi/hanziquiz/ |
| `https://www.tanos.co.uk/hsk/skills/listening/` | page | 2026-02-08 01:07:33 UTC | https://web.archive.org/web/20260208010733/https://www.tanos.co.uk/hsk/skills/listening/ |
| `https://www.tanos.co.uk/hsk/skills/reading/` | page | 2026-02-08 01:27:49 UTC | https://web.archive.org/web/20260208012749/https://www.tanos.co.uk/hsk/skills/reading/ |
| `https://www.tanos.co.uk/hsk/skills/speaking/` | page | 2025-09-15 16:22:19 UTC | https://web.archive.org/web/20250915162219/http://www.tanos.co.uk/hsk/skills/speaking/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/` | page | 2025-08-17 01:00:39 UTC | https://web.archive.org/web/20250817010039/http://www.tanos.co.uk/hsk/skills/vocab/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk1/simp/` | vocabulary-html | 2025-12-03 20:14:51 UTC | https://web.archive.org/web/20251203201451/http://www.tanos.co.uk/hsk/skills/vocab/hsk1/simp/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk1/trad/` | vocabulary-html | 2025-08-24 12:42:25 UTC | https://web.archive.org/web/20250824124225/http://www.tanos.co.uk/hsk/skills/vocab/hsk1/trad/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk2/simp/` | vocabulary-html | 2024-11-11 23:43:59 UTC | https://web.archive.org/web/20241111234359/http://www.tanos.co.uk/hsk/skills/vocab/hsk2/simp/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk2/trad/` | vocabulary-html | 2025-04-28 16:04:02 UTC | https://web.archive.org/web/20250428160402/http://www.tanos.co.uk/hsk/skills/vocab/hsk2/trad/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk3/simp/` | vocabulary-html | 2025-05-12 05:34:40 UTC | https://web.archive.org/web/20250512053440/http://www.tanos.co.uk/hsk/skills/vocab/hsk3/simp/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk3/trad/` | vocabulary-html | 2025-02-13 02:48:04 UTC | https://web.archive.org/web/20250213024804/http://www.tanos.co.uk/hsk/skills/vocab/hsk3/trad/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk4/simp/` | vocabulary-html | 2026-02-08 02:45:36 UTC | https://web.archive.org/web/20260208024536/https://www.tanos.co.uk/hsk/skills/vocab/hsk4/simp/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/hsk4/trad/` | vocabulary-html | 2026-02-08 01:05:09 UTC | https://web.archive.org/web/20260208010509/https://www.tanos.co.uk/hsk/skills/vocab/hsk4/trad/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/vocabbubble/` | page | 2025-06-22 04:43:53 UTC | https://web.archive.org/web/20250622044353/http://www.tanos.co.uk/hsk/skills/vocab/vocabbubble/ |
| `https://www.tanos.co.uk/hsk/skills/vocab/vocabbubble/vocabbubble-chinese.zip` | program-zip | 2011-07-22 16:35:48 UTC | https://web.archive.org/web/20110722163548/http://www.tanos.co.uk/hsk/skills/vocab/vocabbubble/vocabbubble-chinese.zip |
| `https://www.tanos.co.uk/hsk/skills/writing/` | page | 2026-05-16 05:09:13 UTC | https://web.archive.org/web/20260516050913/http://www.tanos.co.uk/hsk/skills/writing/ |
| `https://www.tanos.co.uk/hsk/skills/writing/hanzipad/` | writing-pad | 2020-02-23 10:47:40 UTC | https://web.archive.org/web/20200223104740/http://www.tanos.co.uk:80/hsk/skills/writing/hanzipad/ |
| `https://www.tanos.co.uk/hsk/skills/writing/hanzipad/?grade=0` | writing-pad | 2020-01-25 02:10:27 UTC | https://web.archive.org/web/20200125021027/http://www.tanos.co.uk:80/hsk/skills/writing/hanzipad/?grade=0 |
| `https://www.tanos.co.uk/hsk/skills/writing/hanzipad/?grade=1` | writing-pad | 2020-01-24 22:02:38 UTC | https://web.archive.org/web/20200124220238/http://www.tanos.co.uk:80/hsk/skills/writing/hanzipad/?grade=1 |
| `https://www.tanos.co.uk/hsk/skills/writing/hanzipad/?grade=2` | writing-pad | 2020-01-25 01:20:00 UTC | https://web.archive.org/web/20200125012000/http://www.tanos.co.uk:80/hsk/skills/writing/hanzipad/?grade=2 |
| `https://www.tanos.co.uk/hsk/skills/writing/hanzipad/?grade=3` | writing-pad | 2020-01-25 02:13:26 UTC | https://web.archive.org/web/20200125021326/http://www.tanos.co.uk:80/hsk/skills/writing/hanzipad/?grade=3 |
| `https://www.tanos.co.uk/hsk/skills/writing/hanzipad/?grade=4` | writing-pad | 2020-01-24 22:48:54 UTC | https://web.archive.org/web/20200124224854/http://www.tanos.co.uk:80/hsk/skills/writing/hanzipad/?grade=4 |
| `https://www.tanos.co.uk/hsk/skills/writing/hanzipad/?grade=5` | writing-pad | 2020-01-24 22:41:30 UTC | https://web.archive.org/web/20200124224130/http://www.tanos.co.uk:80/hsk/skills/writing/hanzipad/?grade=5 |
| `https://www.tanos.co.uk/hsk/skills/writing/hanzipad/?grade=6` | writing-pad | 2020-01-24 22:43:19 UTC | https://web.archive.org/web/20200124224319/http://www.tanos.co.uk:80/hsk/skills/writing/hanzipad/?grade=6 |
| `https://www.tanos.co.uk/hsk/skills/writing/hanzipad/?grade=7` | writing-pad | 2020-01-24 23:09:58 UTC | https://web.archive.org/web/20200124230958/http://www.tanos.co.uk:80/hsk/skills/writing/hanzipad/?grade=7 |
| `https://www.tanos.co.uk/hsk/skills/writing/hanzipad/?grade=8` | writing-pad | 2020-01-25 01:54:28 UTC | https://web.archive.org/web/20200125015428/http://www.tanos.co.uk:80/hsk/skills/writing/hanzipad/?grade=8 |
| `https://www.tanos.co.uk/hsk/skills/writing/hanzipad/?grade=9` | writing-pad | 2020-01-25 02:08:57 UTC | https://web.archive.org/web/20200125020857/http://www.tanos.co.uk:80/hsk/skills/writing/hanzipad/?grade=9 |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/` | page | 2011-07-22 02:58:45 UTC | https://web.archive.org/web/20110722025845/http://www.tanos.co.uk/hsk/vocabulary-builders/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/faq/` | page | 2011-07-22 07:16:28 UTC | https://web.archive.org/web/20110722071628/http://www.tanos.co.uk/hsk/vocabulary-builders/faq/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/getmystuff/` | page | 2011-07-22 08:05:20 UTC | https://web.archive.org/web/20110722080520/http://www.tanos.co.uk/hsk/vocabulary-builders/getmystuff/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/list/` | page | 2011-07-22 07:16:52 UTC | https://web.archive.org/web/20110722071652/http://www.tanos.co.uk/hsk/vocabulary-builders/list/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/HSK_1_2_3_4_IF/` | page | 2011-07-22 08:05:15 UTC | https://web.archive.org/web/20110722080515/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/HSK_1_2_3_4_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/HSK_1_2_IF/` | page | 2011-07-22 08:05:29 UTC | https://web.archive.org/web/20110722080529/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/HSK_1_2_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/HSK_1_IF/` | page | 2011-07-22 08:03:47 UTC | https://web.archive.org/web/20110722080347/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/HSK_1_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/HSK_2_IF/` | page | 2011-07-22 07:59:42 UTC | https://web.archive.org/web/20110722075942/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/HSK_2_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/HSK_3_4_IF/` | page | 2011-07-22 08:05:50 UTC | https://web.archive.org/web/20110722080550/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/HSK_3_4_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/HSK_3_IF/` | page | 2011-07-22 08:04:17 UTC | https://web.archive.org/web/20110722080417/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/HSK_3_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/HSK_4_IF/` | page | 2011-07-22 08:01:45 UTC | https://web.archive.org/web/20110722080145/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/HSK_4_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/IC_1_IF/` | page | 2011-07-22 08:06:44 UTC | https://web.archive.org/web/20110722080644/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/IC_1_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/NPCR_1_IF/` | page | 2011-07-22 08:05:07 UTC | https://web.archive.org/web/20110722080507/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/NPCR_1_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/NPCR_2_IF/` | page | 2011-07-22 08:06:11 UTC | https://web.archive.org/web/20110722080611/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/NPCR_2_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/NPCR_3_IF/` | page | 2011-07-22 08:06:33 UTC | https://web.archive.org/web/20110722080633/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/NPCR_3_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/NPCR_4_IF/` | page | 2011-07-22 08:05:40 UTC | https://web.archive.org/web/20110722080540/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/NPCR_4_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/NPCR_5_IF/` | page | 2011-07-22 08:06:25 UTC | https://web.archive.org/web/20110722080625/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/NPCR_5_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/PCR_1_IF/` | page | 2011-07-22 08:06:01 UTC | https://web.archive.org/web/20110722080601/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/PCR_1_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/PCR_2_IF/` | page | 2011-07-22 08:06:58 UTC | https://web.archive.org/web/20110722080658/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/PCR_2_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/PCR_3_IF/` | page | 2011-07-22 08:07:10 UTC | https://web.archive.org/web/20110722080710/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/iframes/PCR_3_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/HSK_1_2_3_4_IF/` | page | 2011-07-22 08:05:11 UTC | https://web.archive.org/web/20110722080511/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/HSK_1_2_3_4_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/HSK_1_2_IF/` | page | 2011-07-22 08:05:24 UTC | https://web.archive.org/web/20110722080524/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/HSK_1_2_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/HSK_1_IF/` | page | 2020-02-23 10:39:24 UTC | https://web.archive.org/web/20200223103924/http://www.tanos.co.uk:80/hsk/vocabulary-builders/playsay/products/HSK_1_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/HSK_2_IF/` | page | 2020-01-24 22:39:58 UTC | https://web.archive.org/web/20200124223958/http://www.tanos.co.uk:80/hsk/vocabulary-builders/playsay/products/HSK_2_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/HSK_3_4_IF/` | page | 2011-07-22 08:05:45 UTC | https://web.archive.org/web/20110722080545/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/HSK_3_4_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/HSK_3_IF/` | page | 2020-02-23 10:40:25 UTC | https://web.archive.org/web/20200223104025/http://www.tanos.co.uk:80/hsk/vocabulary-builders/playsay/products/HSK_3_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/HSK_4_IF/` | page | 2026-02-08 00:56:18 UTC | https://web.archive.org/web/20260208005618/https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/HSK_4_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/IC_1_IF/` | page | 2011-07-22 08:06:40 UTC | https://web.archive.org/web/20110722080640/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/IC_1_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/NPCR_1_IF/` | page | 2011-07-22 08:05:02 UTC | https://web.archive.org/web/20110722080502/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/NPCR_1_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/NPCR_2_IF/` | page | 2011-07-22 08:06:07 UTC | https://web.archive.org/web/20110722080607/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/NPCR_2_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/NPCR_3_IF/` | page | 2011-07-22 08:06:29 UTC | https://web.archive.org/web/20110722080629/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/NPCR_3_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/NPCR_4_IF/` | page | 2011-07-22 08:05:34 UTC | https://web.archive.org/web/20110722080534/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/NPCR_4_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/NPCR_5_IF/` | page | 2011-07-22 08:06:16 UTC | https://web.archive.org/web/20110722080616/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/NPCR_5_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/PCR_1_IF/` | page | 2011-07-22 08:05:55 UTC | https://web.archive.org/web/20110722080555/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/PCR_1_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/PCR_2_IF/` | page | 2011-07-22 08:06:53 UTC | https://web.archive.org/web/20110722080653/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/PCR_2_IF/ |
| `https://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/PCR_3_IF/` | page | 2011-07-22 08:07:06 UTC | https://web.archive.org/web/20110722080706/http://www.tanos.co.uk/hsk/vocabulary-builders/playsay/products/PCR_3_IF/ |

## Redirects, missing URLs, images, and things left in the archive

URLs that are only HTTP 301 to the slashed form: 46. URLs that are only HTTP 404: 3 (`/hsk/skills/vocab/hsk5/simp`, `/hsk/skills/vocab/hsk6/simp`, and `/hsk/www.tanos.co.uk`). Image files under `/hsk/`: 32. Each is a resource in `sources.json`.

Linked from the level checker, with no snapshot in the availability API: `/hsk/levelcheck/hanzi/hsk1/` through `hsk4/`, and `/hsk/levelcheck/grammar/hsk1/` through `hsk4/`. There is no `/hsk/sharing/` capture.

The licence statement used for these lists is on the JLPT sharing page, latest capture 2026-08-09 15:55:44 UTC: <https://web.archive.org/web/20260809155544/https://www.tanos.co.uk/jlpt/sharing/>. The wording is quoted in [`provenance.md`](provenance.md).

The sitemap capture of 2026-02-28 describes the HSK section as "A collection of lists of grammar, hanzi and vocabulary for Chinese study." It does not add list URLs beyond `/hsk/`.

`/hsk/skills/vocab/vocabbubble/vocabbubble-chinese.zip` is one HTTP 200, 2011-07-22, a Windows program (the page says 119.4 KB). It was not committed. The vocabulary-builder pages are a catalogue of audio sets the author was selling; the sharing page leaves out things he is selling, and those audio files were not copied.

The writing pad's grade 0 is labelled "Sample set from Popup Chinese." Those characters were left out of `data/`. Grades 1–9 on the pad match the list page (a newline token in the grade 4 script is a line wrap).

Raw `id_` captures stayed in a working directory outside the repository.

