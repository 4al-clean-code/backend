package fr.esgi.clean.code.backend.domain.metric;

import java.util.Objects;

public record Metric(
        MetricCode code,
        String label,
        String unit,
        Comparison comparison
) {

    public Metric {
        Objects.requireNonNull(code, "Metric code must not be null");
        Objects.requireNonNull(label, "Metric label must not be null");
        Objects.requireNonNull(unit, "Metric unit must not be null");
        Objects.requireNonNull(comparison, "Metric comparison must not be null");
        if (label.isBlank()) {
            throw new IllegalArgumentException("Metric label must not be blank");
        }
    }
}
