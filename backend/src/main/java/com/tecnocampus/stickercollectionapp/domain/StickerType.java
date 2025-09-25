package com.tecnocampus.stickercollectionapp.domain;

public enum StickerType {
    RARE,
    VERY_RARE,
    EPIC,
    LEGENDARY;

    public static String valueList() {
        StringBuilder sb = new StringBuilder();
        for (StickerType type : StickerType.values()) {
            sb.append(type.name()).append(", ");
        }
        return sb.substring(0, sb.length() - 2);
    }
}
