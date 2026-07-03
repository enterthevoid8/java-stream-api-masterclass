package com.reference.streams.demo;

import static com.reference.streams.util.Check.expect;
import static com.reference.streams.util.Check.note;
import static com.reference.streams.util.Check.section;

import com.reference.streams.model.Employee;
import com.reference.streams.model.SampleData;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 06 — Collectors, part 1: turning a stream into containers and summaries.
 * {@code collect} is the most flexible terminal op; {@link Collectors} ships
 * dozens of ready-made recipes.
 */
public class CollectorsBasicsDemo implements Demo {

    @Override
    public String title() {
        return "06 - Collectors I (toList/toSet/toMap/joining/counting/summing/averaging/minBy/reducing)";
    }

    @Override
    public void run() {
        section(title());
        List<Employee> staff = SampleData.employees();

        // toList / toSet / toCollection (pick a concrete impl).
        expect("toList size", staff.stream().map(Employee::name).collect(Collectors.toList()).size(), 10);
        Set<String> depts = staff.stream().map(Employee::department).collect(Collectors.toSet());
        expect("toSet (distinct depts)", depts.size(), 4);
        LinkedList<String> ll = staff.stream().map(Employee::name)
                .collect(Collectors.toCollection(LinkedList::new));
        expect("toCollection(LinkedList::new) firstName", ll.getFirst(), "Aarav");

        // Unmodifiable variants (Java 10+).
        List<String> immutable = Stream.of("a", "b").collect(Collectors.toUnmodifiableList());
        expect("toUnmodifiableList", immutable, List.of("a", "b"));

        // toMap(keyFn, valueFn) — beware duplicate keys throw IllegalStateException;
        // supply a merge function to resolve collisions.
        Map<Integer, String> byId = staff.stream()
                .collect(Collectors.toMap(Employee::id, Employee::name));
        expect("toMap id->name (id 3)", byId.get(3), "Kabir");

        Map<String, Double> highestPaidPerDept = staff.stream()
                .collect(Collectors.toMap(
                        Employee::department,
                        Employee::salary,
                        Math::max));            // merge: keep the larger salary
        expect("toMap with merge (Engineering top salary)",
                highestPaidPerDept.get("Engineering"), 145_000.0);

        // toMap into a specific map type (TreeMap -> sorted keys).
        Map<String, Long> countByDept = staff.stream()
                .collect(Collectors.groupingBy(Employee::department,
                        TreeMap::new, Collectors.counting()));
        expect("groupingBy into TreeMap (first key sorted)",
                countByDept.keySet().iterator().next(), "Engineering");

        // joining — the right tool for building delimited strings.
        String names = staff.stream().limit(3).map(Employee::name)
                .collect(Collectors.joining(", ", "[", "]"));
        expect("joining(\", \", \"[\", \"]\")", names, "[Aarav, Diya, Kabir]");

        // Numeric summarizing collectors.
        expect("counting()", staff.stream().collect(Collectors.counting()), 10L);
        expect("summingDouble(salary)",
                staff.stream().collect(Collectors.summingDouble(Employee::salary)), 860_000.0);
        expect("averagingInt(age)",
                staff.stream().collect(Collectors.averagingInt(Employee::age)), 34.4);

        // summarizingDouble — count/sum/min/max/avg in one pass.
        var salaryStats = staff.stream()
                .collect(Collectors.summarizingDouble(Employee::salary));
        expect("summarizing salary max", salaryStats.getMax(), 145_000.0);

        // minBy / maxBy — Optional-returning reductions inside collect.
        Employee youngest = staff.stream()
                .collect(Collectors.minBy((a, b) -> Integer.compare(a.age(), b.age())))
                .orElseThrow();
        expect("minBy(age) -> name", youngest.name(), "Aditya");

        // reducing — general fold as a collector (handy as a downstream collector).
        double payroll = staff.stream()
                .collect(Collectors.reducing(0.0, Employee::salary, Double::sum));
        expect("reducing(0.0, salary, sum)", payroll, 860_000.0);

        note("toMap throws on duplicate keys unless you pass a merge function — a very common bug.");
    }
}
