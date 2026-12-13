package pl.edu.pjatk.mpr.scheduling;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Schedule {
    private final Map<LocalDate, DaySchedule> days = new LinkedHashMap<>();

    public DaySchedule day(LocalDate date) {
        return days.computeIfAbsent(date, DaySchedule::new);
    }

    public Map<LocalDate, DaySchedule> days() {
        return Map.copyOf(days);
    }
}
