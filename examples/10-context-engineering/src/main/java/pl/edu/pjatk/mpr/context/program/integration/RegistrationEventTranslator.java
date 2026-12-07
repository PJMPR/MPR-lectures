package pl.edu.pjatk.mpr.context.program.integration;

import pl.edu.pjatk.mpr.context.program.domain.DisplayName;
import pl.edu.pjatk.mpr.context.program.domain.ExternalPersonId;
import pl.edu.pjatk.mpr.context.program.domain.SpeakerCandidate;
import pl.edu.pjatk.mpr.context.registration.api.AttendeeRegistered;

public final class RegistrationEventTranslator {
    public SpeakerCandidate translate(AttendeeRegistered event) {
        return new SpeakerCandidate(
                new ExternalPersonId(event.attendeeId()),
                DisplayName.of(event.displayName())
        );
    }
}
