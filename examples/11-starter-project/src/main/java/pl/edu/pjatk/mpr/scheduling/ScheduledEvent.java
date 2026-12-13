package pl.edu.pjatk.mpr.scheduling;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public final class ScheduledEvent {
    private final EventId id;
    private final String title;
    private final TimeSlot timeSlot;
    private final Room room;
    private final Set<Speaker> speakers;
    private EventStatus status;

    public ScheduledEvent(EventId id, String title, TimeSlot timeSlot, Room room, Set<Speaker> speakers) {
        this.id = Objects.requireNonNull(id);
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title cannot be blank");
        this.title = title.trim();
        this.timeSlot = Objects.requireNonNull(timeSlot);
        this.room = Objects.requireNonNull(room);
        this.speakers = new LinkedHashSet<>(Objects.requireNonNull(speakers));
        this.status = EventStatus.PLANNED;
    }

    public EventId id() { return id; }
    public String title() { return title; }
    public TimeSlot timeSlot() { return timeSlot; }
    public Room room() { return room; }
    public Set<Speaker> speakers() { return Set.copyOf(speakers); }
    public EventStatus status() { return status; }

    public void cancel() {
        status = EventStatus.CANCELLED;
    }

    public boolean isActive() {
        return status == EventStatus.PLANNED;
    }
}
