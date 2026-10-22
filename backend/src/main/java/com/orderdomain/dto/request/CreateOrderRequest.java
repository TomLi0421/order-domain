package com.orderdomain.dto.request;

import com.orderdomain.enums.OrderSide;

public record CreateOrderRequest(long accountId, String symbol, OrderSide side,
                                 int quantity, double price) {}
