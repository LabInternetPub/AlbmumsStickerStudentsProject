package com.tecnocampus.stickercollectionapp.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record StickerIdDTO(
        @NotNull(message = "Album ID (album) is required")
        @JsonProperty("album") Long albumId,
        @JsonProperty("section") Integer sectionNumber,
        @NotNull(message = "Sticker number (sticker) is required")
        @JsonProperty("sticker") Integer stickerNumber) {
}
