package com.tecnocampus.stickercollectionapp.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record TimePeriodDTO(
        @NotBlank(message = "Time period (time_period) is required")
        @JsonProperty("time_period") String timePeriod,
        @NotNull(message = "Quantity (quantity) is required")
        @PositiveOrZero(message = "Quantity (quantity) must be positive or zero")
        @JsonProperty("quantity") Integer quantity) {
}
