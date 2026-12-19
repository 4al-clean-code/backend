package fr.esgi.clean.code.backend.domain.review;

import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.exception.CardAlreadyReviewedException;
import fr.esgi.clean.code.backend.domain.exception.CardNotInSessionException;

import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class ReviewSession {

    private final OwnerId owner;
    private final LocalDate date;
    private final Set<CardId> proposedCardIds;
    private final Set<CardId> reviewedCardIds = new LinkedHashSet<>();

    public ReviewSession(OwnerId owner, LocalDate date, Collection<CardId> proposedCardIds) {
        this.owner = Objects.requireNonNull(owner, "Session owner must not be null");
        this.date = Objects.requireNonNull(date, "Session date must not be null");
        this.proposedCardIds = new LinkedHashSet<>(List.copyOf(proposedCardIds));
    }

    public void ensureContains(CardId cardId) {
        Objects.requireNonNull(cardId, "Card id must not be null");
        if (!proposedCardIds.contains(cardId)) {
            throw new CardNotInSessionException(cardId);
        }
    }

    public void markReviewed(CardId cardId) {
        ensureContains(cardId);
        if (!reviewedCardIds.add(cardId)) {
            throw new CardAlreadyReviewedException(cardId);
        }
    }

    public List<CardId> unreviewedCardIds() {
        return proposedCardIds.stream()
                .filter(cardId -> !reviewedCardIds.contains(cardId))
                .toList();
    }

    public OwnerId getOwner() {
        return owner;
    }

    public LocalDate getDate() {
        return date;
    }

    public List<CardId> getProposedCardIds() {
        return List.copyOf(proposedCardIds);
    }

    public List<CardId> getReviewedCardIds() {
        return List.copyOf(reviewedCardIds);
    }
}
