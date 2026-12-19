package fr.esgi.clean.code.backend.domain.review;

import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.exception.CardAlreadyReviewedException;
import fr.esgi.clean.code.backend.domain.exception.CardNotInSessionException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReviewSessionTest {

    private final LocalDate date = LocalDate.of(2028, 2, 27);
    private final CardId first = CardId.generate();
    private final CardId second = CardId.generate();

    @Test
    void refusesToCheckOrMarkACardOutsideTheSession() {
        ReviewSession session = new ReviewSession(OwnerId.ANONYMOUS, date, List.of(first));

        assertThatThrownBy(() -> session.ensureContains(second)).isInstanceOf(CardNotInSessionException.class);
        assertThatThrownBy(() -> session.markReviewed(second)).isInstanceOf(CardNotInSessionException.class);
        assertThat(session.unreviewedCardIds()).containsExactly(first);
        assertThat(session.getReviewedCardIds()).isEmpty();
    }

    @Test
    void refusesASecondReviewOfTheSameCardId() {
        ReviewSession session = new ReviewSession(OwnerId.ANONYMOUS, date, List.of(first));
        CardId sameId = new CardId(first.value());

        session.markReviewed(sameId);
        session.ensureContains(first);

        assertThatThrownBy(() -> session.markReviewed(first)).isInstanceOf(CardAlreadyReviewedException.class);
        assertThat(session.getReviewedCardIds()).containsExactly(first);
    }

    @Test
    void returnsOnlyUnreviewedCardsInTheirProposalOrder() {
        CardId third = CardId.generate();
        List<CardId> proposals = new ArrayList<>(List.of(first, second, first, third));
        ReviewSession session = new ReviewSession(OwnerId.ANONYMOUS, date, proposals);
        proposals.clear();

        assertThat(session.getDate()).isEqualTo(date);
        assertThat(session.getProposedCardIds()).containsExactly(first, second, third);
        session.markReviewed(second);
        assertThat(session.unreviewedCardIds()).containsExactly(first, third);
        session.markReviewed(third);
        session.markReviewed(first);
        assertThat(session.unreviewedCardIds()).isEmpty();
    }
}
