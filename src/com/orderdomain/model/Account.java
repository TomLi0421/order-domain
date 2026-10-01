package com.orderdomain.model;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;

import java.util.*;

public class Account {
    private long accountId;
    private String holderName;
    private double cashBalance;
    private double reservedBalance;
    private final Map<Long, Order> orders = new HashMap<>();

    private static long nextAccountId = 1000;

    public Account(String holderName) {
        this.accountId = ++nextAccountId;
        this.holderName = holderName;
    }

    public long getAccountId() {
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

    public Map<Long, Order> getOrders() {
        return Collections.unmodifiableMap(orders);
    }

    public boolean deposit(double amount) {
        if (amount <= 0) {
            System.out.println("ERROR: Deposit amount must be greater than zero.");
            return false;
        }

        cashBalance += amount;
        return true;
    }

    public boolean reserveFunds(double amount) {
        if (amount < 0) {
            System.out.println("ERROR: Amount cannot be negative.");
            return false;
        }

        if (amount > cashBalance) {
            System.out.printf("ERROR: Insufficient available funds. Required: $%.2f, Available: $%.2f\n", amount, cashBalance);
            return false;
        }

        cashBalance -= amount;
        reservedBalance += amount;
        return true;
    }

    public void releaseFunds(double amount) {
        if (amount < 0) {
            System.out.println("ERROR: Amount cannot be negative.");
            return;
        }

        if (amount > reservedBalance) {
            System.out.printf("ERROR: Insufficient reserved funds. Required: $%.2f, Reserved: $%.2f%n", amount, reservedBalance);
            return;
        }

        reservedBalance -= amount;
        cashBalance += amount;

    }

    public void deductReserved(double amount) {
        if (amount < 0) {
            System.out.println("ERROR: Amount cannot be negative.");
            return;
        }

        if (amount > reservedBalance) {
            System.out.printf("ERROR: Insufficient reserved funds. Required: $%.2f, Reserved: $%.2f%n", amount, reservedBalance);
            return;
        }

        reservedBalance -= amount;
    }

    public Order createOrder(String symbol, OrderSide side, int qty, double price) {
        if (qty <= 0 || price <= 0) {
            System.out.println("ERROR: Quantity and Price must be greater than zero.");
            return null;
        }

        if (!side.equals(OrderSide.BUY) && !side.equals(OrderSide.SELL)) {
            System.out.println("ERROR: Side must be BUY or SELL.");
            return null;
        }

        if (side.equals(OrderSide.BUY)) {
            double totalCost = qty * price;
            if (!reserveFunds(totalCost)) {
                return null;
            }
        }

        Order order = new Order(accountId, symbol, side, qty, price, System.currentTimeMillis());
        orders.put(order.orderId(), order);
        return order;
    }

    public Order fillOrder(long orderId) {
        Order order = orders.get(orderId);
        if (order == null || !order.status().equals(OrderStatus.PENDING)) return null;

        double amount = order.quantity() * order.price();
        return fillOrder(order, amount);
    }

    public Order fillOrder(Order order, double settleAmount) {
        orders.put(order.orderId(), new Order(order.orderId(), accountId, order.symbol(), order.side(),
                order.quantity(), order.price(), OrderStatus.FILLED, System.currentTimeMillis()));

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

        return orders.get(order.orderId());
    }

    public Order cancelOrder(long orderId) {
        Order order = orders.get(orderId);
        if (order == null || !order.status().equals(OrderStatus.PENDING)) return null;

        orders.put(orderId, new Order(orderId, accountId, order.symbol(), order.side(),
                order.quantity(), order.price(), OrderStatus.CANCELLED, System.currentTimeMillis()));

        if (order.side().equals(OrderSide.BUY)) {
            releaseFunds(order.quantity() * order.price());
        }

        return orders.get(orderId);
    }

    public Order findOrder(long orderId) {
        return orders.get(orderId);
    }
}
