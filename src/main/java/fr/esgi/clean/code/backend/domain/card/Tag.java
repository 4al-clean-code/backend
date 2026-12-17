package fr.esgi.clean.code.backend.domain.card;

import fr.esgi.clean.code.backend.domain.exception.InvalidTagException;

public record Tag(String value) {

    public Tag {
        if (value == null || value.isBlank()) {
            throw new InvalidTagException();
        }
        value = value.trim();
    }
}
