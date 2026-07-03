package com.reference.streams.demo;

import static com.reference.streams.util.Check.expect;
import static com.reference.streams.util.Check.note;
import static com.reference.streams.util.Check.print;
import static com.reference.streams.util.Check.section;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * 01 — Creating streams. A stream is not a data structure; it is a pipeline view
 * over a <em>source</em>. Here are the common sources.
 */
public class StreamCreationDemo implements Demo {

    @Override
    public String title() {
        return "01 - Creating Streams";
    }

    @Override
    public void run() {
        section(title());

        // 1. From a Collection (the most common source).
        List<String> list = List.of("a", "b", "c");
        expect("Collection.stream() -> count", list.stream().count(), 3L);

        // 2. From explicit values.
        expect("Stream.of(values) -> joined",
                Stream.of("x", "y", "z").collect(Collectors.joining()), "xyz");

        // 3. From an array (Arrays.stream gives a typed/primitive stream; here object[]).
        String[] arr = {"p", "q"};
        expect("Arrays.stream(array) -> count", Arrays.stream(arr).count(), 2L);

        // 4. Empty stream — the safe alternative to returning null.
        expect("Stream.empty() -> count", Stream.empty().count(), 0L);

        // 5. Stream.builder() — push elements then build (useful when you can't
        //    express the source as a single expression).
        Stream<String> built = Stream.<String>builder().add("one").add("two").build();
        expect("Stream.builder() -> count", built.count(), 2L);

        // 6. Stream.iterate (functional iteration). 2-arg form is INFINITE, so it
        //    MUST be bounded by limit(). The 3-arg form (Java 9+) has its own
        //    predicate and terminates on its own — like a functional for-loop.
        List<Integer> powersOfTwo = Stream.iterate(1, n -> n * 2).limit(5).toList();
        expect("Stream.iterate(seed, next).limit(5)", powersOfTwo, List.of(1, 2, 4, 8, 16));

        List<Integer> bounded = Stream.iterate(1, n -> n <= 16, n -> n * 2).toList();
        expect("Stream.iterate(seed, hasNext, next)", bounded, List.of(1, 2, 4, 8, 16));

        // 7. Stream.generate — infinite supplier; bound it with limit().
        Random rng = new Random(42);
        List<Integer> dice = Stream.generate(() -> rng.nextInt(6) + 1).limit(3).toList();
        print("Stream.generate(dice).limit(3)", dice);

        // 8. IntStream.range / rangeClosed — the idiomatic counted loop.
        expect("IntStream.range(0,5).sum()", IntStream.range(0, 5).sum(), 10);          // 0+1+2+3+4
        expect("IntStream.rangeClosed(1,5).sum()", IntStream.rangeClosed(1, 5).sum(), 15);

        // 9. String.chars() — an IntStream of code points.
        expect("\"abc\".chars().count()", "abc".chars().count(), 3L);

        // 10. Pattern.splitAsStream — lazy splitting, unlike String.split which is eager.
        long words = Pattern.compile("\\s+").splitAsStream("the quick brown fox").count();
        expect("Pattern.splitAsStream(...) -> words", words, 4L);

        // 11. Stream.concat — glue two streams together.
        expect("Stream.concat(a,b) -> count",
                Stream.concat(Stream.of(1, 2), Stream.of(3)).count(), 3L);

        note("Each stream is single-use: once a terminal op runs, the stream is consumed.");
    }
}
