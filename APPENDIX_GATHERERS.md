# Appendix — Stream Gatherers (Java 22 preview, stable in Java 24)

Gatherers (JEP 461 preview in 22/23, finalized as JEP 485 in Java 24) are the
intermediate-operation counterpart to `Collector`: a single, reusable abstraction
for writing **custom intermediate operations**. Where `collect` lets you define
*how a stream ends*, `gather` lets you define *how elements flow through the
middle* — including stateful, one-to-many, and windowing transforms that were
previously awkward or impossible to express.

This project targets Java 21, so the code below is documentation rather than a
compiled demo. On Java 24+ it compiles and runs as-is.

## The shape of a Gatherer

```java
import java.util.stream.Gatherer;

Gatherer<T, A, R>   // input T, private state A, output R
```

Built from up to four pieces (mirroring Collector):

- `initializer()` — create per-evaluation state (omit for stateless gatherers)
- `integrator()`  — receive one input element, push zero or more outputs via the
  downstream; return `false` to short-circuit
- `combiner()`    — merge state for parallel evaluation (optional)
- `finisher()`    — emit any remaining buffered output at end of stream (optional)

## Built-in gatherers (`java.util.stream.Gatherers`)

```java
import java.util.List;
import java.util.stream.Gatherers;
import java.util.stream.Stream;

// fixed-size groups
List<List<Integer>> windows = Stream.of(1, 2, 3, 4, 5)
        .gather(Gatherers.windowFixed(2))
        .toList();
// [[1, 2], [3, 4], [5]]

// sliding windows
List<List<Integer>> sliding = Stream.of(1, 2, 3, 4)
        .gather(Gatherers.windowSliding(2))
        .toList();
// [[1, 2], [2, 3], [3, 4]]

// running fold (emits each intermediate accumulation)
List<Integer> runningSum = Stream.of(1, 2, 3, 4)
        .gather(Gatherers.scan(() -> 0, Integer::sum))
        .toList();
// [1, 3, 6, 10]

// stateful 1:1 with carried state
List<String> mapped = Stream.of("a", "b", "c")
        .gather(Gatherers.fold(() -> "", (acc, s) -> acc + s))
        .toList();
// ["abc"]  (fold emits a single final element)
```

## A custom gatherer: "distinct by key"

A stateful, short-circuit-friendly intermediate op that keeps the first element
per key — something `distinct()` (which uses whole-element equality) can't do:

```java
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Gatherer;

static <T, K> Gatherer<T, ?, T> distinctByKey(Function<? super T, K> keyFn) {
    return Gatherer.ofSequential(
            HashSet::new,                              // state: keys seen so far
            (Set<K> seen, T element, Gatherer.Downstream<? super T> down) -> {
                if (seen.add(keyFn.apply(element))) {  // first time we see this key
                    return down.push(element);         // emit; respect downstream demand
                }
                return true;                           // skip duplicates, keep going
            });
}

// usage:
// employees.stream().gather(distinctByKey(Employee::department)).toList();
// -> one employee per department, in encounter order
```

## When to reach for a gatherer

- You need **windowing** (fixed or sliding) or **running aggregates** (`scan`).
- You need a **stateful** transform (dedupe-by-key, take-until-change, limit-with-side-output).
- The logic is **one-to-many** but doesn't fit `flatMap`/`mapMulti` because it
  depends on previously seen elements.

For everything else, the classic intermediate operations in sections 1–14 remain
the right tool.
