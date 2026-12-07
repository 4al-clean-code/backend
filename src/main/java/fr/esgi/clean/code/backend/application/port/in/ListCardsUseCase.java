package fr.esgi.clean.code.backend.application.port.in;

import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.Tag;

import java.util.Collection;
import java.util.List;

public interface ListCardsUseCase {

    List<Card> listCards(Collection<Tag> tags);

    default List<Card> listCards() {
        return listCards(List.of());
    }
}
