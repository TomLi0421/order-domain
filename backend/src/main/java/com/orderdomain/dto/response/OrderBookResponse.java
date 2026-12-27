package com.orderdomain.dto.response;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

// bid: [{ orderPrice: { orderId: qty } }]
public record OrderBookResponse(String symbol, List<HashMap<Double, HashMap<UUID, Integer>>> bids,
                                List<HashMap<Double, HashMap<UUID, Integer>>> asks) {
}
