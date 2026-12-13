package pl.edu.pjatk.mpr.scheduling;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class DaySchedule {
    private final LocalDate day;
    private final List<ScheduledEvent> events = new ArrayList<>();

    public DaySchedule(LocalDate day) {
        this.day = Objects.requireNonNull(day);
    }

    public void schedule(ScheduledEvent event) {
        Objects.requireNonNull(event);
        if (!event.timeSlot().start().toLocalDate().equals(day) || !event.timeSlot().end().toLocalDate().equals(day)) {
            throw new SchedulingException("Event must start and end on " + day);
        }
        if (events.stream().anyMatch(existing -> existing.id().equals(event.id()))) {
            throw new SchedulingException("Event " + event.id().value() + " is already scheduled");
        }

        // Demo task: add the room-conflict invariant here after agreeing its exact semantics.
        events.add(event);
    }

    public void cancel(EventId eventId) {
        find(eventId).cancel();
    }

    public ScheduledEvent find(EventId eventId) {
        return events.stream()
                .filter(event -> event.id().equals(eventId))
                .findFirst()
                .orElseThrow(() -> new SchedulingException("Unknown event " + eventId.value()));
    }

    public LocalDate day() { return day; }
    public List<ScheduledEvent> events() { return List.copyOf(events); }
}
