package com.orderdomain.model;

import java.util.UUID;

public record Trade(UUID tradeId, String symbol, UUID buyOrderId, UUID sellOrderId,
                    UUID buyerAccountId, UUID sellerAccountId, int quantity,
                    double price, long timestamp) {

    public Trade(String symbol, UUID buyOrderId, UUID sellOrderId, UUID buyerAccountId, UUID sellerAccountId, int quantity, double price, long timestamp) {
        this(UUID.randomUUID(), symbol, buyOrderId, sellOrderId, buyerAccountId, sellerAccountId, quantity, price, timestamp);
    }
}
