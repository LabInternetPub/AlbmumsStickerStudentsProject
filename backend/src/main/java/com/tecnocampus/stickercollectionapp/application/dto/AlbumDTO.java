package com.tecnocampus.stickercollectionapp.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record AlbumDTO(
        @NotBlank(message = "Name (name) is required.")
        @JsonProperty("name") String name,
        @JsonProperty("beginning_date") LocalDate beginningDate,
        @NotNull(message = "End date (end_date) is required")
        @JsonProperty("end_date") LocalDate endDate,
        @JsonProperty("section_list") List<SectionDTO> sectionList,
        @JsonProperty("public") Boolean isPublic,  // Nullable Boolean
        @JsonProperty("editor") String editorEmail,
        @JsonProperty("id") Long id) {
}