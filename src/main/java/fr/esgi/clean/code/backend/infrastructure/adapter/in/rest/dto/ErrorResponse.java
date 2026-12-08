package fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ErrorResponse(
        @Schema(description = "Human-readable error message", example = "Card not found", requiredMode = Schema.RequiredMode.REQUIRED)
        String message
) {
}
