
package com.tecnocampus.stickercollectionapp.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public record ForumMessageDTO(
        @JsonProperty("forum_id") Long forumId,
        @JsonProperty("sender_email") String senderEmail,
        @NotBlank(message = "Content (content) is required")
        @JsonProperty("content") String content,
        @JsonProperty("sent_date") LocalDateTime sentDate) {
    public ForumMessageDTO {
        if(sentDate == null) {
            sentDate = LocalDateTime.now();
        }
    }
}