package com.reference.streams.demo;

import static com.reference.streams.util.Check.expect;
import static com.reference.streams.util.Check.note;
import static com.reference.streams.util.Check.section;

import com.reference.streams.model.Employee;
import com.reference.streams.model.SampleData;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 12 — {@code flatMap} and {@code mapMulti}. Both turn one element into
 * <em>zero or more</em> output elements (a "one-to-many" map), flattening nested
 * structure. {@code flatMap} returns a stream per element; {@code mapMulti}
 * (Java 16+) pushes outputs to a consumer, avoiding a stream allocation per
 * element when the fan-out is small.
 */
public class FlatMapDemo implements Demo {

    @Override
    public String title() {
        return "12 - flatMap & mapMulti (one-to-many / flattening)";
    }

    @Override
    public void run() {
        section(title());

        // Flatten a list of lists.
        List<List<Integer>> nested = List.of(List.of(1, 2), List.of(3, 4), List.of(5));
        expect("flatMap nested lists",
                nested.stream().flatMap(List::stream).toList(),
                List.of(1, 2, 3, 4, 5));

        // Split sentences into a flat stream of words.
        Pattern ws = Pattern.compile("\\s+");
        long wordCount = SampleData.sentences().stream()
                .flatMap(ws::splitAsStream)
                .count();
        expect("flatMap split words -> total", wordCount, 14L);

        // Distinct words across all sentences.
        List<String> distinctWords = SampleData.sentences().stream()
                .flatMap(ws::splitAsStream)
                .distinct()
                .sorted()
                .toList();
        expect("distinct words count", (long) distinctWords.size(), 11L);

        // Domain example: every distinct skill across the company.
        List<String> allSkills = SampleData.employees().stream()
                .flatMap(e -> e.skills().stream())
                .distinct()
                .sorted()
                .toList();
        expect("distinct skills count", allSkills.size(), 12);

        // Inverted index: skill -> employees who have it (flatMap to pairs, then group).
        var bySkill = SampleData.employees().stream()
                .flatMap(e -> e.skills().stream().map(skill -> java.util.Map.entry(skill, e.name())))
                .collect(Collectors.groupingBy(
                        java.util.Map.Entry::getKey,
                        Collectors.mapping(java.util.Map.Entry::getValue, Collectors.toList())));
        expect("inverted index: who knows Java",
                bySkill.get("Java"), List.of("Aarav", "Diya", "Aditya"));

        // flatMapToInt: flatten to a primitive stream.
        int totalSkillChars = SampleData.employees().stream()
                .flatMapToInt(e -> e.skills().stream().mapToInt(String::length))
                .sum();
        expect("flatMapToInt total skill chars", totalSkillChars > 0, true);

        // mapMulti (Java 16+): same fan-out without building a Stream per element.
        // For each number, emit it and its negation.
        List<Integer> plusMinus = Stream.of(1, 2, 3)
                .<Integer>mapMulti((n, consumer) -> {
                    consumer.accept(n);
                    consumer.accept(-n);
                })
                .toList();
        expect("mapMulti emit n and -n", plusMinus, List.of(1, -1, 2, -2, 3, -3));

        note("Reach for flatMap when each element expands into a collection/stream; mapMulti when fan-out is tiny.");
    }
}
