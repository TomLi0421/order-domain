package com.orderdomain.dto.response;

import java.util.HashMap;
import java.util.List;

// bid: [{ orderPrice: { orderId: qty } }]
public record OrderBookResponse(String symbol, List<HashMap<Double, HashMap<Long, Integer>>> bids,
                                List<HashMap<Double, HashMap<Long, Integer>>> asks) {
}
