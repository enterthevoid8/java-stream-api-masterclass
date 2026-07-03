package com.reference.streams.demo;

import static com.reference.streams.util.Check.expect;
import static com.reference.streams.util.Check.note;
import static com.reference.streams.util.Check.section;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * 10 — Laziness &amp; short-circuiting. Intermediate ops build a plan; nothing runs
 * until a terminal op pulls elements through. Elements are processed one at a time
 * down the whole pipeline (not stage-by-stage), and short-circuiting ops can stop
 * early — which is what makes infinite streams usable.
 */
public class LazinessDemo implements Demo {

    @Override
    public String title() {
        return "10 - Laziness, Element-at-a-time Flow & Short-circuiting";
    }

    @Override
    public void run() {
        section(title());

        // PROOF 1: with no terminal op, the mapper never runs.
        List<String> log = new ArrayList<>();
        Stream<Integer> lazy = Stream.of(1, 2, 3).map(n -> {
            log.add("mapped " + n);
            return n * 2;
        });
        expect("no terminal op -> mapper never ran", log.size(), 0);
        lazy.toList(); // now it runs
        expect("after terminal op -> mapper ran 3x", log.size(), 3);

        // PROOF 2: vertical processing. Each element traverses the ENTIRE pipeline
        // before the next element starts. The trace order proves it.
        List<String> trace = new ArrayList<>();
        Stream.of("a", "b").peek(s -> trace.add("filter:" + s))
                .map(s -> { trace.add("map:" + s); return s.toUpperCase(); })
                .forEach(s -> trace.add("forEach:" + s));
        expect("element-at-a-time order",
                trace, List.of("filter:a", "map:a", "forEach:A",
                        "filter:b", "map:b", "forEach:B"));

        // PROOF 3: short-circuiting on an INFINITE stream. Without laziness +
        // short-circuit, this would never terminate.
        List<Integer> firstThreeSquaresOver50 = Stream.iterate(1, n -> n + 1)
                .map(n -> n * n)
                .filter(sq -> sq > 50)
                .limit(3)
                .toList();
        expect("infinite stream + limit short-circuits",
                firstThreeSquaresOver50, List.of(64, 81, 100));

        // PROOF 4: findFirst stops at the first match — count how many were touched.
        int[] touched = {0};
        int firstOver100 = Stream.iterate(1, n -> n + 1)
                .peek(n -> touched[0]++)
                .filter(n -> n > 100)
                .findFirst()
                .orElseThrow();
        expect("findFirst result", firstOver100, 101);
        expect("findFirst touched exactly 101 elements", touched[0], 101);

        note("Stateful ops (sorted, distinct) must buffer; they break short-circuiting and dislike infinite sources.");
    }
}
