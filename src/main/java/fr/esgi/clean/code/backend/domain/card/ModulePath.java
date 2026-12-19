package fr.esgi.clean.code.backend.domain.card;

import fr.esgi.clean.code.backend.domain.exception.InvalidModulePathException;

public record ModulePath(String value) {

    public ModulePath {
        if (value == null || value.isBlank()) {
            throw new InvalidModulePathException();
        }
        value = value.trim();
    }
}
