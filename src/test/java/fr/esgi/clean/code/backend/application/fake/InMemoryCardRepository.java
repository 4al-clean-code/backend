package fr.esgi.clean.code.backend.application.fake;

import fr.esgi.clean.code.backend.application.port.out.CardRepository;
import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.card.OwnerId;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryCardRepository implements CardRepository {

    private final Map<CardId, Card> cards = new LinkedHashMap<>();

    @Override
    public Card save(Card card) {
        cards.put(card.id(), card);
        return card;
    }

    @Override
    public Optional<Card> findById(CardId id) {
        return Optional.ofNullable(cards.get(id));
    }

    @Override
    public List<Card> findAllByOwner(OwnerId owner) {
        return cards.values().stream()
                .filter(card -> card.owner().equals(owner))
                .toList();
    }
}
