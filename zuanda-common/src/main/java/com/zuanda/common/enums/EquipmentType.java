package com.zuanda.common.enums;

public enum EquipmentType {
    WEAPON("Вооружение"),
    COMMUNICATION("Средства связи"),
    VEHICLE("Техника"),
    GEAR("Снаряжение");

    private final String displayName;

    EquipmentType(String displayName) {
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
