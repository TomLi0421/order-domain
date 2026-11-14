package com.orderdomain.service;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.event.OrderAcceptedEvent;
import com.orderdomain.event.OrderCancelledEvent;
import com.orderdomain.model.Account;
import com.orderdomain.model.Order;
import com.orderdomain.model.Trade;
import org.springframework.context.ApplicationEventPublisher;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderService {
    private final ApplicationEventPublisher eventPublisher;

    // The account list should only have one buyer and one seller
    private Map<Long, Account> accountMap;
    private Map<String, OrderBook> orderBookMap; // Symbol -> OrderBook
    private MatchingEngine matchingEngine;

    public OrderService(Map<Long, Account> accountMap, MatchingEngine matchingEngine,
                        ApplicationEventPublisher eventPublisher) {
        this.accountMap = accountMap;
        this.orderBookMap = new HashMap<>();
        this.matchingEngine = matchingEngine;
        this.eventPublisher = eventPublisher;
    }

    public synchronized Map<Long, Account> getAccountMap() {
        return accountMap;
    }

    public synchronized Account account(long accountId) {
        return accountMap.get(accountId);
    }

    public synchronized boolean switchAccount(long accountId) {
        return accountMap.containsKey(accountId);
    }

    public synchronized boolean deposit(long accountId, double amount) {
        Account account = accountMap.get(accountId);
        if (account == null || amount <= 0) return false;
        account.deposit(amount);
        return true;
    }

    public synchronized PlacedOrder createOrder(long accountId, String symbol, OrderSide side, int qty, double price) {
        Account account = accountMap.get(accountId);
        if (account == null) return new PlacedOrder(List.of(), null);;

        Order order = account.createOrder(symbol, side, qty, price);
        if (order == null) return new PlacedOrder(List.of(), null);

        // Register order link with the account
        orderBookMap.computeIfAbsent(symbol, s -> new OrderBook(s)).enqueueOrder(order);
        matchingEngine.getOrderMap().put(order.orderId(), order);

        eventPublisher.publishEvent(new OrderAcceptedEvent(order.orderId(), order.accountId(), order.symbol(),
                order.side(), order.quantity(), order.price(),
                order.status(), order.timestamp()));

        // Do the auto matching
        List<Trade> trades = match(order.symbol());

        return new PlacedOrder(trades, order);
    }

    public synchronized Order cancelOrder(long accountId, long orderId) {
        Account account = accountMap.get(accountId);
        if (account == null) return null;

        Order order = account.cancelOrder(orderId);
        if (order == null) return null;

        OrderBook orderBook = orderBookMap.get(order.symbol());
        if (orderBook == null) return null;

        boolean removed = orderBook.dequeueOrder(order);
        if (!removed) return null;

        // clean up empty book
        if (orderBook.getBids().isEmpty() && orderBook.getAsks().isEmpty()) {
            orderBookMap.remove(order.symbol());
        }

        eventPublisher.publishEvent(new OrderCancelledEvent(order.orderId(), order.accountId()));
        return order;
    }

    public synchronized List<Trade> match(String symbol) {
        OrderBook orderBook = orderBookMap.get(symbol);
        if (orderBook == null) return List.of();

        List<Trade> produced = new ArrayList<>();
        while (matchingEngine.match(orderBook, accountMap)) {
            Trade trade = matchingEngine.getTrades().getLast();
            produced.add(trade);
        }

        return produced;
    }

    public synchronized OrderBook getOrderBook(String symbol) {
        OrderBook book = orderBookMap.get(symbol);
        if (book == null) return null;
        return book.snapshot();
    }

    public synchronized List<Trade> getAllTrades() {
        return matchingEngine.allTradeSnapshot();
    }

    public synchronized List<Trade> getAllTrades(String symbol) {
        return matchingEngine.getTrades()
                .stream()
                .filter(trade -> trade.symbol().equals(symbol))
                .toList();
    }
}
