package fr.esgi.clean.code.backend.domain.review;

import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.card.Level;
import fr.esgi.clean.code.backend.domain.card.ModulePath;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.card.Threshold;
import fr.esgi.clean.code.backend.domain.metric.MetricCatalog;
import fr.esgi.clean.code.backend.domain.metric.MetricCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LastReviewDueDatePolicyTest {

    private final LocalDate lastReview = LocalDate.of(2028, 2, 27);
    private final DueDatePolicy policy = new LastReviewDueDatePolicy();

    @Test
    void proposesANeverReviewedCardRightAway() {
        assertThat(policy.isDue(cardAt(Level.LEVEL_1, null), lastReview)).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
            "LEVEL_1, 1",
            "LEVEL_2, 2",
            "LEVEL_3, 3",
            "LEVEL_4, 5",
            "LEVEL_5, 8",
            "LEVEL_6, 13"
    })
    void waitsTheFullDelayOfTheLevelSinceTheLastReview(Level level, int delay) {
        Card card = cardAt(level, lastReview);

        assertThat(policy.isDue(card, lastReview.plusDays(delay - 1))).isFalse();
        assertThat(policy.isDue(card, lastReview.plusDays(delay))).isTrue();
        assertThat(policy.isDue(card, lastReview.plusDays(delay + 4))).isTrue();
    }

    @Test
    void respectsTheTheoreticalDelaysOfACardConformAtEachReview() {
        Card card = cardAt(Level.LEVEL_1, null);
        LocalDate day = lastReview;

        for (int delay : new int[]{2, 3, 5, 8, 13}) {
            card.review(Measure.of(90), false, day);
            assertThat(policy.isDue(card, day.plusDays(delay - 1))).isFalse();
            day = day.plusDays(delay);
            assertThat(policy.isDue(card, day)).isTrue();
        }

        card.review(Measure.of(90), false, day);
        assertThat(card.isStabilized()).isTrue();
        assertThat(policy.isDue(card, day.plusDays(100))).isFalse();
    }

    @Test
    void neverProposesAStabilizedCard() {
        assertThat(policy.isDue(cardAt(Level.STABILIZED, lastReview), lastReview.plusDays(100))).isFalse();
    }

    private Card cardAt(Level level, LocalDate lastReviewDate) {
        return new Card(
                CardId.generate(),
                OwnerId.ANONYMOUS,
                new ModulePath("src/orders"),
                new MetricCatalog().findByCode(MetricCode.TEST_COVERAGE),
                Threshold.of(80),
                List.of(),
                level,
                lastReviewDate
        );
    }
}
