package fr.esgi.clean.code.backend.domain.review;

import fr.esgi.clean.code.backend.domain.exception.InvalidMeasureException;

import java.math.BigDecimal;

public record Measure(BigDecimal value) {

    public Measure {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidMeasureException(value);
        }
        value = normalize(value);
    }

    public static Measure of(double value) {
        if (!Double.isFinite(value)) {
            throw new InvalidMeasureException(value);
        }
        return new Measure(BigDecimal.valueOf(value));
    }

    public static Measure of(String value) {
        if (value == null) {
            throw new InvalidMeasureException((BigDecimal) null);
        }
        return new Measure(new BigDecimal(value));
    }

    private static BigDecimal normalize(BigDecimal number) {
        BigDecimal stripped = number.stripTrailingZeros();
        return stripped.scale() < 0 ? stripped.setScale(0) : stripped;
    }
}
