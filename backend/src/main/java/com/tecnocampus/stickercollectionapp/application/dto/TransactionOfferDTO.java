package com.tecnocampus.stickercollectionapp.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record TransactionOfferDTO(
        @JsonProperty("id") Long id,
        @NotNull(message = "Album (album) is required")
        @JsonProperty("album") Long albumId,
        @NotNull(message = "Section (section) is required")
        @JsonProperty("section") Integer sectionNumber,
        @NotNull(message = "Sticker (sticker) is required")
        @JsonProperty("sticker") Integer stickerNumber,
        @NotNull(message = "Price (price) is required")
        @Positive(message = "Price (price) must be greater than 0")
        @JsonProperty("price") Float price,
        @JsonProperty("seller") String sellerEmail,
        @JsonProperty("state") String state,
        @JsonProperty("publish_date") LocalDateTime publishDate) {
}