package com.orderdomain.service;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.event.OrderAcceptedEvent;
import com.orderdomain.event.OrderCancelledEvent;
import com.orderdomain.model.Account;
import com.orderdomain.model.Order;
import com.orderdomain.model.Trade;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderService {

    private final ApplicationEventPublisher eventPublisher;

    // The account list should only have one buyer and one seller
    private final Map<Long, Account> accountMap;
    private final Map<String, OrderBook> orderBookMap; // Symbol -> OrderBook
    private final MatchingEngine matchingEngine;
    private final Map<String, Object> symbolLockMap = new ConcurrentHashMap<>();
    private final Map<Long, Object> accountLockMap = new ConcurrentHashMap<>();

    public OrderService(Map<Long, Account> accountMap, MatchingEngine matchingEngine,
                        ApplicationEventPublisher eventPublisher) {
        this.accountMap = accountMap;
        this.orderBookMap = new ConcurrentHashMap<>();
        this.matchingEngine = matchingEngine;
        this.eventPublisher = eventPublisher;
    }

    public synchronized Map<Long, Account> getAccountMap() {
        return Map.copyOf(accountMap);
    }

    public Account account(long accountId) {
        // Avoid doing the deposit and get the cash balance at the same time
        Object accountIdLock = accountLockMap.computeIfAbsent(accountId, k -> new Object());

        synchronized(accountIdLock) {
            return accountMap.get(accountId);
        }
    }

    public double getCashBalance(long accountId) {
        Object accountIdLock = accountLockMap.computeIfAbsent(accountId, k -> new Object());
        synchronized(accountIdLock) {
            Account account = accountMap.get(accountId);
            if (account == null) return -1;
            return account.getCashBalance();
        }
    }

    public double getReservedBalance(long accountId) {
        Object accountIdLock = accountLockMap.computeIfAbsent(accountId, k -> new Object());
        synchronized(accountIdLock) {
            Account account = accountMap.get(accountId);
            if (account == null) return -1;
            return account.getReservedBalance();
        }
    }

    public Map<Long, Order> getOrders(long accountId) {
        Object accountIdLock = accountLockMap.computeIfAbsent(accountId, k -> new Object());
        synchronized(accountIdLock) {
            Account account = accountMap.get(accountId);
            if (account == null) return Map.of();
            return Map.copyOf(account.getOrders());
        }
    }

    public boolean switchAccount(long accountId) {
        return accountMap.containsKey(accountId);
    }

    public boolean deposit(long accountId, double amount) {
        // Could be doing the deposit at the same time
        Object accountIdLock = accountLockMap.computeIfAbsent(accountId, k -> new Object());

        synchronized (accountIdLock) {
            Account account = accountMap.get(accountId);
            if (account == null || amount <= 0) return false;
            account.deposit(amount);
            return true;
        }
    }

    public PlacedOrder createOrder(long accountId, String symbol, OrderSide side, int qty, double price) {
        // Avoid one symbol creating order blocking another symbol
        Object symbolLock = symbolLockMap.computeIfAbsent(symbol, k -> new Object());
        Object accountLock = accountLockMap.computeIfAbsent(accountId, k -> new Object());

        synchronized(symbolLock) {
            Account account = accountMap.get(accountId);
            if (account == null) return new PlacedOrder(List.of(), null);

            Order order;
            synchronized(accountLock) {
                order = account.createOrder(symbol, side, qty, price);
                if (order == null) return new PlacedOrder(List.of(), null);

                // Register order link with the account
                orderBookMap.computeIfAbsent(symbol, OrderBook::new).enqueueOrder(order);
                matchingEngine.getOrderMap().put(order.orderId(), order);
            }

            eventPublisher.publishEvent(new OrderAcceptedEvent(order.orderId(), order.accountId(), order.symbol(),
                    order.side(), order.quantity(), order.price(),
                    order.status(), order.timestamp()));

            // Do the auto matching
            List<Trade> trades = match(order.symbol());
            return new PlacedOrder(trades, order);
        }
    }

    public Order cancelOrder(long accountId, String symbol, long orderId) {
        Object symbolLock = symbolLockMap.computeIfAbsent(symbol, k -> new Object());
        Object accountLock = accountLockMap.computeIfAbsent(accountId, k -> new Object());

        synchronized (symbolLock) {
            Account account = accountMap.get(accountId);
            if (account == null) return null;

            synchronized(accountLock) {
                Order order = account.cancelOrder(orderId);
                if (order == null) return order;

                OrderBook orderBook = orderBookMap.get(order.symbol());
                if (orderBook == null) return order;

                boolean removed = orderBook.dequeueOrder(order);
                if (!removed) return order;

                // clean up empty book
                if (orderBook.getBids().isEmpty() && orderBook.getAsks().isEmpty()) {
                    orderBookMap.remove(order.symbol());
                }

                eventPublisher.publishEvent(new OrderCancelledEvent(order.orderId(), order.accountId()));
                return order;
            }
        }
    }

    public List<Trade> match(String symbol) {
        Object symbolLock = symbolLockMap.computeIfAbsent(symbol, k -> new Object());

        synchronized (symbolLock) {
            OrderBook orderBook = orderBookMap.get(symbol);
            if (orderBook == null) return List.of();

            List<Trade> produced = new ArrayList<>();
            Trade trade;
            while ((trade = matchingEngine.match(orderBook, accountMap, accountLockMap)) != null) {
                produced.add(trade);
            }

            return produced;
        }
    }

    public OrderBook getOrderBook(String symbol) {
        Object symbolLock = symbolLockMap.computeIfAbsent(symbol, k -> new Object());

        synchronized (symbolLock) {
            OrderBook book = orderBookMap.get(symbol);
            if (book == null) return new OrderBook(symbol);
            return book.snapshot();
        }
    }

    public List<Trade> getAllTrades() {
        return matchingEngine.getTradesSnapshot();
    }

    public List<Trade> getAllTrades(String symbol) {
        return matchingEngine.getTradesSnapshot()
                .stream()
                .filter(trade -> trade.symbol().equals(symbol))
                .toList();
    }
}
