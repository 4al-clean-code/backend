package fr.esgi.clean.code.backend.domain.exception;

import fr.esgi.clean.code.backend.domain.card.CardId;

public class CardNotFoundException extends RuntimeException {

    public CardNotFoundException(CardId cardId) {
        super("Card not found: " + cardId.value());
    }
}
