package com.orderdomain.event;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;

import java.time.OffsetDateTime;

public record OrderAcceptedEvent(long orderId, long accountId, String symbol,
                                 OrderSide side, int quantity, double price, OrderStatus status, OffsetDateTime createdAt) {
}
