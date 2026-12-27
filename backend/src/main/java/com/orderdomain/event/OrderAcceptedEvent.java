package com.orderdomain.event;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record OrderAcceptedEvent(UUID orderId, UUID accountId, String symbol,
                                 OrderSide side, int quantity, double price, OrderStatus status, OffsetDateTime createdAt) {
}
