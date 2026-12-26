package com.orderdomain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Trade(UUID tradeId, String symbol, UUID buyOrderId, UUID sellOrderId,
                    UUID buyerAccountId, UUID sellerAccountId, int quantity,
                    double price, OffsetDateTime createdAt) {

    public Trade(String symbol, UUID buyOrderId, UUID sellOrderId, UUID buyerAccountId, UUID sellerAccountId, int quantity, double price, OffsetDateTime createdAt) {
        this(UUID.randomUUID(), symbol, buyOrderId, sellOrderId, buyerAccountId, sellerAccountId, quantity, price, createdAt);
    }
}
