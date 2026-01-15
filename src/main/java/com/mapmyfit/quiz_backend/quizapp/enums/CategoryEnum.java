package com.mapmyfit.quiz_backend.quizapp.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum CategoryEnum {
    AGRICULTURE("Agriculture"),
    SCIENCE("Science"),
    HISTORY("History"),
    GEOGRAPHY("Geography"),
    COMPUTER("Computer");

    private final String displayName;

    public static CategoryEnum getByDisplayName(String category) {
        for (CategoryEnum categoryEnum : CategoryEnum.values()) {
            if (categoryEnum.getDisplayName().equalsIgnoreCase(category)) {
                return categoryEnum;
            }
        }
        return null;
    }

    CategoryEnum(String displayName) {
        this.displayName = displayName;
    }

    @JsonValue
    public String getDisplayName() {
        return displayName;
    }
}