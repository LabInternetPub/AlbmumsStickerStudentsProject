package com.tecnocampus.stickercollectionapp.application.dto.views;

import com.tecnocampus.stickercollectionapp.domain.Sticker;
import com.tecnocampus.stickercollectionapp.domain.StickerType;

public record StickerView(int sticker, String title, String description, String image, StickerType type) {
    public StickerView(Sticker sticker) {
        this(
                sticker.getStickerNumber(),
                sticker.getTitle(),
                sticker.getDescription(),
                sticker.getImage(),
                sticker.getType()
        );
    }
}
