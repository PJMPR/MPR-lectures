package pl.edu.pjatk.mpr.scheduling;

public record EventId(String value) {
    public EventId {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Event id cannot be blank");
        value = value.trim();
    }
}
