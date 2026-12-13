package pl.edu.pjatk.mpr.scheduling;

import java.time.LocalDate;
import java.util.Objects;

public final class Convention {
    private final ConventionId id;
    private final String name;
    private final LocalDate startsOn;
    private final LocalDate endsOn;
    private final Schedule schedule = new Schedule();

    public Convention(ConventionId id, String name, LocalDate startsOn, LocalDate endsOn) {
        this.id = Objects.requireNonNull(id);
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be blank");
        if (startsOn == null || endsOn == null || endsOn.isBefore(startsOn)) throw new IllegalArgumentException("Invalid convention dates");
        this.name = name.trim();
        this.startsOn = startsOn;
        this.endsOn = endsOn;
    }

    public void schedule(ScheduledEvent event) {
        LocalDate day = event.timeSlot().start().toLocalDate();
        if (day.isBefore(startsOn) || day.isAfter(endsOn)) throw new SchedulingException("Event is outside convention dates");
        schedule.day(day).schedule(event);
    }

    public ConventionId id() { return id; }
    public String name() { return name; }
    public Schedule schedule() { return schedule; }
}
