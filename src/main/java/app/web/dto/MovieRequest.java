package app.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record MovieRequest(
        @NotBlank(message = "Title cannot be empty") String title,
        @Positive(message = "Duration must be positive") int durationMinutes
) {}