package com.orderdomain.model;

public record Trade(long tradeId, String symbol, long buyOrderId, long sellOrderId,
                    long buyerAccountId, long sellerAccountId, int quantity,
                    double price, long timestamp) {
}
