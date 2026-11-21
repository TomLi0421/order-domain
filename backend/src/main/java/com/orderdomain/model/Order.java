package com.orderdomain.model;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;

import java.util.concurrent.atomic.AtomicLong;

public record Order (long orderId, long accountId, String symbol,
                     OrderSide side, int quantity, double price, OrderStatus status, long timestamp) {
    private static final AtomicLong NEXT_ORDER_ID = new AtomicLong(1);

    public Order(long accountId, String symbol, OrderSide side, int quantity, double price, long timestamp) {
        this(NEXT_ORDER_ID.getAndIncrement(), accountId, symbol, side, quantity, price, OrderStatus.PENDING, timestamp);
    }
}
