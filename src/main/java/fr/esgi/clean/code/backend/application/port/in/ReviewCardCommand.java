package fr.esgi.clean.code.backend.application.port.in;

import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.review.Measure;

import java.util.Objects;

public record ReviewCardCommand(
        CardId cardId,
        Measure measure,
        boolean forceConformity
) {

    public ReviewCardCommand {
        Objects.requireNonNull(cardId, "Card id must not be null");
        Objects.requireNonNull(measure, "Measure must not be null");
    }
}
