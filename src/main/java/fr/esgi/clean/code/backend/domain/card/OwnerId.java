package fr.esgi.clean.code.backend.domain.card;

public record OwnerId(String value) {

    public static final OwnerId ANONYMOUS = new OwnerId("anonymous");

    public OwnerId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("OwnerId must not be null or blank");
        }
        value = value.trim();
    }
}
