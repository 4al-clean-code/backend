package fr.esgi.clean.code.backend.application.port.in;

import fr.esgi.clean.code.backend.domain.metric.Metric;

import java.util.List;

public interface ListMetricsUseCase {

    List<Metric> listMetrics();
}
