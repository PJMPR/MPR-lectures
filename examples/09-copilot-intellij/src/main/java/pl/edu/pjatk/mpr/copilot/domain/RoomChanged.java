package pl.edu.pjatk.mpr.copilot.domain;

import java.time.LocalDate;
import java.util.Objects;

public record RoomChanged(String eventId, String previousRoomId, String newRoomId, LocalDate date) {
    public RoomChanged {
        Objects.requireNonNull(eventId);
        Objects.requireNonNull(previousRoomId);
        Objects.requireNonNull(newRoomId);
        Objects.requireNonNull(date);
    }

    /**
     * Zwraca komunikat dla uczestnika w formacie:
     * "Wydarzenie opening przeniesiono z main-stage do auditorium."
     */
    public String participantMessage() {
        // TODO: zbuduj komunikat z danych zdarzenia, zachowując podany format.
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
