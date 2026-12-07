package fr.esgi.clean.code.backend.application.service;

import fr.esgi.clean.code.backend.domain.metric.Metric;
import fr.esgi.clean.code.backend.domain.metric.MetricCatalog;
import fr.esgi.clean.code.backend.domain.metric.MetricCode;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ListMetricsServiceTest {

    @Test
    void returnsAllAvailableMetricsFromCatalog() {
        ListMetricsService service = new ListMetricsService(new MetricCatalog());

        assertThat(service.listMetrics())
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
}
