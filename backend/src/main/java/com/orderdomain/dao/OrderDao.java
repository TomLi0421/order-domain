package com.orderdomain.dao;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.model.Order;

import java.util.Optional;

public interface OrderDao {

    Optional<Order> createOrder(long accountId, String symbol, OrderSide side, int quantity, double price);
}
