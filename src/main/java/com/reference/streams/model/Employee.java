package com.reference.streams.model;

import java.util.List;

/**
 * Immutable domain object used across the demos.
 *
 * <p>A {@code record} is perfect for stream examples: it is immutable (so it is
 * safe to share across parallel streams), gives us {@code equals}/{@code hashCode}
 * for free (so {@code distinct()} and {@code Collectors.toSet()} behave), and a
 * readable {@code toString()} for printing results.
 */
public record Employee(
        int id,
        String name,
        String department,
        int age,
        double salary,
        List<String> skills) {

    public Employee {
        // Defensive copy so the record stays truly immutable even if the caller
        // mutates the list afterwards. Important for parallel-stream safety.
        skills = List.copyOf(skills);
    }
}
