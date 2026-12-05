package fr.esgi.clean.code.backend.domain.card;

import java.util.Objects;
import java.util.UUID;

public record CardId(UUID value) {

    public CardId {
        Objects.requireNonNull(value, "CardId value must not be null");
    }

    public static CardId generate() {
        return new CardId(UUID.randomUUID());
    }

    public static CardId from(String rawUuid) {
        Objects.requireNonNull(rawUuid, "Raw UUID string must not be null");
        return new CardId(UUID.fromString(rawUuid));
    }
}
