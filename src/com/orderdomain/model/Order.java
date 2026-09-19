package com.orderdomain.model;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;

public record Order (long orderId, long accountId, String symbol,
                     OrderSide side, int quantity, double price, OrderStatus status) {
    private static long nextOrderId = 1;

    public Order(long accountId, String symbol, OrderSide side, int quantity, double price) {
        this(nextOrderId++, accountId, symbol, side, quantity, price, OrderStatus.PENDING);
    }
}
