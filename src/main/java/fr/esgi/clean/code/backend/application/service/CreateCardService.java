package fr.esgi.clean.code.backend.application.service;

import fr.esgi.clean.code.backend.application.port.in.CreateCardCommand;
import fr.esgi.clean.code.backend.application.port.in.CreateCardUseCase;
import fr.esgi.clean.code.backend.application.port.out.CardRepository;
import fr.esgi.clean.code.backend.application.port.out.CurrentUserProvider;
import fr.esgi.clean.code.backend.domain.card.Card;
import fr.esgi.clean.code.backend.domain.card.ModulePath;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.card.Tag;
import fr.esgi.clean.code.backend.domain.card.Threshold;
import fr.esgi.clean.code.backend.domain.metric.Metric;
import fr.esgi.clean.code.backend.domain.metric.MetricCatalog;

import java.util.List;
import java.util.Objects;

public class CreateCardService implements CreateCardUseCase {

    private final CardRepository cardRepository;
    private final MetricCatalog metricCatalog;
    private final CurrentUserProvider currentUserProvider;

    public CreateCardService(
            CardRepository cardRepository,
            MetricCatalog metricCatalog,
            CurrentUserProvider currentUserProvider
    ) {
        this.cardRepository = Objects.requireNonNull(cardRepository, "Card repository must not be null");
        this.metricCatalog = Objects.requireNonNull(metricCatalog, "Metric catalog must not be null");
        this.currentUserProvider = Objects.requireNonNull(currentUserProvider, "Current user provider must not be null");
    }

    @Override
    public Card createCard(CreateCardCommand command) {
        Objects.requireNonNull(command, "CreateCardCommand must not be null");

        OwnerId owner = currentUserProvider.currentUser();
        ModulePath modulePath = new ModulePath(command.module());
        Metric metric = metricCatalog.findByCode(command.metricCode());
        Threshold threshold = new Threshold(command.threshold());
        List<Tag> tags = command.tags().stream().map(Tag::new).toList();

        Card card = Card.create(owner, modulePath, metric, threshold, tags);
        return cardRepository.save(card);
    }
}
