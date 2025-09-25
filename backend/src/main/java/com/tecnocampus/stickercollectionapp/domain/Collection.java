package com.tecnocampus.stickercollectionapp.domain;

import com.tecnocampus.stickercollectionapp.domain.IDs.CollectionId;
import jakarta.persistence.*;

@Entity
public class Collection {

    @EmbeddedId
    private CollectionId id;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @MapsId("album_id")
    @JoinColumn(name = "album_id", nullable = false)
    private Album album;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @MapsId("user_email")
    @JoinColumn(name = "user_email", nullable = false)
    private User user;


    public Collection() {}

    public Collection(Album album, User user) {
        this.album = album;
        this.user = user;
        this.id = new CollectionId(album.getId(), user.getEmail());
    }

    public Album getAlbum() {
        return album;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

}