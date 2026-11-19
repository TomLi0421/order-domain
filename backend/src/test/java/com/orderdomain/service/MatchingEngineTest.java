package com.orderdomain.service;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;
import com.orderdomain.model.Account;
import com.orderdomain.model.Order;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;

class MatchingEngineTest {

    @Test
    void matchingEmptyOrderBook() {
        final Map<Long, Object> accountLockMap = new ConcurrentHashMap<>();
        ApplicationEventPublisher events = event -> {};
        Account aliceAccount = new Account("Alice");
        Account bobAccount = new Account("Bob");

        Map<Long, Account> accountMap = new HashMap<>();
        accountMap.put(aliceAccount.getAccountId(), aliceAccount);
        accountMap.put(bobAccount.getAccountId(), bobAccount);

        OrderBook orderBook = new OrderBook("VOO");
        MatchingEngine matchingEngine = new MatchingEngine(events);

        assertNull(matchingEngine.match(orderBook, accountMap, accountLockMap));
    }

    @Test
    void matchingUncrossOrderBook() {
        final Map<Long, Object> accountLockMap = new ConcurrentHashMap<>();
        ApplicationEventPublisher events = event -> {};
        Account aliceAccount = new Account("Alice");
        Account bobAccount = new Account("Bob");

        Map<Long, Account> accountMap = new HashMap<>();
        accountMap.put(aliceAccount.getAccountId(), aliceAccount);
        accountMap.put(bobAccount.getAccountId(), bobAccount);

        aliceAccount.deposit(10000.0);

        String symbol = "VOO";
        int qty = 5;
        OrderBook orderBook = new OrderBook(symbol);
        Order aliceOrder = aliceAccount.createOrder(symbol, OrderSide.BUY, qty, 1000.0);
        Order bobOrder = bobAccount.createOrder(symbol, OrderSide.SELL, qty, 1001.0);

        orderBook.enqueueOrder(aliceOrder);
        orderBook.enqueueOrder(bobOrder);

        MatchingEngine matchingEngine = new MatchingEngine(events);

        assertNull(matchingEngine.match(orderBook, accountMap, accountLockMap));
        assertEquals(OrderStatus.PENDING, aliceOrder.status());
        assertEquals(OrderStatus.PENDING, bobOrder.status());
        assertEquals(5000.0, aliceAccount.getReservedBalance());
    }

    @Test
    void matchingRestingAsk() {
        final Map<Long, Object> accountLockMap = new ConcurrentHashMap<>();
        ApplicationEventPublisher events = event -> {};
        Account aliceAccount = new Account("Alice");
        Account bobAccount = new Account("Bob");

        Map<Long, Account> accountMap = new HashMap<>();
        accountMap.put(aliceAccount.getAccountId(), aliceAccount);
        accountMap.put(bobAccount.getAccountId(), bobAccount);

        MatchingEngine matchingEngine = new MatchingEngine(events);

        aliceAccount.deposit(10000.0);

        String symbol = "VOO";
        int qty = 5;
        OrderBook orderBook = new OrderBook(symbol);
        Order bobOrder = bobAccount.createOrder(symbol, OrderSide.SELL, qty, 990.0);
        matchingEngine.getOrderMap().put(bobOrder.orderId(), bobOrder);
        orderBook.enqueueOrder(bobOrder);

        Order aliceOrder = aliceAccount.createOrder(symbol, OrderSide.BUY, qty, 1000.0);
        matchingEngine.getOrderMap().put(aliceOrder.orderId(), aliceOrder);
        orderBook.enqueueOrder(aliceOrder);

        TreeMap<Double, Queue<Long>> bidOrders = orderBook.getBids();
        TreeMap<Double, Queue<Long>> askOrders = orderBook.getAsks();

        assertNotNull(matchingEngine.match(orderBook, accountMap, accountLockMap));
        assertTrue(bidOrders.isEmpty());
        assertTrue(askOrders.isEmpty());
        assertEquals(OrderStatus.FILLED, aliceAccount.findOrder(aliceOrder.orderId()).status());
        assertEquals(OrderStatus.FILLED, bobAccount.findOrder(bobOrder.orderId()).status());
        assertEquals(0, aliceAccount.getReservedBalance());
        assertEquals(5050, aliceAccount.getCashBalance());
        assertEquals(4950, bobAccount.getCashBalance());
    }

