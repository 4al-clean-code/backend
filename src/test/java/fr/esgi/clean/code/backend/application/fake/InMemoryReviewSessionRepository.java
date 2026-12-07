package fr.esgi.clean.code.backend.application.fake;

import fr.esgi.clean.code.backend.application.port.out.ReviewSessionRepository;
import fr.esgi.clean.code.backend.domain.review.ReviewSession;

import java.time.LocalDate;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;

public class InMemoryReviewSessionRepository implements ReviewSessionRepository {

    private final NavigableMap<LocalDate, ReviewSession> sessionsByDate = new TreeMap<>();

    @Override
    public ReviewSession save(ReviewSession session) {
        sessionsByDate.put(session.getDate(), session);
        return session;
    }

    @Override
    public Optional<ReviewSession> findByDate(LocalDate date) {
        return Optional.ofNullable(sessionsByDate.get(date));
    }

    @Override
    public Optional<ReviewSession> findLatest() {
        return sessionsByDate.isEmpty()
                ? Optional.empty()
                : Optional.of(sessionsByDate.lastEntry().getValue());
    }

    @Override
    public boolean existsByDate(LocalDate date) {
        return sessionsByDate.containsKey(date);
    }
}
