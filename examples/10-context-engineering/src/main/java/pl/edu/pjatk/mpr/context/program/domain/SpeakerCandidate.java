package pl.edu.pjatk.mpr.context.program.domain;

import java.util.Objects;

public record SpeakerCandidate(ExternalPersonId externalPersonId, DisplayName displayName) {
    public SpeakerCandidate {
        Objects.requireNonNull(externalPersonId);
        Objects.requireNonNull(displayName);
    }
}
