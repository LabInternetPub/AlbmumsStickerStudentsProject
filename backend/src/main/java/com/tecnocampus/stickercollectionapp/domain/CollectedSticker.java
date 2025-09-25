package com.tecnocampus.stickercollectionapp.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class CollectedSticker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;  // Unique identifier for each collected sticker

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "collection_album_id"),
            @JoinColumn(name = "user_email")
    })
    private Collection collection;


    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumns({
            @JoinColumn(name = "album_id", referencedColumnName = "album_id"),
            @JoinColumn(name = "sectionNumber", referencedColumnName = "sectionNumber"),
            @JoinColumn(name = "stickerNumber", referencedColumnName = "stickerNumber")
    })
    private Sticker sticker;

    private LocalDateTime dateOfAcquisition;

    @ManyToOne
    @JoinColumn(updatable = false)
    private User originalOwner;

    private boolean blocked = false;

    public CollectedSticker() {
    }

    public CollectedSticker(Collection collection, Sticker sticker) {
        this.sticker = sticker;
        this.collection = collection;
        this.dateOfAcquisition = LocalDateTime.now();
        this.originalOwner = collection.getUser();
    }

    // Getters and setters

    public Sticker getSticker() {
        return sticker;
    }

    public Long getId() {
        return id;
    }

    public Collection getCollection() {
        return collection;
    }

    public void setCollection(Collection collection) {
        this.collection = collection;
        this.dateOfAcquisition = LocalDateTime.now();
    }

    public User getOwner() {
        return collection.getUser();
    }

    public void block() {
        this.blocked = true;
    }

    public void unblock() {
        this.blocked = false;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public LocalDateTime getDateOfAcquisition() {
        return dateOfAcquisition;
    }

    public User getOriginalOwner() {
        return originalOwner;
    }
}