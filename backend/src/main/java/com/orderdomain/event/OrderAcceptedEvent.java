package com.orderdomain.event;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;

public record OrderAcceptedEvent(long orderId, long accountId, String symbol,
                                 OrderSide side, int quantity, double price, OrderStatus status, long timestamp) {
}
