package com.tecnocampus.stickercollectionapp.application.dto.details;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public record ForumMessageDetails(LocalDateTime dateSent, String senderEmail, String content, boolean read) {
    public ForumMessageDetails(LocalDateTime dateSent, String senderEmail, String content, boolean read) {
        this.dateSent = dateSent.truncatedTo(ChronoUnit.SECONDS);
        this.senderEmail = senderEmail;
        this.content = content;
        this.read = read;
    }
}
