package com.tecnocampus.stickercollectionapp.application.dto.views;

import com.tecnocampus.stickercollectionapp.domain.Forum;

public record ForumView(Long albumId, String name) {
    public ForumView(Forum forum) {
        this(
                forum.getAlbum().getId(),
                "Forum for album " + forum.getAlbum().getName()
        );
    }
}
