package app.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BuyTicketsRequest(
        @NotNull(message = "Count is required")
        @Positive(message = "Count must be positive")
        Integer count
) {}