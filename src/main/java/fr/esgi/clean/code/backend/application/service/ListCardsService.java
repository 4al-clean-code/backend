package fr.esgi.clean.code.backend.application.service;

import fr.esgi.clean.code.backend.application.port.in.ListCardsUseCase;
import fr.esgi.clean.code.backend.application.port.out.CardRepository;
import fr.esgi.clean.code.backend.application.port.out.CurrentUserProvider;
import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.card.Tag;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

public class ListCardsService implements ListCardsUseCase {

    private final CardRepository cardRepository;
    private final CurrentUserProvider currentUserProvider;

    public ListCardsService(CardRepository cardRepository, CurrentUserProvider currentUserProvider) {
        this.cardRepository = Objects.requireNonNull(cardRepository, "Card repository must not be null");
        this.currentUserProvider = Objects.requireNonNull(currentUserProvider, "Current user provider must not be null");
    }

    @Override
    public List<Card> listCards(Collection<Tag> tags) {
        OwnerId owner = currentUserProvider.currentUser();
        List<Card> ownerCards = cardRepository.findAllByOwner(owner);
        if (tags == null || tags.isEmpty()) {
            return ownerCards;
        }
        return ownerCards.stream()
                .filter(card -> matchesAnyTag(card, tags))
                .toList();
    }

    private boolean matchesAnyTag(Card card, Collection<Tag> tags) {
        return tags.stream().anyMatch(card::hasTag);
    }
}
