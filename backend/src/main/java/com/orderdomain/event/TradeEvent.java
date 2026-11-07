package com.orderdomain.event;

public record TradeEvent(long tradeId, String symbol, long buyOrderId, long sellOrderId,
                         long buyerAccountId, long sellerAccountId, int quantity,
                         double price, long timestamp) {}
