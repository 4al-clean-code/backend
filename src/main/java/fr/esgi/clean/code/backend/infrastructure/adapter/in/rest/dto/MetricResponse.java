package fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto;

import fr.esgi.clean.code.backend.domain.metric.Metric;
import io.swagger.v3.oas.annotations.media.Schema;

public record MetricResponse(
        @Schema(description = "Metric code", example = "TEST_COVERAGE", requiredMode = Schema.RequiredMode.REQUIRED)
        String code,
        @Schema(description = "Metric label", example = "Couverture de test", requiredMode = Schema.RequiredMode.REQUIRED)
        String label,
        @Schema(description = "Metric unit", example = "%", requiredMode = Schema.RequiredMode.REQUIRED)
        String unit,
        @Schema(description = "Comparison used to evaluate a measurement", example = "AT_LEAST", requiredMode = Schema.RequiredMode.REQUIRED)
        String comparison
) {

    public static MetricResponse from(Metric metric) {
        return new MetricResponse(metric.code().name(), metric.label(), metric.unit(), metric.comparison().name());
    }
}
