package com.reference.streams.demo;

import static com.reference.streams.util.Check.expect;
import static com.reference.streams.util.Check.note;
import static com.reference.streams.util.Check.print;
import static com.reference.streams.util.Check.section;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

/**
 * 05 — Primitive streams: {@code IntStream}, {@code LongStream}, {@code DoubleStream}.
 * They avoid boxing (no {@code Integer} objects), add numeric helpers
 * ({@code sum}, {@code average}, {@code summaryStatistics}), and convert to/from
 * object streams via {@code boxed()} / {@code mapToObj} / {@code mapToInt}.
 */
public class PrimitiveStreamsDemo implements Demo {

    @Override
    public String title() {
        return "05 - Primitive Streams (IntStream/LongStream/DoubleStream)";
    }

    @Override
    public void run() {
        section(title());

        // Numeric aggregations come built in (no Collectors needed).
        expect("IntStream.rangeClosed(1,10).sum()", IntStream.rangeClosed(1, 10).sum(), 55);
        expect("average()", IntStream.rangeClosed(1, 10).average().orElseThrow(), 5.5);
        expect("max()", IntStream.of(3, 1, 4, 1, 5, 9).max().orElseThrow(), 9);

        // summaryStatistics — count/sum/min/max/average in one O(n) pass.
        var stats = IntStream.rangeClosed(1, 100).summaryStatistics();
        expect("stats.getSum()", stats.getSum(), 5050L);
        expect("stats.getMax()", stats.getMax(), 100);
        expect("stats.getAverage()", stats.getAverage(), 50.5);

        // mapToInt — pull a primitive out of an object stream to aggregate cheaply.
        List<String> words = List.of("a", "bb", "ccc");
        expect("mapToInt(length).sum()",
                words.stream().mapToInt(String::length).sum(), 6);

        // boxed — go back from IntStream to Stream<Integer> when you need a collection.
        List<Integer> boxed = IntStream.rangeClosed(1, 3).boxed().toList();
        expect("boxed().toList()", boxed, List.of(1, 2, 3));

        // mapToObj — primitive -> object without intermediate boxing of the whole stream.
        String csv = IntStream.rangeClosed(1, 3).mapToObj(Integer::toString)
                .reduce((a, b) -> a + "," + b).orElseThrow();
        expect("mapToObj(...).join", csv, "1,2,3");

        // Cross conversions: asLongStream / asDoubleStream.
        expect("IntStream.asLongStream().sum()",
                IntStream.rangeClosed(1, 5).asLongStream().sum(), 15L);
        long bigSum = LongStream.rangeClosed(1, 1_000_000).sum();
        print("LongStream.rangeClosed(1,1_000_000).sum()", bigSum);

        note("Prefer IntStream/LongStream over Stream<Integer> for math: no autoboxing, plus sum()/average().");
    }
}
