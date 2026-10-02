package com.orderdomain.service;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.model.Order;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

class OrderBookTest {

    @Test
    void emptyOrderBook() {
        OrderBook orderBook = new OrderBook("VOO");

        assertTrue(orderBook.getBids().isEmpty());
        assertTrue(orderBook.getAsks().isEmpty());
    }

    @Test
    void addBidOrderToBook() {
        OrderBook orderBook = new OrderBook("VOO");
        Order order = new Order(1001, "VOO", OrderSide.BUY,
                10, 300, System.currentTimeMillis());

        orderBook.enqueueOrder(order);

        TreeMap<Double, Queue<Long>> bidOrders = orderBook.getBids();
        TreeMap<Double, Queue<Long>> askOrders = orderBook.getAsks();
        Queue<Long> bidQueue = bidOrders.get(order.price());
        assertEquals(300, bidOrders.ceilingKey(order.price()));
        assertTrue(bidQueue.contains(order.orderId()));
        assertTrue(askOrders.isEmpty());
    }

    @Test
    void addAskOrderToBook() {
        OrderBook orderBook = new OrderBook("VOO");
        Order order = new Order(1001, "VOO", OrderSide.SELL,
                5, 350, System.currentTimeMillis());

        orderBook.enqueueOrder(order);

        TreeMap<Double, Queue<Long>> bidOrders = orderBook.getBids();
        TreeMap<Double, Queue<Long>> askOrders = orderBook.getAsks();
        Queue<Long> askQueue = askOrders.get(order.price());
        assertEquals(350, askOrders.ceilingKey(order.price()));
        assertTrue(askQueue.contains(order.orderId()));
        assertTrue(bidOrders.isEmpty());
    }

    @Test
    void addSamePriceBidOrdersToBook() {
        OrderBook orderBook = new OrderBook("VOO");
        double bidPrice = 300;

        Order firstOrder = new Order(1001, "VOO", OrderSide.BUY,
                5, bidPrice, System.currentTimeMillis());
        Order secondOrder = new Order(1001, "VOO", OrderSide.BUY,
                10, bidPrice, System.currentTimeMillis());
        Order thirdOrder = new Order(1001, "VOO", OrderSide.BUY,
                15, bidPrice, System.currentTimeMillis());

        orderBook.enqueueOrder(firstOrder);
        orderBook.enqueueOrder(secondOrder);
        orderBook.enqueueOrder(thirdOrder);

        TreeMap<Double, Queue<Long>> bidOrders = orderBook.getBids();
        Queue<Long> bidQueue = bidOrders.get(bidPrice);

        // Check is it FIFO
        assertEquals(firstOrder.orderId(), bidQueue.poll());
        assertEquals(secondOrder.orderId(), bidQueue.poll());
        assertEquals(thirdOrder.orderId(), bidQueue.poll());
    }

    @Test
    void addDifferentPriceBidOrdersToBook() {
        OrderBook orderBook = new OrderBook("VOO");

        Order firstOrder = new Order(1001, "VOO", OrderSide.BUY,
                5, 1000, System.currentTimeMillis());
        Order secondOrder = new Order(1001, "VOO", OrderSide.BUY,
                10, 200, System.currentTimeMillis());
        Order thirdOrder = new Order(1001, "VOO", OrderSide.BUY,
                15, 500, System.currentTimeMillis());

        orderBook.enqueueOrder(firstOrder);
        orderBook.enqueueOrder(secondOrder);
        orderBook.enqueueOrder(thirdOrder);

        TreeMap<Double, Queue<Long>> bidOrders = orderBook.getBids();

        assertEquals(1000, bidOrders.firstKey());
        assertEquals(200, bidOrders.lastKey());
    }

    @Test
    void addDifferentPriceAskOrdersToBook() {
        OrderBook orderBook = new OrderBook("VOO");

        Order firstOrder = new Order(1001, "VOO", OrderSide.SELL,
                5, 1000, System.currentTimeMillis());
        Order secondOrder = new Order(1001, "VOO", OrderSide.SELL,
                10, 200, System.currentTimeMillis());
        Order thirdOrder = new Order(1001, "VOO", OrderSide.SELL,
                15, 500, System.currentTimeMillis());

        orderBook.enqueueOrder(firstOrder);
        orderBook.enqueueOrder(secondOrder);
        orderBook.enqueueOrder(thirdOrder);

        TreeMap<Double, Queue<Long>> askOrders = orderBook.getAsks();

        assertEquals(200, askOrders.firstKey());
        assertEquals(1000, askOrders.lastKey());
    }

    @Test
    void cancelSameBidPriceOrder() {
        OrderBook orderBook = new OrderBook("VOO");
        double bidPrice = 300;

        Order firstOrder = new Order(1001, "VOO", OrderSide.BUY,
                5, bidPrice, System.currentTimeMillis());
        Order secondOrder = new Order(1001, "VOO", OrderSide.BUY,
                10, bidPrice, System.currentTimeMillis());
        Order thirdOrder = new Order(1001, "VOO", OrderSide.BUY,
                15, bidPrice, System.currentTimeMillis());

        orderBook.enqueueOrder(firstOrder);
        orderBook.enqueueOrder(secondOrder);
        orderBook.enqueueOrder(thirdOrder);

        assertTrue(orderBook.dequeueOrder(secondOrder));

        TreeMap<Double, Queue<Long>> bidOrders = orderBook.getBids();
        assertTrue(bidOrders.containsKey(bidPrice));

        List<Long> ids = new ArrayList<>(bidOrders.get(bidPrice));
        assertEquals(List.of(firstOrder.orderId(), thirdOrder.orderId()), ids);
        assertFalse(ids.contains(secondOrder.orderId()));
    }

    @Test
    void cancelAskOrders() {
        OrderBook orderBook = new OrderBook("VOO");
        Order order = new Order(1001, "VOO", OrderSide.BUY,
                5, 1000, System.currentTimeMillis());

        orderBook.enqueueOrder(order);
        assertTrue(orderBook.dequeueOrder(order));

        orderBook.dequeueOrder(order);

        TreeMap<Double, Queue<Long>> askOrders = orderBook.getAsks();
        assertFalse(askOrders.containsKey(1000.0));
        assertTrue(askOrders.isEmpty());
    }

    @Test
    void cancelSameOrders() {
        OrderBook orderBook = new OrderBook("VOO");
        Order order = new Order(1001, "VOO", OrderSide.BUY,
                5, 300, System.currentTimeMillis());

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
        Order order = new Order(1001, "VOO", OrderSide.BUY,
                5, 1000, System.currentTimeMillis());

        orderBook.dequeueOrder(order);

        TreeMap<Double, Queue<Long>> bidOrders = orderBook.getBids();
        TreeMap<Double, Queue<Long>> askOrders = orderBook.getAsks();

        assertTrue(bidOrders.isEmpty());
        assertTrue(askOrders.isEmpty());
    }
}