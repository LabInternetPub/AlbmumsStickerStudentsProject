package com.tecnocampus.stickercollectionapp.domain.IDs;

import java.io.Serializable;

import jakarta.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public class CollectionId implements Serializable {

    private Long album_id; // Ensure this is the same type as in Album
    private String user_email; // Ensure this is the same type as in User

    public CollectionId() {}

    public CollectionId(Long album_id, String user_email) {
        this.album_id = album_id;
        this.user_email = user_email;
    }

    // Getters and setters
    public Long getAlbumId() {
        return album_id;
    }

    public void setAlbumId(Long album_id) {
        this.album_id = album_id;
    }

    public String getUserEmail() {
        return user_email;
    }

    public void setUserEmail(String user_email) {
        this.user_email = user_email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CollectionId that)) return false;
        return Objects.equals(album_id, that.album_id) &&
                Objects.equals(user_email, that.user_email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(album_id, user_email);
    }
}
