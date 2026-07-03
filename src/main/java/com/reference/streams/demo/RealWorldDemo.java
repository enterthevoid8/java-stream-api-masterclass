package com.reference.streams.demo;

import static com.reference.streams.util.Check.expect;
import static com.reference.streams.util.Check.note;
import static com.reference.streams.util.Check.section;

import com.reference.streams.model.Employee;
import com.reference.streams.model.SampleData;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 13 — Putting it together: realistic analytics over the employee dataset, the
 * kind of thing you actually reach for streams to do.
 */
public class RealWorldDemo implements Demo {

    @Override
    public String title() {
        return "13 - Real-world Analytics (composing the operations)";
    }

    @Override
    public void run() {
        section(title());
        List<Employee> staff = SampleData.employees();

        // Top 3 earners (sort desc, take 3, project to names).
        List<String> top3 = staff.stream()
                .sorted(Comparator.comparingDouble(Employee::salary).reversed())
                .limit(3)
                .map(Employee::name)
                .toList();
        expect("top 3 earners", top3, List.of("Kabir", "Diya", "Aarav"));

        // Multi-key sort: by department asc, then salary desc — first entry.
        Employee firstSorted = staff.stream()
                .sorted(Comparator.comparing(Employee::department)
                        .thenComparing(Comparator.comparingDouble(Employee::salary).reversed()))
                .findFirst().orElseThrow();
        expect("sort by dept asc, salary desc -> first", firstSorted.name(), "Kabir");

        // Headcount and payroll per department, sorted by spend.
        Map<String, Double> payrollByDept = staff.stream()
                .collect(Collectors.groupingBy(Employee::department,
                        Collectors.summingDouble(Employee::salary)));
        String biggestSpendDept = payrollByDept.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElseThrow();
        expect("department with biggest payroll", biggestSpendDept, "Engineering");

        // Average age per department, rounded.
        Map<String, Double> avgAge = staff.stream()
                .collect(Collectors.groupingBy(Employee::department,
                        Collectors.averagingInt(Employee::age)));
        expect("avg age Sales", avgAge.get("Sales"), 36.0); // (27+45)/2

        // Skill frequency leaderboard across the company (flatMap + group + count).
        // Java, React and Leadership all appear 3 times, so we break the tie
        // deterministically by alphabetical key — never rely on HashMap order.
        Map<String, Long> skillFreq = staff.stream()
                .flatMap(e -> e.skills().stream())
                .collect(Collectors.groupingBy(s -> s, Collectors.counting()));
        String mostCommonSkill = skillFreq.entrySet().stream()
                .sorted(Comparator.<Map.Entry<String, Long>>comparingLong(Map.Entry::getValue)
                        .reversed()
                        .thenComparing(Map.Entry::getKey))
                .map(Map.Entry::getKey)
                .findFirst().orElseThrow();
        expect("most common skill (ties broken alphabetically)", mostCommonSkill, "Java");

        // A formatted report line per department: "Dept: n people, avg ₹X".
        String report = staff.stream()
                .collect(Collectors.groupingBy(Employee::department,
                        java.util.TreeMap::new,
                        Collectors.teeing(
                                Collectors.counting(),
                                Collectors.averagingDouble(Employee::salary),
                                (n, avg) -> n + " people, avg " + Math.round(avg))))
                .entrySet().stream()
                .map(e -> e.getKey() + ": " + e.getValue())
                .collect(Collectors.joining(" | "));
        expect("formatted report",
                report,
                "Engineering: 4 people, avg 107000 | HR: 2 people, avg 61000 | "
                        + "Marketing: 2 people, avg 80000 | Sales: 2 people, avg 75000");

        note("These compose a handful of operations — readable, declarative, and easy to change.");
    }
}
