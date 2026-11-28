package dev.ai.tourassistant.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record TripRequest(
        @Schema(description = "Destination city", example = "Lisbon",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String destination,

        @Schema(description = "Trip length in days", example = "5", minimum = "1")
        int numberOfDays,

        @Schema(description = "Total budget", example = "1500.00")
        BigDecimal budget,

        @Schema(description = "Free-form preferences", example = "vegetarian, museums")
        String preferences
) {
}
