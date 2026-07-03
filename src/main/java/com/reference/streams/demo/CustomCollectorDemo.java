package com.reference.streams.demo;

import static com.reference.streams.util.Check.expect;
import static com.reference.streams.util.Check.note;
import static com.reference.streams.util.Check.section;

import java.util.List;
import java.util.StringJoiner;
import java.util.stream.Collector;

/**
 * 08 — Writing your own {@link Collector}. Most needs are covered by the built-in
 * factory methods, but understanding the five pieces of a Collector demystifies
 * the whole {@code collect} machinery.
 *
 * <p>A Collector&lt;T, A, R&gt; has:
 * <ul>
 *   <li>supplier()   — create a new mutable accumulator A</li>
 *   <li>accumulator()— fold one element T into the accumulator A</li>
 *   <li>combiner()   — merge two accumulators (needed for parallel)</li>
 *   <li>finisher()   — transform the accumulator A into the result R</li>
 *   <li>characteristics() — hints like UNORDERED / CONCURRENT / IDENTITY_FINISH</li>
 * </ul>
 */
public class CustomCollectorDemo implements Demo {

    @Override
    public String title() {
        return "08 - Custom Collector (implementing the Collector contract)";
    }

    @Override
    public void run() {
        section(title());

        // A custom collector that joins strings as a bulleted list.
        Collector<String, StringJoiner, String> bulletList = Collector.of(
                () -> new StringJoiner("\n- ", "- ", ""), // supplier
                StringJoiner::add,                          // accumulator
                StringJoiner::merge,                        // combiner (parallel)
                StringJoiner::toString);                    // finisher

        String result = List.of("Buy milk", "Walk dog", "Write code").stream()
                .collect(bulletList);
        expect("custom bulletList collector",
                result, "- Buy milk\n- Walk dog\n- Write code");

        // A custom averaging collector built from scratch (long[] = {sum, count}).
        Collector<Integer, long[], Double> average = Collector.of(
                () -> new long[2],
                (acc, n) -> { acc[0] += n; acc[1]++; },
                (a, b) -> { a[0] += b[0]; a[1] += b[1]; return a; },
                acc -> acc[1] == 0 ? 0.0 : (double) acc[0] / acc[1]);

        expect("custom average collector",
                List.of(2, 4, 6, 8).stream().collect(average), 5.0);

        // Verify it is parallel-safe: same answer with a parallel stream.
        expect("custom average collector (parallel)",
                List.of(2, 4, 6, 8).parallelStream().collect(average), 5.0);

        note("The combiner is exercised only on parallel streams; get it wrong and sequential code still 'works'.");
    }
}
