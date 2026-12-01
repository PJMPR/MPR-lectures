package pl.edu.pjatk.mpr.copilot.application;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import pl.edu.pjatk.mpr.copilot.adapters.out.CollectingParticipantNotifier;
import pl.edu.pjatk.mpr.copilot.adapters.out.InMemoryDayScheduleRepository;
import pl.edu.pjatk.mpr.copilot.application.ports.in.ChangeProgramEventRoomCommand;
import pl.edu.pjatk.mpr.copilot.domain.DaySchedule;
import pl.edu.pjatk.mpr.copilot.domain.TimeSlot;

class ChangeProgramEventRoomServiceTest {
    @Test
    void saves_schedule_and_notifies_participants_after_room_change() {
        var date = LocalDate.of(2026, 11, 14);
        var schedule = DaySchedule.empty(date);
        schedule.schedule("opening", "main-stage",
                new TimeSlot(LocalTime.of(10, 0), LocalTime.of(11, 0)));
        var repository = new InMemoryDayScheduleRepository();
        repository.save(schedule);
        var notifier = new CollectingParticipantNotifier();
        var service = new ChangeProgramEventRoomService(repository, notifier);

        var result = service.handle(new ChangeProgramEventRoomCommand("opening", "auditorium", date));

        assertEquals("auditorium", result.newRoomId());
        assertEquals("opening", notifier.onlyEvent().eventId());
        assertEquals("auditorium", repository.findByDate(date).orElseThrow().roomOf("opening"));
    }
}
