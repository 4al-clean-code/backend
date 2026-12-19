package fr.esgi.clean.code.backend.application.service;

import fr.esgi.clean.code.backend.application.fake.InMemoryCardRepository;
import fr.esgi.clean.code.backend.application.fake.InMemoryReviewSessionRepository;
import fr.esgi.clean.code.backend.application.port.in.ReviewCardCommand;
import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.card.Level;
import fr.esgi.clean.code.backend.domain.card.ModulePath;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.card.Threshold;
import fr.esgi.clean.code.backend.domain.exception.CardAlreadyReviewedException;
import fr.esgi.clean.code.backend.domain.exception.CardAlreadyStabilizedException;
import fr.esgi.clean.code.backend.domain.exception.CardNotFoundException;
import fr.esgi.clean.code.backend.domain.exception.CardNotInSessionException;
import fr.esgi.clean.code.backend.domain.exception.NoActiveReviewSessionException;
import fr.esgi.clean.code.backend.domain.metric.Metric;
import fr.esgi.clean.code.backend.domain.metric.MetricCatalog;
import fr.esgi.clean.code.backend.domain.metric.MetricCode;
import fr.esgi.clean.code.backend.domain.review.CalendarDueDatePolicy;
import fr.esgi.clean.code.backend.domain.review.Measure;
import fr.esgi.clean.code.backend.domain.review.ReviewOutcome;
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

class ReviewCardServiceTest {

    private final LocalDate day1 = LocalDate.of(2028, 2, 27);
    private final Clock clockOnDay1 = Clock.fixed(Instant.parse("2028-02-27T08:00:00Z"), ZoneOffset.UTC);
    private final OwnerId alice = new OwnerId("alice");
    private final Metric metric = new MetricCatalog().findByCode(MetricCode.CYCLOMATIC_COMPLEXITY);
    private final InMemoryCardRepository cardRepository = new InMemoryCardRepository();
    private final InMemoryReviewSessionRepository sessionRepository = new InMemoryReviewSessionRepository();

    private final StartReviewSessionService startSessionService = new StartReviewSessionService(
            cardRepository,
            sessionRepository,
            new CalendarDueDatePolicy(day1),
            () -> alice,
            clockOnDay1
    );

    private final ReviewCardService reviewCardService = new ReviewCardService(
            cardRepository,
            sessionRepository,
            () -> alice
    );

    @Test
    void usesLatestSessionDateInsteadOfSystemClockAndProgressesAcrossMultipleDays() {
        Card card = cardRepository.save(Card.create(
                alice,
                new ModulePath("src/OrderService.ts"),
                metric,
                Threshold.of(10),
                List.of()
        ));

        // Day 1: conform -> LEVEL_2, lastReviewDate = day1
        startSessionService.startSession(Optional.of(day1));
        ReviewOutcome day1Outcome = reviewCardService.reviewCard(new ReviewCardCommand(card.id(), Measure.of(8), false));
        assertThat(day1Outcome.previousLevel()).isEqualTo(Level.LEVEL_1);
        assertThat(card.level()).isEqualTo(Level.LEVEL_2);
        assertThat(card.lastReviewDate()).isEqualTo(day1);

        // Day 2: card is proposed (day 2 multiple of 2), left unreviewed
        LocalDate day2 = day1.plusDays(1);
        ReviewSession day2Session = startSessionService.startSession(Optional.of(day2));
        assertThat(day2Session.getProposedCardIds()).containsExactly(card.id());

        // Day 3: carried over from Day 2, reviewed with derogation -> LEVEL_3, lastReviewDate = day3 (NOT clockOnDay1!)
        LocalDate day3 = day1.plusDays(2);
        ReviewSession day3Session = startSessionService.startSession(Optional.of(day3));
        assertThat(day3Session.getProposedCardIds()).containsExactly(card.id());

        ReviewOutcome day3Outcome = reviewCardService.reviewCard(new ReviewCardCommand(card.id(), Measure.of(15), true));
        assertThat(day3Outcome.waived()).isTrue();
        assertThat(card.level()).isEqualTo(Level.LEVEL_3);
        assertThat(card.lastReviewDate()).isEqualTo(day3);

        // Day 4: LEVEL_3 (delay 3) is not due on day 4
        LocalDate day4 = day1.plusDays(3);
        ReviewSession day4Session = startSessionService.startSession(Optional.of(day4));
        assertThat(day4Session.getProposedCardIds()).isEmpty();

        // Day 6: LEVEL_3 is due on day 6 (6 % 3 == 0)
        LocalDate day6 = day1.plusDays(5);
        ReviewSession day6Session = startSessionService.startSession(Optional.of(day6));
        assertThat(day6Session.getProposedCardIds()).containsExactly(card.id());
    }

