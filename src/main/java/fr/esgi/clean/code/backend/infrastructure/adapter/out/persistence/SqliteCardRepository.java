package fr.esgi.clean.code.backend.infrastructure.adapter.out.persistence;

import fr.esgi.clean.code.backend.application.port.out.CardRepository;
import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.card.Level;
import fr.esgi.clean.code.backend.domain.card.ModulePath;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.card.Tag;
import fr.esgi.clean.code.backend.domain.card.Threshold;
import fr.esgi.clean.code.backend.domain.metric.MetricCatalog;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class SqliteCardRepository implements CardRepository {

    private static final String CARD_COLUMNS = """
            SELECT c.id, c.owner_id, c.module, c.metric_code, c.threshold, c.level, c.last_review_date
            FROM card c
            """;

    private final JdbcClient jdbcClient;
    private final MetricCatalog metricCatalog;
    private final TransactionTemplate transactionTemplate;

    public SqliteCardRepository(
            JdbcClient jdbcClient,
            MetricCatalog metricCatalog,
            TransactionTemplate transactionTemplate
    ) {
        this.jdbcClient = Objects.requireNonNull(jdbcClient, "JdbcClient must not be null");
        this.metricCatalog = Objects.requireNonNull(metricCatalog, "Metric catalog must not be null");
        this.transactionTemplate = Objects.requireNonNull(transactionTemplate, "Transaction template must not be null");
    }

    @Override
    public Card save(Card card) {
        Objects.requireNonNull(card, "Card must not be null");
        transactionTemplate.executeWithoutResult(status -> {
            jdbcClient.sql("""
                            INSERT INTO card (id, owner_id, module, metric_code, threshold, level, last_review_date)
                            VALUES (:id, :ownerId, :module, :metricCode, :threshold, :level, :lastReviewDate)
                            ON CONFLICT(id) DO UPDATE SET
                                owner_id = excluded.owner_id,
                                module = excluded.module,
                                metric_code = excluded.metric_code,
                                threshold = excluded.threshold,
                                level = excluded.level,
                                last_review_date = excluded.last_review_date
                            """)
                    .param("id", card.id().value().toString())
                    .param("ownerId", card.owner().value())
                    .param("module", card.module().value())
                    .param("metricCode", card.metric().code().name())
                    .param("threshold", card.threshold().value().toPlainString())
                    .param("level", card.level().name())
                    .param("lastReviewDate", card.lastReviewDate() == null ? null : card.lastReviewDate().toString())
                    .update();

            jdbcClient.sql("DELETE FROM card_tag WHERE card_id = :cardId")
                    .param("cardId", card.id().value().toString())
                    .update();
            for (Tag tag : card.tags()) {
                jdbcClient.sql("INSERT INTO card_tag (card_id, tag) VALUES (:cardId, :tag)")
                        .param("cardId", card.id().value().toString())
                        .param("tag", tag.value())
                        .update();
            }
        });
        return card;
    }

    @Override
    public Optional<Card> findById(CardId id) {
        Objects.requireNonNull(id, "Card id must not be null");
        return findCards("WHERE c.id = :value", "value", id.value().toString()).stream().findFirst();
    }

    @Override
    public List<Card> findAllByOwner(OwnerId owner) {
        Objects.requireNonNull(owner, "Owner id must not be null");
        return findCards("WHERE c.owner_id = :value", "value", owner.value());
    }

    private List<Card> findCards(String condition, String parameterName, Object parameterValue) {
        String tagSql = """
                SELECT ct.card_id, ct.tag
                FROM card_tag ct
                JOIN card c ON c.id = ct.card_id
                """ + condition + " ORDER BY c.rowid, ct.rowid";
        List<TagRow> tagRows = jdbcClient.sql(tagSql)
                .param(parameterName, parameterValue)
                .query((resultSet, rowNumber) -> new TagRow(resultSet.getString("card_id"), new Tag(resultSet.getString("tag"))))
                .list();
        Map<String, List<Tag>> tagsByCardId = new LinkedHashMap<>();
        for (TagRow tagRow : tagRows) {
            tagsByCardId.computeIfAbsent(tagRow.cardId(), ignored -> new ArrayList<>()).add(tagRow.tag());
        }

        return jdbcClient.sql(CARD_COLUMNS + condition + " ORDER BY c.rowid")
                .param(parameterName, parameterValue)
                .query((resultSet, rowNumber) -> toCard(
                        resultSet,
                        tagsByCardId.getOrDefault(resultSet.getString("id"), List.of())
                ))
                .list();
    }

    private Card toCard(ResultSet resultSet, List<Tag> tags) throws SQLException {
        String lastReviewDate = resultSet.getString("last_review_date");
        return new Card(
                CardId.from(resultSet.getString("id")),
                new OwnerId(resultSet.getString("owner_id")),
                new ModulePath(resultSet.getString("module")),
                metricCatalog.findByCode(resultSet.getString("metric_code")),
                new Threshold(new BigDecimal(resultSet.getString("threshold"))),
                tags,
                Level.valueOf(resultSet.getString("level")),
                lastReviewDate == null ? null : LocalDate.parse(lastReviewDate)
        );
    }

    private record TagRow(String cardId, Tag tag) {
    }
}
