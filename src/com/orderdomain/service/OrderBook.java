package com.orderdomain.service;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.model.Order;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;

public class OrderBook {
    private String symbol;
    private TreeMap<Double, Queue<Long>> bids;
    private TreeMap<Double, Queue<Long>> asks;

    public OrderBook(String symbol) {
        this.symbol = symbol;
        this.bids = new TreeMap<>(Comparator.reverseOrder());
        this.asks = new TreeMap<>();
    }

    public TreeMap<Double, Queue<Long>> getBids() {
        return bids;
    }

    public TreeMap<Double, Queue<Long>> getAsks() {
        return asks;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        out.append("=== ").append(symbol).append(" ORDER BOOK ===\n");
        out.append("ASKS\n");
        appendLevels(out, asks.descendingMap());
        out.append("BIDS\n");
        appendLevels(out, bids);
        return out.toString().stripTrailing();
    }

    private void appendLevels(StringBuilder out, Map<Double, Queue<Long>> levels) {
        if (levels.isEmpty()) {
            out.append("  (empty)\n");
            return;
        }
        for (Map.Entry<Double, Queue<Long>> level : levels.entrySet()) {
            out.append(String.format("  $%.2f | orders: %s%n", level.getKey(), level.getValue()));
        }
    }

    public void enqueueOrder(Order order) {
        TreeMap<Double, Queue<Long>> book = order.side().equals(OrderSide.BUY) ? bids : asks;
        book.computeIfAbsent(order.price(), price -> new ArrayDeque<>())
                .add(order.orderId());

        System.out.printf(
                "SUCCESS: Order #%d enqueued on %s %s book @ $%.2f%n",
                order.orderId(), order.symbol(), order.side(), order.price());
    }

    public void dequeueOrder(Order order) {
        TreeMap<Double, Queue<Long>> book = order.side().equals(OrderSide.BUY) ? bids : asks;

        if (!book.containsKey(order.price())) {
            System.out.printf("ERROR: Order #%d is not on the %s %s book @ $%.2f%n",
                    order.orderId(), order.symbol(), order.side(), order.price());
            return;
        }

        Queue<Long> orderQueue = book.get(order.price());

        if (!orderQueue.contains(order.orderId())) {
            System.out.printf("ERROR: Order #%d is not on the %s %s book @ $%.2f%n",
                    order.orderId(), order.symbol(), order.side(), order.price());
            return;
        }

        orderQueue.remove(order.orderId());
        if (orderQueue.isEmpty()) {
            book.remove(order.price());
            System.out.printf("SUCCESS: Price $%.2f removed from the %s %s book.%n",
                    order.price(), order.symbol(), order.side());
        }
    }
}
