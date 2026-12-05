package fr.esgi.clean.code.backend.domain.metric;

import fr.esgi.clean.code.backend.domain.card.Threshold;
import fr.esgi.clean.code.backend.domain.review.Conformity;
import fr.esgi.clean.code.backend.domain.review.Measure;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Objects;

public enum Comparison {
    AT_LEAST,
    AT_MOST;

    private static final BigDecimal MINOR_DEVIATION_LIMIT = new BigDecimal("0.2");
    private static final int DEVIATION_SCALE = 10;

    public boolean isConform(Measure measure, Threshold threshold) {
        Objects.requireNonNull(measure, "Measure must not be null");
        Objects.requireNonNull(threshold, "Threshold must not be null");
        int comparisonResult = measure.value().compareTo(threshold.value());
        return switch (this) {
            case AT_LEAST -> comparisonResult >= 0;
            case AT_MOST -> comparisonResult <= 0;
        };
    }

    public BigDecimal deviationRate(Measure measure, Threshold threshold) {
        if (isConform(measure, threshold)) {
            return BigDecimal.ZERO;
        }
        BigDecimal rawRate = absoluteDifference(measure, threshold)
                .divide(threshold.value(), DEVIATION_SCALE, RoundingMode.HALF_UP);
        return normalize(rawRate);
    }

    public Conformity conformity(Measure measure, Threshold threshold) {
        if (isConform(measure, threshold)) {
            return Conformity.CONFORM;
        }
        BigDecimal exactRate = absoluteDifference(measure, threshold)
                .divide(threshold.value(), MathContext.DECIMAL128);
        return exactRate.compareTo(MINOR_DEVIATION_LIMIT) <= 0
                ? Conformity.MINOR_DEVIATION
                : Conformity.MAJOR_DEVIATION;
    }

    private static BigDecimal absoluteDifference(Measure measure, Threshold threshold) {
        return measure.value().subtract(threshold.value()).abs();
    }

    private static BigDecimal normalize(BigDecimal number) {
        BigDecimal stripped = number.stripTrailingZeros();
        return stripped.scale() < 0 ? stripped.setScale(0) : stripped;
    }
}
