package pl.edu.pjatk.mpr.copilot.application;

import pl.edu.pjatk.mpr.copilot.application.ports.in.ChangeProgramEventRoom;
import pl.edu.pjatk.mpr.copilot.application.ports.in.ChangeProgramEventRoomCommand;
import pl.edu.pjatk.mpr.copilot.application.ports.out.DayScheduleRepository;
import pl.edu.pjatk.mpr.copilot.application.ports.out.ParticipantNotifier;
import pl.edu.pjatk.mpr.copilot.domain.RoomChanged;
import pl.edu.pjatk.mpr.copilot.domain.UnknownProgramEvent;

public final class ChangeProgramEventRoomService implements ChangeProgramEventRoom {
    private final DayScheduleRepository schedules;
    private final ParticipantNotifier notifier;

    public ChangeProgramEventRoomService(DayScheduleRepository schedules, ParticipantNotifier notifier) {
        this.schedules = schedules;
        this.notifier = notifier;
    }

    @Override
    public RoomChanged handle(ChangeProgramEventRoomCommand command) {
        var schedule = schedules.findByDate(command.date())
                .orElseThrow(() -> new UnknownProgramEvent(command.eventId()));
        var event = schedule.changeRoom(command.eventId(), command.newRoomId());
        schedules.save(schedule);
        notifier.roomChanged(event);
        return event;
    }
}
