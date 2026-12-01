package pl.edu.pjatk.mpr.copilot.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class DaySchedule {
    private final LocalDate date;
    private final List<Entry> entries = new ArrayList<>();

    private DaySchedule(LocalDate date) {
        this.date = Objects.requireNonNull(date);
    }

    public static DaySchedule empty(LocalDate date) {
        return new DaySchedule(date);
    }

    public ProgramEventScheduled schedule(String eventId, String roomId, TimeSlot timeSlot) {
        requireRoomAvailable(roomId, timeSlot, null);
        entries.add(new Entry(eventId, roomId, timeSlot));
        return new ProgramEventScheduled(eventId, roomId, date, timeSlot);
    }

    public RoomChanged changeRoom(String eventId, String newRoomId) {
        Objects.requireNonNull(eventId);
        Objects.requireNonNull(newRoomId);
        Entry current = entries.stream()
                .filter(entry -> entry.eventId.equals(eventId))
                .findFirst()
                .orElseThrow(() -> new UnknownProgramEvent(eventId));

        // Celowa luka do wykładu 09: brakuje sprawdzenia konfliktu w nowej sali.
        String previousRoomId = current.roomId;
        current.roomId = newRoomId;
        return new RoomChanged(eventId, previousRoomId, newRoomId, date);
    }

    private void requireRoomAvailable(String roomId, TimeSlot timeSlot, String ignoredEventId) {
        Objects.requireNonNull(roomId);
        Objects.requireNonNull(timeSlot);
        boolean conflict = entries.stream().anyMatch(entry ->
                !entry.eventId.equals(ignoredEventId)
                        && entry.roomId.equals(roomId)
                        && entry.timeSlot.overlaps(timeSlot));
        if (conflict) throw new SchedulingConflict("Room " + roomId + " is already occupied");
    }

    public LocalDate date() {
        return date;
    }

    public String roomOf(String eventId) {
        return entries.stream()
                .filter(entry -> entry.eventId.equals(eventId))
                .map(entry -> entry.roomId)
                .findFirst()
                .orElseThrow(() -> new UnknownProgramEvent(eventId));
    }

    /**
     * Sprawdza, czy wydarzenie o podanym identyfikatorze znajduje się
     * w tym harmonogramie dnia.
     */
    public boolean containsEvent(String eventId) {
        // TODO: sprawdź wpisy harmonogramu bez udostępniania kolekcji entries.
        throw new UnsupportedOperationException("Not implemented yet");
    }

    private static final class Entry {
        private final String eventId;
        private String roomId;
        private final TimeSlot timeSlot;

        private Entry(String eventId, String roomId, TimeSlot timeSlot) {
            this.eventId = Objects.requireNonNull(eventId);
            this.roomId = Objects.requireNonNull(roomId);
            this.timeSlot = Objects.requireNonNull(timeSlot);
        }
    }
}
