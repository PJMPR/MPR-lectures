package pl.edu.pjatk.mpr.scheduling;

import java.util.Objects;

public record ConventionId(String value) {
    public ConventionId {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Convention id cannot be blank");
        value = value.trim();
    }
}
