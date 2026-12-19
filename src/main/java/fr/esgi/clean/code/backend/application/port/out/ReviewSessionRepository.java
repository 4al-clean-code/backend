package fr.esgi.clean.code.backend.application.port.out;

import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.review.ReviewSession;

import java.time.LocalDate;
import java.util.Optional;

public interface ReviewSessionRepository {

    ReviewSession save(ReviewSession session);

    Optional<ReviewSession> findByDate(OwnerId owner, LocalDate date);

    Optional<ReviewSession> findLatest(OwnerId owner);

    boolean existsByDate(OwnerId owner, LocalDate date);
}
