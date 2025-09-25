package com.tecnocampus.stickercollectionapp.domain;

import jakarta.persistence.*;

@Entity
public class Forum {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "album_id", nullable = false)
    private Album album; // Each forum is associated with one album

    public Forum(Album album) {
        this.album = album;
    }

    public Forum() {

    }

    public Long getId() {
        return id;
    }

    public Album getAlbum() {
        return album;
    }

}
