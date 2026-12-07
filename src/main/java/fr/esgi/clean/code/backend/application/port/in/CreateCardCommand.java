package fr.esgi.clean.code.backend.application.port.in;

import java.math.BigDecimal;
import java.util.List;

public record CreateCardCommand(
        String module,
        String metricCode,
        BigDecimal threshold,
        List<String> tags
) {

    public CreateCardCommand {
        tags = tags == null ? List.of() : List.copyOf(tags);
    }
}
