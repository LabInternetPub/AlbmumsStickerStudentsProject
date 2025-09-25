package com.tecnocampus.stickercollectionapp.domain;

import com.tecnocampus.stickercollectionapp.domain.IDs.BanId;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;

@Entity
public class Ban {

    @EmbeddedId
    private BanId id;

    public Ban() {}

    public Ban(String banner, String banned) {
        this.id = new BanId(banner, banned);
    }



    public BanId getId() {
        return id;
    }

    public void setId(BanId id) {
        this.id = id;
    }
}
