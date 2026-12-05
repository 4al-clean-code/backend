package fr.esgi.clean.code.backend.domain.card;

import fr.esgi.clean.code.backend.domain.exception.CardAlreadyStabilizedException;
import fr.esgi.clean.code.backend.domain.metric.Metric;
import fr.esgi.clean.code.backend.domain.metric.MetricCatalog;
import fr.esgi.clean.code.backend.domain.metric.MetricCode;
import fr.esgi.clean.code.backend.domain.review.Conformity;
import fr.esgi.clean.code.backend.domain.review.Evaluation;
import fr.esgi.clean.code.backend.domain.review.Measure;
import fr.esgi.clean.code.backend.domain.review.ReviewOutcome;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CardTest {

    private final MetricCatalog catalog = new MetricCatalog();
    private final Metric complexityMetric = catalog.findByCode(MetricCode.CYCLOMATIC_COMPLEXITY);
    private final OwnerId owner = new OwnerId("dev-1");
    private final ModulePath modulePath = new ModulePath("src/order/OrderService.ts");
    private final Threshold threshold = Threshold.of(10);

    @Test
    void createsCardAtLevel1WithNullLastReviewDate() {
        Card card = Card.create(
                owner,
                modulePath,
                complexityMetric,
                threshold,
                List.of(new Tag("backend"), new Tag("legacy"), new Tag("backend"))
        );

        assertThat(card.id()).isNotNull();
        assertThat(card.owner()).isEqualTo(owner);
        assertThat(card.module()).isEqualTo(modulePath);
        assertThat(card.metric()).isEqualTo(complexityMetric);
        assertThat(card.threshold()).isEqualTo(threshold);
        assertThat(card.level()).isEqualTo(Level.LEVEL_1);
        assertThat(card.lastReviewDate()).isNull();
        assertThat(card.isStabilized()).isFalse();
        assertThat(card.tags()).containsExactly(new Tag("backend"), new Tag("legacy"));
        assertThat(card.hasTag(new Tag("backend"))).isTrue();
        assertThat(card.hasTag(new Tag("frontend"))).isFalse();
    }

    @Test
    void evaluateDoesNotMutateCardLevelOrLastReviewDate() {
        Card card = Card.create(owner, modulePath, complexityMetric, threshold, List.of());

        Evaluation evaluation = card.evaluate(Measure.of(13));

        assertThat(evaluation.conformity()).isEqualTo(Conformity.MAJOR_DEVIATION);
        assertThat(evaluation.deviationRate()).isEqualByComparingTo("0.3");
        assertThat(card.level()).isEqualTo(Level.LEVEL_1);
        assertThat(card.lastReviewDate()).isNull();
    }

    @Test
    void promotesCardAndUpdatesLastReviewDateOnConformReview() {
        Card card = Card.create(owner, modulePath, complexityMetric, threshold, List.of());
        LocalDate reviewDate = LocalDate.of(2026, 12, 5);

        ReviewOutcome outcome = card.review(Measure.of(8), false, reviewDate);

        assertThat(outcome.previousLevel()).isEqualTo(Level.LEVEL_1);
        assertThat(outcome.waived()).isFalse();
        assertThat(outcome.evaluation().conformity()).isEqualTo(Conformity.CONFORM);
        assertThat(card.level()).isEqualTo(Level.LEVEL_2);
        assertThat(card.lastReviewDate()).isEqualTo(reviewDate);
    }

    @Test
    void demotesByOneLevelOnMinorDeviation() {
        Card card = new Card(
                CardId.generate(),
                owner,
                modulePath,
                complexityMetric,
                threshold,
                List.of(),
                Level.LEVEL_3,
                LocalDate.of(2026, 12, 1)
        );
        LocalDate reviewDate = LocalDate.of(2026, 12, 5);

        ReviewOutcome outcome = card.review(Measure.of(12), false, reviewDate);

        assertThat(outcome.previousLevel()).isEqualTo(Level.LEVEL_3);
        assertThat(outcome.evaluation().conformity()).isEqualTo(Conformity.MINOR_DEVIATION);
        assertThat(outcome.waived()).isFalse();
        assertThat(card.level()).isEqualTo(Level.LEVEL_2);
        assertThat(card.lastReviewDate()).isEqualTo(reviewDate);
    }

    @Test
    void resetsToLevel1OnMajorDeviation() {
        Card card = new Card(
                CardId.generate(),
                owner,
                modulePath,
                complexityMetric,
                threshold,
                List.of(),
                Level.LEVEL_4,
                LocalDate.of(2026, 12, 1)
        );
        LocalDate reviewDate = LocalDate.of(2026, 12, 6);

        ReviewOutcome outcome = card.review(Measure.of(13), false, reviewDate);

        assertThat(outcome.previousLevel()).isEqualTo(Level.LEVEL_4);
        assertThat(outcome.evaluation().conformity()).isEqualTo(Conformity.MAJOR_DEVIATION);
        assertThat(outcome.waived()).isFalse();
        assertThat(card.level()).isEqualTo(Level.LEVEL_1);
        assertThat(card.lastReviewDate()).isEqualTo(reviewDate);
    }

    @Test
    void waivesNonConformityAndPromotesCardWhenForceConformityIsEnabled() {
        Card card = Card.create(owner, modulePath, complexityMetric, threshold, List.of());
        LocalDate reviewDate = LocalDate.of(2026, 12, 5);

        ReviewOutcome outcome = card.review(Measure.of(15), true, reviewDate);

        assertThat(outcome.previousLevel()).isEqualTo(Level.LEVEL_1);
        assertThat(outcome.evaluation().conformity()).isEqualTo(Conformity.MAJOR_DEVIATION);
        assertThat(outcome.waived()).isTrue();
        assertThat(card.level()).isEqualTo(Level.LEVEL_2);
        assertThat(card.lastReviewDate()).isEqualTo(reviewDate);
    }

    @Test
    void transitionsLevel6ConformCardToStabilized() {
        Card card = new Card(
                CardId.generate(),
                owner,
                modulePath,
                complexityMetric,
                threshold,
                List.of(),
                Level.LEVEL_6,
                LocalDate.of(2026, 11, 20)
        );

        card.review(Measure.of(10), false, LocalDate.of(2026, 12, 5));

        assertThat(card.level()).isEqualTo(Level.STABILIZED);
        assertThat(card.isStabilized()).isTrue();
    }

    @Test
    void refusesToReviewAlreadyStabilizedCard() {
        Card card = new Card(
                CardId.generate(),
                owner,
                modulePath,
                complexityMetric,
                threshold,
                List.of(),
                Level.STABILIZED,
                LocalDate.of(2026, 12, 5)
        );

        assertThatThrownBy(() -> card.review(Measure.of(8), false, LocalDate.of(2026, 12, 6)))
                .isInstanceOf(CardAlreadyStabilizedException.class);
    }

    @Test
    void comparesCardsByIdentityAndValidatesIds() {
        UUID rawId = UUID.randomUUID();
        CardId id = CardId.from(rawId.toString());
        Card first = new Card(id, OwnerId.ANONYMOUS, modulePath, complexityMetric, threshold, List.of(), Level.LEVEL_1, null);
        Card second = new Card(id, OwnerId.ANONYMOUS, modulePath, complexityMetric, threshold, List.of(), Level.LEVEL_4, LocalDate.of(2026, 12, 5));

        assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
        assertThatThrownBy(() -> new OwnerId("  ")).isInstanceOf(IllegalArgumentException.class);
    }
}
