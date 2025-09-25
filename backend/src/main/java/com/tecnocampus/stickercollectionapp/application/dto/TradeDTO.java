package com.tecnocampus.stickercollectionapp.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tecnocampus.stickercollectionapp.domain.CollectedSticker;
import com.tecnocampus.stickercollectionapp.domain.TradeStatus;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

public record TradeDTO(
        @JsonProperty("initiator") String initiatorEmail,
        @NotBlank(message = "Receiver (receiver) is required")
        @JsonProperty("receiver") String receiverEmail,
        @JsonProperty("status") TradeStatus status,
        @JsonProperty("initiator_stickers") List<CollectedSticker> initiatorStickers,
        @JsonProperty("receiver_stickers") List<CollectedSticker> receiverStickers,
        @JsonProperty("creation_date") LocalDateTime creationDate,
        @JsonProperty("last_update") LocalDateTime lastUpdate
) {

}
