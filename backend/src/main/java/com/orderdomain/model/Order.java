package com.orderdomain.model;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;

public record Order (long orderId, long accountId, String symbol,
                     OrderSide side, int quantity, double price, OrderStatus status, long timestamp) {}
