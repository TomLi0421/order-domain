package com.orderdomain.event;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TradeEvent(UUID tradeId, String symbol, UUID buyOrderId, UUID sellOrderId,
                         UUID buyerAccountId, UUID sellerAccountId, int quantity,
                         double price, OffsetDateTime createdAt) {}
