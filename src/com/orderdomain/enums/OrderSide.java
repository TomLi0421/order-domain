package com.orderdomain.enums;

public enum OrderSide {
    BUY, SELL;

    public static OrderSide parseOrderSide(String sideStr) {
        if (sideStr == null || sideStr.isBlank()) return null;

        try {
            return OrderSide.valueOf(sideStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
