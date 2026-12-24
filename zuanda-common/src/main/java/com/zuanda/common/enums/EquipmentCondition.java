package com.zuanda.common.enums;

public enum EquipmentCondition {
    OPERATIONAL("Исправно"),
    REPAIR("В ремонте"),
    WRITTEN_OFF("Списано");

    private final String displayName;

    EquipmentCondition(String displayName) {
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
