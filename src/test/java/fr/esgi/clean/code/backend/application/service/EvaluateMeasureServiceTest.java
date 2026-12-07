package fr.esgi.clean.code.backend.application.service;

import fr.esgi.clean.code.backend.application.fake.InMemoryCardRepository;
import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.card.Level;
import fr.esgi.clean.code.backend.domain.card.ModulePath;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.card.Threshold;
import fr.esgi.clean.code.backend.domain.exception.CardNotFoundException;
import fr.esgi.clean.code.backend.domain.metric.Metric;
import fr.esgi.clean.code.backend.domain.metric.MetricCatalog;
import fr.esgi.clean.code.backend.domain.metric.MetricCode;
import fr.esgi.clean.code.backend.domain.review.Conformity;
import fr.esgi.clean.code.backend.domain.review.Evaluation;
import fr.esgi.clean.code.backend.domain.review.Measure;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EvaluateMeasureServiceTest {

    private final InMemoryCardRepository cardRepository = new InMemoryCardRepository();
    private final OwnerId alice = new OwnerId("alice");
    private final Metric metric = new MetricCatalog().findByCode(MetricCode.CYCLOMATIC_COMPLEXITY);
    private final EvaluateMeasureService service = new EvaluateMeasureService(cardRepository, () -> alice);

    @Test
    void evaluatesMeasureWithoutChangingCardState() {
        Card card = cardRepository.save(Card.create(
                alice,
                new ModulePath("src/OrderService.ts"),
                metric,
                Threshold.of(10),
                List.of()
        ));

        Evaluation evaluation = service.evaluateMeasure(card.id(), Measure.of(13));

        assertThat(evaluation.conformity()).isEqualTo(Conformity.MAJOR_DEVIATION);
        assertThat(evaluation.deviationRate()).isEqualByComparingTo("0.3");
        assertThat(card.level()).isEqualTo(Level.LEVEL_1);
        assertThat(card.lastReviewDate()).isNull();
    }

    @Test
    void rejectsUnknownOrForeignCard() {
        Card bobCard = cardRepository.save(Card.create(
                new OwnerId("bob"),
                new ModulePath("src/BobService.ts"),
                metric,
                Threshold.of(10),
                List.of()
        ));

        assertThatThrownBy(() -> service.evaluateMeasure(CardId.generate(), Measure.of(8)))
                .isInstanceOf(CardNotFoundException.class);
        assertThatThrownBy(() -> service.evaluateMeasure(bobCard.id(), Measure.of(8)))
                .isInstanceOf(CardNotFoundException.class);
    }
}
