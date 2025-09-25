package com.tecnocampus.stickercollectionapp.application.dto.details;

import com.tecnocampus.stickercollectionapp.domain.Section;

import java.util.List;

public record SectionDetails(int section, String name, String description, List<StickerDetails> stickerList) {
    public SectionDetails(Section section, List<StickerDetails> stickerList) {
        this(section.getSectionNumber(), section.getName(), section.getDescription(), stickerList);
    }
}
