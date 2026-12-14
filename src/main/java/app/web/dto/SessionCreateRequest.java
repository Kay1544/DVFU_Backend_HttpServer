package app.web.dto;

import app.domain.model.HallType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.Instant;

public record SessionCreateRequest(
        @Positive(message = "Movie id must be positive") long movieId,
        @NotNull(message = "Start time is required") Instant startTime,
        @NotNull(message = "Hall type is required") HallType hallType,
        @PositiveOrZero(message = "Price cannot be negative") double price
) {}