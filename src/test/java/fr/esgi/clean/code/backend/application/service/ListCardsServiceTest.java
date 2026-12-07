package fr.esgi.clean.code.backend.application.service;

import fr.esgi.clean.code.backend.application.fake.InMemoryCardRepository;
import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.ModulePath;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.card.Tag;
import fr.esgi.clean.code.backend.domain.card.Threshold;
import fr.esgi.clean.code.backend.domain.metric.Metric;
import fr.esgi.clean.code.backend.domain.metric.MetricCatalog;
import fr.esgi.clean.code.backend.domain.metric.MetricCode;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ListCardsServiceTest {

    private final InMemoryCardRepository cardRepository = new InMemoryCardRepository();
    private final OwnerId alice = new OwnerId("alice");
    private final OwnerId bob = new OwnerId("bob");
    private final Metric metric = new MetricCatalog().findByCode(MetricCode.CYCLOMATIC_COMPLEXITY);
    private final ListCardsService service = new ListCardsService(cardRepository, () -> alice);

    @Test
    void listsOnlyCurrentUsersCardsWhenNoTagFilterIsProvided() {
        Card aliceCard1 = saveCard(alice, "src/A.ts", List.of("backend"));
        Card aliceCard2 = saveCard(alice, "src/B.ts", List.of("frontend"));
        saveCard(bob, "src/C.ts", List.of("backend"));

        assertThat(service.listCards()).containsExactly(aliceCard1, aliceCard2);
        assertThat(service.listCards(null)).containsExactly(aliceCard1, aliceCard2);
    }

    @Test
    void filtersCardsMatchingAtLeastOneTag() {
        Card backendOnly = saveCard(alice, "src/Order.ts", List.of("backend"));
        Card legacyFrontend = saveCard(alice, "src/LegacyView.tsx", List.of("frontend", "legacy"));
        saveCard(alice, "src/Infra.ts", List.of("infra"));

        List<Card> filtered = service.listCards(List.of(new Tag("backend"), new Tag("legacy")));

        assertThat(filtered).containsExactly(backendOnly, legacyFrontend);
    }

    private Card saveCard(OwnerId owner, String module, List<String> rawTags) {
        List<Tag> tags = rawTags.stream().map(Tag::new).toList();
        Card card = Card.create(owner, new ModulePath(module), metric, Threshold.of(10), tags);
        return cardRepository.save(card);
    }
}
