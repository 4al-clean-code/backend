package fr.esgi.clean.code.backend.domain.card;

import fr.esgi.clean.code.backend.domain.exception.InvalidThresholdException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ThresholdTest {

    @ParameterizedTest
    @ValueSource(strings = {"0.0001", "0.3", "1", "10", "80.5"})
    void acceptsStrictlyPositiveValues(String rawValue) {
        Threshold threshold = Threshold.of(rawValue);
        assertThat(threshold.value()).isEqualByComparingTo(new BigDecimal(rawValue));
    }

    @Test
    void normalizesEquivalentDecimalRepresentations() {
        assertThat(Threshold.of("10.00")).isEqualTo(Threshold.of(10));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -0.0001, -1.0, -80.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void rejectsZeroNegativeAndNonFiniteDoubles(double invalidValue) {
        assertThatThrownBy(() -> Threshold.of(invalidValue))
                .isInstanceOf(InvalidThresholdException.class);
    }

    @Test
    void rejectsNullValues() {
        assertThatThrownBy(() -> new Threshold(null))
                .isInstanceOf(InvalidThresholdException.class);
        assertThatThrownBy(() -> Threshold.of(null))
                .isInstanceOf(InvalidThresholdException.class);
    }
}
