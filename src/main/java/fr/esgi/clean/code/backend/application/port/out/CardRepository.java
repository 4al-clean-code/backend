package fr.esgi.clean.code.backend.application.port.out;

import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.card.OwnerId;

import java.util.List;
import java.util.Optional;

public interface CardRepository {

    Card save(Card card);

    Optional<Card> findById(CardId id);

    List<Card> findAllByOwner(OwnerId owner);
}
