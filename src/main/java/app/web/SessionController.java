package app.web;

import app.domain.exception.ValidationException;
import app.domain.model.HallType;
import app.domain.model.Session;
import app.domain.service.SessionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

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
            @RequestParam(required = false) String hallType,
            @RequestParam(required = false) Boolean onlyAvailable) {
        
        HallType type = null;
        if (hallType != null && !hallType.isBlank()) {
            try {
                type = HallType.valueOf(hallType.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new ValidationException("Invalid hall type: " + hallType);
            }
        }
        return sessionService.findAll(movieId, type, onlyAvailable);
    }

    @GetMapping("/{id}")
    public Session getById(@PathVariable long id) {
        return sessionService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Session create(@RequestBody Map<String, Object> body) {
        long movieId = body.get("movieId") instanceof Number n ? n.longValue() : -1;
        String startStr = (String) body.get("startTime");
        Instant startTime = parseInstant(startStr);
        HallType type = parseHallType((String) body.get("hallType"));
        double price = body.get("price") instanceof Number n ? n.doubleValue() : 0;
        
        return sessionService.create(movieId, startTime, type, price);
    }

    @PutMapping("/{id}")
    public Session update(@PathVariable long id, @RequestBody Map<String, Object> body) {
        Double price = body.get("price") instanceof Number n ? n.doubleValue() : null;
        String startStr = (String) body.get("startTime");
        Instant startTime = parseInstant(startStr);
        return sessionService.update(id, price, startTime);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        sessionService.delete(id);
    }

    @PostMapping("/{id}/buy")
    public Session buyTickets(@PathVariable long id, @RequestBody Map<String, Object> body) {
        int count = body.get("count") instanceof Number n ? n.intValue() : 0;
        return sessionService.buyTickets(id, count);
    }

    private Instant parseInstant(String str) {
        if (str == null) return null;
        try {
            return Instant.parse(str);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Invalid startTime format, use ISO-8601");
        }
    }

    private HallType parseHallType(String val) {
        if (val == null || val.isBlank()) return null;
        try {
            return HallType.valueOf(val.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid hall type: " + val);
        }
    }
}