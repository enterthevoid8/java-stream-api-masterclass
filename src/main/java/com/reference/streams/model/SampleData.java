package com.reference.streams.model;

import java.util.List;

/**
 * Central, reusable sample dataset. Kept in one place so every demo tells a
 * story about the same people and the printed numbers line up across sections.
 */
public final class SampleData {

    private SampleData() {
    }

    public static List<Employee> employees() {
        return List.of(
                new Employee(1, "Aarav", "Engineering", 29, 95_000, List.of("Java", "AWS", "React")),
                new Employee(2, "Diya", "Engineering", 34, 120_000, List.of("Java", "Go", "Kubernetes")),
                new Employee(3, "Kabir", "Engineering", 41, 145_000, List.of("Go", "AWS", "Terraform")),
                new Employee(4, "Ananya", "Sales", 27, 60_000, List.of("Negotiation", "CRM")),
                new Employee(5, "Vivaan", "Sales", 45, 90_000, List.of("CRM", "Leadership")),
                new Employee(6, "Ishaan", "Marketing", 31, 72_000, List.of("SEO", "Analytics", "React")),
                new Employee(7, "Saanvi", "Marketing", 38, 88_000, List.of("Analytics", "Leadership")),
                new Employee(8, "Reyansh", "HR", 50, 70_000, List.of("Recruiting", "Leadership")),
                new Employee(9, "Myra", "HR", 26, 52_000, List.of("Recruiting")),
                new Employee(10, "Aditya", "Engineering", 23, 68_000, List.of("Java", "React")));
    }

    /** A few words for text-processing / flatMap examples. */
    public static List<String> sentences() {
        return List.of(
                "the quick brown fox",
                "jumps over the lazy dog",
                "the dog was not amused");
    }
}
