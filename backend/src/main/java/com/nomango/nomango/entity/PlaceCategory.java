package com.nomango.nomango.entity;

public enum PlaceCategory {
    LANDMARK("명소"),
    CULTURE("문화"),
    NATURE("자연"),
    FOOD("맛집"),
    SHOPPING("쇼핑"),
    EXPERIENCE("체험"),
    STAY("숙박");

    private final String label;

    PlaceCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
