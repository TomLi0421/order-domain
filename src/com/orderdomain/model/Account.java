package com.orderdomain.model;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;

public class Account {
    private long accountId;
    private String holderName;
    private double cashBalance;
    private double reservedBalance;
    private Order currentOrder;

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

    public Order getCurrentOrder() {
        return currentOrder;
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
        if (currentOrder != null && currentOrder.status().equals(OrderStatus.PENDING)) {
            System.out.println("ERROR: Active order exists. Cancel or fill it before creating another.");
            return null;
        }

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

        currentOrder = new Order(accountId, symbol, side, qty, price);
        return currentOrder;
    }

    public Order cancelOrder(long orderId) {
        if (currentOrder == null || currentOrder.orderId() != orderId || !currentOrder.status().equals(OrderStatus.PENDING)) {
            return null;
        }

        currentOrder = new Order(orderId, accountId, currentOrder.symbol(), currentOrder.side(),
                currentOrder.quantity(), currentOrder.price(), OrderStatus.CANCELLED);

        if (currentOrder.side().equals(OrderSide.BUY)) {
            releaseFunds(currentOrder.quantity() * currentOrder.price());
        }

        return currentOrder;
    }
}
