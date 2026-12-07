package com.orderdomain.dao;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;
import com.orderdomain.model.Order;

import java.util.Optional;

public interface OrderDao {

    Optional<Order> createOrder(long accountId, String symbol, OrderSide side,
                                int quantity, double price, OrderStatus status,
                                double cashBalance, double reservedBalance);
    Optional<Order> cancelOrder(long accountId, long orderId, double cashBalance, double reservedBalance);
}
