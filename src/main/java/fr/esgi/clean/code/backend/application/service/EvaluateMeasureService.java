package fr.esgi.clean.code.backend.application.service;

import fr.esgi.clean.code.backend.application.port.in.EvaluateMeasureUseCase;
import fr.esgi.clean.code.backend.application.port.out.CardRepository;
import fr.esgi.clean.code.backend.application.port.out.CurrentUserProvider;
import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.exception.CardNotFoundException;
import fr.esgi.clean.code.backend.domain.review.Evaluation;
import fr.esgi.clean.code.backend.domain.review.Measure;

import java.util.Objects;

public class EvaluateMeasureService implements EvaluateMeasureUseCase {

    private final CardRepository cardRepository;
    private final CurrentUserProvider currentUserProvider;

    public EvaluateMeasureService(CardRepository cardRepository, CurrentUserProvider currentUserProvider) {
        this.cardRepository = Objects.requireNonNull(cardRepository, "Card repository must not be null");
        this.currentUserProvider = Objects.requireNonNull(currentUserProvider, "Current user provider must not be null");
    }

    @Override
    public Evaluation evaluateMeasure(CardId cardId, Measure measure) {
        Objects.requireNonNull(cardId, "Card id must not be null");
        Objects.requireNonNull(measure, "Measure must not be null");

        OwnerId currentOwner = currentUserProvider.currentUser();
        Card card = cardRepository.findById(cardId)
                .filter(found -> found.owner().equals(currentOwner))
                .orElseThrow(() -> new CardNotFoundException(cardId));

        return card.evaluate(measure);
    }
}
