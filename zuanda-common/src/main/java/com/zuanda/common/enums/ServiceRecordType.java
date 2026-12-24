package com.zuanda.common.enums;

public enum ServiceRecordType {
    PROMOTION("Повышение в звании"),
    TRANSFER("Перевод в другую часть"),
    AWARD("Награждение"),
    DISCHARGE("Увольнение в запас");

    private final String displayName;

    ServiceRecordType(String displayName) {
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
