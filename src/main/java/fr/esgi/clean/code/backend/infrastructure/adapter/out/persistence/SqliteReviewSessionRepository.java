package fr.esgi.clean.code.backend.infrastructure.adapter.out.persistence;

import fr.esgi.clean.code.backend.application.port.out.ReviewSessionRepository;
import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.review.ReviewSession;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.support.TransactionTemplate;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class SqliteReviewSessionRepository implements ReviewSessionRepository {

    private final JdbcClient jdbcClient;
    private final TransactionTemplate transactionTemplate;

    public SqliteReviewSessionRepository(JdbcClient jdbcClient, TransactionTemplate transactionTemplate) {
        this.jdbcClient = Objects.requireNonNull(jdbcClient, "JdbcClient must not be null");
        this.transactionTemplate = Objects.requireNonNull(transactionTemplate, "Transaction template must not be null");
    }

    @Override
    public ReviewSession save(ReviewSession session) {
        Objects.requireNonNull(session, "Review session must not be null");
        transactionTemplate.executeWithoutResult(status -> {
            String sessionDate = session.getDate().toString();
            jdbcClient.sql("INSERT INTO review_session (session_date) VALUES (:date) ON CONFLICT(session_date) DO NOTHING")
                    .param("date", sessionDate)
                    .update();
            jdbcClient.sql("DELETE FROM review_session_card WHERE session_date = :date")
                    .param("date", sessionDate)
                    .update();

            Set<CardId> reviewedCardIds = new HashSet<>(session.getReviewedCardIds());
            List<CardId> proposedCardIds = session.getProposedCardIds();
            for (int position = 0; position < proposedCardIds.size(); position++) {
                CardId cardId = proposedCardIds.get(position);
                jdbcClient.sql("""
                                INSERT INTO review_session_card (session_date, card_id, position, reviewed)
                                VALUES (:date, :cardId, :position, :reviewed)
                                """)
                        .param("date", sessionDate)
                        .param("cardId", cardId.value().toString())
                        .param("position", position)
                        .param("reviewed", reviewedCardIds.contains(cardId) ? 1 : 0)
                        .update();
            }
        });
        return session;
    }

    @Override
    public Optional<ReviewSession> findByDate(LocalDate date) {
        Objects.requireNonNull(date, "Review date must not be null");
        return findSession(date);
    }

    @Override
    public Optional<ReviewSession> findLatest() {
        List<LocalDate> dates = jdbcClient.sql("SELECT session_date FROM review_session ORDER BY session_date DESC LIMIT 1")
                .query((resultSet, rowNumber) -> LocalDate.parse(resultSet.getString("session_date")))
                .list();
        return dates.stream().findFirst().flatMap(this::findSession);
    }

    @Override
    public boolean existsByDate(LocalDate date) {
        Objects.requireNonNull(date, "Review date must not be null");
        return !jdbcClient.sql("SELECT session_date FROM review_session WHERE session_date = :date")
                .param("date", date.toString())
                .query((resultSet, rowNumber) -> resultSet.getString("session_date"))
                .list()
                .isEmpty();
    }

    private Optional<ReviewSession> findSession(LocalDate date) {
        List<LocalDate> sessionDates = jdbcClient.sql("SELECT session_date FROM review_session WHERE session_date = :date")
                .param("date", date.toString())
                .query((resultSet, rowNumber) -> LocalDate.parse(resultSet.getString("session_date")))
                .list();
        if (sessionDates.isEmpty()) {
            return Optional.empty();
        }

        List<SessionCard> cards = jdbcClient.sql("""
                        SELECT card_id, reviewed
                        FROM review_session_card
                        WHERE session_date = :date
                        ORDER BY position
                        """)
                .param("date", date.toString())
                .query(this::toSessionCard)
                .list();
        List<CardId> proposedIds = cards.stream().map(SessionCard::cardId).toList();
        ReviewSession session = new ReviewSession(date, proposedIds);
        cards.stream()
                .filter(SessionCard::reviewed)
                .map(SessionCard::cardId)
                .forEach(session::markReviewed);
        return Optional.of(session);
    }

    private SessionCard toSessionCard(ResultSet resultSet, int rowNumber) throws SQLException {
        return new SessionCard(CardId.from(resultSet.getString("card_id")), resultSet.getInt("reviewed") != 0);
    }

    private record SessionCard(CardId cardId, boolean reviewed) {
    }
}
