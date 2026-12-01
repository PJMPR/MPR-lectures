package pl.edu.pjatk.mpr.copilot.application.ports.out;

import pl.edu.pjatk.mpr.copilot.domain.RoomChanged;

public interface ParticipantNotifier {
    void roomChanged(RoomChanged event);
}
