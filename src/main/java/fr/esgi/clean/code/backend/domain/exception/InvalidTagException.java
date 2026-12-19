package fr.esgi.clean.code.backend.domain.exception;

public class InvalidTagException extends RuntimeException {

    public InvalidTagException() {
        super("Tag must not be null or blank");
    }
}
