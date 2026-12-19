package fr.esgi.clean.code.backend.application.service;

import fr.esgi.clean.code.backend.application.port.in.ReviewCardCommand;
import fr.esgi.clean.code.backend.application.port.in.ReviewCardUseCase;
import fr.esgi.clean.code.backend.application.port.out.CardRepository;
import fr.esgi.clean.code.backend.application.port.out.CurrentUserProvider;
import fr.esgi.clean.code.backend.application.port.out.ReviewSessionRepository;
import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.exception.CardAlreadyStabilizedException;
import fr.esgi.clean.code.backend.domain.exception.CardNotFoundException;
import fr.esgi.clean.code.backend.domain.exception.NoActiveReviewSessionException;
import fr.esgi.clean.code.backend.domain.review.ReviewOutcome;
import fr.esgi.clean.code.backend.domain.review.ReviewSession;

import java.util.Objects;

public class ReviewCardService implements ReviewCardUseCase {

    private final CardRepository cardRepository;
    private final ReviewSessionRepository reviewSessionRepository;
    private final CurrentUserProvider currentUserProvider;

    public ReviewCardService(
            CardRepository cardRepository,
            ReviewSessionRepository reviewSessionRepository,
            CurrentUserProvider currentUserProvider
    ) {
        this.cardRepository = Objects.requireNonNull(cardRepository, "Card repository must not be null");
        this.reviewSessionRepository = Objects.requireNonNull(reviewSessionRepository, "Review session repository must not be null");
        this.currentUserProvider = Objects.requireNonNull(currentUserProvider, "Current user provider must not be null");
    }

    @Override
    public ReviewOutcome reviewCard(ReviewCardCommand command) {
        Objects.requireNonNull(command, "ReviewCardCommand must not be null");

        OwnerId currentOwner = currentUserProvider.currentUser();
        Card card = cardRepository.findById(command.cardId())
                .filter(found -> found.owner().equals(currentOwner))
                .orElseThrow(() -> new CardNotFoundException(command.cardId()));

        ReviewSession session = reviewSessionRepository.findLatest(currentOwner)
                .orElseThrow(NoActiveReviewSessionException::new);

        if (card.isStabilized()) {
            throw new CardAlreadyStabilizedException();
        }

        session.markReviewed(card.id());
        ReviewOutcome outcome = card.review(command.measure(), command.forceConformity(), session.getDate());

        cardRepository.save(card);
        reviewSessionRepository.save(session);

        return outcome;
    }
}
