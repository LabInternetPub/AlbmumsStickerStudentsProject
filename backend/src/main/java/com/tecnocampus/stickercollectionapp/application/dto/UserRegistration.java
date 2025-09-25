package com.tecnocampus.stickercollectionapp.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record UserRegistration(
        @NotBlank(message = "Name (name) is required")
        @JsonProperty("name") String name,

        @NotBlank(message = "Second name (second_name) is required")
        @JsonProperty("second_name") String secondName,

        @NotBlank(message = "Email (email) is required")
        @Email(message = "Email must be valid")
        @JsonProperty("email") String email,

        @NotBlank(message = "Password (password) is required")
        @JsonProperty("password") String password,

        @NotNull(message = "Birth date (birth_date) is required")
        @JsonProperty("birth_date") LocalDate birthDate
) {
}
