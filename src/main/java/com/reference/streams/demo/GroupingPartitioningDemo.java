package com.reference.streams.demo;

import static com.reference.streams.util.Check.expect;
import static com.reference.streams.util.Check.note;
import static com.reference.streams.util.Check.section;

import com.reference.streams.model.Employee;
import com.reference.streams.model.SampleData;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 07 — Collectors, part 2: the powerful multi-level recipes. {@code groupingBy}
 * and {@code partitioningBy} accept a <em>downstream</em> collector, which is
 * what lets you build maps-of-counts, maps-of-averages, nested maps, and so on.
 */
public class GroupingPartitioningDemo implements Demo {

    @Override
    public String title() {
        return "07 - Collectors II (groupingBy/partitioningBy/mapping/filtering/flatMapping/collectingAndThen/teeing)";
    }

    @Override
    public void run() {
        section(title());
        List<Employee> staff = SampleData.employees();

        // groupingBy(classifier) -> Map<K, List<T>>.
        Map<String, List<Employee>> byDept =
                staff.stream().collect(Collectors.groupingBy(Employee::department));
        expect("groupingBy(dept) -> Engineering size", byDept.get("Engineering").size(), 4);

        // groupingBy + downstream counting -> Map<K, Long>.
        Map<String, Long> countByDept = staff.stream()
                .collect(Collectors.groupingBy(Employee::department, Collectors.counting()));
        expect("groupingBy + counting -> Sales", countByDept.get("Sales"), 2L);

        // groupingBy + averagingDouble.
        Map<String, Double> avgSalaryByDept = staff.stream()
                .collect(Collectors.groupingBy(Employee::department,
                        Collectors.averagingDouble(Employee::salary)));
        expect("avg salary Engineering",
                avgSalaryByDept.get("Engineering"), 107_000.0); // (95+120+145+68)k / 4

        // groupingBy + mapping (transform elements before the downstream collects).
        Map<String, List<String>> namesByDept = staff.stream()
                .collect(Collectors.groupingBy(Employee::department,
                        Collectors.mapping(Employee::name, Collectors.toList())));
        expect("mapping names -> HR", namesByDept.get("HR"), List.of("Reyansh", "Myra"));

        // groupingBy + filtering (Java 9+) — keep the group key even if it empties,
        // unlike pre-filtering the stream which would drop empty groups.
        Map<String, List<Employee>> seniorsByDept = staff.stream()
                .collect(Collectors.groupingBy(Employee::department,
                        Collectors.filtering(e -> e.age() >= 40, Collectors.toList())));
        expect("filtering(age>=40) Sales count", seniorsByDept.get("Sales").size(), 1); // Vivaan(45)
        expect("filtering keeps empty group (Marketing)", seniorsByDept.get("Marketing").size(), 0);

        // groupingBy + flatMapping (Java 9+) — flatten a per-element collection
        // (here, each employee's skills) into the group.
        Map<String, Long> skillCountByDept = staff.stream()
                .collect(Collectors.groupingBy(Employee::department,
                        Collectors.flatMapping(e -> e.skills().stream(), Collectors.counting())));
        expect("flatMapping skills count Engineering", skillCountByDept.get("Engineering"), 11L);

        // Multi-level grouping: group by dept, then by an age bucket.
        Map<String, Map<String, List<Employee>>> deptThenBand = staff.stream()
                .collect(Collectors.groupingBy(Employee::department,
                        Collectors.groupingBy(e -> e.age() < 35 ? "younger" : "older")));
        expect("dept->band Engineering/younger count",
                deptThenBand.get("Engineering").get("younger").size(), 3); // Aarav(29), Diya(34), Aditya(23)

        // collectingAndThen — post-process the finished collection (e.g. make it
        // unmodifiable, or unwrap an Optional).
        List<String> immutableNames = staff.stream().limit(2).map(Employee::name)
                .collect(Collectors.collectingAndThen(
                        Collectors.toList(), List::copyOf));
        expect("collectingAndThen -> copyOf", immutableNames, List.of("Aarav", "Diya"));

        // groupingBy + collectingAndThen(maxBy, unwrap) — top earner per department.
        Map<String, String> topEarnerByDept = staff.stream()
                .collect(Collectors.groupingBy(Employee::department,
                        Collectors.collectingAndThen(
                                Collectors.maxBy((a, b) -> Double.compare(a.salary(), b.salary())),
                                opt -> opt.map(Employee::name).orElse("?"))));
        expect("top earner Engineering", topEarnerByDept.get("Engineering"), "Kabir");

        // partitioningBy -> Map<Boolean, List<T>>, ALWAYS has both true & false keys.
        Map<Boolean, List<Employee>> highEarners = staff.stream()
                .collect(Collectors.partitioningBy(e -> e.salary() >= 90_000));
        expect("partitioningBy(>=90k) true count", highEarners.get(true).size(), 4);
        expect("partitioningBy false count", highEarners.get(false).size(), 6);

        // teeing (Java 12+) — run TWO collectors over one stream and merge the
        // results. Classic use: compute an average in a single pass via sum & count.
        double avgSalary = staff.stream().collect(Collectors.teeing(
                Collectors.summingDouble(Employee::salary),
                Collectors.counting(),
                (sum, n) -> sum / n));
        expect("teeing(sum, count -> avg)", avgSalary, 86_000.0);

        note("partitioningBy always yields keys true AND false; groupingBy only yields keys that occur.");
    }
}
