package fr.esgi.clean.code.backend.domain.card;

public record ModulePath(String value) {

    public ModulePath {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Module path must not be null or blank");
        }
        value = value.trim();
    }
}
