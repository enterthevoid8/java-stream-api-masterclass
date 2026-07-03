package com.reference.streams.demo;

import static com.reference.streams.util.Check.expect;
import static com.reference.streams.util.Check.note;
import static com.reference.streams.util.Check.section;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * 02 — Intermediate operations. They are <em>lazy</em> (do nothing until a
 * terminal op runs) and return a new stream, so they chain.
 */
public class IntermediateOperationsDemo implements Demo {

    @Override
    public String title() {
        return "02 - Intermediate Operations (filter/map/sorted/distinct/limit/skip/takeWhile/dropWhile/peek)";
    }

    @Override
    public void run() {
        section(title());

        List<Integer> nums = List.of(5, 3, 8, 1, 9, 2, 7, 4, 6, 3);

        // filter — keep elements matching a predicate.
        expect("filter(even)",
                nums.stream().filter(n -> n % 2 == 0).toList(), List.of(8, 2, 4, 6));

        // map — transform each element 1:1.
        expect("map(square first 3)",
                nums.stream().limit(3).map(n -> n * n).toList(), List.of(25, 9, 64));

        // distinct — drop duplicates (uses equals/hashCode).
        expect("distinct()",
                nums.stream().distinct().count(), 9L); // one duplicate '3'

        // sorted — natural order, then with a comparator (reverse).
        expect("sorted() natural, first 3",
                nums.stream().sorted().limit(3).toList(), List.of(1, 2, 3));
        expect("sorted(reverse), first 3",
                nums.stream().sorted(Comparator.reverseOrder()).limit(3).toList(), List.of(9, 8, 7));

        // limit / skip — bound or page the stream.
        expect("skip(2).limit(3) of sorted",
                nums.stream().sorted().skip(2).limit(3).toList(), List.of(3, 3, 4));

        // takeWhile (Java 9+) — take from the start WHILE predicate holds, then stop.
        // Note: it stops at the FIRST failure, it is not the same as filter.
        expect("takeWhile(<8) on 5,3,8,1...",
                nums.stream().takeWhile(n -> n < 8).toList(), List.of(5, 3));

        // dropWhile (Java 9+) — the complement: drop the leading run, keep the rest.
        expect("dropWhile(<8) on 5,3,8,1...",
                nums.stream().dropWhile(n -> n < 8).toList(), List.of(8, 1, 9, 2, 7, 4, 6, 3));

        // peek — observe elements mid-pipeline WITHOUT consuming the stream.
        // Intended for debugging/logging, never for mutation. We use it to count
        // how many elements actually flow through (proves laziness + short-circuit).
        int[] seen = {0};
        List<Integer> firstTwoBig = nums.stream()
                .peek(n -> seen[0]++)
                .filter(n -> n > 4)
                .limit(2)
                .toList();
        expect("limit(2) result", firstTwoBig, List.of(5, 8));
        note("peek saw only " + seen[0] + " elements (not all 10) — limit short-circuits the pipeline.");

        // Chaining it all together — a realistic pipeline.
        String pipeline = Stream.of("  Java ", "go", "", "  RUST", "java", null)
                .filter(s -> s != null)        // null-guard
                .map(String::trim)             // normalise
                .filter(s -> !s.isEmpty())     // drop blanks
                .map(String::toLowerCase)
                .distinct()
                .sorted()
                .reduce((a, b) -> a + "," + b)
                .orElse("");
        expect("composed pipeline", pipeline, "go,java,rust");
    }
}
