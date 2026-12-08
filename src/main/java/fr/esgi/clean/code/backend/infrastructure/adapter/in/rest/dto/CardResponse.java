package fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto;

import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.Tag;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CardResponse(
        @Schema(description = "Card identifier", example = "00000000-0000-4000-8000-000000000001", format = "uuid", requiredMode = Schema.RequiredMode.REQUIRED)
        String id,
        @Schema(description = "Module path", example = "src/main/java", requiredMode = Schema.RequiredMode.REQUIRED)
        String module,
        @Schema(description = "Metric code", example = "TEST_COVERAGE", requiredMode = Schema.RequiredMode.REQUIRED)
        String metric,
        @Schema(description = "Positive metric threshold", example = "80", requiredMode = Schema.RequiredMode.REQUIRED)
        BigDecimal threshold,
        @Schema(description = "Tags attached to the card", example = "[\"backend\"]", requiredMode = Schema.RequiredMode.REQUIRED)
        List<String> tags,
        @Schema(description = "Current card level", example = "LEVEL_1", requiredMode = Schema.RequiredMode.REQUIRED)
        String level,
        @Schema(description = "Date of the last review", example = "2026-12-08", format = "date", nullable = true, requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDate lastReviewDate
) {

    public static CardResponse from(Card card) {
        return new CardResponse(
                card.id().value().toString(),
                card.module().value(),
                card.metric().code().name(),
                card.threshold().value(),
                card.tags().stream().map(Tag::value).toList(),
                card.level().name(),
                card.lastReviewDate()
        );
    }
}
