package fr.esgi.clean.code.backend.domain.exception;

import java.math.BigDecimal;

public class InvalidThresholdException extends RuntimeException {

    public InvalidThresholdException(BigDecimal value) {
        super("Threshold must be strictly positive, got: " + value);
    }

    public InvalidThresholdException(double value) {
        super("Threshold must be a finite strictly positive number, got: " + value);
    }
}
