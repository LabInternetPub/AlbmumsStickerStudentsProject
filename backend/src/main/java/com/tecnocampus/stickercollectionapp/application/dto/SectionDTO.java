package com.tecnocampus.stickercollectionapp.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record SectionDTO(
        @JsonProperty("section") Integer sectionNumber,
         @NotBlank(message = "Name (name) is required")
         @JsonProperty("name") String name,
         @NotBlank(message = "Description (description) is required")
         @JsonProperty("description") String description,
         @JsonProperty("album") Long albumId) {
}
