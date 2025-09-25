package com.tecnocampus.stickercollectionapp.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tecnocampus.stickercollectionapp.domain.Sticker;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StickerDTO(
        @JsonProperty("album") Long albumId,
        @JsonProperty("section") Integer sectionNumber,
        @JsonProperty("sticker") Integer stickerNumber,
        @NotNull(message = "Title (title) is required")
        @NotBlank(message = "Title (title) is required")
        @JsonProperty("title") String title,
        @NotNull(message = "Description (description) is required")
        @NotBlank(message = "Description (description) is required")
        @JsonProperty("description") String description,
        @NotBlank(message = "Image (image) is required")
        @JsonProperty("image") String image,
        @NotBlank(message = "Type (type) is required")
        @JsonProperty("type") String type
) {
    public StickerDTO (Sticker sticker) {
        this(
                sticker.getSection().getAlbum().getId(),
                sticker.getSection().getSectionNumber(),
                sticker.getId().getStickerNumber(),
                sticker.getTitle(),
                sticker.getDescription(),
                sticker.getImage(),
                sticker.getType().name()
        );
    }
}
