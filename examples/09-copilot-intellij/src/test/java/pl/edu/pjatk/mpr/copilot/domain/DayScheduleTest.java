package pl.edu.pjatk.mpr.copilot.domain;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class DayScheduleTest {
    private static final LocalDate CONVENTION_DAY = LocalDate.of(2026, 11, 14);
    private static final TimeSlot MORNING = new TimeSlot(LocalTime.of(10, 0), LocalTime.of(11, 0));

    @Test
    void changes_event_room_when_target_room_is_available() {
        var schedule = DaySchedule.empty(CONVENTION_DAY);
        schedule.schedule("opening", "main-stage", MORNING);

        var event = schedule.changeRoom("opening", "auditorium");

        assertEquals("main-stage", event.previousRoomId());
        assertEquals("auditorium", event.newRoomId());
        assertEquals("auditorium", schedule.roomOf("opening"));
    }

    @Test
    void rejects_room_change_when_target_room_is_occupied_at_the_same_time() {
        var schedule = DaySchedule.empty(CONVENTION_DAY);
        schedule.schedule("opening", "main-stage", MORNING);
        schedule.schedule("java-panel", "auditorium", MORNING);

        assertThrows(SchedulingConflict.class,
                () -> schedule.changeRoom("opening", "auditorium"));
        assertEquals("main-stage", schedule.roomOf("opening"));
    }

    @Test
    void rejects_change_for_unknown_event() {
        var schedule = DaySchedule.empty(CONVENTION_DAY);

        assertThrows(UnknownProgramEvent.class,
                () -> schedule.changeRoom("missing", "auditorium"));
    }
}
