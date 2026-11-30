package app.domain.service;

import app.domain.exception.NotFoundException;
import app.domain.exception.ValidationException;
import app.domain.model.Movie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MovieServiceTest {
    private MovieService movieService;

    @BeforeEach
    void setUp() {
        movieService = new MovieService();
    }

    @Test
    void createMovie_Success() {
        Movie movie = movieService.create("Inception", 148);
        assertNotNull(movie);
        assertEquals("Inception", movie.getTitle());
        assertEquals(148, movie.getDurationMinutes());
    }

    @Test
    void createMovie_EmptyTitle_ThrowsException() {
        assertThrows(ValidationException.class, () -> movieService.create("  ", 120));
    }

    @Test
    void findById_NotFound_ThrowsException() {
        assertThrows(NotFoundException.class, () -> movieService.findById(999L));
    }
}