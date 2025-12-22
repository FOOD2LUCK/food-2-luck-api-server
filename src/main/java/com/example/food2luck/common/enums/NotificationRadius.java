package com.example.food2luck.common.enums;

public enum NotificationRadius {

    KM_1(1),
    KM_3(3),
    KM_5(5),
    KM_10(10);

    private final int km;

    NotificationRadius(int km) {
        this.km = km;
    }

    public int getKm() {
        return km;
    }
}
