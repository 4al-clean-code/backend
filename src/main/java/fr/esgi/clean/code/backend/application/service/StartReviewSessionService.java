package fr.esgi.clean.code.backend.application.service;

import fr.esgi.clean.code.backend.application.port.in.StartReviewSessionUseCase;
import fr.esgi.clean.code.backend.application.port.out.CardRepository;
import fr.esgi.clean.code.backend.application.port.out.CurrentUserProvider;
import fr.esgi.clean.code.backend.application.port.out.ReviewSessionRepository;
import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.exception.SessionAlreadyExistsException;
import fr.esgi.clean.code.backend.domain.review.DueDatePolicy;
import fr.esgi.clean.code.backend.domain.review.ReviewSession;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class StartReviewSessionService implements StartReviewSessionUseCase {

    private final CardRepository cardRepository;
    private final ReviewSessionRepository reviewSessionRepository;
    private final DueDatePolicy dueDatePolicy;
    private final CurrentUserProvider currentUserProvider;
    private final Clock clock;

    public StartReviewSessionService(
            CardRepository cardRepository,
            ReviewSessionRepository reviewSessionRepository,
            DueDatePolicy dueDatePolicy,
            CurrentUserProvider currentUserProvider,
            Clock clock
    ) {
        this.cardRepository = Objects.requireNonNull(cardRepository, "Card repository must not be null");
        this.reviewSessionRepository = Objects.requireNonNull(reviewSessionRepository, "Review session repository must not be null");
        this.dueDatePolicy = Objects.requireNonNull(dueDatePolicy, "Due date policy must not be null");
        this.currentUserProvider = Objects.requireNonNull(currentUserProvider, "Current user provider must not be null");
        this.clock = Objects.requireNonNull(clock, "Clock must not be null");
    }

    @Override
    public ReviewSession startSession(Optional<LocalDate> date) {
        Objects.requireNonNull(date, "Date parameter must not be null");
        LocalDate sessionDate = date.orElseGet(() -> LocalDate.now(clock));

        OwnerId owner = currentUserProvider.currentUser();
        if (reviewSessionRepository.existsByDate(owner, sessionDate)) {
            throw new SessionAlreadyExistsException(sessionDate);
        }

        Set<CardId> carriedOverIds = unreviewedIdsFromPreviousSession(owner);
        List<CardId> proposedIds = cardRepository.findAllByOwner(owner).stream()
                .filter(card -> isEligible(card, sessionDate, carriedOverIds))
                .map(Card::id)
                .toList();

        ReviewSession session = new ReviewSession(owner, sessionDate, proposedIds);
        return reviewSessionRepository.save(session);
    }

    private Set<CardId> unreviewedIdsFromPreviousSession(OwnerId owner) {
        return reviewSessionRepository.findLatest(owner)
                .map(previous -> Set.copyOf(previous.unreviewedCardIds()))
                .orElseGet(Set::of);
    }

    private boolean isEligible(Card card, LocalDate sessionDate, Set<CardId> carriedOverIds) {
        if (card.isStabilized()) {
            return false;
        }
        return dueDatePolicy.isDue(card, sessionDate) || carriedOverIds.contains(card.id());
    }
}
