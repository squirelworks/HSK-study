# errata

Places the published Tanos pages disagree with themselves. The lists in the level folders keep the published characters and glosses. Nothing in those files was rewritten to force a heading to match.

`hanzi-grades.csv` has one row per grade whose heading count differs from the characters recovered from the list page. `characters_recovered` is the number of rows in `hanzi-by-grade/grade-N.csv`. `tools/validate_csv.py` checks that the two still agree with each other. `heading_count` is the number printed in the heading, left as printed.

Grades whose heading matches the recovered characters have no row here.
