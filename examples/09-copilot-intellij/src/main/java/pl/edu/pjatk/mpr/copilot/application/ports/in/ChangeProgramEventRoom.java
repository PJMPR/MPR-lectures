package pl.edu.pjatk.mpr.copilot.application.ports.in;

import pl.edu.pjatk.mpr.copilot.domain.RoomChanged;

public interface ChangeProgramEventRoom {
    RoomChanged handle(ChangeProgramEventRoomCommand command);
}
