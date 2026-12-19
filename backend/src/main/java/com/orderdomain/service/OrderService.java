package com.orderdomain.service;

import com.orderdomain.dao.OrderDao;
import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;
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
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderService {

    private final ApplicationEventPublisher eventPublisher;
    private final AccountService accountService;
    private final OrderDao orderDao;
    private final Map<String, OrderBook> orderBookMap; // Symbol -> OrderBook
    private final MatchingEngine matchingEngine;
    private final Map<String, Object> symbolLockMap = new ConcurrentHashMap<>();
    private final Map<UUID, Object> accountLockMap = new ConcurrentHashMap<>();

    public OrderService(AccountService accountService, OrderDao orderDao, MatchingEngine matchingEngine,
                        ApplicationEventPublisher eventPublisher) {
        this.accountService = accountService;
        this.orderDao = orderDao;
        this.orderBookMap = new ConcurrentHashMap<>();
        this.matchingEngine = matchingEngine;
        this.eventPublisher = eventPublisher;
    }

    public PlacedOrder createOrder(UUID accountId, String symbol, OrderSide side, int qty, double price) {
        // Avoid one symbol creating order blocking another symbol
        Object symbolLock = symbolLockMap.computeIfAbsent(symbol, k -> new Object());
        Object accountLock = accountLockMap.computeIfAbsent(accountId, k -> new Object());

        synchronized(symbolLock) {
            Account account = accountService.getAccountById(accountId);
            if (account == null) return new PlacedOrder(List.of(), null);

            Order order;
            synchronized(accountLock) {
                double newCashBalance = account.getCashBalance();
                double newReservedBalance = account.getReservedBalance();

                if (side.equals(OrderSide.BUY)) {
                    double totalAmount = qty * price;
                    if (totalAmount > newCashBalance) {
                        return new PlacedOrder(List.of(), null);
                    }
                    newCashBalance -= totalAmount;
                    newReservedBalance += totalAmount;
                }

                order = orderDao.createOrder(accountId, symbol, side, qty, price, OrderStatus.PENDING,
                        newCashBalance, newReservedBalance)
                        .orElse(null);
                if (order == null) return new PlacedOrder(List.of(), null);

                // Reserve the amount and add the order to the map
                account.acceptOrder(order);

                // Register order link with the account
                orderBookMap.computeIfAbsent(symbol, OrderBook::new).enqueueOrder(order);
                matchingEngine.getOrderMap().put(order.orderId(), order);
            }

            eventPublisher.publishEvent(new OrderAcceptedEvent(order.orderId(), order.accountId(), order.symbol(),
                    order.side(), order.quantity(), order.price(),
                    order.status(), order.createdAt()));

            // Do the auto matching
            List<Trade> trades = match(order.symbol());
            return new PlacedOrder(trades, order);
        }
    }

    public Order cancelOrder(UUID accountId, String symbol, UUID orderId) {
        Object symbolLock = symbolLockMap.computeIfAbsent(symbol, k -> new Object());
        Object accountLock = accountLockMap.computeIfAbsent(accountId, k -> new Object());

        synchronized (symbolLock) {
            Account account = accountService.getAccountById(accountId);
            if (account == null) return null;

            synchronized(accountLock) {
                Order existingOrder = account.getOrders().get(orderId);
                if (existingOrder == null || !existingOrder.status().equals(OrderStatus.PENDING)) return null;

                Order order = orderDao.cancelOrder(accountId, orderId,
                        account.getCashBalance(), account.getReservedBalance()).orElse(null);
                if (order == null) return null;

                OrderBook orderBook = orderBookMap.get(order.symbol());
                if (orderBook == null) return order;

                account.cancelOrder(order);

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

            // TODO: fix the auto matching
//            while ((trade = matchingEngine.match(orderBook, accountMap, accountLockMap)) != null) {
//                produced.add(trade);
//            }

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
