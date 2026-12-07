package fr.esgi.clean.code.backend.application.port.out;

import fr.esgi.clean.code.backend.domain.card.OwnerId;

import java.time.LocalTime;

public interface ReviewReminderPort {

    void scheduleDailyReminder(OwnerId owner, LocalTime reminderTime);
}
