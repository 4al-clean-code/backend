package fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto;

import fr.esgi.clean.code.backend.domain.review.Measure;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record MeasureRequest(
        @NotNull
        @PositiveOrZero
        @Schema(description = "Measured metric value", example = "85", requiredMode = Schema.RequiredMode.REQUIRED)
        BigDecimal measuredValue
) {

    public Measure toMeasure() {
        return new Measure(measuredValue);
    }
}
