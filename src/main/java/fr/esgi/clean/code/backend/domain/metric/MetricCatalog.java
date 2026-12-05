package fr.esgi.clean.code.backend.domain.metric;

import fr.esgi.clean.code.backend.domain.exception.UnknownMetricException;

import java.util.List;
import java.util.Objects;

public class MetricCatalog {

    private static final List<Metric> DEFAULT_METRICS = List.of(
            new Metric(MetricCode.TEST_COVERAGE, "Couverture de test", "%", Comparison.AT_LEAST),
            new Metric(MetricCode.CYCLOMATIC_COMPLEXITY, "Complexité cyclomatique maximale", "—", Comparison.AT_MOST),
            new Metric(MetricCode.FUNCTION_LENGTH, "Longueur maximale d’une fonction", "lignes", Comparison.AT_MOST),
            new Metric(MetricCode.PARAMETER_COUNT, "Nombre maximal de paramètres d’une fonction", "—", Comparison.AT_MOST),
            new Metric(MetricCode.DUPLICATION_RATE, "Taux de duplication", "%", Comparison.AT_MOST)
    );

    private final List<Metric> metrics;

    public MetricCatalog() {
        this(DEFAULT_METRICS);
    }

    public MetricCatalog(List<Metric> metrics) {
        Objects.requireNonNull(metrics, "Metrics list must not be null");
        this.metrics = List.copyOf(metrics);
    }

    public List<Metric> findAll() {
        return metrics;
    }

    public Metric findByCode(MetricCode code) {
        if (code == null) {
            throw new UnknownMetricException(null);
        }
        return findByCode(code.name());
    }

    public Metric findByCode(String code) {
        if (code == null) {
            throw new UnknownMetricException(null);
        }
        return metrics.stream()
                .filter(metric -> metric.code().name().equals(code))
                .findFirst()
                .orElseThrow(() -> new UnknownMetricException(code));
    }
}
