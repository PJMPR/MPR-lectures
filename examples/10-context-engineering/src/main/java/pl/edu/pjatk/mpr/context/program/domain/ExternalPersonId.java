package pl.edu.pjatk.mpr.context.program.domain;

import java.util.Objects;

public record ExternalPersonId(String value) {
    public ExternalPersonId {
        Objects.requireNonNull(value);
    }
}
