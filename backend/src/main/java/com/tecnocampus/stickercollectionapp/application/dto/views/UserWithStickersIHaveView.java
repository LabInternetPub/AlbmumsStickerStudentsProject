package com.tecnocampus.stickercollectionapp.application.dto.views;

import com.tecnocampus.stickercollectionapp.application.dto.details.CollectionDetails;

import java.util.List;

public record UserWithStickersIHaveView(UserView user, List<CollectionDetails> missingStickers) {
    public UserWithStickersIHaveView {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        if (missingStickers == null) {
            throw new IllegalArgumentException("Missing stickers cannot be null");
        }
    }
}
