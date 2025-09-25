package com.tecnocampus.stickercollectionapp.domain;

import com.tecnocampus.stickercollectionapp.domain.IDs.StickerId;
import jakarta.persistence.*;

@Entity
public class Sticker {

    @EmbeddedId
    private StickerId id = new StickerId();

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumns({
            @JoinColumn(name = "album_id", referencedColumnName = "album_id", insertable = false, updatable = false),
            @JoinColumn(name = "sectionNumber", referencedColumnName = "sectionNumber", insertable = false, updatable = false)
    })
    private Section section;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    private String image;

    @Enumerated(EnumType.STRING)
    private StickerType type;

    @PrePersist
    private void assignStickerNumber() {
        this.id = new StickerId(section.getStickerList().size() + 1, section.getId());
    }


    public Sticker(String title, String description, String image, StickerType type, Section section) {
        this.title = title;
        this.description = description;
        this.image = image;
        this.type = type;
        this.section = section;
        int nextStickerNumber = section.getStickerList().size() + 1;
        this.id = new StickerId(nextStickerNumber, section.getId());
    }

    public Sticker() {}

    public Section getSection() {
        return section;
    }

    public StickerId getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getImage() {
        return image;
    }

    public StickerType getType() {
        return type;
    }

    public int getStickerNumber() {
        return this.id.getStickerNumber();
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setImage(String image) {
        this.image = image;
    }

}

