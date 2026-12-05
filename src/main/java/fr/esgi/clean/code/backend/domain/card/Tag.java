package fr.esgi.clean.code.backend.domain.card;

public record Tag(String value) {

    public Tag {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Tag must not be null or blank");
        }
        value = value.trim();
    }
}
