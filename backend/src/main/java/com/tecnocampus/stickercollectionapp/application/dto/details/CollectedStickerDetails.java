package com.tecnocampus.stickercollectionapp.application.dto.details;

import com.tecnocampus.stickercollectionapp.domain.Sticker;
import com.tecnocampus.stickercollectionapp.domain.StickerType;

public record CollectedStickerDetails(int sticker, String title, String description, String image, StickerType type, int collectedTimes) {
    public CollectedStickerDetails(Sticker sticker, int collectedTimes) {
        this(sticker.getStickerNumber(), sticker.getTitle(), sticker.getDescription(), sticker.getImage(), sticker.getType(), collectedTimes);
    }

    public CollectedStickerDetails(Sticker sticker, Long collectedTimes){
        this(sticker, collectedTimes.intValue());
    }

    public boolean obtained() {
        return collectedTimes > 0;
    }
}
