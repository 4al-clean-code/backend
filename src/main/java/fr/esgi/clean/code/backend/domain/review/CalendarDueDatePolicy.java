package fr.esgi.clean.code.backend.domain.review;

import fr.esgi.clean.code.backend.domain.card.Card;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class CalendarDueDatePolicy implements DueDatePolicy {

    private final LocalDate firstDay;

    public CalendarDueDatePolicy(LocalDate firstDay) {
        this.firstDay = Objects.requireNonNull(firstDay, "First calendar day must not be null");
    }

    @Override
    public boolean isDue(Card card, LocalDate date) {
        Objects.requireNonNull(card, "Card must not be null");
        Objects.requireNonNull(date, "Review date must not be null");
        long dayNumber = ChronoUnit.DAYS.between(firstDay, date) + 1;
        return !card.isStabilized() && dayNumber > 0 && dayNumber % card.level().delayInDays() == 0;
    }
}
