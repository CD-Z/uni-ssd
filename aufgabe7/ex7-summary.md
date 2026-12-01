# Exercise 7: DOM

Scenario: TU Wien courses and curricula (student ID ending in 6). The input is
the course catalogue reused from Exercise 6.

## Files

- `ex7.xml` : input document (8 courses, 3 curricula)
- `ex7-src/DomStats.java` : Java DOM program
- `ex7-out.xml` : generated output

## What the program does

1. Loads `ex7.xml` into memory with `DocumentBuilderFactory`.
2. Traverses the DOM and computes:
   - per course: lecturer count, assessment count, sum of assessment weights,
     and the number of curricula that reference it
   - per curriculum: module count, summed module ECTS, course reference count,
     distinct courses, and the module ECTS share of `totalEcts`
   - document totals: courses, curricula, weekly hours, ECTS, and average ECTS
     per course
3. Stores the results in the tree as new attributes on `<course>` and
   `<curriculum>`, plus a new `<statistics>` element under the root.
4. Writes the modified tree to `ex7-out.xml` using a Transformer.

Whitespace-only text nodes are removed before serialization so the Transformer
produces clean indentation.

## Build and run

```sh
cd aufgabe7
javac -d /tmp/ex7-src ex7-src/DomStats.java
java -cp /tmp/ex7-src DomStats ex7.xml ex7-out.xml
```

## Verification

`javac`, the program run, and `xmllint --noout ex7-out.xml` all succeeded.
Spot checks confirmed values such as Web Engineering (`lecturers="2"`,
`curricula="2"`) and the curriculum shares (`14.17%`, `7.50%`, `8.75%`).

## Observations on DOM

- The whole document is available at once, so links such as `courseRef` can be
  resolved in both directions without building a separate model.
- Direct-child queries are still needed because `getElementsByTagName` searches
  the whole subtree; a course would otherwise see grandchildren like lecturer
  names.
- Adding attributes and elements is straightforward, but the serializer does
  not clean up existing whitespace text nodes, so indentation must be handled
  manually.

## Not included

The discussion report scan and `metadata.xml` require the TUWEL template and the
individual reflection, so they are not part of this folder yet. They are still
needed for `ex7.zip`.
