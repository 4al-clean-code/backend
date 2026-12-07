package fr.esgi.clean.code.backend.application.port.in;

import fr.esgi.clean.code.backend.domain.card.Card;

public interface CreateCardUseCase {

    Card createCard(CreateCardCommand command);
}
