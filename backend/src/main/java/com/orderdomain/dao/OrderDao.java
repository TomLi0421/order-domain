package com.orderdomain.dao;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;
import com.orderdomain.model.Order;

import java.util.Optional;
import java.util.UUID;

public interface OrderDao {

    Optional<Order> createOrder(UUID accountId, String symbol, OrderSide side,
                                int quantity, double price, OrderStatus status,
                                double cashBalance, double reservedBalance);
    Optional<Order> cancelOrder(UUID accountId, UUID orderId, double cashBalance, double reservedBalance);
    Optional<Order> fillOrder(UUID accountId, UUID orderId, double settleAmount, double cashBalance, double reservedBalance);
}
