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

class CalendarDueDatePolicyTest {

    private final LocalDate firstDay = LocalDate.of(2028, 2, 27);
    private final DueDatePolicy policy = new CalendarDueDatePolicy(firstDay);

    @ParameterizedTest
    @CsvSource({
            "LEVEL_1, 2028-02-27, 2028-02-28, 2028-02-26",
            "LEVEL_2, 2028-02-28, 2028-03-01, 2028-02-29",
            "LEVEL_3, 2028-02-29, 2028-03-03, 2028-03-01",
            "LEVEL_4, 2028-03-02, 2028-03-07, 2028-03-03",
            "LEVEL_5, 2028-03-05, 2028-03-13, 2028-03-06",
            "LEVEL_6, 2028-03-10, 2028-03-23, 2028-03-11"
    })
    void schedulesActiveLevelsOnMultiplesOfTheirDelay(Level level, LocalDate firstDue, LocalDate nextDue, LocalDate offDay) {
        Card card = cardAt(level);

        assertThat(policy.isDue(card, firstDue)).isTrue();
        assertThat(policy.isDue(card, nextDue)).isTrue();
        assertThat(policy.isDue(card, offDay)).isFalse();
    }

    @Test
    void excludesDatesBeforeDayOneEvenForAnExactMultiple() {
        assertThat(policy.isDue(cardAt(Level.LEVEL_2), firstDay.minusDays(3))).isFalse();
    }

    @Test
    void keepsTheCalendarOriginWhenAReviewChangesTheLevel() {
        Card card = cardAt(Level.LEVEL_2);
        card.review(Measure.of(80), false, firstDay.plusDays(1));

        assertThat(policy.isDue(card, firstDay.plusDays(2))).isTrue();
        assertThat(policy.isDue(card, firstDay.plusDays(3))).isFalse();
    }

    @Test
    void neverSchedulesAStabilizedCard() {
        Card card = cardAt(Level.STABILIZED);

        assertThat(policy.isDue(card, firstDay)).isFalse();
        assertThat(policy.isDue(card, firstDay.plusDays(12))).isFalse();
    }

    private Card cardAt(Level level) {
        return new Card(
                CardId.generate(),
                OwnerId.ANONYMOUS,
                new ModulePath("src/orders"),
                new MetricCatalog().findByCode(MetricCode.TEST_COVERAGE),
                Threshold.of(80),
                List.of(),
                level,
                null
        );
    }
}
