package com.tecnocampus.stickercollectionapp.application.dto.details;

import com.tecnocampus.stickercollectionapp.domain.Section;

import java.util.List;

public record CollectedSectionDetails(int section, String name, String description, List<CollectedStickerDetails> stickerList, boolean completed) {

    public CollectedSectionDetails(Section section, List<CollectedStickerDetails> stickerList) {
        this(section.getSectionNumber(), section.getName(), section.getDescription(), stickerList,
                stickerList.stream().allMatch(CollectedStickerDetails::obtained)&&
                            stickerList.size() == section.getNumberOfStickers());
    }
}
