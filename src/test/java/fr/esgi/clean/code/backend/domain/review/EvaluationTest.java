package fr.esgi.clean.code.backend.domain.review;

import fr.esgi.clean.code.backend.domain.card.Threshold;
import fr.esgi.clean.code.backend.domain.metric.Comparison;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class EvaluationTest {

    @Test
    void setsDeviationRateToZeroWhenConform() {
        Evaluation evaluation = Evaluation.evaluate(Measure.of(85), Threshold.of(80), Comparison.AT_LEAST);

        assertThat(evaluation.measuredValue()).isEqualByComparingTo("85");
        assertThat(evaluation.threshold()).isEqualByComparingTo("80");
        assertThat(evaluation.comparison()).isEqualTo(Comparison.AT_LEAST);
        assertThat(evaluation.deviationRate()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(evaluation.conformity()).isEqualTo(Conformity.CONFORM);
    }

    @Test
    void computesDeviationAndConformityWhenNonConform() {
        Evaluation evaluation = Evaluation.evaluate(Measure.of(12), Threshold.of(10), Comparison.AT_MOST);

        assertThat(evaluation.deviationRate()).isEqualByComparingTo("0.2");
        assertThat(evaluation.conformity()).isEqualTo(Conformity.MINOR_DEVIATION);
    }
}