    @Test
    void stabilizedCardAfterLevel6ReviewIsNeverProposedAgain() {
        Card level6Card = cardRepository.save(new Card(
                CardId.generate(),
                alice,
                new ModulePath("src/CoreDomain.ts"),
                metric,
                Threshold.of(10),
                List.of(),
                Level.LEVEL_6,
                day1
        ));

        LocalDate day13 = day1.plusDays(12);
        ReviewSession day13Session = startSessionService.startSession(Optional.of(day13));
        assertThat(day13Session.getProposedCardIds()).containsExactly(level6Card.id());

        reviewCardService.reviewCard(new ReviewCardCommand(level6Card.id(), Measure.of(9), false));
        assertThat(level6Card.isStabilized()).isTrue();

        LocalDate day26 = day1.plusDays(25);
        ReviewSession day26Session = startSessionService.startSession(Optional.of(day26));
        assertThat(day26Session.getProposedCardIds()).isEmpty();
    }

    @Test
    void enforcesSessionAndCardPreconditions() {
        Card inSessionCard = cardRepository.save(Card.create(alice, new ModulePath("src/A.ts"), metric, Threshold.of(10), List.of()));
        Card outsideCard = cardRepository.save(new Card(CardId.generate(), alice, new ModulePath("src/B.ts"), metric, Threshold.of(10), List.of(), Level.LEVEL_2, null));

        // Unknown card is reported before the missing session
        assertThatThrownBy(() -> reviewCardService.reviewCard(new ReviewCardCommand(CardId.generate(), Measure.of(8), false)))
                .isInstanceOf(CardNotFoundException.class);

        // No session started yet
        assertThatThrownBy(() -> reviewCardService.reviewCard(new ReviewCardCommand(inSessionCard.id(), Measure.of(8), false)))
                .isInstanceOf(NoActiveReviewSessionException.class);

        startSessionService.startSession(Optional.of(day1));

        // Unknown card
        assertThatThrownBy(() -> reviewCardService.reviewCard(new ReviewCardCommand(CardId.generate(), Measure.of(8), false)))
                .isInstanceOf(CardNotFoundException.class);

        // Card not part of today's session
        assertThatThrownBy(() -> reviewCardService.reviewCard(new ReviewCardCommand(outsideCard.id(), Measure.of(8), false)))
                .isInstanceOf(CardNotInSessionException.class);

        // Second review of the same card in the same session
        reviewCardService.reviewCard(new ReviewCardCommand(inSessionCard.id(), Measure.of(8), false));
        assertThatThrownBy(() -> reviewCardService.reviewCard(new ReviewCardCommand(inSessionCard.id(), Measure.of(8), false)))
                .isInstanceOf(CardAlreadyReviewedException.class);
    }

    @Test
    void rejectsCorruptedStabilizedCardInSession() {
        Card stabilizedCard = cardRepository.save(new Card(
                CardId.generate(),
                alice,
                new ModulePath("src/Stabilized.ts"),
                metric,
                Threshold.of(10),
                List.of(),
                Level.STABILIZED,
                day1
        ));
        sessionRepository.save(new ReviewSession(alice, day1, List.of(stabilizedCard.id())));

        assertThatThrownBy(() -> reviewCardService.reviewCard(new ReviewCardCommand(stabilizedCard.id(), Measure.of(8), false)))
                .isInstanceOf(CardAlreadyStabilizedException.class);
    }
}
