package com.reference.streams.demo;

import static com.reference.streams.util.Check.expect;
import static com.reference.streams.util.Check.note;
import static com.reference.streams.util.Check.section;

import java.util.List;
import java.util.stream.Stream;

/**
 * 04 — {@code reduce}: folding a stream into a single value. There are three
 * overloads, and understanding the third (with a combiner) is the key to writing
 * correct parallel reductions.
 */
public class ReduceOperationsDemo implements Demo {

    @Override
    public String title() {
        return "04 - Reduce (identity / accumulator / combiner)";
    }

    @Override
    public void run() {
        section(title());

        List<Integer> nums = List.of(1, 2, 3, 4, 5);

        // FORM 1: reduce(accumulator) -> Optional<T>. No identity, so empty streams
        // yield an empty Optional.
        expect("reduce((a,b)->a+b)",
                nums.stream().reduce(Integer::sum).orElseThrow(), 15);

        // FORM 2: reduce(identity, accumulator) -> T. Identity is returned for an
        // empty stream and must be a true identity (id op x == x).
        expect("reduce(0, sum)", nums.stream().reduce(0, Integer::sum), 15);
        expect("reduce(1, product)", nums.stream().reduce(1, (a, b) -> a * b), 120);

        // FORM 3: reduce(identity, accumulator, combiner) -> U. Used when the result
        // type U differs from the element type T, OR for parallel reduction. The
        // combiner merges partial results from different threads.
        // Here we reduce a Stream<String> down to a total character count (int).
        List<String> words = List.of("alpha", "beta", "gamma");
        int totalChars = words.stream().reduce(
                0,                                   // identity (U = Integer)
                (partialLen, str) -> partialLen + str.length(), // accumulator: U,T -> U
                Integer::sum);                       // combiner: U,U -> U (used in parallel)
        expect("reduce(0, len-accumulate, sum-combine)", totalChars, 14); // 5+4+5

        // The same computation done in PARALLEL must yield the same answer because
        // the operation is associative and the identity/combiner are correct.
        int totalCharsParallel = words.parallelStream()
                .reduce(0, (p, s) -> p + s.length(), Integer::sum);
        expect("...same result in parallel", totalCharsParallel, 14);

        note("reduce must be associative and stateless; the combiner is what makes parallel folds correct.");

        // A common gotcha: string concatenation with reduce is O(n^2) and the
        // 'identity' "" is fine, but for joining prefer Collectors.joining.
        String joined = Stream.of("a", "b", "c").reduce("", String::concat);
        expect("reduce concat (works but use joining instead)", joined, "abc");
    }
}
