package com.orderdomain.service;

import com.orderdomain.event.TradeEvent;
import com.orderdomain.model.Account;
import com.orderdomain.model.Order;
import com.orderdomain.model.Trade;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MatchingEngine {
    private final ApplicationEventPublisher eventPublisher;
    private List<Trade> trades;
    private Map<Long, Order> orderMap; // orderId -> order

    public MatchingEngine(ApplicationEventPublisher eventPublisher) {
        this.trades = new ArrayList<>();
        this.orderMap = new ConcurrentHashMap<>();
        this.eventPublisher = eventPublisher;
    }

    public List<Trade> getTrades() {
        return trades;
    }

    public Map<Long, Order> getOrderMap() {
        return orderMap;
    }

    public boolean match(OrderBook orderBook, Map<Long, Account> accountMap, Map<Long, Object> accountLockMap) {
        if (orderBook.getBids().isEmpty() || orderBook.getAsks().isEmpty()) return false;

        double bid = orderBook.getBids().firstKey();
        double ask = orderBook.getAsks().firstKey();

        // Return it if the bid price not across the ask
        if (bid < ask) return false;

        Queue<Long> bidsQueue = orderBook.getBids().get(bid);
        Queue<Long> askQueue = orderBook.getAsks().get(ask);

        if (!orderMap.containsKey(bidsQueue.peek()) || !orderMap.containsKey(askQueue.peek())) return false;

        Order bidOrder = orderMap.get(bidsQueue.peek());
        Order askOrder = orderMap.get(askQueue.peek());

        // Only match with same qty
        if (bidOrder.quantity() == askOrder.quantity()) {
            // Match the order
            Account buyerAccount = accountMap.get(bidOrder.accountId());
            Account sellerAccount = accountMap.get(askOrder.accountId());

            // Using resting price to settle it
            double settlePrice = (bidOrder.orderId() > askOrder.orderId() ? ask : bid);
            double settleAmount = settlePrice * bidOrder.quantity();

            Object buyerAccountLock = accountLockMap.computeIfAbsent(buyerAccount.getAccountId(), k -> new Object());
            Object sellerAccountLock = accountLockMap.computeIfAbsent(sellerAccount.getAccountId(), k -> new Object());

            // Using the smaller accountId lock first, to make other method in this sequence to avoid deadlock
            if (buyerAccount.getAccountId() > sellerAccount.getAccountId()) {
                synchronized (sellerAccountLock) {
                    buyerAccount.fillOrder(bidOrder, settleAmount);
                    sellerAccount.fillOrder(askOrder, settleAmount);
                }
            } else {
                synchronized (buyerAccountLock) {
                    buyerAccount.fillOrder(bidOrder, settleAmount);
                    sellerAccount.fillOrder(askOrder, settleAmount);
                }
            }

            // Remove the order from the order book
            orderBook.dequeueOrder(bidOrder);
            orderBook.dequeueOrder(askOrder);

            String symbol = bidOrder.symbol();
            int qty = bidOrder.quantity();

            Trade trade = new Trade(symbol, bidOrder.orderId(), askOrder.orderId(), bidOrder.accountId(),
                    askOrder.accountId(), qty, settlePrice, System.currentTimeMillis());
            trades.add(trade);

            eventPublisher.publishEvent(new TradeEvent(trade.tradeId(), trade.symbol(), trade.buyOrderId(),
                    trade.sellOrderId(), trade.buyerAccountId(), trade.sellerAccountId(),
                    trade.quantity(), trade.price(), trade.timestamp()));
            return true;
        }

        return false;
    }

    public List<Trade> allTradeSnapshot() {
        return List.copyOf(trades);
    }
}
