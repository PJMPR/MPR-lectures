package pl.edu.pjatk.mpr.copilot.domain;

import java.time.LocalTime;
import java.time.Duration;
import java.util.Objects;

public record TimeSlot(LocalTime start, LocalTime end) {
    public TimeSlot {
        Objects.requireNonNull(start);
        Objects.requireNonNull(end);
        if (!start.isBefore(end)) throw new IllegalArgumentException("Start must be before end");
    }

    public boolean overlaps(TimeSlot other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }

    /**
     * Zwraca pełny czas trwania przedziału w minutach.
     * Przykład: 10:15–11:45 trwa 90 minut.
     */
    public long durationInMinutes() {
        // TODO: oblicz liczbę minut pomiędzy początkiem i końcem przedziału.
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
