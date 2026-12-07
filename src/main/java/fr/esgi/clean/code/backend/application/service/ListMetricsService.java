package fr.esgi.clean.code.backend.application.service;

import fr.esgi.clean.code.backend.application.port.in.ListMetricsUseCase;
import fr.esgi.clean.code.backend.domain.metric.Metric;
import fr.esgi.clean.code.backend.domain.metric.MetricCatalog;

import java.util.List;
import java.util.Objects;

public class ListMetricsService implements ListMetricsUseCase {

    private final MetricCatalog metricCatalog;

    public ListMetricsService(MetricCatalog metricCatalog) {
        this.metricCatalog = Objects.requireNonNull(metricCatalog, "Metric catalog must not be null");
    }

    @Override
    public List<Metric> listMetrics() {
        return metricCatalog.findAll();
    }
}
