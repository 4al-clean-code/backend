package fr.esgi.clean.code.backend.application.port.out;

import fr.esgi.clean.code.backend.domain.review.ReviewSession;

import java.time.LocalDate;
import java.util.Optional;

public interface ReviewSessionRepository {

    ReviewSession save(ReviewSession session);

    Optional<ReviewSession> findByDate(LocalDate date);

    Optional<ReviewSession> findLatest();

    boolean existsByDate(LocalDate date);
}
