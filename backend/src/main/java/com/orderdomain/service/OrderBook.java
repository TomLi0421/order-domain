package com.orderdomain.service;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.model.Order;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;
import java.util.UUID;

public class OrderBook {
    private final String symbol;
    // Price -> Queue<UUID> (Order ids)
    private final TreeMap<Double, Queue<UUID>> bids;
    private final TreeMap<Double, Queue<UUID>> asks;

    public OrderBook(String symbol) {
        this.symbol = symbol;
        this.bids = new TreeMap<>(Comparator.reverseOrder());
        this.asks = new TreeMap<>();
    }

    public TreeMap<Double, Queue<UUID>> getBids() {
        return bids;
    }

    public TreeMap<Double, Queue<UUID>> getAsks() {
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

    private void appendLevels(StringBuilder out, Map<Double, Queue<UUID>> levels) {
        if (levels.isEmpty()) {
            out.append("  (empty)\n");
            return;
        }
        for (Map.Entry<Double, Queue<UUID>> level : levels.entrySet()) {
            out.append(String.format("  $%.2f | orders: %s%n", level.getKey(), level.getValue()));
        }
    }

    public void enqueueOrder(Order order) {
        TreeMap<Double, Queue<UUID>> book = order.side().equals(OrderSide.BUY) ? bids : asks;
        book.computeIfAbsent(order.price(), price -> new ArrayDeque<>())
                .add(order.orderId());
    }

    public boolean dequeueOrder(Order order) {
        TreeMap<Double, Queue<UUID>> book = order.side().equals(OrderSide.BUY) ? bids : asks;

        if (!book.containsKey(order.price())) return false;

        Queue<UUID> orderQueue = book.get(order.price());

        if (!orderQueue.contains(order.orderId())) return false;

        orderQueue.remove(order.orderId());
        if (orderQueue.isEmpty()) book.remove(order.price());

        return true;
    }

    public OrderBook snapshot() {
        OrderBook copy = new OrderBook(this.symbol);
        copy.bids.clear();
        copy.asks.clear();

        for (Map.Entry<Double, Queue<UUID>> e : bids.entrySet()) {
            copy.bids.put(e.getKey(), new ArrayDeque<>(e.getValue()));
        }
        for (Map.Entry<Double, Queue<UUID>> e : asks.entrySet()) {
            copy.asks.put(e.getKey(), new ArrayDeque<>(e.getValue()));
        }
        return copy;
    }
}
