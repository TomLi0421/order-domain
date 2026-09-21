package com.orderdomain.model;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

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

    public boolean releaseFunds(double amount) {
        if (amount < 0) {
            System.out.println("ERROR: Amount cannot be negative.");
            return false;
        }

        if (amount > reservedBalance) {
            System.out.printf("ERROR: Insufficient reserved funds. Required: $%.2f, Reserved: $%.2f%n", amount, reservedBalance);
            return false;
        }

        reservedBalance -= amount;
        cashBalance += amount;

        return true;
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

        Order order = new Order(accountId, symbol, side, qty, price);
        orders.put(order.orderId(), order);
        return order;
    }

    public Order fillOrder(long orderId) {
        Order order = orders.get(orderId);
        if (order == null || !order.status().equals(OrderStatus.PENDING)) return null;

        orders.put(orderId, new Order(orderId, accountId, order.symbol(), order.side(),
                order.quantity(), order.price(), OrderStatus.FILLED));

        double amount = order.quantity() * order.price();
        if (order.side().equals(OrderSide.BUY)) {
            deductReserved(amount);
        }

        return orders.get(orderId);
    }

    public Order cancelOrder(long orderId) {
        Order order = orders.get(orderId);
        if (order == null || !order.status().equals(OrderStatus.PENDING)) return null;

        orders.put(orderId, new Order(orderId, accountId, order.symbol(), order.side(),
                order.quantity(), order.price(), OrderStatus.CANCELLED));

        if (order.side().equals(OrderSide.BUY)) {
            releaseFunds(order.quantity() * order.price());
        }

        return orders.get(orderId);
    }
}
