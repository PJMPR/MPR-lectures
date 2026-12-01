package pl.edu.pjatk.mpr.copilot.domain;

public final class UnknownProgramEvent extends RuntimeException {
    public UnknownProgramEvent(String eventId) {
        super("Unknown program event: " + eventId);
    }
}
