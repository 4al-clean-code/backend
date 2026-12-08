package fr.esgi.clean.code.backend.infrastructure.adapter.out.notification;

import fr.esgi.clean.code.backend.application.port.out.ReviewReminderPort;
import fr.esgi.clean.code.backend.domain.card.OwnerId;

import java.time.LocalTime;

public class NoOpReviewReminder implements ReviewReminderPort {

    @Override
    public void scheduleDailyReminder(OwnerId owner, LocalTime reminderTime) {
    }
}
