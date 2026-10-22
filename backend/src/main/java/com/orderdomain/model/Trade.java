package com.orderdomain.model;

public record Trade(long tradeId, String symbol, long buyOrderId, long sellOrderId,
                    long buyerAccountId, long sellerAccountId, int quantity,
                    double price, long timestamp) {

    private static long nextTradeId = 1;

    public Trade(String symbol, long buyOrderId, long sellOrderId, long buyerAccountId, long sellerAccountId, int quantity, double price, long timestamp) {
        this(nextTradeId++, symbol, buyOrderId, sellOrderId, buyerAccountId, sellerAccountId, quantity, price, timestamp);
    }
}
