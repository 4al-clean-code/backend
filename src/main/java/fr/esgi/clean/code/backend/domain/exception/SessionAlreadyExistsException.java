package fr.esgi.clean.code.backend.domain.exception;

import java.time.LocalDate;

public class SessionAlreadyExistsException extends RuntimeException {

    public SessionAlreadyExistsException(LocalDate date) {
        super("A review session already exists for date: " + date);
    }
}
