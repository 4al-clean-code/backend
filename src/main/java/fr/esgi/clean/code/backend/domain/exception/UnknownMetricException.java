package fr.esgi.clean.code.backend.domain.exception;

public class UnknownMetricException extends RuntimeException {

    public UnknownMetricException(String code) {
        super("Unknown metric code: " + code);
    }
}
