package com.orderdomain.dto.response;

import com.orderdomain.model.Order;
import com.orderdomain.model.Trade;

import java.util.List;

public record CreateOrderResponse(List<Trade> trades, Order order) {}
