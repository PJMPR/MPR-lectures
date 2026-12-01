package pl.edu.pjatk.mpr.copilot.domain;

public final class SchedulingConflict extends RuntimeException {
    public SchedulingConflict(String message) {
        super(message);
    }
}
