package com.reference.streams;

import com.reference.streams.demo.CollectorsBasicsDemo;
import com.reference.streams.demo.CustomCollectorDemo;
import com.reference.streams.demo.Demo;
import com.reference.streams.demo.FlatMapDemo;
import com.reference.streams.demo.GroupingPartitioningDemo;
import com.reference.streams.demo.IntermediateOperationsDemo;
import com.reference.streams.demo.LazinessDemo;
import com.reference.streams.demo.OptionalStreamDemo;
import com.reference.streams.demo.ParallelStreamsDemo;
import com.reference.streams.demo.PitfallsDemo;
import com.reference.streams.demo.PrimitiveStreamsDemo;
import com.reference.streams.demo.RealWorldDemo;
import com.reference.streams.demo.ReduceOperationsDemo;
import com.reference.streams.demo.StreamCreationDemo;
import com.reference.streams.demo.TerminalOperationsDemo;
import com.reference.streams.util.Check;
import java.util.List;

/**
 * Runnable tour of the entire {@code java.util.stream} API.
 *
 * <p>Run with no arguments to execute every section, or pass a number (1-14) to
 * run just that section, e.g. {@code java ... Main 7}.
 *
 * <p>Every printed line ending in {@code \u2713} is an assertion that passed, so a
 * clean run (exit code 0) means every example produced exactly the documented
 * result.
 */
public final class Main {

    private static final List<Demo> DEMOS = List.of(
            new StreamCreationDemo(),          // 1
            new IntermediateOperationsDemo(),  // 2
            new TerminalOperationsDemo(),      // 3
            new ReduceOperationsDemo(),        // 4
            new PrimitiveStreamsDemo(),        // 5
            new CollectorsBasicsDemo(),        // 6
            new GroupingPartitioningDemo(),    // 7
            new CustomCollectorDemo(),         // 8
            new ParallelStreamsDemo(),         // 9
            new LazinessDemo(),                // 10
            new OptionalStreamDemo(),          // 11
            new FlatMapDemo(),                 // 12
            new RealWorldDemo(),               // 13
            new PitfallsDemo());               // 14

    private Main() {
    }

    public static void main(String[] args) {
        // Ensure the checkmarks/dashes render the same on every platform (Windows
        // consoles often default to cp1252).
        System.setOut(new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8));

        System.out.println("Java Stream API — Complete, Self-verifying Reference");
        System.out.println("Running on Java " + Runtime.version());

        if (args.length == 1) {
            int idx = Integer.parseInt(args[0]) - 1;
            if (idx < 0 || idx >= DEMOS.size()) {
                System.err.println("Section must be 1.." + DEMOS.size());
                System.exit(2);
            }
            DEMOS.get(idx).run();
        } else {
            DEMOS.forEach(Demo::run);
        }

        System.out.println();
        System.out.println("-".repeat(78));
        System.out.println("All sections completed. Assertions passed: " + Check.totalChecks());
    }
}
