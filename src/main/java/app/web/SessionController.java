package app.web;

import app.domain.model.HallType;
import app.domain.model.Session;
import app.domain.service.SessionService;
import app.web.dto.BuyTicketsRequest;
import app.web.dto.SessionCreateRequest;
import app.web.dto.SessionUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sessions")
public class SessionController {
    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping
    public List<Session> getAll(
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) HallType hallType,
            @RequestParam(required = false) Boolean onlyAvailable) {
        return sessionService.findAll(movieId, hallType, onlyAvailable);
    }

    @GetMapping("/{id}")
    public Session getById(@PathVariable long id) {
        return sessionService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Session create(@Valid @RequestBody SessionCreateRequest request) {
        return sessionService.create(
                request.movieId(),
                request.startTime(),
                request.hallType(),
                request.price()
        );
    }

    @PutMapping("/{id}")
    public Session update(@PathVariable long id, @Valid @RequestBody SessionUpdateRequest request) {
        return sessionService.update(id, request.price(), request.startTime());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        sessionService.delete(id);
    }

    @PostMapping("/{id}/buy")
    public Session buyTickets(@PathVariable long id, @Valid @RequestBody BuyTicketsRequest request) {
        return sessionService.buyTickets(id, request.count());
    }
}