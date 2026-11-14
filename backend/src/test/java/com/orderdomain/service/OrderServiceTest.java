package com.orderdomain.service;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;
import com.orderdomain.model.Account;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderServiceTest {

    @Test
    void concurrentCreateOrder() throws InterruptedException {
        ApplicationEventPublisher events = event -> {};
        Account aliceAccount = new Account("Alice");
        Account bobAccount = new Account("Bob");
        aliceAccount.deposit(10000);
        bobAccount.deposit(10000);

        MatchingEngine matchingEngine = new MatchingEngine(events);

        Map<Long, Account> accountMap = new HashMap<>();
        accountMap.put(aliceAccount.getAccountId(), aliceAccount);
        accountMap.put(bobAccount.getAccountId(), bobAccount);

        OrderService orderService = new OrderService(accountMap, matchingEngine, events);

        Thread t1 = new Thread(() -> {
           orderService.createOrder(aliceAccount.getAccountId(), "AAPL", OrderSide.BUY, 5, 10);
        });
        Thread t2 = new Thread(() -> {
            orderService.createOrder(bobAccount.getAccountId(), "AAPL", OrderSide.BUY, 20, 5);
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        assertEquals(9950, aliceAccount.getCashBalance());
        assertEquals(9900, bobAccount.getCashBalance());
        assertEquals(2, orderService.getOrderBook("AAPL").getBids().size());
    }

    @Test
    void doubleFillOrder() throws InterruptedException {
        ApplicationEventPublisher events = event -> {};
        Account aliceAccount = new Account("Alice");
        Account bobAccount = new Account("Bob");
        aliceAccount.deposit(10000);
        bobAccount.deposit(10000);

        MatchingEngine matchingEngine = new MatchingEngine(events);

        Map<Long, Account> accountMap = new HashMap<>();
        accountMap.put(aliceAccount.getAccountId(), aliceAccount);
        accountMap.put(bobAccount.getAccountId(), bobAccount);

        OrderService orderService = new OrderService(accountMap, matchingEngine, events);

        // Ensure the ask order place it first
        orderService.createOrder(aliceAccount.getAccountId(), "AAPL", OrderSide.BUY, 5, 10);

        Thread firstAskOrderThread = new Thread(() -> {
            orderService.createOrder(bobAccount.getAccountId(), "AAPL", OrderSide.SELL, 5, 9);
        });

        Thread secondAskOrderThread = new Thread(() -> {
            orderService.createOrder(bobAccount.getAccountId(), "AAPL", OrderSide.SELL, 5, 8);
        });

        firstAskOrderThread.start();
        secondAskOrderThread.start();

        firstAskOrderThread.join();
        secondAskOrderThread.join();

        assertEquals(1, orderService.getAllTrades("AAPL").size());
        assertEquals(1, orderService.getOrderBook("AAPL").getAsks().size());
    }

    @Test
    void cancelVersusMatch() throws InterruptedException {
        ApplicationEventPublisher events = event -> {};
        Account aliceAccount = new Account("Alice");
        Account bobAccount = new Account("Bob");
        aliceAccount.deposit(10000);
        bobAccount.deposit(10000);

        MatchingEngine matchingEngine = new MatchingEngine(events);

        Map<Long, Account> accountMap = new HashMap<>();
        accountMap.put(aliceAccount.getAccountId(), aliceAccount);
        accountMap.put(bobAccount.getAccountId(), bobAccount);

        OrderService orderService = new OrderService(accountMap, matchingEngine, events);

        PlacedOrder alicePlacedOrder =  orderService.createOrder(aliceAccount.getAccountId(), "AAPL",
                OrderSide.BUY, 5, 10);

        Thread bidOrderThread = new Thread(() -> {
            orderService.cancelOrder(aliceAccount.getAccountId(), alicePlacedOrder.order().orderId());

        });

        Thread askOrderThread = new Thread(() -> {
            orderService.createOrder(bobAccount.getAccountId(), "AAPL",
                    OrderSide.SELL, 5, 9);
        });

        bidOrderThread.start();
        askOrderThread.start();

        bidOrderThread.join();
        askOrderThread.join();

        long aliceOrderId = alicePlacedOrder.order().orderId();
        OrderStatus aliceStatus = aliceAccount.getOrders().get(aliceOrderId).status();
        int tradeCount = orderService.getAllTrades("AAPL").size();

        boolean cancelWon = tradeCount == 0 && aliceStatus == OrderStatus.CANCELLED;
        boolean matchWon = tradeCount == 1 && aliceStatus == OrderStatus.FILLED;
        assertTrue(cancelWon || matchWon,
                () -> "cancel-vs-match must end CANCELLED with 0 trades, or FILLED with 1 trade, but was "
                        + aliceStatus + " with " + tradeCount + " trade(s)");
    }
}
