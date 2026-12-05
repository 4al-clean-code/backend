package fr.esgi.clean.code.backend.domain.metric;

import fr.esgi.clean.code.backend.domain.card.Threshold;
import fr.esgi.clean.code.backend.domain.review.Conformity;
import fr.esgi.clean.code.backend.domain.review.Measure;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ComparisonTest {

    @Nested
    class AtLeastThreshold80 {

        private final Threshold threshold = Threshold.of(80);

        @ParameterizedTest(name = "measure {0} with threshold 80 -> {1} (deviation {2})")
        @CsvSource({
                "80,  CONFORM,         0",
                "100, CONFORM,         0",
                "79,  MINOR_DEVIATION, 0.0125",
                "64,  MINOR_DEVIATION, 0.2",
                "63,  MAJOR_DEVIATION, 0.2125"
        })
        void evaluatesConformityAndDeviation(String measured, Conformity expectedConformity, String expectedDeviation) {
            Measure measure = Measure.of(measured);

            assertThat(Comparison.AT_LEAST.isConform(measure, threshold))
                    .isEqualTo(expectedConformity == Conformity.CONFORM);
            assertThat(Comparison.AT_LEAST.conformity(measure, threshold))
                    .isEqualTo(expectedConformity);
            assertThat(Comparison.AT_LEAST.deviationRate(measure, threshold))
                    .isEqualByComparingTo(new BigDecimal(expectedDeviation));
        }
    }

    @Nested
    class AtMostThreshold10 {

        private final Threshold threshold = Threshold.of(10);

        @ParameterizedTest(name = "measure {0} with threshold 10 -> {1} (deviation {2})")
        @CsvSource({
                "10, CONFORM,         0",
                "0,  CONFORM,         0",
                "12, MINOR_DEVIATION, 0.2",
                "13, MAJOR_DEVIATION, 0.3"
        })
        void evaluatesConformityAndDeviation(String measured, Conformity expectedConformity, String expectedDeviation) {
            Measure measure = Measure.of(measured);

            assertThat(Comparison.AT_MOST.isConform(measure, threshold))
                    .isEqualTo(expectedConformity == Conformity.CONFORM);
            assertThat(Comparison.AT_MOST.conformity(measure, threshold))
                    .isEqualTo(expectedConformity);
            assertThat(Comparison.AT_MOST.deviationRate(measure, threshold))
                    .isEqualByComparingTo(new BigDecimal(expectedDeviation));
        }
    }

    @Nested
    class TwentyPercentDecimalBoundary {

        @ParameterizedTest(name = "{0} measure={1} threshold={2} -> {3}")
        @CsvSource({
                "AT_MOST,  0.36,     0.3,  MINOR_DEVIATION",
                "AT_MOST,  0.360001, 0.3,  MAJOR_DEVIATION",
                "AT_MOST,  1.2,      1.0,  MINOR_DEVIATION",
                "AT_MOST,  1.20001,  1.0,  MAJOR_DEVIATION",
                "AT_LEAST, 64.00,    80.0, MINOR_DEVIATION",
                "AT_LEAST, 63.9999,  80.0, MAJOR_DEVIATION",
                "AT_LEAST, 0.24,     0.3,  MINOR_DEVIATION",
                "AT_LEAST, 0.239999, 0.3,  MAJOR_DEVIATION"
        })
        void handlesExactTwentyPercentBoundaryWithoutFloatingPointDrift(
                Comparison comparison,
                String measured,
                String thresholdValue,
                Conformity expectedConformity
        ) {
            Measure measure = Measure.of(measured);
            Threshold threshold = Threshold.of(thresholdValue);

            assertThat(comparison.conformity(measure, threshold)).isEqualTo(expectedConformity);
        }

        @Test
        void handlesNonTerminatingDecimalDivisionsSafely() {
            Measure measure = Measure.of(4);
            Threshold threshold = Threshold.of(3);

            assertThat(Comparison.AT_MOST.conformity(measure, threshold)).isEqualTo(Conformity.MAJOR_DEVIATION);
            assertThat(Comparison.AT_MOST.deviationRate(measure, threshold))
                    .isEqualByComparingTo(new BigDecimal("0.3333333333"));
        }
    }
}
