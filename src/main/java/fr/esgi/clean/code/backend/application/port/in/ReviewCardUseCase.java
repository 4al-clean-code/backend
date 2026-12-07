package fr.esgi.clean.code.backend.application.port.in;

import fr.esgi.clean.code.backend.domain.review.ReviewOutcome;

public interface ReviewCardUseCase {

    ReviewOutcome reviewCard(ReviewCardCommand command);
}
