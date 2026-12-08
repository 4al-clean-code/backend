package fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto;

import fr.esgi.clean.code.backend.application.port.in.ReviewCardCommand;
import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.review.Measure;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ReviewRequest(
        @NotNull
        @PositiveOrZero
        @Schema(description = "Measured metric value", example = "85", requiredMode = Schema.RequiredMode.REQUIRED)
        BigDecimal measuredValue,
        @Schema(description = "Treat this review as conforming", example = "false", defaultValue = "false", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        Boolean forceConformity
) {

    public ReviewRequest {
        forceConformity = Boolean.TRUE.equals(forceConformity);
    }

    public ReviewCardCommand toCommand(CardId cardId) {
        return new ReviewCardCommand(cardId, new Measure(measuredValue), forceConformity);
    }
}
