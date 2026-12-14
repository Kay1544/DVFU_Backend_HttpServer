package app.domain.repository;

import app.domain.exception.NotFoundException;
import app.domain.model.Session;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class SessionRepository {
    private final Map<Long, Session> sessions = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public long nextId() {
        return nextId.getAndIncrement();
    }

    public void save(Session session) {
        sessions.put(session.getId(), session);
    }

    public Session findById(long id) {
        Session s = sessions.get(id);
        if (s == null) {
            throw new NotFoundException("Session with id " + id + " not found");
        }
        return s;
    }

    public List<Session> findAll() {
        return sessions.values().stream()
                .sorted(Comparator.comparingLong(Session::getId))
                .collect(Collectors.toList());
    }

    public boolean existsByMovieId(long movieId) {
        return sessions.values().stream().anyMatch(s -> s.getMovieId() == movieId);
    }

    public void delete(long id) {
        sessions.remove(id);
    }
}