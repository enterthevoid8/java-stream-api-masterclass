# Java Stream API — Complete, Self-verifying Reference

A single, runnable Maven project that demonstrates **every major part of
`java.util.stream`** with worked examples. It is built for Java 21.

What makes it different from a pile of snippets: **every example asserts its own
result.** Running the program prints an annotated tour where each line ending in
`✓` is a passing assertion. A clean run (exit code `0`, *"Assertions passed:
111"*) means every documented result is actually correct on your JDK. The same
ground is covered by a JUnit 5 suite for `mvn test`.

## Run it

No build tool needed — only a JDK 21+:

```bash
# from the project root
javac -d target/classes $(find src/main/java -name "*.java")
java -cp target/classes com.reference.streams.Main          # run all 14 sections
java -cp target/classes com.reference.streams.Main 7        # run only section 7
```

Or with the bundled runnable jar:

```bash
java -jar stream-api-masterclass.jar
```

Or with Maven (downloads JUnit on first run):

```bash
mvn compile exec:java     # run the tour
mvn test                  # run the JUnit 5 suite
```

## What's covered

| # | Section | Key operations shown |
|---|---------|----------------------|
| 1 | Creating streams | `Collection.stream`, `Stream.of/empty/builder/iterate/generate/concat`, `Arrays.stream`, `IntStream.range(Closed)`, `String.chars`, `Pattern.splitAsStream` |
| 2 | Intermediate ops | `filter`, `map`, `sorted`, `distinct`, `limit`, `skip`, `takeWhile`, `dropWhile`, `peek` |
| 3 | Terminal ops | `forEach(Ordered)`, `toArray`, `count`, `min`/`max`, `anyMatch`/`allMatch`/`noneMatch`, `findFirst`/`findAny`, `toList` |
| 4 | `reduce` | all three overloads (identity / accumulator / combiner) + parallel correctness |
| 5 | Primitive streams | `IntStream`/`LongStream`/`DoubleStream`, `sum`/`average`/`summaryStatistics`, `boxed`, `mapToInt`/`mapToObj`, `asLongStream` |
| 6 | Collectors I | `toList`/`toSet`/`toCollection`/`toUnmodifiable*`, `toMap` (+ merge), `joining`, `counting`, `summing`/`averaging`/`summarizing`, `minBy`/`maxBy`, `reducing` |
| 7 | Collectors II | `groupingBy` (multi-level, downstream), `partitioningBy`, `mapping`, `filtering`, `flatMapping`, `collectingAndThen`, `teeing` |
| 8 | Custom collector | implementing the 5-part `Collector` contract via `Collector.of` |
| 9 | Parallel streams | correct parallel reductions, data-race hazards, thread-safe accumulation, ordering |
| 10 | Laziness | lazy evaluation, element-at-a-time flow, short-circuiting, infinite streams |
| 11 | `Optional` + streams | `Optional`-returning terminals, `Optional.stream()` to flatten |
| 12 | `flatMap` / `mapMulti` | flattening nested data, inverted index, `flatMapToInt`, `mapMulti` (Java 16+) |
| 13 | Real-world analytics | top-N, multi-key sort, payroll/age aggregation, skill leaderboard, formatted report |
| 14 | Pitfalls | single-use streams, side effects, autoboxing, lazy no-ops, `toMap` duplicates, `count()` short-circuit |

See `APPENDIX_GATHERERS.md` for `Stream.gather` / `Gatherers` (Java 22+ preview,
stable in 24) — left as documentation so this project stays Java-21 clean.

## Layout

```
src/main/java/com/reference/streams/
  Main.java                 # runs the tour
  model/Employee.java        # immutable record used across demos
  model/SampleData.java      # the shared dataset
  util/Check.java            # tiny print + assert helper (no dependencies)
  demo/*.java                # one class per section (implements Demo)
src/test/java/com/reference/streams/
  StreamApiTest.java         # JUnit 5 mirror of the tour
```

## A few takeaways worth remembering

- Streams are **lazy** and **single-use**; intermediate ops build a plan, a
  terminal op runs it, and the stream is then consumed.
- Processing is **element-at-a-time** down the whole pipeline, which is what lets
  short-circuiting ops (`limit`, `findFirst`, `anyMatch`) work on infinite sources.
- For numeric work prefer **primitive streams** to avoid autoboxing.
- `Collectors.toMap` **throws on duplicate keys** unless you pass a merge function.
- `reduce`/custom collectors must be **associative** with a correct **combiner**,
  or parallel results will be wrong (while sequential code still "works").
- **Parallelize only** large, CPU-bound, side-effect-free pipelines — and measure.
