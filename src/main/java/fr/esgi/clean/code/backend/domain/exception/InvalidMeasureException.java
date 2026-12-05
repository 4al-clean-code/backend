package fr.esgi.clean.code.backend.domain.exception;

import java.math.BigDecimal;

public class InvalidMeasureException extends RuntimeException {

    public InvalidMeasureException(BigDecimal value) {
        super("Measure must be zero or positive, got: " + value);
    }

    public InvalidMeasureException(double value) {
        super("Measure must be a finite zero or positive number, got: " + value);
    }
}
