package fr.esgi.clean.code.backend.domain.review;

import fr.esgi.clean.code.backend.domain.card.Card;

import java.time.LocalDate;

public interface DueDatePolicy {

    boolean isDue(Card card, LocalDate date);
}
