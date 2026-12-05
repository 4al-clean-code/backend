package fr.esgi.clean.code.backend.domain.review;

import fr.esgi.clean.code.backend.domain.card.Threshold;
import fr.esgi.clean.code.backend.domain.metric.Comparison;

import java.math.BigDecimal;
import java.util.Objects;

public record Evaluation(
        BigDecimal measuredValue,
        BigDecimal threshold,
        Comparison comparison,
        BigDecimal deviationRate,
        Conformity conformity
) {

    public Evaluation {
        Objects.requireNonNull(measuredValue, "Measured value must not be null");
        Objects.requireNonNull(threshold, "Threshold must not be null");
        Objects.requireNonNull(comparison, "Comparison must not be null");
        Objects.requireNonNull(deviationRate, "Deviation rate must not be null");
        Objects.requireNonNull(conformity, "Conformity must not be null");
        if (conformity == Conformity.CONFORM) {
            deviationRate = BigDecimal.ZERO;
        }
    }

    public static Evaluation evaluate(Measure measure, Threshold threshold, Comparison comparison) {
        Objects.requireNonNull(measure, "Measure must not be null");
        Objects.requireNonNull(threshold, "Threshold must not be null");
        Objects.requireNonNull(comparison, "Comparison must not be null");
        return new Evaluation(
                measure.value(),
                threshold.value(),
                comparison,
                comparison.deviationRate(measure, threshold),
                comparison.conformity(measure, threshold)
        );
    }
}
