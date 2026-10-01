package com.orderdomain.model;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    @Test
    void depositRejectsNonPositive() {
        var account = new Account("Tom");

        assertFalse(account.deposit(0));
        assertFalse(account.deposit(-100));
        assertEquals(0, account.getCashBalance());
    }

    @Test
    void buyCreateReservesCash() {
        var account = new Account("Tom");

        int initAmount = 1000;
        account.deposit(initAmount);
        var order = account.createOrder("VOO", OrderSide.BUY, 10, 20);
        var orderTotalAmount = order.quantity() * order.price();

        assertEquals(initAmount - orderTotalAmount, account.getCashBalance());
        assertEquals(orderTotalAmount, account.getReservedBalance());
        assertEquals(OrderStatus.PENDING, order.status());
        assertEquals(OrderSide.BUY, order.side());
        assertEquals(order, account.getOrders().get(order.orderId()));
    }

    @Test
    void buyCreateInsufficientFunds() {
        var account = new Account("Tom");

        account.deposit(100);
        var order = account.createOrder("VOO", OrderSide.BUY, 10, 20);

        assertNull(order);
        assertEquals(new HashMap<>(), account.getOrders());
        assertEquals(100, account.getCashBalance());
        assertEquals(0, account.getReservedBalance());
    }

    @Test
    void sellCreateDoesNotMoveCash() {
        var account = new Account("Tom");

        account.deposit(100);
        var order = account.createOrder("VOO", OrderSide.SELL, 10, 20);

        assertNotNull(order);
        assertEquals(OrderStatus.PENDING, order.status());
        assertEquals(OrderSide.SELL, order.side());
        assertEquals(order, account.getOrders().get(order.orderId()));
        assertEquals(100, account.getCashBalance());
        assertEquals(0, account.getReservedBalance());
    }

    @Test
    void cancelBuyReleasesReserve() {
        var account = new Account("Tom");

        var initAmount = 1000;
        account.deposit(initAmount);
        var order = account.createOrder("VOO", OrderSide.BUY, 10, 20);
        var orderTotalAmount = order.quantity() * order.price();
        assertEquals(initAmount - orderTotalAmount, account.getCashBalance());
        assertEquals(orderTotalAmount, account.getReservedBalance());

        var cancelledOrder = account.cancelOrder(order.orderId());

        assertEquals(initAmount, account.getCashBalance());
        assertEquals(OrderStatus.CANCELLED, cancelledOrder.status());
        assertEquals(0, account.getReservedBalance());
    }

    @Test
    void fillBuyDeductsReserved() {
        var account = new Account("Tom");

        int initAmount = 1000;
        account.deposit(initAmount);
        var order = account.createOrder("VOO", OrderSide.BUY, 10, 20);
        var filledOrder = account.fillOrder(order.orderId());

        assertEquals(OrderStatus.FILLED, filledOrder.status());
        assertEquals(0, account.getReservedBalance());
        assertEquals(initAmount - order.price() * order.quantity(), account.getCashBalance());
    }

    @Test
    void fillSellCreditsCash() {
        var account = new Account("Tom");

        account.deposit(1000);
        var order = account.createOrder("VOO", OrderSide.SELL, 10, 20);
        var filledOrder = account.fillOrder(order.orderId());

        assertEquals(OrderStatus.FILLED, filledOrder.status());
        assertEquals(1200.0, account.getCashBalance());
        assertEquals(0.0, account.getReservedBalance());
    }

    @Test
    void rejectUnknownAndTerminalOrder() {
        var account = new Account("Tom");
        account.deposit(1000);

        assertNull(account.fillOrder(Long.MAX_VALUE));
        assertNull(account.cancelOrder(Long.MAX_VALUE));
        assertEquals(1000, account.getCashBalance());
        assertEquals(0, account.getReservedBalance());

        var filledBuy = account.createOrder("VOO", OrderSide.BUY, 10, 20);
        account.fillOrder(filledBuy.orderId());
        double cashAfterFill = account.getCashBalance();
        double reservedAfterFill = account.getReservedBalance();

        assertNull(account.fillOrder(filledBuy.orderId()));
        assertNull(account.cancelOrder(filledBuy.orderId()));
        assertEquals(cashAfterFill, account.getCashBalance());
        assertEquals(reservedAfterFill, account.getReservedBalance());
        assertEquals(OrderStatus.FILLED, account.getOrders().get(filledBuy.orderId()).status());

        var cancelledBuy = account.createOrder("VOO", OrderSide.BUY, 5, 10);
        account.cancelOrder(cancelledBuy.orderId());
        double cashAfterCancel = account.getCashBalance();
        double reservedAfterCancel = account.getReservedBalance();

        assertNull(account.fillOrder(cancelledBuy.orderId()));
        assertNull(account.cancelOrder(cancelledBuy.orderId()));
        assertEquals(cashAfterCancel, account.getCashBalance());
        assertEquals(reservedAfterCancel, account.getReservedBalance());
        assertEquals(OrderStatus.CANCELLED, account.getOrders().get(cancelledBuy.orderId()).status());
    }
}