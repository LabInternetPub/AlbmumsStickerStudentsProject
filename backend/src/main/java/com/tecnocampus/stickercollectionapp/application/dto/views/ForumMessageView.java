package com.tecnocampus.stickercollectionapp.application.dto.views;

import java.time.LocalDateTime;

public record ForumMessageView(String forumName,String senderEmail, String content, LocalDateTime sentDate) {
}
