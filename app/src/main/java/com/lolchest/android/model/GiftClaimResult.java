package com.lolchest.android.model;

public class GiftClaimResult {
    private final GiftArea area;
    private final boolean success;
    private final String message;
    private final int essenceAmount;

    public GiftClaimResult(GiftArea area, boolean success, String message, int essenceAmount) {
        this.area = area;
        this.success = success;
        this.message = message;
        this.essenceAmount = essenceAmount;
    }

    public GiftArea getArea() {
        return area;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public int getEssenceAmount() {
        return essenceAmount;
    }
}