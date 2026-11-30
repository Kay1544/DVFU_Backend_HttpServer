package app.web;

import app.domain.exception.ConflictException;
import app.domain.model.Movie;
import app.domain.service.MovieService;
import app.domain.service.SessionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/movies")
public class MovieController {
    private final MovieService movieService;
    private final SessionService sessionService;

    public MovieController(MovieService movieService, SessionService sessionService) {
        this.movieService = movieService;
        this.sessionService = sessionService;
    }

    @GetMapping
    public List<Movie> getAll(@RequestParam(required = false) String title) {
        return movieService.findAll(title);
    }

    @GetMapping("/{id}")
    public Movie getById(@PathVariable long id) {
        return movieService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Movie create(@RequestBody Map<String, Object> body) {
        String title = (String) body.get("title");
        int duration = body.get("durationMinutes") instanceof Number n ? n.intValue() : -1;
        return movieService.create(title, duration);
    }

    @PutMapping("/{id}")
    public Movie update(@PathVariable long id, @RequestBody Map<String, Object> body) {
        String title = (String) body.get("title");
        int duration = body.get("durationMinutes") instanceof Number n ? n.intValue() : -1;
        return movieService.update(id, title, duration);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        if (sessionService.existsByMovieId(id)) {
            throw new ConflictException("Cannot delete movie with existing sessions");
        }
        movieService.delete(id);
    }
}