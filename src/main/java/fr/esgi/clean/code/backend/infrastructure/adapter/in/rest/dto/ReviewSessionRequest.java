package fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.Optional;

public record ReviewSessionRequest(
        @Schema(description = "Review session date; defaults to today", example = "2026-12-08", format = "date", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        LocalDate date
) {

    public Optional<LocalDate> toDate() {
        return Optional.ofNullable(date);
    }
}
