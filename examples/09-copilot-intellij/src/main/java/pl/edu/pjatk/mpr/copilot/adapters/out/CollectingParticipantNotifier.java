package pl.edu.pjatk.mpr.copilot.adapters.out;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import pl.edu.pjatk.mpr.copilot.application.ports.out.ParticipantNotifier;
import pl.edu.pjatk.mpr.copilot.domain.RoomChanged;

public final class CollectingParticipantNotifier implements ParticipantNotifier {
    private final List<RoomChanged> events = new ArrayList<>();

    public void roomChanged(RoomChanged event) {
        events.add(event);
    }

    public RoomChanged onlyEvent() {
        if (events.size() != 1) throw new IllegalStateException("Expected exactly one event");
        return events.get(0);
    }

    public int eventCount() {
        return events.size();
    }

    /**
     * Zwraca ostatnie zebrane zdarzenie albo {@link Optional#empty()},
     * jeśli adapter nie otrzymał jeszcze żadnego zdarzenia.
     */
    public Optional<RoomChanged> lastEvent() {
        // TODO: obsłuż pustą listę bez rzucania wyjątku.
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
