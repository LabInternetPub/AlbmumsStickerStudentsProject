package com.tecnocampus.stickercollectionapp.application.dto.details;

import com.tecnocampus.stickercollectionapp.domain.Sticker;
import com.tecnocampus.stickercollectionapp.domain.StickerType;

public record StickerDetails(int sticker, String title, String description, String image, StickerType type) {
    public StickerDetails(Sticker sticker) {
        this(
                sticker.getStickerNumber(),
                sticker.getTitle(),
                sticker.getDescription(),
                sticker.getImage(),
                sticker.getType()
        );
    }
}
