package com.zuanda.common.enums;

public enum ServicemanStatus {
    ACTIVE("На службе"),
    RESERVE("В запасе"),
    DISCHARGED("Уволен в запас");

    private final String displayName;

    ServicemanStatus(String displayName) {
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
