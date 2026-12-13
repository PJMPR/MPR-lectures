package pl.edu.pjatk.mpr.scheduling;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TimeSlotTest {
    private static LocalDateTime at(int hour, int minute) {
        return LocalDateTime.of(2026, 5, 16, hour, minute);
    }

    @Test void overlapping_slots_overlap() {
        assertTrue(new TimeSlot(at(10, 0), at(11, 0)).overlaps(new TimeSlot(at(10, 30), at(11, 30))));
    }

    @Test void adjacent_slots_do_not_overlap() {
        assertFalse(new TimeSlot(at(10, 0), at(11, 0)).overlaps(new TimeSlot(at(11, 0), at(12, 0))));
    }

    @Test void rejects_empty_or_reversed_slot() {
        assertThrows(IllegalArgumentException.class, () -> new TimeSlot(at(11, 0), at(11, 0)));
        assertThrows(IllegalArgumentException.class, () -> new TimeSlot(at(12, 0), at(11, 0)));
    }
}
