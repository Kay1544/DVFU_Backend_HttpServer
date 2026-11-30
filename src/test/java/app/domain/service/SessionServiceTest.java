package app.domain.service;

import app.domain.exception.ConflictException;
import app.domain.exception.NotFoundException;
import app.domain.exception.ValidationException;
import app.domain.model.HallType;
import app.domain.model.Movie;
import app.domain.model.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

class SessionServiceTest {
    private SessionService sessionService;
    private MovieService movieService;

    @BeforeEach
    void setUp() {
        // Создаем РЕАЛЬНЫЙ сервис фильмов, без моков
        movieService = new MovieService();
        sessionService = new SessionService(movieService);
        
        // Создаем фильм, чтобы сеанс мог к нему привязаться
        movieService.create("Test Movie", 120);
    }

    @Test
    void createSession_Success() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        Session session = sessionService.create(1L, future, HallType.STANDARD, 500.0);
        
        assertNotNull(session);
        assertEquals(1L, session.getMovieId());
        assertEquals(HallType.STANDARD, session.getHallType());
        assertEquals(0, session.getSoldTickets());
    }

    @Test
    void createSession_PastDate_ThrowsException() {
        Instant past = Instant.now().minus(1, ChronoUnit.HOURS);
        assertThrows(ValidationException.class, () -> 
            sessionService.create(1L, past, HallType.STANDARD, 500.0));
    }

    @Test
    void buyTickets_Success() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        Session session = sessionService.create(1L, future, HallType.STANDARD, 500.0);
        
        Session updated = sessionService.buyTickets(session.getId(), 3);
        assertEquals(3, updated.getSoldTickets());
    }

    @Test
    void buyTickets_IntOverflow_ThrowsConflict() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        Session session = sessionService.create(1L, future, HallType.STANDARD, 500.0);
        
        assertThrows(ConflictException.class, () -> 
            sessionService.buyTickets(session.getId(), Integer.MAX_VALUE));
    }
}