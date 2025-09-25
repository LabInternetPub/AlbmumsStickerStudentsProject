package com.tecnocampus.stickercollectionapp.domain.IDs;

import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class BanId implements Serializable {

    @JoinColumn(name = "banner_id", referencedColumnName = "id")
    private String banner;

    @JoinColumn(name = "banned_id", referencedColumnName = "id")
    private String banned;

    public BanId() {}

    public BanId(String banner, String banned) {
        this.banner = banner;
        this.banned = banned;
    }

    public String getBanner() {
        return banner;
    }

    public void setBanner(String banner) {
        this.banner = banner;
    }

    public String getBanned() {
        return banned;
    }

    public void setBanned(String banned) {
        this.banned = banned;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BanId banId = (BanId) o;
        return Objects.equals(banner, banId.banner) && Objects.equals(banned, banId.banned);
    }

    @Override
    public int hashCode() {
        return Objects.hash(banner, banned);
    }
}
