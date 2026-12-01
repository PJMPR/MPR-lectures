package pl.edu.pjatk.mpr.copilot.application.ports.in;

import java.time.LocalDate;
import java.util.Objects;

public record ChangeProgramEventRoomCommand(String eventId, String newRoomId, LocalDate date) {
    public ChangeProgramEventRoomCommand {
        Objects.requireNonNull(eventId);
        Objects.requireNonNull(newRoomId);
        Objects.requireNonNull(date);
    }
}
