package pl.edu.pjatk.mpr.copilot.application.ports.out;

import java.time.LocalDate;
import java.util.Optional;
import pl.edu.pjatk.mpr.copilot.domain.DaySchedule;

public interface DayScheduleRepository {
    Optional<DaySchedule> findByDate(LocalDate date);
    void save(DaySchedule schedule);
}
