package com.zuanda.common.enums;

public enum MilitaryBranch {
    GROUND_FORCES("Сухопутные войска"),
    MOUNTAIN_TROOPS("Горные войска"),
    SIGNAL_CORPS("Войска связи"),
    AIR_FORCES("Военно-воздушные силы"),
    ENGINEERING("Инженерные войска"),
    NAVY("Военно-морской флот");

    private final String displayName;

    MilitaryBranch(String displayName) {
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
