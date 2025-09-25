package com.tecnocampus.stickercollectionapp.application.dto.views;

import com.tecnocampus.stickercollectionapp.domain.CollectedSticker;
import com.tecnocampus.stickercollectionapp.domain.StickerType;

import java.time.LocalDateTime;

public record CollectedStickerView (Long id, String title, String description, String image, StickerType type, LocalDateTime adquisitionDate, UserView originalOwner) {
    public CollectedStickerView(CollectedSticker collectedSticker) {
        this(
                collectedSticker.getId(),
                collectedSticker.getSticker().getTitle(),
                collectedSticker.getSticker().getDescription(),
                collectedSticker.getSticker().getImage(),
                collectedSticker.getSticker().getType(),
                collectedSticker.getDateOfAcquisition().truncatedTo(java.time.temporal.ChronoUnit.SECONDS),
                new UserView(collectedSticker.getOriginalOwner())
        );
    }
}
