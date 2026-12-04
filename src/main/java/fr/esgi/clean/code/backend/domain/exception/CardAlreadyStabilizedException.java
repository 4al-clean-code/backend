package fr.esgi.clean.code.backend.domain.exception;

public class CardAlreadyStabilizedException extends RuntimeException {

    public CardAlreadyStabilizedException() {
        super("Cannot review or schedule a card that is already stabilized.");
    }
}
