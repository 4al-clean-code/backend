package fr.esgi.clean.code.backend.application.port.in;

import fr.esgi.clean.code.backend.domain.review.ReviewSession;

import java.time.LocalDate;
import java.util.Optional;

public interface StartReviewSessionUseCase {

    ReviewSession startSession(Optional<LocalDate> date);

    default ReviewSession startSession() {
        return startSession(Optional.empty());
    }
}
