package fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto;

import fr.esgi.clean.code.backend.domain.review.ReviewOutcome;
import io.swagger.v3.oas.annotations.media.Schema;

public record ReviewOutcomeResponse(
        @Schema(description = "Reviewed card", requiredMode = Schema.RequiredMode.REQUIRED)
        CardResponse card,
        @Schema(description = "Measurement evaluation", requiredMode = Schema.RequiredMode.REQUIRED)
        EvaluationResponse evaluation,
        @Schema(description = "Level before the review", example = "LEVEL_1", requiredMode = Schema.RequiredMode.REQUIRED)
        String previousLevel,
        @Schema(description = "Whether a non-conforming result was waived", example = "false", requiredMode = Schema.RequiredMode.REQUIRED)
        boolean waived
) {

    public static ReviewOutcomeResponse from(ReviewOutcome outcome) {
        return new ReviewOutcomeResponse(
                CardResponse.from(outcome.card()),
                EvaluationResponse.from(outcome.evaluation()),
                outcome.previousLevel().name(),
                outcome.waived()
        );
    }
}