    @Test
    void matchingRestingBid() {
        final Map<Long, Object> accountLockMap = new ConcurrentHashMap<>();
        ApplicationEventPublisher events = event -> {};
        Account aliceAccount = new Account("Alice");
        Account bobAccount = new Account("Bob");

        Map<Long, Account> accountMap = new HashMap<>();
        accountMap.put(aliceAccount.getAccountId(), aliceAccount);
        accountMap.put(bobAccount.getAccountId(), bobAccount);

        MatchingEngine matchingEngine = new MatchingEngine(events);

        aliceAccount.deposit(10000.0);

        String symbol = "VOO";
        int qty = 5;
        OrderBook orderBook = new OrderBook(symbol);
        Order aliceOrder = aliceAccount.createOrder(symbol, OrderSide.BUY, qty, 1000.0);
        matchingEngine.getOrderMap().put(aliceOrder.orderId(), aliceOrder);
        orderBook.enqueueOrder(aliceOrder);

        Order bobOrder = bobAccount.createOrder(symbol, OrderSide.SELL, qty, 990.0);
        matchingEngine.getOrderMap().put(bobOrder.orderId(), bobOrder);
        orderBook.enqueueOrder(bobOrder);

        TreeMap<Double, Queue<Long>> bidOrders = orderBook.getBids();
        TreeMap<Double, Queue<Long>> askOrders = orderBook.getAsks();

        assertNotNull(matchingEngine.match(orderBook, accountMap, accountLockMap));
        assertTrue(bidOrders.isEmpty());
        assertTrue(askOrders.isEmpty());
        assertEquals(OrderStatus.FILLED, aliceAccount.findOrder(aliceOrder.orderId()).status());
        assertEquals(OrderStatus.FILLED, bobAccount.findOrder(bobOrder.orderId()).status());
        assertEquals(0, aliceAccount.getReservedBalance());
        assertEquals(5000, aliceAccount.getCashBalance());
        assertEquals(5000, bobAccount.getCashBalance());
    }

    @Test
    void matchingImbalanceQty() {
        final Map<Long, Object> accountLockMap = new ConcurrentHashMap<>();
        ApplicationEventPublisher events = event -> {};
        Account aliceAccount = new Account("Alice");
        Account bobAccount = new Account("Bob");

        Map<Long, Account> accountMap = new HashMap<>();
        accountMap.put(aliceAccount.getAccountId(), aliceAccount);
        accountMap.put(bobAccount.getAccountId(), bobAccount);

        aliceAccount.deposit(10000.0);

        MatchingEngine matchingEngine = new MatchingEngine(events);

        String symbol = "VOO";
        OrderBook orderBook = new OrderBook(symbol);
        Order aliceOrder = aliceAccount.createOrder(symbol, OrderSide.BUY, 5, 1000.0);
        matchingEngine.getOrderMap().put(aliceOrder.orderId(), aliceOrder);
        orderBook.enqueueOrder(aliceOrder);

        Order bobOrder = bobAccount.createOrder(symbol, OrderSide.SELL, 4, 990.0);
        matchingEngine.getOrderMap().put(bobOrder.orderId(), bobOrder);
        orderBook.enqueueOrder(bobOrder);

        TreeMap<Double, Queue<Long>> bidOrders = orderBook.getBids();
        TreeMap<Double, Queue<Long>> askOrders = orderBook.getAsks();

        assertNull(matchingEngine.match(orderBook, accountMap, accountLockMap));
        assertFalse(bidOrders.isEmpty());
        assertFalse(askOrders.isEmpty());
        assertEquals(OrderStatus.PENDING, aliceAccount.findOrder(aliceOrder.orderId()).status());
        assertEquals(OrderStatus.PENDING, bobAccount.findOrder(bobOrder.orderId()).status());
        assertEquals(5000, aliceAccount.getReservedBalance());
    }

