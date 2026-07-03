package com.reference.streams.util;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tiny zero-dependency helper used inside the demos.
 *
 * <p>It does two jobs:
 * <ul>
 *   <li>{@link #print} – pretty-prints a labelled result so running the program
 *       reads like an annotated tutorial.</li>
 *   <li>{@link #expect} – asserts the result equals what the comment claims, so
 *       the whole program is also a self-checking test suite. If any expectation
 *       fails the program exits non-zero, which makes it CI-friendly.</li>
 * </ul>
 * The full JUnit 5 suite under {@code src/test} covers the same ground for Maven
 * builds; this keeps the runnable program honest even with just a JDK.
 */
public final class Check {

    private static final AtomicInteger PASS = new AtomicInteger();

    private Check() {
    }

    /** Print a labelled value. */
    public static void print(String label, Object value) {
        System.out.printf("  %-46s %s%n", label + ":", value);
    }

    /** Print a labelled value AND assert it equals the expected value. */
    public static <T> void expect(String label, T actual, T expected) {
        if (!Objects.equals(actual, expected)) {
            throw new AssertionError(
                    "FAILED [" + label + "] expected <" + expected + "> but was <" + actual + ">");
        }
        PASS.incrementAndGet();
        System.out.printf("  %-46s %s   \u2713%n", label + ":", actual);
    }

    public static void section(String title) {
        System.out.println();
        System.out.println("=".repeat(78));
        System.out.println("  " + title);
        System.out.println("=".repeat(78));
    }

    public static void note(String text) {
        System.out.println("  // " + text);
    }

    public static int totalChecks() {
        return PASS.get();
    }
}
