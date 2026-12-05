package fr.esgi.clean.code.backend.domain.metric;

import fr.esgi.clean.code.backend.domain.exception.UnknownMetricException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MetricCatalogTest {

    private final MetricCatalog catalog = new MetricCatalog();

    @Test
    void returnsAllFiveBuiltinMetrics() {
        assertThat(catalog.findAll())
                .hasSize(5)
                .extracting(Metric::code)
                .containsExactly(
                        MetricCode.TEST_COVERAGE,
                        MetricCode.CYCLOMATIC_COMPLEXITY,
                        MetricCode.FUNCTION_LENGTH,
                        MetricCode.PARAMETER_COUNT,
                        MetricCode.DUPLICATION_RATE
                );
    }

    @Test
    void testCoverageUsesAtLeastComparison() {
        Metric coverage = catalog.findByCode(MetricCode.TEST_COVERAGE);
        assertThat(coverage.comparison()).isEqualTo(Comparison.AT_LEAST);
    }

    @ParameterizedTest
    @EnumSource(value = MetricCode.class, names = "TEST_COVERAGE", mode = EnumSource.Mode.EXCLUDE)
    void allOtherMetricsUseAtMostComparison(MetricCode code) {
        Metric metric = catalog.findByCode(code);
        assertThat(metric.comparison()).isEqualTo(Comparison.AT_MOST);
    }

    @Test
    void findsMetricByStringCode() {
        Metric metric = catalog.findByCode("CYCLOMATIC_COMPLEXITY");
        assertThat(metric.code()).isEqualTo(MetricCode.CYCLOMATIC_COMPLEXITY);
    }

    @Test
    void rejectsUnknownOrNullMetricCode() {
        assertThatThrownBy(() -> catalog.findByCode("UNKNOWN_METRIC"))
                .isInstanceOf(UnknownMetricException.class);
        assertThatThrownBy(() -> catalog.findByCode((String) null))
                .isInstanceOf(UnknownMetricException.class);
        assertThatThrownBy(() -> catalog.findByCode((MetricCode) null))
                .isInstanceOf(UnknownMetricException.class);
    }

    @Test
    void metricRejectsBlankLabel() {
        assertThatThrownBy(() -> new Metric(MetricCode.TEST_COVERAGE, "   ", "%", Comparison.AT_LEAST))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
