package fr.esgi.clean.code.backend.infrastructure.adapter.out.persistence;

import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.CardId;
import fr.esgi.clean.code.backend.domain.card.Level;
import fr.esgi.clean.code.backend.domain.card.ModulePath;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.card.Tag;
import fr.esgi.clean.code.backend.domain.card.Threshold;
import fr.esgi.clean.code.backend.domain.metric.MetricCatalog;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SqliteCardRepositoryTest {

    @TempDir
    Path tempDir;

    private SqliteCardRepository repository;

    @BeforeEach
    void setUp() throws SQLException {
        DataSource dataSource = new DriverManagerDataSource("jdbc:sqlite:" + tempDir.resolve("cards.sqlite"));
        try (var connection = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("schema.sql"));
        }
        repository = new SqliteCardRepository(
                JdbcClient.create(dataSource),
                new MetricCatalog(),
                new TransactionTemplate(new DataSourceTransactionManager(dataSource))
        );
    }

    @Test
    void savesAndReloadsEveryCardFieldIncludingANullReviewDate() {
        Card card = card("00000000-0000-0000-0000-000000000001", OwnerId.ANONYMOUS,
                "src/main", Level.LEVEL_3, null, List.of("backend", "quality"));

        repository.save(card);

        Card restored = repository.findById(card.id()).orElseThrow();
        assertEquals(card.id(), restored.id());
        assertEquals(card.owner(), restored.owner());
        assertEquals(card.module(), restored.module());
        assertEquals(card.metric(), restored.metric());
        assertEquals(card.threshold(), restored.threshold());
        assertEquals(card.tags(), restored.tags());
        assertEquals(Level.LEVEL_3, restored.level());
        assertNull(restored.lastReviewDate());
    }

    @Test
    void upsertReplacesCardStateAndTagsWithoutDuplicates() {
        CardId id = CardId.from("00000000-0000-0000-0000-000000000002");
        Card original = new Card(id, OwnerId.ANONYMOUS, new ModulePath("src/old"),
                new MetricCatalog().findByCode("TEST_COVERAGE"), new Threshold(new BigDecimal("80")),
                List.of(new Tag("old")), Level.LEVEL_1, null);
        repository.save(original);
        Card updated = new Card(id, OwnerId.ANONYMOUS, new ModulePath("src/new"),
                new MetricCatalog().findByCode("TEST_COVERAGE"), new Threshold(new BigDecimal("85.25")),
                List.of(new Tag("new"), new Tag("new")), Level.STABILIZED, LocalDate.of(2026, 12, 8));

        repository.save(updated);

        Card restored = repository.findById(id).orElseThrow();
        assertEquals("src/new", restored.module().value());
        assertEquals(new BigDecimal("85.25"), restored.threshold().value());
        assertEquals(List.of(new Tag("new")), List.copyOf(restored.tags()));
        assertEquals(Level.STABILIZED, restored.level());
        assertEquals(LocalDate.of(2026, 12, 8), restored.lastReviewDate());
    }

    @Test
    void listsOnlyCardsBelongingToTheRequestedOwner() {
        Card anonymousCard = card("00000000-0000-0000-0000-000000000003", OwnerId.ANONYMOUS,
                "src/anonymous", Level.LEVEL_1, null, List.of());
        Card otherCard = card("00000000-0000-0000-0000-000000000004", new OwnerId("another-user"),
                "src/other", Level.LEVEL_1, null, List.of());
        repository.save(anonymousCard);
        repository.save(otherCard);

        assertEquals(List.of(anonymousCard), repository.findAllByOwner(OwnerId.ANONYMOUS));
    }

    private Card card(String id, OwnerId owner, String module, Level level, LocalDate lastReviewDate, List<String> tags) {
        return new Card(
                CardId.from(id),
                owner,
                new ModulePath(module),
                new MetricCatalog().findByCode("TEST_COVERAGE"),
                new Threshold(new BigDecimal("80")),
                tags.stream().map(Tag::new).toList(),
                level,
                lastReviewDate
        );
    }
}
