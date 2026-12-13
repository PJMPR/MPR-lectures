package pl.edu.pjatk.mpr.scheduling;

public record Speaker(String id, String displayName) {
    public Speaker {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Speaker id cannot be blank");
        if (displayName == null || displayName.isBlank()) throw new IllegalArgumentException("Display name cannot be blank");
        id = id.trim();
        displayName = displayName.trim();
    }
}
