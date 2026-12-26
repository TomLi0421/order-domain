package com.orderdomain.dto.request;

import com.orderdomain.enums.OrderSide;

import java.util.UUID;

public record CreateOrderRequest(UUID accountId, String symbol, OrderSide side,
                                 int quantity, double price) {}
