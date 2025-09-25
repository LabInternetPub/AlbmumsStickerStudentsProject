package com.tecnocampus.stickercollectionapp.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tecnocampus.stickercollectionapp.domain.Role;
import com.tecnocampus.stickercollectionapp.domain.User;

import java.time.LocalDate;

public record UserDTO(
        @JsonProperty("name") String name,
        @JsonProperty("second_name") String secondName,
        @JsonProperty("email") String email,
        @JsonProperty("birth_date") LocalDate birthDate,
        @JsonProperty("registration_date") LocalDate registrationDate,
        @JsonProperty("role") Role role,
        @JsonProperty("balance") float balance
){
    public UserDTO(User user) {
        this(
                user.getName(),
                user.getSecondName(),
                user.getEmail(),
                user.getDateOfBirth(),
                user.getDateOfRegistration(),
                user.getRole(),
                user.getBalance()
        );
    }
}
