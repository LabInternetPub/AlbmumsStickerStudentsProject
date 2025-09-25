package com.tecnocampus.stickercollectionapp.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GiftDTO(
        @JsonProperty("sender_email") String senderEmail,
        @NotBlank(message = "Receiver email (receiver) is required")
        @JsonProperty("receiver") String receiverEmail,
        @NotNull(message = "Album ID (album) is required")
        @JsonProperty("album") Long albumId,
        @NotNull(message = "Section number (section) is required")
        @JsonProperty("section") Integer sectionNumber,
        @NotNull(message = "Sticker number (sticker) is required")
        @JsonProperty("sticker") Integer stickerNumber) {
}
