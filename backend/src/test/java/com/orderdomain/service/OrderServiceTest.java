package com.orderdomain.service;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;
import com.orderdomain.model.Account;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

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

        Thread bidOrderThread = new Thread(() -> {
            orderService.createOrder(aliceAccount.getAccountId(), "AAPL", OrderSide.BUY, 5, 10);
        });

        Thread askOrderThread = new Thread(() -> {
            orderService.createOrder(bobAccount.getAccountId(), "AAPL", OrderSide.SELL, 5, 9);
            orderService.createOrder(bobAccount.getAccountId(), "AAPL", OrderSide.SELL, 5, 9);
        });

        bidOrderThread.start();
        askOrderThread.start();

        bidOrderThread.join();
        askOrderThread.join();

        assertEquals(1, orderService.getAllTrades("AAPL").size());
        assertEquals(1, orderService.getOrderBook("AAPL").getBids().size());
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

        Thread bidOrderThread = new Thread(() -> {
            PlacedOrder alicePlacedOrder =  orderService.createOrder(aliceAccount.getAccountId(), "AAPL",
                    OrderSide.BUY, 5, 10);
            orderService.cancelOrder(aliceAccount.getAccountId(), alicePlacedOrder.order().orderId());

        });

        Thread askOrderThread = new Thread(() -> {
            PlacedOrder bobPlacedOrder =  orderService.createOrder(aliceAccount.getAccountId(), "AAPL",
                    OrderSide.SELL, 5, 9);
            orderService.cancelOrder(bobAccount.getAccountId(), bobPlacedOrder.order().orderId());
        });

        bidOrderThread.start();
        askOrderThread.start();

        bidOrderThread.join();
        askOrderThread.join();

        assertEquals(0, orderService.getAllTrades("AAPL").size());
    }
}
