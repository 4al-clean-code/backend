package fr.esgi.clean.code.backend.domain.review;

import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.Level;

import java.util.Objects;

public record ReviewOutcome(
        Card card,
        Evaluation evaluation,
        Level previousLevel,
        boolean waived
) {

    public ReviewOutcome {
        Objects.requireNonNull(card, "Card must not be null");
        Objects.requireNonNull(evaluation, "Evaluation must not be null");
        Objects.requireNonNull(previousLevel, "Previous level must not be null");
    }
}
