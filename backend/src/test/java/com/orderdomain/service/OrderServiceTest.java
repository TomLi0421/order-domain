package com.orderdomain.service;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;
import com.orderdomain.model.Account;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;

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
        PlacedOrder alicePlacedOrder = orderService.createOrder(aliceAccount.getAccountId(), "AAPL", OrderSide.BUY, 5, 10);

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

        long aliceOrderId = alicePlacedOrder.order().orderId();
        OrderStatus aliceOrderStatus = aliceAccount.getOrders().get(aliceOrderId).status();
        TreeMap<Double, Queue<Long>> bids = orderService.getOrderBook("AAPL").getBids();
        TreeMap<Double, Queue<Long>> asks = orderService.getOrderBook("AAPL").getAsks();

        assertEquals(1, orderService.getAllTrades("AAPL").size());
        assertEquals(1, bids.size());
        assertEquals(1, asks.size());
        assertEquals(OrderStatus.FILLED, aliceOrderStatus);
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

        Thread cancelOrderThread = new Thread(() -> {
            orderService.cancelOrder(aliceAccount.getAccountId(), alicePlacedOrder.order().orderId());

        });

        Thread askOrderThread = new Thread(() -> {
            orderService.createOrder(bobAccount.getAccountId(), "AAPL",
                    OrderSide.SELL, 5, 9);
        });

        cancelOrderThread.start();
        askOrderThread.start();

        cancelOrderThread.join();
        askOrderThread.join();

        long aliceOrderId = alicePlacedOrder.order().orderId();
        OrderStatus aliceOrderStatus = aliceAccount.getOrders().get(aliceOrderId).status();
        int tradeCount = orderService.getAllTrades("AAPL").size();
        TreeMap<Double, Queue<Long>> bids = orderService.getOrderBook("AAPL").getBids();
        TreeMap<Double, Queue<Long>> asks = orderService.getOrderBook("AAPL").getAsks();

        // If cancel order thread run first is expected no any trade, order status set to CANCELLED, no bid order in queue
        boolean cancelWon = tradeCount == 0 && aliceOrderStatus == OrderStatus.CANCELLED && bids.isEmpty() && asks.size() == 1;
        // If ask order thread run first is expected to have one trade, order status set to FILLED, no bid order in queue
        boolean matchWon = tradeCount == 1 && aliceOrderStatus == OrderStatus.FILLED && bids.isEmpty() && asks.isEmpty();
        assertTrue(cancelWon || matchWon);
    }
}
