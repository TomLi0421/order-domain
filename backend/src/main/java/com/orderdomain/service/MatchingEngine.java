package com.orderdomain.service;

import com.orderdomain.dao.OrderDao;
import com.orderdomain.dao.TradeDao;
import com.orderdomain.event.TradeEvent;
import com.orderdomain.model.Account;
import com.orderdomain.model.Order;
import com.orderdomain.model.Trade;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MatchingEngine {

    private final ApplicationEventPublisher eventPublisher;
    private final Map<UUID, Order> orderMap; // orderId -> order
    private final AccountService accountService;
    private final TradeService tradeService;
    private final TradeDao tradeDao;
    private final OrderDao orderDao;
    private final TransactionTemplate transactionTemplate;
    private final Map<UUID, Object> accountLockMap = new ConcurrentHashMap<>();

    public MatchingEngine(ApplicationEventPublisher eventPublisher, AccountService accountService, TradeService tradeService,
                          TradeDao tradeDao, OrderDao orderDao, TransactionTemplate transactionTemplate) {
        this.orderMap = new ConcurrentHashMap<>();
        this.eventPublisher = eventPublisher;
        this.accountService = accountService;
        this.tradeService = tradeService;
        this.tradeDao = tradeDao;
        this.orderDao = orderDao;
        this.transactionTemplate = transactionTemplate;
    }

    public Map<UUID, Order> getOrderMap() {
        return orderMap;
    }

    public Trade match(OrderBook orderBook) {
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

        if (bidOrder.accountId() == askOrder.accountId()) return null;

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

            Object buyerLock = accountLockMap.computeIfAbsent(buyerAccount.getAccountId(), k -> new Object());
            Object sellerLock = accountLockMap.computeIfAbsent(sellerAccount.getAccountId(), k -> new Object());
            int cmp = buyerAccount.getAccountId().compareTo(sellerAccount.getAccountId());
            Object firstLock = cmp > 0 ? sellerLock : buyerLock;
            Object secondLock = cmp > 0 ? buyerLock : sellerLock;

            synchronized (firstLock) {
                synchronized (secondLock) {
                    Trade trade = transactionTemplate.execute(status -> {
                        Trade saved = tradeDao.addTrade(symbol, bidOrder.orderId(), askOrder.orderId(),
                                        bidOrder.accountId(), askOrder.accountId(), qty, settlePrice)
                                .orElseThrow(() -> new IllegalStateException("trade insert failed"));
                        orderDao.fillOrder(buyerAccount.getAccountId(), bidOrder.orderId(), settleAmount,
                                        buyerAccount.getCashBalance(), buyerAccount.getReservedBalance())
                                .orElseThrow(() -> new IllegalStateException("buyer fill failed"));
                        orderDao.fillOrder(sellerAccount.getAccountId(), askOrder.orderId(), settleAmount,
                                        sellerAccount.getCashBalance(), sellerAccount.getReservedBalance())
                                .orElseThrow(() -> new IllegalStateException("seller fill failed"));
                        return saved;
                    });

                    if (trade == null) return null;

                    // Remove the order from the order book
                    orderBook.dequeueOrder(bidOrder);
                    orderBook.dequeueOrder(askOrder);

                    tradeService.addTrade(trade);

                    buyerAccount.fillOrder(bidOrder, settleAmount);
                    sellerAccount.fillOrder(askOrder, settleAmount);

                    eventPublisher.publishEvent(new TradeEvent(trade.tradeId(), trade.symbol(), trade.buyOrderId(),
                            trade.sellOrderId(), trade.buyerAccountId(), trade.sellerAccountId(),
                            trade.quantity(), trade.price(), trade.createdAt()));
                    return trade;
                }
            }
        }

        return null;
    }
}
