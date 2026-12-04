package fr.esgi.clean.code.backend.domain.card;

import fr.esgi.clean.code.backend.domain.exception.CardAlreadyStabilizedException;
import fr.esgi.clean.code.backend.domain.review.Conformity;

import java.util.Objects;

public enum Level {
    LEVEL_1(1),
    LEVEL_2(2),
    LEVEL_3(3),
    LEVEL_4(5),
    LEVEL_5(8),
    LEVEL_6(13),
    STABILIZED(0);

    private final int delayInDays;

    Level(int delayInDays) {
        this.delayInDays = delayInDays;
    }

    public int delayInDays() {
        if (this == STABILIZED) {
            throw new CardAlreadyStabilizedException();
        }
        return delayInDays;
    }

    public boolean isStabilized() {
        return this == STABILIZED;
    }

    public Level after(Conformity conformity) {
        Objects.requireNonNull(conformity, "Conformity must not be null");
        return switch (conformity) {
            case CONFORM -> promote();
            case MINOR_DEVIATION -> demote();
            case MAJOR_DEVIATION -> resetToFirstLevel();
        };
    }

    private Level promote() {
        return switch (this) {
            case LEVEL_1 -> LEVEL_2;
            case LEVEL_2 -> LEVEL_3;
            case LEVEL_3 -> LEVEL_4;
            case LEVEL_4 -> LEVEL_5;
            case LEVEL_5 -> LEVEL_6;
            case LEVEL_6 -> STABILIZED;
            case STABILIZED -> throw new CardAlreadyStabilizedException();
        };
    }

    private Level demote() {
        return switch (this) {
            case LEVEL_1, LEVEL_2 -> LEVEL_1;
            case LEVEL_3 -> LEVEL_2;
            case LEVEL_4 -> LEVEL_3;
            case LEVEL_5 -> LEVEL_4;
            case LEVEL_6 -> LEVEL_5;
            case STABILIZED -> throw new CardAlreadyStabilizedException();
        };
    }

    private Level resetToFirstLevel() {
        if (this == STABILIZED) {
            throw new CardAlreadyStabilizedException();
        }
        return LEVEL_1;
    }
}
