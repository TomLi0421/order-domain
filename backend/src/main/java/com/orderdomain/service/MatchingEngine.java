package com.orderdomain.service;

import com.orderdomain.dao.OrderDao;
import com.orderdomain.dao.TradeDao;
import com.orderdomain.event.TradeEvent;
import com.orderdomain.model.Account;
import com.orderdomain.model.Order;
import com.orderdomain.model.Trade;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class MatchingEngine {

    private final ApplicationEventPublisher eventPublisher;
    private final List<Trade> trades = new CopyOnWriteArrayList<>();
    private final Map<UUID, Order> orderMap; // orderId -> order
    private final AccountService accountService;
    private final TradeDao tradeDao;
    private final OrderDao orderDao;

    public MatchingEngine(ApplicationEventPublisher eventPublisher, AccountService accountService,
                          TradeDao tradeDao, OrderDao orderDao) {
        this.orderMap = new ConcurrentHashMap<>();
        this.eventPublisher = eventPublisher;
        this.accountService = accountService;
        this.tradeDao = tradeDao;
        this.orderDao = orderDao;
    }

    public Map<UUID, Order> getOrderMap() {
        return orderMap;
    }

    public Trade match(OrderBook orderBook, Map<UUID, Object> accountLockMap) {
        if (orderBook.getBids().isEmpty() || orderBook.getAsks().isEmpty()) return null;

        double bid = orderBook.getBids().firstKey();
        double ask = orderBook.getAsks().firstKey();

        // Return it if the bid price not across the ask
        if (bid < ask) return null;

        Queue<UUID> bidsQueue = orderBook.getBids().get(bid);
        Queue<UUID> askQueue = orderBook.getAsks().get(ask);

        if (!orderMap.containsKey(bidsQueue.peek()) || !orderMap.containsKey(askQueue.peek())) return null;

        Order bidOrder = orderMap.get(bidsQueue.peek());
        Order askOrder = orderMap.get(askQueue.peek());

        // Only match with same qty
        if (bidOrder.quantity() == askOrder.quantity()) {
            // Match the order
            Account buyerAccount = accountService.getAccountById(bidOrder.accountId());
            Account sellerAccount = accountService.getAccountById(askOrder.accountId());

            // Using resting price to settle it (earlier createdAt rests)
            double settlePrice = bidOrder.createdAt().isAfter(askOrder.createdAt()) ? ask : bid;
            double settleAmount = settlePrice * bidOrder.quantity();

            String symbol = bidOrder.symbol();
            int qty = bidOrder.quantity();

            Trade trade = tradeDao.addTrade(symbol, bidOrder.orderId(), askOrder.orderId(), bidOrder.accountId(),
                    askOrder.accountId(), qty, settlePrice).orElse(null);

            if (trade == null) return null;

            // Remove the order from the order book
            orderBook.dequeueOrder(bidOrder);
            orderBook.dequeueOrder(askOrder);

            trades.add(trade);

            Object buyerAccountLock = accountLockMap.computeIfAbsent(buyerAccount.getAccountId(), k -> new Object());
            Object sellerAccountLock = accountLockMap.computeIfAbsent(sellerAccount.getAccountId(), k -> new Object());

            // Using the smaller accountId lock first, to make other method in this sequence to avoid deadlock
            int accountIdCmp = buyerAccount.getAccountId().compareTo(sellerAccount.getAccountId());
            Object firstLock = accountIdCmp > 0 ? sellerAccountLock : buyerAccountLock;
            Object secondLock = accountIdCmp > 0 ? buyerAccountLock : sellerAccountLock;

            synchronized (firstLock) {
                synchronized (secondLock) {
                    orderDao.fillOrder(buyerAccount.getAccountId(), bidOrder.orderId(), settleAmount,
                            buyerAccount.getCashBalance(), buyerAccount.getReservedBalance());
                    buyerAccount.fillOrder(bidOrder, settleAmount);

                    orderDao.fillOrder(sellerAccount.getAccountId(), askOrder.orderId(), settleAmount,
                            sellerAccount.getCashBalance(), sellerAccount.getReservedBalance());
                    sellerAccount.fillOrder(askOrder, settleAmount);
                }
            }

            eventPublisher.publishEvent(new TradeEvent(trade.tradeId(), trade.symbol(), trade.buyOrderId(),
                    trade.sellOrderId(), trade.buyerAccountId(), trade.sellerAccountId(),
                    trade.quantity(), trade.price(), trade.createdAt()));
            return trade;
        }

        return null;
    }

    public List<Trade> getTradesSnapshot() {
        return List.copyOf(trades);
    }
}
