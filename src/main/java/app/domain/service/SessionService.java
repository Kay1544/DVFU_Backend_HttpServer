package app.domain.service;
import app.domain.model.*;

import app.domain.exception.ConflictException;
import app.domain.exception.ValidationException;
import app.domain.model.HallType;
import app.domain.model.Session;
import app.domain.repository.SessionRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SessionService {
    private final SessionRepository sessionRepository;
    private final MovieService movieService;

    public SessionService(SessionRepository sessionRepository, MovieService movieService) {
        this.sessionRepository = sessionRepository;
        this.movieService = movieService;
    }

    public Session create(long movieId, Instant startTime, HallType type, double price) {
        movieService.findById(movieId);

        if (startTime == null) throw new ValidationException("Start time is required");
        if (startTime.isBefore(Instant.now())) throw new ValidationException("Start time must be in the future");
        if (price < 0) throw new ValidationException("Price cannot be negative");
        if (type == null) throw new ValidationException("Hall type is required");

        long id = sessionRepository.nextId();
        Session session = type == HallType.IMAX
                ? new ImaxSession(id, movieId, startTime, price)
                : new StandardSession(id, movieId, startTime, price);
        sessionRepository.save(session);
        return session;
    }

    public List<Session> findAll(Long movieId, HallType type, Boolean onlyAvailable) {
        return sessionRepository.findAll().stream()
                .filter(s -> movieId == null || s.getMovieId() == movieId)
                .filter(s -> type == null || s.getHallType() == type)
                .filter(s -> onlyAvailable == null || !onlyAvailable || s.getSoldTickets() < s.getCapacity())
                .collect(Collectors.toList());
    }

    public Session findById(long id) {
        return sessionRepository.findById(id);
    }

    public Session update(long id, Double price, Instant startTime) {
        Session s = sessionRepository.findById(id);
        if (s.getStartTime().isBefore(Instant.now())) {
            throw new ConflictException("Cannot update a session that has already started");
        }
        s.update(startTime, price);
        return s;
    }

    public void delete(long id) {
        sessionRepository.findById(id);
        sessionRepository.delete(id);
    }

    public Session buyTickets(long id, int count) {
        Session s = sessionRepository.findById(id);
        if (count <= 0) throw new ValidationException("Ticket count must be positive");
        s.validateBuy(count, Instant.now());
        s.buyTickets(count);
        return s;
    }
}