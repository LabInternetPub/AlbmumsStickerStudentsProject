package com.tecnocampus.stickercollectionapp.domain.IDs;

import com.tecnocampus.stickercollectionapp.application.dto.StickerIdDTO;
import jakarta.persistence.Embeddable;


@Embeddable
public class StickerId {

    private int stickerNumber;
    private SectionId sectionId;

    public StickerId(int stickerNumber, SectionId section_id) {
        this.stickerNumber = stickerNumber;
        this.sectionId = section_id;
    }

    public StickerId() {}

    public StickerId(StickerIdDTO stickerIdDTO) {
        this.stickerNumber = stickerIdDTO.stickerNumber();
        this.sectionId = new SectionId(stickerIdDTO.albumId(), stickerIdDTO.sectionNumber());
    }

    public int getStickerNumber() {
        return stickerNumber;
    }

    public SectionId getSectionId() {
        return sectionId;
    }

    // Implement equals and hashCode as needed
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StickerId)) return false;

        StickerId stickerId = (StickerId) o;
        return stickerNumber == stickerId.stickerNumber && sectionId.equals(stickerId.sectionId);
    }

    @Override
    public int hashCode() {
        return 31 * stickerNumber + sectionId.hashCode();
    }
}
