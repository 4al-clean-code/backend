package fr.esgi.clean.code.backend.domain.card;

import fr.esgi.clean.code.backend.domain.exception.CardAlreadyStabilizedException;
import fr.esgi.clean.code.backend.domain.metric.Metric;
import fr.esgi.clean.code.backend.domain.review.Conformity;
import fr.esgi.clean.code.backend.domain.review.Evaluation;
import fr.esgi.clean.code.backend.domain.review.Measure;
import fr.esgi.clean.code.backend.domain.review.ReviewOutcome;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public class Card {

    private final CardId id;
    private final OwnerId owner;
    private final ModulePath module;
    private final Metric metric;
    private final Threshold threshold;
    private final Set<Tag> tags;
    private Level level;
    private LocalDate lastReviewDate;

    public Card(
            CardId id,
            OwnerId owner,
            ModulePath module,
            Metric metric,
            Threshold threshold,
            Collection<Tag> tags,
            Level level,
            LocalDate lastReviewDate
    ) {
        this.id = Objects.requireNonNull(id, "Card id must not be null");
        this.owner = Objects.requireNonNull(owner, "Card owner must not be null");
        this.module = Objects.requireNonNull(module, "Module path must not be null");
        this.metric = Objects.requireNonNull(metric, "Metric must not be null");
        this.threshold = Objects.requireNonNull(threshold, "Threshold must not be null");
        Objects.requireNonNull(tags, "Tags collection must not be null");
        tags.forEach(tag -> Objects.requireNonNull(tag, "Tag element must not be null"));
        this.tags = Collections.unmodifiableSet(new LinkedHashSet<>(tags));
        this.level = Objects.requireNonNull(level, "Level must not be null");
        this.lastReviewDate = lastReviewDate;
    }

    public static Card create(
            OwnerId owner,
            ModulePath module,
            Metric metric,
            Threshold threshold,
            Collection<Tag> tags
    ) {
        return new Card(
                CardId.generate(),
                owner,
                module,
                metric,
                threshold,
                tags,
                Level.LEVEL_1,
                null
        );
    }

    public Evaluation evaluate(Measure measure) {
        Objects.requireNonNull(measure, "Measure must not be null");
        return Evaluation.evaluate(measure, threshold, metric.comparison());
    }

    public ReviewOutcome review(Measure measure, boolean forceConformity, LocalDate date) {
        Objects.requireNonNull(measure, "Measure must not be null");
        Objects.requireNonNull(date, "Review date must not be null");
        if (level.isStabilized()) {
            throw new CardAlreadyStabilizedException();
        }

        Level previousLevel = this.level;
        Evaluation evaluation = evaluate(measure);
        boolean waived = forceConformity && evaluation.conformity() != Conformity.CONFORM;
        Conformity effectiveConformity = forceConformity ? Conformity.CONFORM : evaluation.conformity();

        this.level = previousLevel.after(effectiveConformity);
        this.lastReviewDate = date;

        return new ReviewOutcome(this, evaluation, previousLevel, waived);
    }

    public CardId id() {
        return id;
    }

    public OwnerId owner() {
        return owner;
    }

    public ModulePath module() {
        return module;
    }

    public Metric metric() {
        return metric;
    }

    public Threshold threshold() {
        return threshold;
    }

    public Set<Tag> tags() {
        return tags;
    }

    public Level level() {
        return level;
    }

    public LocalDate lastReviewDate() {
        return lastReviewDate;
    }

    public boolean isStabilized() {
        return level.isStabilized();
    }

    public boolean hasTag(Tag tag) {
        Objects.requireNonNull(tag, "Tag must not be null");
        return tags.contains(tag);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Card otherCard)) {
            return false;
        }
        return id.equals(otherCard.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
