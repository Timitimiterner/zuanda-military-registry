package com.zuanda.common.enums;

public enum RankCategory {
    SOLDIERS("Солдаты и матросы"),
    SERGEANTS("Сержанты и старшины"),
    OFFICERS("Офицерский состав");

    private final String displayName;

    RankCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
