package fr.esgi.clean.code.backend.application.service;

import fr.esgi.clean.code.backend.application.fake.InMemoryCardRepository;
import fr.esgi.clean.code.backend.application.port.in.CreateCardCommand;
import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.Level;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.card.Tag;
import fr.esgi.clean.code.backend.domain.exception.InvalidThresholdException;
import fr.esgi.clean.code.backend.domain.exception.UnknownMetricException;
import fr.esgi.clean.code.backend.domain.metric.MetricCatalog;
import fr.esgi.clean.code.backend.domain.metric.MetricCode;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CreateCardServiceTest {

    private final InMemoryCardRepository cardRepository = new InMemoryCardRepository();
    private final OwnerId currentOwner = new OwnerId("alice");
    private final CreateCardService service = new CreateCardService(
            cardRepository,
            new MetricCatalog(),
            () -> currentOwner
    );

    @Test
    void createsAndPersistsCardAtLevel1ForCurrentUser() {
        CreateCardCommand command = new CreateCardCommand(
                "src/order/OrderService.ts",
                "CYCLOMATIC_COMPLEXITY",
                BigDecimal.TEN,
                List.of("backend", "order")
        );

        Card created = service.createCard(command);

        assertThat(created.owner()).isEqualTo(currentOwner);
        assertThat(created.module().value()).isEqualTo("src/order/OrderService.ts");
        assertThat(created.metric().code()).isEqualTo(MetricCode.CYCLOMATIC_COMPLEXITY);
        assertThat(created.threshold().value()).isEqualByComparingTo("10");
        assertThat(created.level()).isEqualTo(Level.LEVEL_1);
        assertThat(created.lastReviewDate()).isNull();
        assertThat(created.tags()).containsExactly(new Tag("backend"), new Tag("order"));
        assertThat(cardRepository.findById(created.id())).contains(created);
    }

    @Test
    void rejectsUnknownMetricCode() {
        CreateCardCommand command = new CreateCardCommand(
                "src/order/OrderService.ts",
                "UNKNOWN_METRIC",
                BigDecimal.TEN,
                null
        );

        assertThatThrownBy(() -> service.createCard(command))
                .isInstanceOf(UnknownMetricException.class);
        assertThat(cardRepository.findAllByOwner(currentOwner)).isEmpty();
    }

    @Test
    void rejectsNonPositiveThreshold() {
        CreateCardCommand command = new CreateCardCommand(
                "src/order/OrderService.ts",
                "TEST_COVERAGE",
                BigDecimal.ZERO,
                List.of()
        );

        assertThatThrownBy(() -> service.createCard(command))
                .isInstanceOf(InvalidThresholdException.class);
    }
}
