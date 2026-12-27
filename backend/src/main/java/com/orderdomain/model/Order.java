package com.orderdomain.model;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Order (UUID orderId, UUID accountId, String symbol,
                     OrderSide side, int quantity, double price, OrderStatus status, OffsetDateTime createdAt) {}
