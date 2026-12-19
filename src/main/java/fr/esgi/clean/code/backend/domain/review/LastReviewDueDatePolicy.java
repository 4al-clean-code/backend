package fr.esgi.clean.code.backend.domain.review;

import fr.esgi.clean.code.backend.domain.card.Card;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class LastReviewDueDatePolicy implements DueDatePolicy {

    @Override
    public boolean isDue(Card card, LocalDate date) {
        Objects.requireNonNull(card, "Card must not be null");
        Objects.requireNonNull(date, "Review date must not be null");
        if (card.isStabilized()) {
            return false;
        }
        LocalDate lastReviewDate = card.lastReviewDate();
        return lastReviewDate == null
                || ChronoUnit.DAYS.between(lastReviewDate, date) >= card.level().delayInDays();
    }
}
