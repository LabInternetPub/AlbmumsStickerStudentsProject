package com.tecnocampus.stickercollectionapp.application.dto.views;

import com.tecnocampus.stickercollectionapp.domain.Section;

public record SectionView(String name, String description, int stickers) {
    public SectionView(Section section) {
        this(
                section.getName(),
                section.getDescription(),
                section.getNumberOfStickers()
        );
    }
}
