package fr.esgi.clean.code.backend.application.service;

import fr.esgi.clean.code.backend.application.fake.InMemoryCardRepository;
import fr.esgi.clean.code.backend.application.fake.InMemoryReviewSessionRepository;
import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.card.Level;
import fr.esgi.clean.code.backend.domain.card.ModulePath;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.card.Threshold;
import fr.esgi.clean.code.backend.domain.exception.SessionAlreadyExistsException;
import fr.esgi.clean.code.backend.domain.metric.Metric;
import fr.esgi.clean.code.backend.domain.metric.MetricCatalog;
import fr.esgi.clean.code.backend.domain.metric.MetricCode;
import fr.esgi.clean.code.backend.domain.review.CalendarDueDatePolicy;
import fr.esgi.clean.code.backend.domain.review.ReviewSession;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StartReviewSessionServiceTest {

    private final LocalDate day1 = LocalDate.of(2028, 2, 27);
    private final Clock fixedClock = Clock.fixed(Instant.parse("2028-02-27T09:00:00Z"), ZoneOffset.UTC);
    private final OwnerId owner = new OwnerId("alice");
    private final Metric metric = new MetricCatalog().findByCode(MetricCode.TEST_COVERAGE);
    private final InMemoryCardRepository cardRepository = new InMemoryCardRepository();
    private final InMemoryReviewSessionRepository sessionRepository = new InMemoryReviewSessionRepository();
    private final StartReviewSessionService service = new StartReviewSessionService(
            cardRepository,
            sessionRepository,
            new CalendarDueDatePolicy(day1),
            () -> owner,
            fixedClock
    );

    @Test
    void startsSessionForClockDateWhenNoExplicitDateIsProvided() {
        Card level1Card = saveCardAt(Level.LEVEL_1, "src/Day1Due.ts");
        saveCardAt(Level.LEVEL_2, "src/Day2Due.ts");
        saveCardAt(Level.STABILIZED, "src/Stabilized.ts");

        ReviewSession session = service.startSession();

        assertThat(session.getDate()).isEqualTo(day1);
        assertThat(session.getProposedCardIds()).containsExactly(level1Card.id());
        assertThat(sessionRepository.findByDate(owner, day1)).contains(session);
    }

    @Test
    void letsEachOwnerStartTheirOwnSessionOnTheSameDate() {
        OwnerId bob = new OwnerId("bob");
        StartReviewSessionService bobService = new StartReviewSessionService(
                cardRepository,
                sessionRepository,
                new CalendarDueDatePolicy(day1),
                () -> bob,
                fixedClock
        );
        Card aliceCard = saveCardAt(Level.LEVEL_1, "src/Alice.ts");
        Card bobCard = cardRepository.save(Card.create(bob, new ModulePath("src/Bob.ts"), metric, Threshold.of(10), List.of()));

        ReviewSession aliceSession = service.startSession(Optional.of(day1));
        ReviewSession bobSession = bobService.startSession(Optional.of(day1));

        assertThat(aliceSession.getProposedCardIds()).containsExactly(aliceCard.id());
        assertThat(bobSession.getProposedCardIds()).containsExactly(bobCard.id());
        assertThat(bobSession.getOwner()).isEqualTo(bob);
    }

    @Test
    void rejectsSecondSessionOnSameDate() {
        service.startSession(Optional.of(day1));

        assertThatThrownBy(() -> service.startSession(Optional.of(day1)))
                .isInstanceOf(SessionAlreadyExistsException.class);
    }

    @Test
    void carriesOverUnreviewedCardsToNextSessionAndNeverProposesStabilizedCards() {
        LocalDate day2 = day1.plusDays(1);
        LocalDate day3 = day1.plusDays(2);

        Card level2Unreviewed = saveCardAt(Level.LEVEL_2, "src/UnreviewedLevel2.ts");
        Card level2Reviewed = saveCardAt(Level.LEVEL_2, "src/ReviewedLevel2.ts");
        saveCardAt(Level.STABILIZED, "src/Stabilized.ts");

        ReviewSession day2Session = service.startSession(Optional.of(day2));
        assertThat(day2Session.getProposedCardIds())
                .containsExactly(level2Unreviewed.id(), level2Reviewed.id());

        day2Session.markReviewed(level2Reviewed.id());
        sessionRepository.save(day2Session);

        ReviewSession day3Session = service.startSession(Optional.of(day3));

        assertThat(day3Session.getProposedCardIds()).containsExactly(level2Unreviewed.id());
    }

    private Card saveCardAt(Level level, String module) {
        Card card = new Card(
                CardId.generate(),
                owner,
                new ModulePath(module),
                metric,
                Threshold.of(80),
                List.of(),
                level,
                null
        );
        return cardRepository.save(card);
    }
}
