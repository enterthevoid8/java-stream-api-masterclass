package com.reference.streams.demo;

import static com.reference.streams.util.Check.expect;
import static com.reference.streams.util.Check.note;
import static com.reference.streams.util.Check.section;

import java.util.List;
import java.util.Optional;

/**
 * 11 — {@link Optional} and streams. Several terminal ops return {@code Optional}
 * because the answer may not exist (empty stream, no match). And
 * {@code Optional.stream()} bridges the two worlds: it turns an Optional into a
 * 0-or-1 element stream, perfect for flat-mapping away the empties.
 */
public class OptionalStreamDemo implements Demo {

    @Override
    public String title() {
        return "11 - Optional + Streams (findFirst/reduce return Optional; Optional.stream() to flatten)";
    }

    @Override
    public void run() {
        section(title());

        // Empty stream -> empty Optional, handled with orElse.
        Optional<Integer> max = List.<Integer>of().stream().max(Integer::compareTo);
        expect("max of empty -> isPresent", max.isPresent(), false);
        expect("max of empty -> orElse(-1)", max.orElse(-1), -1);

        // map/filter on the Optional result.
        String label = List.of(3, 1, 2).stream().max(Integer::compareTo)
                .map(n -> "max=" + n)
                .orElse("none");
        expect("optional.map", label, "max=3");

        // Optional.stream() (Java 9+): flat-map a stream of Optionals, dropping
        // empties in one clean step instead of filter(isPresent).map(get).
        List<Optional<String>> maybe = List.of(
                Optional.of("a"), Optional.empty(), Optional.of("c"), Optional.empty());
        List<String> present = maybe.stream()
                .flatMap(Optional::stream)
                .toList();
        expect("flatMap(Optional::stream)", present, List.of("a", "c"));

        // Same idea applied to a lookup that may fail per element.
        List<String> ids = List.of("12", "x", "34", "yy", "56");
        List<Integer> parsed = ids.stream()
                .flatMap(s -> parseInt(s).stream())   // bad entries vanish
                .toList();
        expect("parse-or-skip via Optional.stream", parsed, List.of(12, 34, 56));

        note("Optional.stream() is the idiomatic way to keep only the values that exist.");
    }

    /** A safe parser returning Optional instead of throwing. */
    private static Optional<Integer> parseInt(String s) {
        try {
            return Optional.of(Integer.parseInt(s));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
