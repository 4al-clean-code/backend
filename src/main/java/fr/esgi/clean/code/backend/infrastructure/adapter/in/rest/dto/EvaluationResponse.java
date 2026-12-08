package fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto;

import fr.esgi.clean.code.backend.domain.review.Evaluation;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record EvaluationResponse(
        @Schema(description = "Measured value", example = "85", requiredMode = Schema.RequiredMode.REQUIRED)
        BigDecimal measuredValue,
        @Schema(description = "Configured threshold", example = "80", requiredMode = Schema.RequiredMode.REQUIRED)
        BigDecimal threshold,
        @Schema(description = "Metric comparison", example = "AT_LEAST", requiredMode = Schema.RequiredMode.REQUIRED)
        String comparison,
        @Schema(description = "Deviation rate as a ratio", example = "0", requiredMode = Schema.RequiredMode.REQUIRED)
        BigDecimal deviationRate,
        @Schema(description = "Evaluation result", example = "CONFORM", requiredMode = Schema.RequiredMode.REQUIRED)
        String conformity
) {

    public static EvaluationResponse from(Evaluation evaluation) {
        return new EvaluationResponse(
                evaluation.measuredValue(),
                evaluation.threshold(),
                evaluation.comparison().name(),
                evaluation.deviationRate(),
                evaluation.conformity().name()
        );
    }
}
