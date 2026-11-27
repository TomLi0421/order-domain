package com.orderdomain.enums;

public enum OrderSide {
    BUY(1), SELL(2);

    private final int sideNum;

    OrderSide(int sideNum) {
        this.sideNum = sideNum;
    }

    public static OrderSide parseOrderSide(String sideStr) {
        if (sideStr == null || sideStr.isBlank()) return null;

        try {
            return OrderSide.valueOf(sideStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public int getSideNum() {
        return sideNum;
    }
}
