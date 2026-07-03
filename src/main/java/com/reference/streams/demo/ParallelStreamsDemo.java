package com.reference.streams.demo;

import static com.reference.streams.util.Check.expect;
import static com.reference.streams.util.Check.note;
import static com.reference.streams.util.Check.print;
import static com.reference.streams.util.Check.section;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

/**
 * 09 — Parallel streams. {@code parallel()} splits the source across the common
 * ForkJoinPool. It can speed up CPU-bound work on large datasets, but only if the
 * operations are stateless, associative, and side-effect-free. Most of the time
 * the safe default is a sequential stream.
 */
public class ParallelStreamsDemo implements Demo {

    @Override
    public String title() {
        return "09 - Parallel Streams (and their hazards)";
    }

    @Override
    public void run() {
        section(title());

        // Correct parallel reduction: sum is associative, so order doesn't matter.
        long sum = LongStream.rangeClosed(1, 1_000_000).parallel().sum();
        expect("parallel sum 1..1_000_000", sum, 500_000_500_000L);

        // collect into a concurrent/merge-safe container is fine.
        long evens = IntStream.rangeClosed(1, 1_000).parallel()
                .filter(n -> n % 2 == 0).count();
        expect("parallel even count 1..1000", evens, 500L);

        // HAZARD 1: a non-thread-safe accumulator + forEach loses/corrupts data.
        // Adding to a plain ArrayList from multiple threads is a race condition that
        // can drop elements OR throw (e.g. ArrayIndexOutOfBounds). We catch it so the
        // tour continues; the point is precisely that this is unreliable.
        List<Integer> unsafe = new ArrayList<>();
        String raceOutcome;
        try {
            IntStream.range(0, 10_000).parallel().forEach(unsafe::add); // DON'T DO THIS
            raceOutcome = "size=" + unsafe.size() + " (expected 10000)";
        } catch (RuntimeException ex) {
            raceOutcome = "threw " + ex.getClass().getSimpleName();
        }
        note("Unsafe ArrayList.add under parallel forEach -> " + raceOutcome
                + " — data race, non-deterministic.");

        // FIX: collect(...) handles thread-safe accumulation/merging for you.
        List<Integer> safe = IntStream.range(0, 10_000).parallel().boxed()
                .collect(Collectors.toList());
        expect("parallel collect (safe) size", safe.size(), 10_000);

        // Or use a concurrent collection if you must share one.
        var concurrent = new ConcurrentLinkedQueue<Integer>();
        IntStream.range(0, 10_000).parallel().forEach(concurrent::add);
        expect("ConcurrentLinkedQueue size", concurrent.size(), 10_000);

        // HAZARD 2: order. findFirst is still deterministic; forEach is not, but
        // forEachOrdered restores encounter order (at a performance cost).
        print("note", "Prefer forEachOrdered (or collect) when you need encounter order in parallel.");

        note("Rule of thumb: parallelize only large, CPU-bound, side-effect-free pipelines; measure, don't guess.");
    }
}