    @Test
    void matchingInFIFOOrdering() {
        final Map<Long, Object> accountLockMap = new ConcurrentHashMap<>();
        ApplicationEventPublisher events = event -> {};
        Account aliceAccount = new Account("Alice");
        Account bobAccount = new Account("Bob");

        Map<Long, Account> accountMap = new HashMap<>();
        accountMap.put(aliceAccount.getAccountId(), aliceAccount);
        accountMap.put(bobAccount.getAccountId(), bobAccount);

        MatchingEngine matchingEngine = new MatchingEngine(events);

        aliceAccount.deposit(10000.0);

        String symbol = "VOO";
        int qty = 5;
        OrderBook orderBook = new OrderBook(symbol);
        Order aliceFirstOrder = aliceAccount.createOrder(symbol, OrderSide.BUY, qty, 1000.0);
        Order aliceSecondOrder = aliceAccount.createOrder(symbol, OrderSide.BUY, qty, 1000.0);
        matchingEngine.getOrderMap().put(aliceFirstOrder.orderId(), aliceFirstOrder);
        matchingEngine.getOrderMap().put(aliceSecondOrder.orderId(), aliceSecondOrder);
        orderBook.enqueueOrder(aliceFirstOrder);
        orderBook.enqueueOrder(aliceSecondOrder);

        Order bobOrder = bobAccount.createOrder(symbol, OrderSide.SELL, qty, 990.0);
        matchingEngine.getOrderMap().put(bobOrder.orderId(), bobOrder);
        orderBook.enqueueOrder(bobOrder);

        TreeMap<Double, Queue<Long>> bidOrders = orderBook.getBids();
        TreeMap<Double, Queue<Long>> askOrders = orderBook.getAsks();

        Queue<Long> bidQueue = bidOrders.get(aliceSecondOrder.price());

        // Place bid order in same price, first order should be filled, second order still remain in the bid queue
        assertNotNull(matchingEngine.match(orderBook, accountMap, accountLockMap));
        assertFalse(bidOrders.isEmpty());
        assertTrue(askOrders.isEmpty());
        assertEquals(aliceSecondOrder.orderId(), bidQueue.peek());
        assertEquals(OrderStatus.FILLED, aliceAccount.findOrder(aliceFirstOrder.orderId()).status());
        assertEquals(OrderStatus.PENDING, aliceAccount.findOrder(aliceSecondOrder.orderId()).status());
        assertEquals(OrderStatus.FILLED, bobAccount.findOrder(bobOrder.orderId()).status());
        assertEquals(5000.0, aliceAccount.getReservedBalance());
    }

    @Test
    void matchingBestBid() {
        final Map<Long, Object> accountLockMap = new ConcurrentHashMap<>();
        ApplicationEventPublisher events = event -> {};
        Account aliceAccount = new Account("Alice");
        Account bobAccount = new Account("Bob");

        Map<Long, Account> accountMap = new HashMap<>();
        accountMap.put(aliceAccount.getAccountId(), aliceAccount);
        accountMap.put(bobAccount.getAccountId(), bobAccount);

        MatchingEngine matchingEngine = new MatchingEngine(events);

        aliceAccount.deposit(10000.0);

        String symbol = "VOO";
        int qty = 5;
        OrderBook orderBook = new OrderBook(symbol);
        Order aliceFirstOrder = aliceAccount.createOrder(symbol, OrderSide.BUY, qty, 1000.0);
        Order aliceSecondOrder = aliceAccount.createOrder(symbol, OrderSide.BUY, qty, 999.0);
        matchingEngine.getOrderMap().put(aliceFirstOrder.orderId(), aliceFirstOrder);
        matchingEngine.getOrderMap().put(aliceSecondOrder.orderId(), aliceSecondOrder);
        orderBook.enqueueOrder(aliceFirstOrder);
        orderBook.enqueueOrder(aliceSecondOrder);

        Order bobOrder = bobAccount.createOrder(symbol, OrderSide.SELL, qty, 990.0);
        matchingEngine.getOrderMap().put(bobOrder.orderId(), bobOrder);
        orderBook.enqueueOrder(bobOrder);

        TreeMap<Double, Queue<Long>> bidOrders = orderBook.getBids();
        TreeMap<Double, Queue<Long>> askOrders = orderBook.getAsks();

        assertNotNull(matchingEngine.match(orderBook, accountMap, accountLockMap));
        assertFalse(bidOrders.isEmpty());
        assertTrue(askOrders.isEmpty());
        assertTrue(bidOrders.containsKey(999.0));
        assertEquals(OrderStatus.FILLED, aliceAccount.findOrder(aliceFirstOrder.orderId()).status());
        assertEquals(OrderStatus.PENDING, aliceAccount.findOrder(aliceSecondOrder.orderId()).status());
        assertEquals(OrderStatus.FILLED, bobAccount.findOrder(bobOrder.orderId()).status());
        assertEquals(4995.0, aliceAccount.getReservedBalance());
    }
}