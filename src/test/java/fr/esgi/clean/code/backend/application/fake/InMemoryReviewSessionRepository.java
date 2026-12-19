package fr.esgi.clean.code.backend.application.fake;

import fr.esgi.clean.code.backend.application.port.out.ReviewSessionRepository;
import fr.esgi.clean.code.backend.domain.card.OwnerId;
import fr.esgi.clean.code.backend.domain.review.ReviewSession;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;

public class InMemoryReviewSessionRepository implements ReviewSessionRepository {

    private final Map<OwnerId, NavigableMap<LocalDate, ReviewSession>> sessionsByOwner = new HashMap<>();

    @Override
    public ReviewSession save(ReviewSession session) {
        sessionsOf(session.getOwner()).put(session.getDate(), session);
        return session;
    }

    @Override
    public Optional<ReviewSession> findByDate(OwnerId owner, LocalDate date) {
        return Optional.ofNullable(sessionsOf(owner).get(date));
    }

    @Override
    public Optional<ReviewSession> findLatest(OwnerId owner) {
        NavigableMap<LocalDate, ReviewSession> sessions = sessionsOf(owner);
        return sessions.isEmpty() ? Optional.empty() : Optional.of(sessions.lastEntry().getValue());
    }

    @Override
    public boolean existsByDate(OwnerId owner, LocalDate date) {
        return sessionsOf(owner).containsKey(date);
    }

    private NavigableMap<LocalDate, ReviewSession> sessionsOf(OwnerId owner) {
        return sessionsByOwner.computeIfAbsent(owner, ignored -> new TreeMap<>());
    }
}
