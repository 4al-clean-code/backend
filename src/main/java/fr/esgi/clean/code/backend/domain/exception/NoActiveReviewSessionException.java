package fr.esgi.clean.code.backend.domain.exception;

public class NoActiveReviewSessionException extends RuntimeException {

    public NoActiveReviewSessionException() {
        super("No review session has been started.");
    }
}
