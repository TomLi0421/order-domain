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
        Thread aliceCreateOrderThread = new Thread(() -> {
            orderService.createOrder(aliceAccount.getAccountId(), "AAPL", OrderSide.BUY, 5, 10);
            orderService.createOrder(aliceAccount.getAccountId(), "META", OrderSide.BUY, 10, 20);
        });

        Thread bobCreateOrderThread = new Thread(() -> {
            orderService.createOrder(bobAccount.getAccountId(), "AAPL", OrderSide.BUY, 20, 5);
            orderService.createOrder(bobAccount.getAccountId(), "META", OrderSide.BUY, 10, 20);
            orderService.createOrder(aliceAccount.getAccountId(), "META", OrderSide.BUY, 50, 20);
        });

        aliceCreateOrderThread.start();
        bobCreateOrderThread.start();
        aliceCreateOrderThread.join();
        bobCreateOrderThread.join();

        assertEquals(8750, aliceAccount.getCashBalance());
        assertEquals(9700, bobAccount.getCashBalance());
        assertEquals(2, orderService.getOrderBook("AAPL").getBids().size());
        assertEquals(1, orderService.getOrderBook("META").getBids().size());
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
        PlacedOrder alicePlacedFirstOrder = orderService.createOrder(aliceAccount.getAccountId(), "AAPL", OrderSide.BUY, 5, 10);
        PlacedOrder alicePlacedSecondOrder = orderService.createOrder(aliceAccount.getAccountId(), "META", OrderSide.BUY, 3, 5);
        PlacedOrder alicePlacedThirdOrder = orderService.createOrder(aliceAccount.getAccountId(), "META", OrderSide.BUY, 3, 3);

        Thread firstAskOrderThread = new Thread(() -> {
            orderService.createOrder(bobAccount.getAccountId(), "AAPL", OrderSide.SELL, 5, 9);
            orderService.createOrder(bobAccount.getAccountId(), "META", OrderSide.SELL, 3, 4);

        });

        Thread secondAskOrderThread = new Thread(() -> {
            orderService.createOrder(bobAccount.getAccountId(), "AAPL", OrderSide.SELL, 5, 8);
            orderService.createOrder(bobAccount.getAccountId(), "META", OrderSide.SELL, 3, 3);
        });

        firstAskOrderThread.start();
        secondAskOrderThread.start();

        firstAskOrderThread.join();
        secondAskOrderThread.join();

        long aliceFirstOrderId = alicePlacedFirstOrder.order().orderId();
        long aliceSecondOrderId = alicePlacedSecondOrder.order().orderId();
        long aliceThirdOrderId = alicePlacedThirdOrder.order().orderId();

        OrderStatus aliceFirstOrderStatus = aliceAccount.getOrders().get(aliceFirstOrderId).status();
        OrderStatus aliceSecondOrderStatus = aliceAccount.getOrders().get(aliceSecondOrderId).status();
        OrderStatus aliceThirdOrderStatus = aliceAccount.getOrders().get(aliceThirdOrderId).status();

        TreeMap<Double, Queue<Long>> aaplBids = orderService.getOrderBook("AAPL").getBids();
        TreeMap<Double, Queue<Long>> aaplAsks = orderService.getOrderBook("AAPL").getAsks();
        TreeMap<Double, Queue<Long>> metaBids = orderService.getOrderBook("META").getBids();
        TreeMap<Double, Queue<Long>> metaAsks = orderService.getOrderBook("META").getAsks();
        int metaTradeCount = orderService.getAllTrades("META").size();

        assertEquals(1, orderService.getAllTrades("AAPL").size());
        assertEquals(0, aaplBids.size());
        assertEquals(1, aaplAsks.size());
        assertEquals(OrderStatus.FILLED, aliceFirstOrderStatus);
        assertEquals(OrderStatus.FILLED, aliceSecondOrderStatus);

        // SELL $4 arrives first: matches BUY $5, then SELL $3 matches BUY $3
        boolean metaSellFourFirst = metaTradeCount == 2
                && metaBids.isEmpty()
                && metaAsks.isEmpty()
                && aliceThirdOrderStatus == OrderStatus.FILLED;
        // SELL $3 arrives first: matches BUY $5; remaining BUY $3 does not cross SELL $4
        boolean metaSellThreeFirst = metaTradeCount == 1
                && metaBids.size() == 1 && metaBids.containsKey(3.0)
                && metaAsks.size() == 1 && metaAsks.containsKey(4.0)
                && aliceThirdOrderStatus == OrderStatus.PENDING;
        assertTrue(metaSellFourFirst || metaSellThreeFirst);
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
            orderService.cancelOrder(aliceAccount.getAccountId(), "AAPL", alicePlacedOrder.order().orderId());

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
        double balance = cancelWon ? 10000 : 9950;
        assertEquals(balance, orderService.getCashBalance(aliceAccount.getAccountId()));
    }

    @Test
    void depositVersusCreate() throws InterruptedException {
        ApplicationEventPublisher events = event -> {};
        Account aliceAccount = new Account("Alice");

        Map<Long, Account> accountMap = new HashMap<>();
        accountMap.put(aliceAccount.getAccountId(), aliceAccount);

        MatchingEngine matchingEngine = new MatchingEngine(events);
        OrderService orderService = new OrderService(accountMap, matchingEngine, events);
        double orderBidPrice = 10;

        Thread depositThread = new Thread(() -> {
           orderService.deposit(aliceAccount.getAccountId(), 10000);
        });

        Thread createOrderThread = new Thread(() -> {
            orderService.createOrder(aliceAccount.getAccountId(), "AAPL",
                    OrderSide.BUY, 5, orderBidPrice);
        });

        depositThread.start();
        createOrderThread.start();
        depositThread.join();
        createOrderThread.join();

        boolean createWon = !orderService.getOrders(aliceAccount.getAccountId()).isEmpty();
        double cash = orderService.getCashBalance(aliceAccount.getAccountId());

        boolean depositFirst = createWon && cash == 9950;
        boolean createFirst  = !createWon && cash == 10000;
        assertTrue(depositFirst || createFirst);
    }
}
