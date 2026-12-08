package pl.edu.pjatk.mpr.scheduling;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DayScheduleTest {
    private static final LocalDate DAY = LocalDate.of(2026, 5, 16);
    private static final Room MAIN = new Room("main", "Sala Główna");

    @Test void schedules_and_finds_an_event() {
        var schedule = new DaySchedule(DAY);
        var event = event("e-1", 10, 0, 11, 0);
        schedule.schedule(event);
        assertSame(event, schedule.find(new EventId("e-1")));
    }

    @Test void rejects_duplicate_event_id() {
        var schedule = new DaySchedule(DAY);
        schedule.schedule(event("e-1", 10, 0, 11, 0));
        assertThrows(SchedulingException.class, () -> schedule.schedule(event("e-1", 12, 0, 13, 0)));
    }

    @Test void cancellation_changes_status_but_keeps_history() {
        var schedule = new DaySchedule(DAY);
        schedule.schedule(event("e-1", 10, 0, 11, 0));
        schedule.cancel(new EventId("e-1"));
        assertEquals(EventStatus.CANCELLED, schedule.find(new EventId("e-1")).status());
        assertEquals(1, schedule.events().size());
    }

    private static ScheduledEvent event(String id, int startHour, int startMinute, int endHour, int endMinute) {
        return new ScheduledEvent(new EventId(id), "Panel", new TimeSlot(
                LocalDateTime.of(DAY, java.time.LocalTime.of(startHour, startMinute)),
                LocalDateTime.of(DAY, java.time.LocalTime.of(endHour, endMinute))), MAIN,
                Set.of(new Speaker("s-1", "Ada Nowak")));
    }
}
