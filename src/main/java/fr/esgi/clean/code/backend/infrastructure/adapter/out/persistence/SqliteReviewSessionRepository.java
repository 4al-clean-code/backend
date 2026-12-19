package fr.esgi.clean.code.backend.infrastructure.adapter.out.persistence;

import fr.esgi.clean.code.backend.application.port.out.ReviewSessionRepository;
import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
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
            String owner = session.getOwner().value();
            String sessionDate = session.getDate().toString();
            jdbcClient.sql("""
                            INSERT INTO review_session (owner_id, session_date) VALUES (:owner, :date)
                            ON CONFLICT(owner_id, session_date) DO NOTHING
                            """)
                    .param("owner", owner)
                    .param("date", sessionDate)
                    .update();
            jdbcClient.sql("DELETE FROM review_session_card WHERE owner_id = :owner AND session_date = :date")
                    .param("owner", owner)
                    .param("date", sessionDate)
                    .update();

            Set<CardId> reviewedCardIds = new HashSet<>(session.getReviewedCardIds());
            List<CardId> proposedCardIds = session.getProposedCardIds();
            for (int position = 0; position < proposedCardIds.size(); position++) {
                CardId cardId = proposedCardIds.get(position);
                jdbcClient.sql("""
                                INSERT INTO review_session_card (owner_id, session_date, card_id, position, reviewed)
                                VALUES (:owner, :date, :cardId, :position, :reviewed)
                                """)
                        .param("owner", owner)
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
    public Optional<ReviewSession> findByDate(OwnerId owner, LocalDate date) {
        Objects.requireNonNull(owner, "Session owner must not be null");
        Objects.requireNonNull(date, "Review date must not be null");
        return existsByDate(owner, date) ? Optional.of(loadSession(owner, date)) : Optional.empty();
    }

    @Override
    public Optional<ReviewSession> findLatest(OwnerId owner) {
        Objects.requireNonNull(owner, "Session owner must not be null");
        return jdbcClient.sql("""
                        SELECT session_date FROM review_session
                        WHERE owner_id = :owner
                        ORDER BY session_date DESC LIMIT 1
                        """)
                .param("owner", owner.value())
                .query((resultSet, rowNumber) -> LocalDate.parse(resultSet.getString("session_date")))
                .optional()
                .map(date -> loadSession(owner, date));
    }

    @Override
    public boolean existsByDate(OwnerId owner, LocalDate date) {
        Objects.requireNonNull(owner, "Session owner must not be null");
        Objects.requireNonNull(date, "Review date must not be null");
        return jdbcClient.sql("SELECT COUNT(*) FROM review_session WHERE owner_id = :owner AND session_date = :date")
                .param("owner", owner.value())
                .param("date", date.toString())
                .query(Integer.class)
                .single() > 0;
    }

    private ReviewSession loadSession(OwnerId owner, LocalDate date) {
        List<SessionCard> cards = jdbcClient.sql("""
                        SELECT card_id, reviewed
                        FROM review_session_card
                        WHERE owner_id = :owner AND session_date = :date
                        ORDER BY position
                        """)
                .param("owner", owner.value())
                .param("date", date.toString())
                .query(this::toSessionCard)
                .list();
        List<CardId> proposedIds = cards.stream().map(SessionCard::cardId).toList();
        ReviewSession session = new ReviewSession(owner, date, proposedIds);
        cards.stream()
                .filter(SessionCard::reviewed)
                .map(SessionCard::cardId)
                .forEach(session::markReviewed);
        return session;
    }

    private SessionCard toSessionCard(ResultSet resultSet, int rowNumber) throws SQLException {
        return new SessionCard(CardId.from(resultSet.getString("card_id")), resultSet.getInt("reviewed") != 0);
    }

    private record SessionCard(CardId cardId, boolean reviewed) {
    }
}
