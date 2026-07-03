package com.reference.streams;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.reference.streams.model.Employee;
import com.reference.streams.model.SampleData;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * JUnit 5 mirror of the runnable tour. {@code mvn test} runs this; it requires
 * internet the first time to download JUnit. The {@code Main} program is the
 * offline, zero-dependency equivalent.
 */
@DisplayName("java.util.stream API")
class StreamApiTest {

    private final List<Employee> staff = SampleData.employees();

    @Nested
    @DisplayName("creation & intermediate ops")
    class CreationAndIntermediate {

        @Test
        void iterateIsBoundedByLimit() {
            assertEquals(List.of(1, 2, 4, 8, 16),
                    Stream.iterate(1, n -> n * 2).limit(5).toList());
        }

        @Test
        void filterMapDistinctSorted() {
            assertEquals(List.of(2, 4, 6, 8),
                    Stream.of(5, 3, 8, 1, 9, 2, 4, 6).filter(n -> n % 2 == 0).sorted().toList());
        }

        @Test
        void takeWhileStopsAtFirstFailure() {
            assertEquals(List.of(5, 3),
                    Stream.of(5, 3, 8, 1).takeWhile(n -> n < 8).toList());
        }

        @Test
        void dropWhileIsTheComplement() {
            assertEquals(List.of(8, 1),
                    Stream.of(5, 3, 8, 1).dropWhile(n -> n < 8).toList());
        }
    }

    @Nested
    @DisplayName("terminal ops")
    class Terminal {

        @Test
        void matchOpsShortCircuit() {
            List<Integer> nums = List.of(5, 3, 8, 1, 9, 2);
            assertTrue(nums.stream().anyMatch(n -> n > 8));
            assertTrue(nums.stream().allMatch(n -> n > 0));
            assertTrue(nums.stream().noneMatch(n -> n < 0));
        }

        @Test
        void findFirstIsDeterministic() {
            assertEquals(5, (int) Stream.of(5, 3, 8).filter(n -> n > 4).findFirst().orElseThrow());
        }

        @Test
        void maxOfEmptyIsEmptyOptional() {
            assertFalse(Stream.<Integer>of().max(Integer::compareTo).isPresent());
        }
    }

    @Nested
    @DisplayName("reduce")
    class Reduce {

        @Test
        void identityAccumulator() {
            assertEquals(15, (int) Stream.of(1, 2, 3, 4, 5).reduce(0, Integer::sum));
            assertEquals(120, (int) Stream.of(1, 2, 3, 4, 5).reduce(1, (a, b) -> a * b));
        }

        @Test
        void threeArgFormMatchesInParallel() {
            List<String> words = List.of("alpha", "beta", "gamma");
            int seq = words.stream().reduce(0, (p, s) -> p + s.length(), Integer::sum);
            int par = words.parallelStream().reduce(0, (p, s) -> p + s.length(), Integer::sum);
            assertEquals(14, seq);
            assertEquals(seq, par);
        }
    }

    @Nested
    @DisplayName("primitive streams")
    class Primitives {

        @Test
        void rangeSumAndStats() {
            assertEquals(55, IntStream.rangeClosed(1, 10).sum());
            var stats = IntStream.rangeClosed(1, 100).summaryStatistics();
            assertEquals(5050L, stats.getSum());
            assertEquals(50.5, stats.getAverage());
        }

        @Test
        void mapToIntAvoidsBoxing() {
            assertEquals(6, List.of("a", "bb", "ccc").stream().mapToInt(String::length).sum());
        }
    }

    @Nested
    @DisplayName("collectors")
    class Collectors_ {

        @Test
        void toMapNeedsMergeOnDuplicateKeys() {
            assertThrows(IllegalStateException.class, () ->
                    Stream.of("apple", "avocado").collect(Collectors.toMap(s -> s.charAt(0), s -> s)));

            Map<Character, String> merged = Stream.of("apple", "avocado")
                    .collect(Collectors.toMap(s -> s.charAt(0), s -> s, (a, b) -> a + "," + b));
            assertEquals("apple,avocado", merged.get('a'));
        }

        @Test
        void groupingByWithCounting() {
            Map<String, Long> byDept = staff.stream()
                    .collect(Collectors.groupingBy(Employee::department, Collectors.counting()));
            assertEquals(4L, (long) byDept.get("Engineering"));
            assertEquals(2L, (long) byDept.get("Sales"));
        }

        @Test
        void groupingByWithAveraging() {
            Map<String, Double> avg = staff.stream()
                    .collect(Collectors.groupingBy(Employee::department,
                            Collectors.averagingDouble(Employee::salary)));
            assertEquals(107_000.0, (double) avg.get("Engineering"));
        }

        @Test
        void partitioningByAlwaysHasBothKeys() {
            Map<Boolean, List<Employee>> p = staff.stream()
                    .collect(Collectors.partitioningBy(e -> e.salary() >= 90_000));
            assertEquals(4, p.get(true).size());
            assertEquals(6, p.get(false).size());
        }

        @Test
        void teeingComputesAverageInOnePass() {
            double avg = staff.stream().collect(Collectors.teeing(
                    Collectors.summingDouble(Employee::salary),
                    Collectors.counting(),
                    (sum, n) -> sum / n));
            assertEquals(86_000.0, avg);
        }
    }

    @Nested
    @DisplayName("flatMap & Optional")
    class FlatMapAndOptional {

        @Test
        void flattenNestedLists() {
            assertEquals(List.of(1, 2, 3, 4, 5),
                    Stream.of(List.of(1, 2), List.of(3, 4), List.of(5))
                            .flatMap(List::stream).toList());
        }

        @Test
        void optionalStreamDropsEmpties() {
            List<String> present = Stream.of(Optional.of("a"), Optional.<String>empty(), Optional.of("c"))
                    .flatMap(Optional::stream).toList();
            assertEquals(List.of("a", "c"), present);
        }
    }

    @Nested
    @DisplayName("semantics & pitfalls")
    class Semantics {

        @Test
        void streamIsSingleUse() {
            Stream<Integer> s = Stream.of(1, 2, 3);
            s.forEach(x -> { });
            assertThrows(IllegalStateException.class, () -> s.forEach(x -> { }));
        }

        @Test
        void intermediateOpsAreLazy() {
            int[] ran = {0};
            Stream.of(1, 2, 3).map(n -> { ran[0]++; return n; }); // no terminal op
            assertEquals(0, ran[0]);
        }

        @Test
        void infiniteStreamWithLimitTerminates() {
            assertEquals(List.of(64, 81, 100),
                    Stream.iterate(1, n -> n + 1).map(n -> n * n).filter(sq -> sq > 50).limit(3).toList());
        }
    }
}
