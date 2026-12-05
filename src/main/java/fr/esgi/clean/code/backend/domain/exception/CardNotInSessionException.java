package fr.esgi.clean.code.backend.domain.exception;

import fr.esgi.clean.code.backend.domain.card.CardId;

public class CardNotInSessionException extends RuntimeException {

    public CardNotInSessionException(CardId cardId) {
        super("Card " + cardId.value() + " is not part of this review session.");
    }
}
