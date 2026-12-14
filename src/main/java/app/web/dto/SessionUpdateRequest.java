package app.web.dto;

import jakarta.validation.constraints.PositiveOrZero;

import java.time.Instant;

public record SessionUpdateRequest(
        @PositiveOrZero(message = "Price cannot be negative") Double price,
        Instant startTime
) {}