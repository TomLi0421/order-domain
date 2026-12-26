package com.orderdomain.model;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;

import java.util.*;
import java.util.UUID;

public class Account {
    private UUID accountId;
    private final String holderName;
    private double cashBalance;
    private double reservedBalance;
    // Order Id -> Order
    private final Map<UUID, Order> orders = new HashMap<>();

    public Account(String holderName) {
        this.holderName = holderName;
    }

    public Account(UUID accountId, String holderName, double cashBalance, double reservedBalance) {
        this.accountId = accountId;
        this.holderName = holderName;
        this.cashBalance = cashBalance;
        this.reservedBalance = reservedBalance;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public String getHolderName() {
        return holderName;
    }

    public double getCashBalance() {
        return cashBalance;
    }

    public double getReservedBalance() {
        return reservedBalance;
    }

    public Map<UUID, Order> getOrders() {
        return Map.copyOf(orders);
    }

    public boolean deposit(double amount) {
        if (amount <= 0) return false;

        cashBalance += amount;
        return true;
    }

    public void reserveFunds(double amount) {
        if (amount < 0) return;
        if (amount > cashBalance) return;

        cashBalance -= amount;
        reservedBalance += amount;
    }

    public void releaseFunds(double amount) {
        if (amount < 0) return;


        if (amount > reservedBalance) return;

        reservedBalance -= amount;
        cashBalance += amount;

    }

    public void deductReserved(double amount) {
        if (amount < 0) return;

        if (amount > reservedBalance) return;

        reservedBalance -= amount;
    }

    public void acceptOrder(Order order) {
        if (order.side().equals(OrderSide.BUY)) {
            reserveFunds(order.price() * order.quantity());
        }
        orders.put(order.orderId(), order);
    }

    public void fillOrder(Order order, double settleAmount) {
        if (order.side().equals(OrderSide.BUY)) {
            deductReserved(settleAmount);

            // Buy order could be use less amount of reserve amount to fill the order,
            // remaining need to release it back to the balance
            if (order.quantity() * order.price() > settleAmount) {
                double releaseAmount = order.quantity() * order.price() - settleAmount;
                releaseFunds(releaseAmount);
            }
        } else {
            cashBalance += settleAmount;
        }
        Order filledOrder = order.status() == OrderStatus.FILLED
                ? order
                : new Order(order.orderId(), order.accountId(), order.symbol(), order.side(),
                        order.quantity(), order.price(), OrderStatus.FILLED, order.createdAt());
        orders.put(filledOrder.orderId(), filledOrder);
    }

    public void cancelOrder(Order order) {
        orders.put(order.orderId(), order);

        if (order.side().equals(OrderSide.BUY)) {
            releaseFunds(order.quantity() * order.price());
        }
    }

    public Order findOrder(UUID orderId) {
        return orders.get(orderId);
    }

    public static Account restore(UUID accountId, String holderName,
                                  double cashBalance, double reservedBalance,
                                  Collection<Order> ordersFromDb) {
        Account account = new Account(accountId, holderName, cashBalance, reservedBalance);
        for (Order order : ordersFromDb) {
            account.orders.put(order.orderId(), order);
        }
        return account;
    }
}
