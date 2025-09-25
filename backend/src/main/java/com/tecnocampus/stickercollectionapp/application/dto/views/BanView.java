package com.tecnocampus.stickercollectionapp.application.dto.views;

import com.tecnocampus.stickercollectionapp.domain.Ban;

public record BanView(String banner, String banned) {
    public BanView (Ban ban) {
        this(ban.getId().getBanner(), ban.getId().getBanned());
    }
}
