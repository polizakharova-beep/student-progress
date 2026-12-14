package ru.university.studentprogress.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record StatisticsSummary(String attendance, String defenses) {
    public static StatisticsSummary of(List<Map<String,Object>> students) {
        long visited = 0, lessons = 0, defended = 0, works = 0;
        for (var student : students) {
            visited += count(student,"present") + count(student,"late");
            lessons += count(student,"lessons");
            defended += count(student,"defenses");
            works += count(student,"works");
        }
        return new StatisticsSummary(display(visited, lessons), display(defended, works));
    }

    static List<Map<String,Object>> withPercentages(List<Map<String,Object>> students) {
        return students.stream().map(student -> {
            Map<String,Object> row = new LinkedHashMap<>(student);
            var percentages = of(List.of(student));
            row.put("attendancePercent", percentages.attendance());
            row.put("defensePercent", percentages.defenses());
            return row;
        }).toList();
    }

    private static long count(Map<String,Object> row, String column) {
        return ((Number)row.get(column)).longValue();
    }

    static BigDecimal percent(long count, long total) {
        return total == 0 ? null : BigDecimal.valueOf(count).movePointRight(2)
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }

    private static String display(long count, long total) {
        var value = percent(count,total);
        return value == null ? "—" : value.stripTrailingZeros().toPlainString().replace('.', ',') + "%";
    }
}
