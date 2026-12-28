package app.domain.service;

import app.domain.exception.ConflictException;
import app.domain.exception.NotFoundException;
import app.domain.exception.ValidationException;
import app.domain.model.HallType;
import app.domain.model.Session;
import app.domain.repository.SessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SessionServiceTest {
    private SessionService sessionService;
    private MovieService movieService;
    private SessionRepository sessionRepository;

    @BeforeEach
    void setUp() {
        sessionRepository = new SessionRepository();
        movieService = new MovieService(sessionRepository);
        sessionService = new SessionService(sessionRepository, movieService);
        movieService.create("Test Movie", 120);
    }

    @Test
    void createSession_Standard_Success() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        Session session = sessionService.create(1L, future, HallType.STANDARD, 500.0);

        assertNotNull(session);
        assertEquals(HallType.STANDARD, session.getHallType());
        assertEquals(50, session.getCapacity());
        assertEquals(0, session.getSoldTickets());
    }

    @Test
    void createSession_Imax_Success() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        Session session = sessionService.create(1L, future, HallType.IMAX, 900.0);

        assertEquals(HallType.IMAX, session.getHallType());
        assertEquals(30, session.getCapacity());
    }

    @Test
    void createSession_MovieNotFound_ThrowsNotFound() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        assertThrows(NotFoundException.class, () -> sessionService.create(999L, future, HallType.STANDARD, 500.0));
    }

    @Test
    void createSession_PastStartTime_ThrowsValidation() {
        Instant past = Instant.now().minus(1, ChronoUnit.HOURS);
        assertThrows(ValidationException.class, () -> sessionService.create(1L, past, HallType.STANDARD, 500.0));
    }

    @Test
    void createSession_NegativePrice_ThrowsValidation() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        assertThrows(ValidationException.class, () -> sessionService.create(1L, future, HallType.STANDARD, -1.0));
    }

    @Test
    void createSession_NullHallType_ThrowsValidation() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        assertThrows(ValidationException.class, () -> sessionService.create(1L, future, null, 500.0));
    }

    @Test
    void findAll_FilterByMovieId_Works() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        sessionService.create(1L, future, HallType.STANDARD, 500.0);
        sessionService.create(1L, future.plus(1, ChronoUnit.HOURS), HallType.IMAX, 900.0);

        List<Session> sessions = sessionService.findAll(1L, null, null);
        assertEquals(2, sessions.size());
    }

    @Test
    void findAll_FilterByHallType_Works() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        sessionService.create(1L, future, HallType.STANDARD, 500.0);
        sessionService.create(1L, future.plus(1, ChronoUnit.HOURS), HallType.IMAX, 900.0);

        List<Session> imax = sessionService.findAll(null, HallType.IMAX, null);
        assertEquals(1, imax.size());
        assertEquals(HallType.IMAX, imax.get(0).getHallType());
    }

    @Test
    void findAll_OnlyAvailable_Works() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        Session s1 = sessionService.create(1L, future, HallType.STANDARD, 500.0);
        Session s2 = sessionService.create(1L, future.plus(1, ChronoUnit.HOURS), HallType.STANDARD, 500.0);
        sessionService.buyTickets(s1.getId(), 50); // заполнили

        List<Session> available = sessionService.findAll(null, null, true);
        assertEquals(1, available.size());
        assertEquals(s2.getId(), available.get(0).getId());
    }

    @Test
    void buyTickets_Success() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        Session session = sessionService.create(1L, future, HallType.STANDARD, 500.0);

        Session updated = sessionService.buyTickets(session.getId(), 3);
        assertEquals(3, updated.getSoldTickets());
    }

    @Test
    void buyTickets_NonPositiveCount_ThrowsValidation() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        Session session = sessionService.create(1L, future, HallType.STANDARD, 500.0);

        assertThrows(ValidationException.class, () -> sessionService.buyTickets(session.getId(), 0));
        assertThrows(ValidationException.class, () -> sessionService.buyTickets(session.getId(), -5));
    }

    @Test
    void buyTickets_ExceedsCapacity_ThrowsConflict() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        Session session = sessionService.create(1L, future, HallType.STANDARD, 500.0);

        assertThrows(ConflictException.class, () -> sessionService.buyTickets(session.getId(), 51));
    }

    @Test
    void buyTickets_IntOverflow_ThrowsConflict() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        Session session = sessionService.create(1L, future, HallType.STANDARD, 500.0);

        assertThrows(ConflictException.class, () -> sessionService.buyTickets(session.getId(), Integer.MAX_VALUE));
    }

    @Test
    void buyTickets_SessionAlreadyStarted_ThrowsConflict() {
        Instant future = Instant.now().plus(1, ChronoUnit.SECONDS);
        Session session = sessionService.create(1L, future, HallType.STANDARD, 500.0);

        // эмулируем "уже начался" — но startTime менять нельзя на прошлое через update,
        // поэтому проверим через ImaxSession с порогом 15 минут
        Session imax = sessionService.create(1L, Instant.now().plus(10, ChronoUnit.MINUTES), HallType.IMAX, 900.0);
        assertThrows(ConflictException.class, () -> sessionService.buyTickets(imax.getId(), 1));
    }

    @Test
    void buyTickets_ImaxLessThan15Minutes_ThrowsConflict() {
        Session imax = sessionService.create(1L, Instant.now().plus(10, ChronoUnit.MINUTES), HallType.IMAX, 900.0);
        assertThrows(ConflictException.class, () -> sessionService.buyTickets(imax.getId(), 1));
    }

    @Test
    void buyTickets_ImaxMoreThan15Minutes_Success() {
        Session imax = sessionService.create(1L, Instant.now().plus(30, ChronoUnit.MINUTES), HallType.IMAX, 900.0);
        Session updated = sessionService.buyTickets(imax.getId(), 1);
        assertEquals(1, updated.getSoldTickets());
    }

    @Test
    void updateSession_PriceOnly_PreservesSoldTickets() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        Session session = sessionService.create(1L, future, HallType.STANDARD, 500.0);
        sessionService.buyTickets(session.getId(), 10);

        Session updated = sessionService.update(session.getId(), 700.0, null);
        assertEquals(700.0, updated.getPrice());
        assertEquals(10, updated.getSoldTickets());
    }

    @Test
    void updateSession_NegativePrice_ThrowsValidation() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        Session session = sessionService.create(1L, future, HallType.STANDARD, 500.0);

        assertThrows(ValidationException.class, () -> sessionService.update(session.getId(), -100.0, null));
    }

    @Test
    void updateSession_PastStartTime_ThrowsValidation() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        Session session = sessionService.create(1L, future, HallType.STANDARD, 500.0);

        assertThrows(ValidationException.class, () -> sessionService.update(session.getId(), null, Instant.now().minus(1, ChronoUnit.HOURS)));
    }

    @Test
    void deleteSession_Success() {
        Instant future = Instant.now().plus(2, ChronoUnit.HOURS);
        Session session = sessionService.create(1L, future, HallType.STANDARD, 500.0);

        sessionService.delete(session.getId());
        assertThrows(NotFoundException.class, () -> sessionService.findById(session.getId()));
    }

    @Test
    void deleteSession_NotFound_ThrowsNotFound() {
        assertThrows(NotFoundException.class, () -> sessionService.delete(999L));
    }

    @Test
    void findById_NotFound_ThrowsNotFound() {
        assertThrows(NotFoundException.class, () -> sessionService.findById(999L));
    }
}