package com.tecnocampus.stickercollectionapp.domain;

import com.tecnocampus.stickercollectionapp.application.exceptions.NotFoundException;
import com.tecnocampus.stickercollectionapp.domain.IDs.SectionId;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Section {

    @EmbeddedId
    private SectionId id = new SectionId();

    private String name;
    private String description;

    @ManyToOne
    @JoinColumn(name = "album_id", insertable = false, updatable = false)
    private Album album;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumns({
            @JoinColumn(name = "album_id", referencedColumnName = "album_id"),
            @JoinColumn(name = "sectionNumber", referencedColumnName = "sectionNumber")
    })
    private List<Sticker> stickerList = new ArrayList<>();

    @PrePersist
    private void assignSectionNumber() {
        this.id = new SectionId(album.getId(), album.getSectionList().size());
    }

    public Section() {
    }

    // Constructors
    public Section(String name, String description, Album album) {
        this.name = name;
        this.description = description;
        this.album = album;
    }

    // Getters and Setters

    public SectionId getId() {
        return id;
    }

    public Long getAlbumId() {
        return this.album.getId();
    }

    public int getSectionNumber() {
        return this.id.getSectionNumber();
    }


    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public List<Sticker> getStickerList() {
        return stickerList;
    }

    public void removeSticker(Sticker sticker) {
        stickerList.remove(sticker);
    }


    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getNumberOfStickers() {
        return stickerList.size();
    }

    public Sticker getSticker(Integer stickerNumber) throws NotFoundException {
        if(stickerNumber < stickerList.getFirst().getStickerNumber() || stickerNumber > stickerList.getLast().getStickerNumber())
            throw new NotFoundException("Sticker not found");
        return stickerList.stream().filter(sticker -> sticker.getStickerNumber() == stickerNumber).findFirst().orElseThrow(NotFoundException::new);
    }

    public int getStickerCount() {
        return stickerList.size();
    }

    public Album getAlbum() {
        return album;
    }
}
