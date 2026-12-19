package fr.esgi.clean.code.backend.infrastructure.adapter.out.persistence;

import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.card.Level;
import fr.esgi.clean.code.backend.domain.card.ModulePath;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.card.Threshold;
import fr.esgi.clean.code.backend.domain.metric.MetricCatalog;
import fr.esgi.clean.code.backend.domain.review.ReviewSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteReviewSessionRepositoryTest {

    @TempDir
    Path tempDir;

    private SqliteCardRepository cardRepository;
    private SqliteReviewSessionRepository repository;

    @BeforeEach
    void setUp() throws SQLException {
        DataSource dataSource = new DriverManagerDataSource("jdbc:sqlite:" + tempDir.resolve("sessions.sqlite"));
        try (var connection = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("schema.sql"));
        }
        JdbcClient jdbcClient = JdbcClient.create(dataSource);
        TransactionTemplate transactionTemplate = new TransactionTemplate(new DataSourceTransactionManager(dataSource));
        cardRepository = new SqliteCardRepository(jdbcClient, new MetricCatalog(), transactionTemplate);
        repository = new SqliteReviewSessionRepository(jdbcClient, transactionTemplate);
    }

    @Test
    void restoresReviewedAndUnreviewedCardsInTheirOriginalOrder() {
        Card first = card("00000000-0000-0000-0000-000000000011");
        Card second = card("00000000-0000-0000-0000-000000000012");
        cardRepository.save(first);
        cardRepository.save(second);
        ReviewSession session = new ReviewSession(OwnerId.ANONYMOUS, LocalDate.of(2026, 12, 8), List.of(second.id(), first.id()));
        session.markReviewed(first.id());

        repository.save(session);

        ReviewSession restored = repository.findByDate(OwnerId.ANONYMOUS, session.getDate()).orElseThrow();
        assertEquals(List.of(second.id(), first.id()), restored.getProposedCardIds());
        assertEquals(List.of(first.id()), restored.getReviewedCardIds());
        assertEquals(List.of(second.id()), restored.unreviewedCardIds());
        assertTrue(repository.existsByDate(OwnerId.ANONYMOUS, session.getDate()));
        assertFalse(repository.existsByDate(OwnerId.ANONYMOUS, session.getDate().plusDays(1)));
    }

    @Test
    void findsTheLatestSessionByIsoDate() {
        repository.save(new ReviewSession(OwnerId.ANONYMOUS, LocalDate.of(2026, 12, 1), List.of()));
        ReviewSession latest = new ReviewSession(OwnerId.ANONYMOUS, LocalDate.of(2026, 12, 10), List.of());
        repository.save(latest);

        assertEquals(latest.getDate(), repository.findLatest(OwnerId.ANONYMOUS).orElseThrow().getDate());
    }

    @Test
    void keepsSessionsOfDifferentOwnersApart() {
        OwnerId alice = new OwnerId("alice");
        OwnerId bob = new OwnerId("bob");
        LocalDate date = LocalDate.of(2026, 12, 8);
        Card aliceCard = card("00000000-0000-0000-0000-000000000021");
        Card bobCard = card("00000000-0000-0000-0000-000000000022");
        cardRepository.save(aliceCard);
        cardRepository.save(bobCard);

        repository.save(new ReviewSession(alice, date, List.of(aliceCard.id())));
        repository.save(new ReviewSession(bob, date, List.of(bobCard.id())));

        assertEquals(List.of(aliceCard.id()), repository.findByDate(alice, date).orElseThrow().getProposedCardIds());
        assertEquals(List.of(bobCard.id()), repository.findLatest(bob).orElseThrow().getProposedCardIds());
        assertFalse(repository.existsByDate(new OwnerId("carol"), date));
    }

    private Card card(String id) {
        return new Card(
                CardId.from(id),
                OwnerId.ANONYMOUS,
                new ModulePath("src/main"),
                new MetricCatalog().findByCode("TEST_COVERAGE"),
                new Threshold(new BigDecimal("80")),
                List.of(),
                Level.LEVEL_1,
                null
        );
    }
}
