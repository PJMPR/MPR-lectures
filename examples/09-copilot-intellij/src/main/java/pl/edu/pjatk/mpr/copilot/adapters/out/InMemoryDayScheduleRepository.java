package pl.edu.pjatk.mpr.copilot.adapters.out;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import pl.edu.pjatk.mpr.copilot.application.ports.out.DayScheduleRepository;
import pl.edu.pjatk.mpr.copilot.domain.DaySchedule;

public final class InMemoryDayScheduleRepository implements DayScheduleRepository {
    private final Map<LocalDate, DaySchedule> schedules = new HashMap<>();

    public Optional<DaySchedule> findByDate(LocalDate date) {
        return Optional.ofNullable(schedules.get(date));
    }

    public void save(DaySchedule schedule) {
        schedules.put(schedule.date(), schedule);
    }
}
