package com.orderdomain.model;

import java.util.concurrent.atomic.AtomicLong;

public record Trade(long tradeId, String symbol, long buyOrderId, long sellOrderId,
                    long buyerAccountId, long sellerAccountId, int quantity,
                    double price, long timestamp) {

    private static final AtomicLong NEXT_TRADE_ID = new AtomicLong(1);

    public Trade(String symbol, long buyOrderId, long sellOrderId, long buyerAccountId, long sellerAccountId, int quantity, double price, long timestamp) {
        this(NEXT_TRADE_ID.getAndIncrement(), symbol, buyOrderId, sellOrderId, buyerAccountId, sellerAccountId, quantity, price, timestamp);
    }
}
