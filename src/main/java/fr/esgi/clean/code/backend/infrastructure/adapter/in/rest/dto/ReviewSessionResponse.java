package fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto;

import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.review.ReviewSession;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

public record ReviewSessionResponse(
        @Schema(description = "Review session date", example = "2026-12-08", format = "date", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDate date,
        @Schema(description = "Cards proposed for review", requiredMode = Schema.RequiredMode.REQUIRED)
        List<CardResponse> cards
) {

    public static ReviewSessionResponse from(ReviewSession session, List<Card> cards) {
        return new ReviewSessionResponse(session.getDate(), cards.stream().map(CardResponse::from).toList());
    }
}
