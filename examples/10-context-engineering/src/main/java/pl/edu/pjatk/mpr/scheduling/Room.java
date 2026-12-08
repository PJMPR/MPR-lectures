package pl.edu.pjatk.mpr.scheduling;

public record Room(String id, String name) {
    public Room {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Room id cannot be blank");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Room name cannot be blank");
        id = id.trim();
        name = name.trim();
    }
}
