package com.tecnocampus.stickercollectionapp.domain.IDs;


import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class SectionId {
    @Column(name = "album_id")
    private Long albumId;
    private int sectionNumber;


    public SectionId(Long albumId, int sectionNumber) {
        this.albumId = albumId;
        this.sectionNumber = sectionNumber;
    }

    public SectionId() {}

    public Long getAlbumId() {
        return albumId;
    }

    public int getSectionNumber() {
        return sectionNumber;
    }
}
