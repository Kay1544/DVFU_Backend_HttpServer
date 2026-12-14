package app.domain.service;

import app.domain.exception.ConflictException;
import app.domain.exception.NotFoundException;
import app.domain.exception.ValidationException;
import app.domain.model.HallType;
import app.domain.model.Movie;
import app.domain.repository.SessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MovieServiceTest {
    private MovieService movieService;
    private SessionRepository sessionRepository;
    private SessionService sessionService;

    @BeforeEach
    void setUp() {
        sessionRepository = new SessionRepository();
        movieService = new MovieService(sessionRepository);
        sessionService = new SessionService(sessionRepository, movieService);
    }

    @Test
    void createMovie_Success() {
        Movie movie = movieService.create("Inception", 148);
        assertNotNull(movie);
        assertEquals("Inception", movie.getTitle());
        assertEquals(148, movie.getDurationMinutes());
        assertEquals(1L, movie.getId());
    }

    @Test
    void createMovie_BlankTitle_ThrowsValidation() {
        assertThrows(ValidationException.class, () -> movieService.create("  ", 120));
    }

    @Test
    void createMovie_NonPositiveDuration_ThrowsValidation() {
        assertThrows(ValidationException.class, () -> movieService.create("Inception", 0));
        assertThrows(ValidationException.class, () -> movieService.create("Inception", -10));
    }

    @Test
    void findAll_FilterByTitle_Works() {
        movieService.create("Inception", 148);
        movieService.create("Interstellar", 169);
        movieService.create("Matrix", 136);

        List<Movie> filtered = movieService.findAll("in");
        assertEquals(2, filtered.size());
        assertTrue(filtered.stream().anyMatch(m -> m.getTitle().equals("Inception")));
        assertTrue(filtered.stream().anyMatch(m -> m.getTitle().equals("Interstellar")));
    }

    @Test
    void findById_NotFound_ThrowsNotFound() {
        assertThrows(NotFoundException.class, () -> movieService.findById(999L));
    }

    @Test
    void updateMovie_Success() {
        Movie movie = movieService.create("Inception", 148);
        Movie updated = movieService.update(movie.getId(), "Inception 2", 150);
        assertEquals("Inception 2", updated.getTitle());
        assertEquals(150, updated.getDurationMinutes());
    }

    @Test
    void updateMovie_BlankTitle_ThrowsValidation() {
        Movie movie = movieService.create("Inception", 148);
        assertThrows(ValidationException.class, () -> movieService.update(movie.getId(), "", 150));
    }

    @Test
    void updateMovie_NonPositiveDuration_ThrowsValidation() {
        Movie movie = movieService.create("Inception", 148);
        assertThrows(ValidationException.class, () -> movieService.update(movie.getId(), "Inception", 0));
    }

    @Test
    void deleteMovie_Success() {
        Movie movie = movieService.create("Inception", 148);
        movieService.delete(movie.getId());
        assertThrows(NotFoundException.class, () -> movieService.findById(movie.getId()));
    }

    @Test
    void deleteMovie_WithSessions_ThrowsConflict() {
        Movie movie = movieService.create("Inception", 148);
        sessionService.create(movie.getId(), Instant.now().plus(2, ChronoUnit.HOURS), HallType.STANDARD, 500);

        assertThrows(ConflictException.class, () -> movieService.delete(movie.getId()));
    }

    @Test
    void deleteMovie_NotFound_ThrowsNotFound() {
        assertThrows(NotFoundException.class, () -> movieService.delete(999L));
    }
}