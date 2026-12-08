package fr.esgi.clean.code.backend.infrastructure.adapter.in.rest.dto;

import fr.esgi.clean.code.backend.application.port.in.CreateCardCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

public record CreateCardRequest(
        @NotBlank
        @Schema(description = "Module path", example = "src/main/java", requiredMode = Schema.RequiredMode.REQUIRED)
        String module,
        @NotBlank
        @Schema(description = "Metric code", example = "TEST_COVERAGE", requiredMode = Schema.RequiredMode.REQUIRED)
        String metric,
        @NotNull
        @Positive
        @Schema(description = "Positive metric threshold", example = "80", requiredMode = Schema.RequiredMode.REQUIRED)
        BigDecimal threshold,
        @NotNull
        @Schema(description = "Tags attached to the card", example = "[\"backend\"]", requiredMode = Schema.RequiredMode.REQUIRED)
        List<@NotBlank String> tags
) {

    public CreateCardCommand toCommand() {
        return new CreateCardCommand(module, metric, threshold, tags == null ? List.of() : tags);
    }
}
