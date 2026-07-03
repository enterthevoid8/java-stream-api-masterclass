package com.reference.streams.demo;

import static com.reference.streams.util.Check.expect;
import static com.reference.streams.util.Check.note;
import static com.reference.streams.util.Check.section;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * 14 — Pitfalls &amp; gotchas. The mistakes that bite people in code review.
 */
public class PitfallsDemo implements Demo {

    @Override
    public String title() {
        return "14 - Pitfalls & Gotchas";
    }

    @Override
    public void run() {
        section(title());

        // PITFALL 1: a stream is single-use. Reusing it throws IllegalStateException.
        Stream<Integer> once = Stream.of(1, 2, 3);
        once.forEach(x -> { });
        boolean threw;
        try {
            once.forEach(x -> { });          // second terminal op on same stream
            threw = false;
        } catch (IllegalStateException e) {
            threw = true;
        }
        expect("reusing a consumed stream throws", threw, true);
        note("Fix: create a fresh stream each time, or wrap in a Supplier<Stream<T>>.");

        // PITFALL 2: side effects in map/peek. Mutating external state from a
        // pipeline is fragile (and outright wrong in parallel). Use collect/reduce.
        List<Integer> badTarget = new ArrayList<>();
        Stream.of(1, 2, 3).forEach(badTarget::add);   // works sequentially, but...
        List<Integer> goodTarget = Stream.of(1, 2, 3).collect(Collectors.toList());
        expect("prefer collect over side-effecting forEach", goodTarget, badTarget);

        // PITFALL 3: autoboxing. Stream<Integer> boxes every element; for math use
        // IntStream. Both give 4950 here, but the primitive path allocates nothing.
        int boxedSum = Stream.iterate(0, n -> n + 1).limit(100)
                .mapToInt(Integer::intValue).sum();
        int primitiveSum = IntStream.range(0, 100).sum();
        expect("boxed vs primitive sum agree", boxedSum, primitiveSum);

        // PITFALL 4: forgetting that filter/map are lazy — a pipeline with no
        // terminal op does nothing at all (no exception, just silently inert).
        int[] ran = {0};
        Stream.of(1, 2, 3).map(n -> { ran[0]++; return n; }); // no terminal op!
        expect("no terminal op -> nothing executed", ran[0], 0);

        // PITFALL 5: Collectors.toMap throws on duplicate keys without a merge fn.
        boolean dupThrew;
        try {
            Stream.of("apple", "avocado", "banana")
                    .collect(Collectors.toMap(s -> s.charAt(0), s -> s)); // 'a' twice
            dupThrew = false;
        } catch (IllegalStateException e) {
            dupThrew = true;
        }
        expect("toMap duplicate key throws", dupThrew, true);

        // PITFALL 6: count() may skip the pipeline. Since Java 9, count() can be
        // computed without traversing when the size is known, so peek/map with side
        // effects might NOT run. Never put logic you depend on before a bare count().
        note("count() can short-circuit the pipeline (Java 9+) — don't hide needed work behind it.");

        // PITFALL 7: sorted()/distinct() on an infinite stream never terminate.
        note("Stateful ops (sorted, distinct) buffer everything — never apply them to an unbounded stream.");
    }
}
