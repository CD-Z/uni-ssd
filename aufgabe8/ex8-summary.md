# Exercise 8: Property Graphs

Scenario: TU Wien courses and curricula (student ID ending in 6).

## What was done

- Created a small property graph from the Exercise 7 course catalogue:
  16 nodes (5 `Course`, 4 `Lecturer`, 2 `Curriculum`, 5 `Assessment`),
  16 relationships (`TEACHES`, `REQUIRES`, `HAS_ASSESSMENT`).
- Wrote `ex8-create.cypher` with the Cypher `CREATE` statements.
- Wrote five `MATCH` queries in `ex8-queries.txt`, each with a description
  and the actual query result:
  1. `WHERE` filter and `ORDER BY`
  2. multi-hop pattern match
  3. aggregation with `count` and `sum`
  4. `WITH` plus `WHERE` (HAVING-like filter)
  5. conditional aggregation with `CASE`
- Created a labelled graph drawing in `ex8-graph.svg` and exported it as
  `ex8-graph.jpg` and `ex8-graph.pdf`.
- Created `metadata.xml` with the student group data and the individual
  reflection (under 300 words).

## Verification

Neo4j Community 5.26.0 was started locally, `ex8-create.cypher` was executed,
the graph contained 16 nodes and 16 relationships, and all five queries plus
the Task 1 query (`WITH TRUE AS madeIt RETURN madeIt` -> `TRUE`) were run
successfully. `metadata.xml` passed `xmllint --noout`.

## Manual steps still needed

- Task 1 asks for Neo4j Desktop specifically; the local Community server was
  used here only to execute and verify the scripts.
- Redraw or print `ex8-graph.jpg`/`ex8-graph.pdf` and submit a scan or
  photograph of the hand-drawn graph (or submit the generated image if allowed).
- After the group session, scan/photograph the discussion report and add it
  to `ex8.zip`.
- Update the discussion date, slot, and student IDs in `metadata.xml` if they
  differ from the Exercise 6 values.

## Files

- `ex8-create.cypher`
- `ex8-queries.txt`
- `ex8-graph.svg`, `ex8-graph.jpg`, `ex8-graph.pdf`
- `metadata.xml`
- `ex8.zip` (contains the files above except the still-missing discussion report)
