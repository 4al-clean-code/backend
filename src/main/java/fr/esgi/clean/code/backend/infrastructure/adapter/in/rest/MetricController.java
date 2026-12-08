package fr.esgi.clean.code.backend.infrastructure.adapter.in.rest;

import fr.esgi.clean.code.backend.application.port.in.ListMetricsUseCase;
import fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto.ErrorResponse;
import fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto.MetricResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/metrics")
@Tag(name = "Metrics")
public class MetricController {

    private final ListMetricsUseCase listMetricsUseCase;

    public MetricController(ListMetricsUseCase listMetricsUseCase) {
        this.listMetricsUseCase = Objects.requireNonNull(listMetricsUseCase, "List metrics use case must not be null");
    }

    @GetMapping
    @Operation(operationId = "getMetrics", summary = "List the available review metrics")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Available metrics", content = @Content(array = @ArraySchema(schema = @Schema(implementation = MetricResponse.class)))),
            @ApiResponse(responseCode = "500", description = "Unexpected error", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public List<MetricResponse> getMetrics() {
        return listMetricsUseCase.listMetrics().stream().map(MetricResponse::from).toList();
    }
}
