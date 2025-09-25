package com.tecnocampus.stickercollectionapp.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tecnocampus.stickercollectionapp.domain.DirectMessage;
import jakarta.validation.constraints.NotBlank;

public record DirectMessageSendDTO(
        @NotBlank(message = "Receiver email (receiver) is required")
        @JsonProperty("receiver") String receiverEmail,
        @NotBlank(message = "Content (content) is required")
        @JsonProperty("content") String content,
        @JsonProperty("one_time") Boolean oneTime) {
    public DirectMessageSendDTO(DirectMessage save) {
        this(save.getReceiver().getEmail(), save.getContent(), save.isOneTime());
    }
}
