package com.orderdomain.service;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;
import com.orderdomain.model.Order;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.TreeMap;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderBookTest {

    private static final UUID ACCOUNT_ID = UUID.randomUUID();

    @Test
    void emptyOrderBook() {
        OrderBook orderBook = new OrderBook("VOO");

        assertTrue(orderBook.getBids().isEmpty());
        assertTrue(orderBook.getAsks().isEmpty());
    }

    @Test
    void addBidOrderToBook() {
        OrderBook orderBook = new OrderBook("VOO");
        Order order = new Order(UUID.randomUUID(), ACCOUNT_ID, "VOO", OrderSide.BUY, 10, 300, OrderStatus.PENDING, OffsetDateTime.now());

        orderBook.enqueueOrder(order);

        TreeMap<Double, Queue<UUID>> bidOrders = orderBook.getBids();
        TreeMap<Double, Queue<UUID>> askOrders = orderBook.getAsks();
        Queue<UUID> bidQueue = bidOrders.get(order.price());
        assertEquals(300, bidOrders.ceilingKey(order.price()));
        assertTrue(bidQueue.contains(order.orderId()));
        assertTrue(askOrders.isEmpty());
    }

    @Test
    void addAskOrderToBook() {
        OrderBook orderBook = new OrderBook("VOO");
        Order order = new Order(UUID.randomUUID(), ACCOUNT_ID, "VOO", OrderSide.SELL, 5, 350, OrderStatus.PENDING, OffsetDateTime.now());

        orderBook.enqueueOrder(order);

        TreeMap<Double, Queue<UUID>> bidOrders = orderBook.getBids();
        TreeMap<Double, Queue<UUID>> askOrders = orderBook.getAsks();
        Queue<UUID> askQueue = askOrders.get(order.price());
        assertEquals(350, askOrders.ceilingKey(order.price()));
        assertTrue(askQueue.contains(order.orderId()));
        assertTrue(bidOrders.isEmpty());
    }

    @Test
    void addSamePriceBidOrdersToBook() {
        OrderBook orderBook = new OrderBook("VOO");
        double bidPrice = 300;

        Order firstOrder = new Order(UUID.randomUUID(), ACCOUNT_ID, "VOO", OrderSide.BUY, 5, bidPrice, OrderStatus.PENDING, OffsetDateTime.now());
        Order secondOrder = new Order(UUID.randomUUID(), ACCOUNT_ID, "VOO", OrderSide.BUY, 10, bidPrice, OrderStatus.PENDING, OffsetDateTime.now());
        Order thirdOrder = new Order(UUID.randomUUID(), ACCOUNT_ID, "VOO", OrderSide.BUY, 15, bidPrice, OrderStatus.PENDING, OffsetDateTime.now());

        orderBook.enqueueOrder(firstOrder);
        orderBook.enqueueOrder(secondOrder);
        orderBook.enqueueOrder(thirdOrder);

        List<UUID> ids = new ArrayList<>(orderBook.getBids().get(bidPrice));

        assertEquals(List.of(firstOrder.orderId(), secondOrder.orderId(), thirdOrder.orderId()), ids);
    }

    @Test
    void addDifferentPriceBidOrdersToBook() {
        OrderBook orderBook = new OrderBook("VOO");

        Order firstOrder = new Order(UUID.randomUUID(), ACCOUNT_ID, "VOO", OrderSide.BUY, 5, 1000, OrderStatus.PENDING, OffsetDateTime.now());
        Order secondOrder = new Order(UUID.randomUUID(), ACCOUNT_ID, "VOO", OrderSide.BUY, 10, 200, OrderStatus.PENDING, OffsetDateTime.now());
        Order thirdOrder = new Order(UUID.randomUUID(), ACCOUNT_ID, "VOO", OrderSide.BUY, 15, 500, OrderStatus.PENDING, OffsetDateTime.now());

        orderBook.enqueueOrder(firstOrder);
        orderBook.enqueueOrder(secondOrder);
        orderBook.enqueueOrder(thirdOrder);

        TreeMap<Double, Queue<UUID>> bidOrders = orderBook.getBids();

        assertEquals(1000, bidOrders.firstKey());
        assertEquals(200, bidOrders.lastKey());
    }

    @Test
    void addDifferentPriceAskOrdersToBook() {
        OrderBook orderBook = new OrderBook("VOO");

        Order firstOrder = new Order(UUID.randomUUID(), ACCOUNT_ID, "VOO", OrderSide.SELL, 5, 1000, OrderStatus.PENDING, OffsetDateTime.now());
        Order secondOrder = new Order(UUID.randomUUID(), ACCOUNT_ID, "VOO", OrderSide.SELL, 10, 200, OrderStatus.PENDING, OffsetDateTime.now());
        Order thirdOrder = new Order(UUID.randomUUID(), ACCOUNT_ID, "VOO", OrderSide.SELL, 15, 500, OrderStatus.PENDING, OffsetDateTime.now());

        orderBook.enqueueOrder(firstOrder);
        orderBook.enqueueOrder(secondOrder);
        orderBook.enqueueOrder(thirdOrder);

        TreeMap<Double, Queue<UUID>> askOrders = orderBook.getAsks();

        assertEquals(200, askOrders.firstKey());
        assertEquals(1000, askOrders.lastKey());
    }

    @Test
    void cancelSameBidPriceOrder() {
        OrderBook orderBook = new OrderBook("VOO");
        double bidPrice = 300;

        Order firstOrder = new Order(UUID.randomUUID(), ACCOUNT_ID, "VOO", OrderSide.BUY, 5, bidPrice, OrderStatus.PENDING, OffsetDateTime.now());
        Order secondOrder = new Order(UUID.randomUUID(), ACCOUNT_ID, "VOO", OrderSide.BUY, 10, bidPrice, OrderStatus.PENDING, OffsetDateTime.now());
        Order thirdOrder = new Order(UUID.randomUUID(), ACCOUNT_ID, "VOO", OrderSide.BUY, 15, bidPrice, OrderStatus.PENDING, OffsetDateTime.now());

        orderBook.enqueueOrder(firstOrder);
        orderBook.enqueueOrder(secondOrder);
        orderBook.enqueueOrder(thirdOrder);

        assertTrue(orderBook.dequeueOrder(secondOrder));

        TreeMap<Double, Queue<UUID>> bidOrders = orderBook.getBids();
        assertTrue(bidOrders.containsKey(bidPrice));

        List<UUID> ids = new ArrayList<>(bidOrders.get(bidPrice));
        assertEquals(List.of(firstOrder.orderId(), thirdOrder.orderId()), ids);
        assertFalse(ids.contains(secondOrder.orderId()));
    }

    @Test
    void cancelAskOrders() {
        OrderBook orderBook = new OrderBook("VOO");
        Order order = new Order(UUID.randomUUID(), ACCOUNT_ID, "VOO", OrderSide.SELL, 5, 1000, OrderStatus.PENDING, OffsetDateTime.now());

        orderBook.enqueueOrder(order);
        assertTrue(orderBook.dequeueOrder(order));

        assertFalse(orderBook.getAsks().containsKey(1000.0));
    }

    @Test
    void cancelSameOrders() {
        OrderBook orderBook = new OrderBook("VOO");
        Order order = new Order(UUID.randomUUID(), ACCOUNT_ID, "VOO", OrderSide.BUY, 5, 300, OrderStatus.PENDING, OffsetDateTime.now());

        orderBook.enqueueOrder(order);

        assertTrue(orderBook.dequeueOrder(order));
        assertFalse(orderBook.getBids().containsKey(300.0));
        assertTrue(orderBook.getBids().isEmpty());

        assertFalse(orderBook.dequeueOrder(order));
        assertTrue(orderBook.getBids().isEmpty());
        assertTrue(orderBook.getAsks().isEmpty());
    }

    @Test
    void cancelNotExistingBidOrder() {
        OrderBook orderBook = new OrderBook("VOO");
        Order order = new Order(UUID.randomUUID(), ACCOUNT_ID, "VOO", OrderSide.BUY, 5, 1000, OrderStatus.PENDING, OffsetDateTime.now());

        orderBook.dequeueOrder(order);

        TreeMap<Double, Queue<UUID>> bidOrders = orderBook.getBids();
        TreeMap<Double, Queue<UUID>> askOrders = orderBook.getAsks();

        assertTrue(bidOrders.isEmpty());
        assertTrue(askOrders.isEmpty());
    }
}
