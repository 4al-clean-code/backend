package fr.esgi.clean.code.backend.domain.review;

import fr.esgi.clean.code.backend.domain.exception.InvalidMeasureException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MeasureTest {

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.0", "0.0001", "12.5", "100"})
    void acceptsZeroAndPositiveValues(String rawValue) {
        Measure measure = Measure.of(rawValue);
        assertThat(measure.value()).isEqualByComparingTo(new BigDecimal(rawValue));
    }

    @Test
    void normalizesEquivalentDecimalRepresentations() {
        assertThat(Measure.of("0.00")).isEqualTo(Measure.of(0));
        assertThat(Measure.of("20.00")).isEqualTo(Measure.of(20));
    }

    @ParameterizedTest
    @ValueSource(doubles = {-0.0001, -1.0, -50.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void rejectsNegativeAndNonFiniteDoubles(double invalidValue) {
        assertThatThrownBy(() -> Measure.of(invalidValue))
                .isInstanceOf(InvalidMeasureException.class);
    }

    @Test
    void rejectsNullValues() {
        assertThatThrownBy(() -> new Measure(null))
                .isInstanceOf(InvalidMeasureException.class);
        assertThatThrownBy(() -> Measure.of(null))
                .isInstanceOf(InvalidMeasureException.class);
    }
}
