package com.orderdomain.dto.response;

import java.util.HashMap;

public record OrderBookResponse(String symbol, HashMap<Double, HashMap<Long, Integer>> bids, HashMap<Double, HashMap<Long, Integer>> asks) {
}
