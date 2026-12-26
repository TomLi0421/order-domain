package com.orderdomain.model;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    @Test
    void depositRejectsNonPositive() {
        var account = new Account(UUID.randomUUID(), "Tom", 0, 0);

        assertFalse(account.deposit(0));
        assertFalse(account.deposit(-100));
        assertEquals(0, account.getCashBalance());
    }

    @Test
    void acceptBuyOrderReservesCash() {
        var account = new Account(UUID.randomUUID(), "Tom", 0, 0);

        int initAmount = 1000;
        account.deposit(initAmount);
        var order = new Order(UUID.randomUUID(), account.getAccountId(), "VOO", OrderSide.BUY, 10, 20, OrderStatus.PENDING, OffsetDateTime.now());
        account.acceptOrder(order);
        var orderTotalAmount = order.quantity() * order.price();

        assertEquals(initAmount - orderTotalAmount, account.getCashBalance());
        assertEquals(orderTotalAmount, account.getReservedBalance());
        assertEquals(OrderStatus.PENDING, order.status());
        assertEquals(OrderSide.BUY, order.side());
        assertEquals(order, account.getOrders().get(order.orderId()));
    }

    @Test
    void reserveFundsIgnoresInsufficientFunds() {
        var account = new Account(UUID.randomUUID(), "Tom", 0, 0);

        account.deposit(100);
        account.reserveFunds(200);

        assertEquals(100, account.getCashBalance());
        assertEquals(0, account.getReservedBalance());
    }

    @Test
    void acceptSellOrderDoesNotMoveCash() {
        var account = new Account(UUID.randomUUID(), "Tom", 0, 0);

        account.deposit(100);
        var order = new Order(UUID.randomUUID(), account.getAccountId(), "VOO", OrderSide.SELL, 10, 20, OrderStatus.PENDING, OffsetDateTime.now());
        account.acceptOrder(order);

        assertEquals(OrderStatus.PENDING, order.status());
        assertEquals(OrderSide.SELL, order.side());
        assertEquals(order, account.getOrders().get(order.orderId()));
        assertEquals(100, account.getCashBalance());
        assertEquals(0, account.getReservedBalance());
    }

    @Test
    void cancelBuyReleasesReserve() {
        var account = new Account(UUID.randomUUID(), "Tom", 0, 0);

        var initAmount = 1000;
        account.deposit(initAmount);
        var order = new Order(UUID.randomUUID(), account.getAccountId(), "VOO", OrderSide.BUY, 10, 20, OrderStatus.PENDING, OffsetDateTime.now());
        account.acceptOrder(order);
        var orderTotalAmount = order.quantity() * order.price();
        assertEquals(initAmount - orderTotalAmount, account.getCashBalance());
        assertEquals(orderTotalAmount, account.getReservedBalance());

        var cancelled = new Order(order.orderId(), order.accountId(), order.symbol(), order.side(),
                order.quantity(), order.price(), OrderStatus.CANCELLED, order.createdAt());
        account.cancelOrder(cancelled);

        assertEquals(initAmount, account.getCashBalance());
        assertEquals(OrderStatus.CANCELLED, account.findOrder(order.orderId()).status());
        assertEquals(0, account.getReservedBalance());
    }
}
