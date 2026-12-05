package fr.esgi.clean.code.backend.domain.card;

import fr.esgi.clean.code.backend.domain.exception.InvalidThresholdException;

import java.math.BigDecimal;

public record Threshold(BigDecimal value) {

    public Threshold {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidThresholdException(value);
        }
        value = normalize(value);
    }

    public static Threshold of(double value) {
        if (!Double.isFinite(value)) {
            throw new InvalidThresholdException(value);
        }
        return new Threshold(BigDecimal.valueOf(value));
    }

    public static Threshold of(String value) {
        if (value == null) {
            throw new InvalidThresholdException((BigDecimal) null);
        }
        return new Threshold(new BigDecimal(value));
    }

    private static BigDecimal normalize(BigDecimal number) {
        BigDecimal stripped = number.stripTrailingZeros();
        return stripped.scale() < 0 ? stripped.setScale(0) : stripped;
    }
}
