package fr.esgi.clean.code.backend.domain.exception;

import fr.esgi.clean.code.backend.domain.card.CardId;

public class CardAlreadyReviewedException extends RuntimeException {

    public CardAlreadyReviewedException(CardId cardId) {
        super("Card " + cardId.value() + " has already been reviewed in this session.");
    }
}
