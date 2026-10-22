package com.orderdomain.service;

import com.orderdomain.model.Order;
import com.orderdomain.model.Trade;

import java.util.List;

public record PlacedOrder(List<Trade> trades, Order order) {}
