package fr.esgi.clean.code.backend.domain.card;

import fr.esgi.clean.code.backend.domain.exception.CardAlreadyStabilizedException;
import fr.esgi.clean.code.backend.domain.review.Conformity;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LevelTest {

    @Nested
    class Delays {

        @ParameterizedTest(name = "{0} has a review delay of {1} day(s)")
        @CsvSource({
                "LEVEL_1, 1",
                "LEVEL_2, 2",
                "LEVEL_3, 3",
                "LEVEL_4, 5",
                "LEVEL_5, 8",
                "LEVEL_6, 13"
        })
        void returnsFibonacciDelayForActiveLevels(Level level, int expectedDelayInDays) {
            assertThat(level.delayInDays()).isEqualTo(expectedDelayInDays);
        }

        @Test
        void throwsWhenRequestingDelayOfStabilizedLevel() {
            assertThatThrownBy(Level.STABILIZED::delayInDays)
                    .isInstanceOf(CardAlreadyStabilizedException.class);
        }

        @ParameterizedTest
        @EnumSource(value = Level.class, names = "STABILIZED", mode = EnumSource.Mode.EXCLUDE)
        void activeLevelsAreNotStabilized(Level activeLevel) {
            assertThat(activeLevel.isStabilized()).isFalse();
        }

        @Test
        void stabilizedLevelReportsStabilized() {
            assertThat(Level.STABILIZED.isStabilized()).isTrue();
        }
    }

    @Nested
    class Transitions {

        @ParameterizedTest(name = "{0} moves up to {1} when conform")
        @CsvSource({
                "LEVEL_1, LEVEL_2",
                "LEVEL_2, LEVEL_3",
                "LEVEL_3, LEVEL_4",
                "LEVEL_4, LEVEL_5",
                "LEVEL_5, LEVEL_6"
        })
        void promotesByOneLevelWhenConform(Level currentLevel, Level expectedNextLevel) {
            assertThat(currentLevel.after(Conformity.CONFORM)).isEqualTo(expectedNextLevel);
        }

        @Test
        void stabilizesCardWhenConformAtLevel6() {
            assertThat(Level.LEVEL_6.after(Conformity.CONFORM)).isEqualTo(Level.STABILIZED);
        }

        @ParameterizedTest(name = "{0} steps back to {1} on minor deviation")
        @CsvSource({
                "LEVEL_2, LEVEL_1",
                "LEVEL_3, LEVEL_2",
                "LEVEL_4, LEVEL_3",
                "LEVEL_5, LEVEL_4",
                "LEVEL_6, LEVEL_5"
        })
        void demotesByOneLevelOnMinorDeviation(Level currentLevel, Level expectedNextLevel) {
            assertThat(currentLevel.after(Conformity.MINOR_DEVIATION)).isEqualTo(expectedNextLevel);
        }

        @Test
        void staysAtLevel1OnMinorDeviation() {
            assertThat(Level.LEVEL_1.after(Conformity.MINOR_DEVIATION)).isEqualTo(Level.LEVEL_1);
        }

        @ParameterizedTest(name = "{0} resets to LEVEL_1 on major deviation")
        @EnumSource(value = Level.class, names = "STABILIZED", mode = EnumSource.Mode.EXCLUDE)
        void resetsToLevel1FromEveryActiveLevelOnMajorDeviation(Level currentLevel) {
            assertThat(currentLevel.after(Conformity.MAJOR_DEVIATION)).isEqualTo(Level.LEVEL_1);
        }

        @ParameterizedTest(name = "STABILIZED.after({0}) throws CardAlreadyStabilizedException")
        @EnumSource(Conformity.class)
        void throwsWhenTransitioningFromStabilized(Conformity conformity) {
            assertThatThrownBy(() -> Level.STABILIZED.after(conformity))
                    .isInstanceOf(CardAlreadyStabilizedException.class);
        }

        @Test
        void rejectsNullConformity() {
            assertThatThrownBy(() -> Level.LEVEL_1.after(null))
                    .isInstanceOf(NullPointerException.class);
        }
    }
}
