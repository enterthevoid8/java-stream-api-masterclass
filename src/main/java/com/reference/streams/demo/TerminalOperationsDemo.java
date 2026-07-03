package com.reference.streams.demo;

import static com.reference.streams.util.Check.expect;
import static com.reference.streams.util.Check.note;
import static com.reference.streams.util.Check.section;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * 03 — Terminal operations. They trigger execution and produce a result (a value,
 * a collection, or a side effect). After a terminal op the stream is consumed.
 */
public class TerminalOperationsDemo implements Demo {

    @Override
    public String title() {
        return "03 - Terminal Operations (forEach/toArray/count/match/find/min/max)";
    }

    @Override
    public void run() {
        section(title());

        List<Integer> nums = List.of(5, 3, 8, 1, 9, 2);

        // forEach vs forEachOrdered. forEach gives NO ordering guarantee on parallel
        // streams; forEachOrdered respects encounter order even in parallel.
        StringBuilder sb = new StringBuilder();
        nums.stream().forEachOrdered(sb::append);
        expect("forEachOrdered append", sb.toString(), "538192");

        // toArray — into Object[] or a typed array via a generator.
        Integer[] asArray = nums.stream().toArray(Integer[]::new);
        expect("toArray(Integer[]::new).length", asArray.length, 6);

        // count.
        expect("count()", nums.stream().count(), 6L);

        // min / max — return Optional because the stream might be empty.
        expect("min()", nums.stream().min(Comparator.naturalOrder()).orElseThrow(), 1);
        expect("max()", nums.stream().max(Comparator.naturalOrder()).orElseThrow(), 9);

        // Matching — all short-circuit as soon as the answer is known.
        expect("anyMatch(>8)", nums.stream().anyMatch(n -> n > 8), true);
        expect("allMatch(>0)", nums.stream().allMatch(n -> n > 0), true);
        expect("noneMatch(<0)", nums.stream().noneMatch(n -> n < 0), true);

        // findFirst — deterministic (first in encounter order).
        // findAny — may return any element; faster on parallel streams.
        expect("findFirst(>4)", nums.stream().filter(n -> n > 4).findFirst().orElseThrow(), 5);
        note("findAny() is allowed to return any match; prefer it when order does not matter.");

        // toList() (Java 16+) returns an UNMODIFIABLE list — the modern shorthand
        // for collect(Collectors.toList()) when you don't need a specific impl.
        List<Integer> doubled = Stream.of(1, 2, 3).map(n -> n * 2).toList();
        expect("toList()", doubled, List.of(2, 4, 6));
    }
}
