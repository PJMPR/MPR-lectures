package pl.edu.pjatk.mpr.scheduling;

import java.time.LocalDateTime;
import java.util.Objects;

public record TimeSlot(LocalDateTime start, LocalDateTime end) {
    public TimeSlot {
        Objects.requireNonNull(start, "Start cannot be null");
        Objects.requireNonNull(end, "End cannot be null");
        if (!start.isBefore(end)) throw new IllegalArgumentException("Start must be before end");
    }

    public boolean overlaps(TimeSlot other) {
        Objects.requireNonNull(other, "Other time slot cannot be null");
        return start.isBefore(other.end) && other.start.isBefore(end);
    }
}
