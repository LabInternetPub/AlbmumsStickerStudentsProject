package com.tecnocampus.stickercollectionapp.application.dto.details;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public record DirectMessageDetails (LocalDateTime dateSent, String senderEmail, String content, boolean read) {
    public DirectMessageDetails(LocalDateTime dateSent, String senderEmail, String content, boolean read) {
        this.dateSent = dateSent.truncatedTo(ChronoUnit.SECONDS);
        this.senderEmail = senderEmail;
        this.content = content;
        this.read = read;
    }
}
