package app.web;

import app.domain.model.Movie;
import app.domain.service.MovieService;
import app.web.dto.MovieRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movies")
public class MovieController {
    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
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
    public Movie create(@Valid @RequestBody MovieRequest request) {
        return movieService.create(request.title(), request.durationMinutes());
    }

    @PutMapping("/{id}")
    public Movie update(@PathVariable long id, @Valid @RequestBody MovieRequest request) {
        return movieService.update(id, request.title(), request.durationMinutes());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        movieService.delete(id);
    }
}