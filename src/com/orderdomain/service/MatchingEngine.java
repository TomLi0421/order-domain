package com.orderdomain.service;

import com.orderdomain.model.Account;
import com.orderdomain.model.Order;
import com.orderdomain.model.Trade;

import java.util.*;

public class MatchingEngine {
    private List<Trade> trades;

    public MatchingEngine() {
        this.trades = new ArrayList<>();
    }

    public boolean match(OrderBook orderBook, Map<Long, Account> accountMap) {
        if (orderBook.getBids().isEmpty() || orderBook.getAsks().isEmpty()) return false;

        double bid = orderBook.getBids().firstKey();
        double ask = orderBook.getAsks().firstKey();

        // Return it if the bid price not across the ask
        if (bid < ask) {
//                System.out.printf("ERROR: No match. Best bid $%.2f is below best ask $%.2f%n",
//                        bid, ask);
            return false;
        }

        Queue<Long> bidsQueue = orderBook.getBids().get(bid);
        Queue<Long> askQueue = orderBook.getAsks().get(ask);

        Order bidOrder = null;
        Order askOrder = null;

        // Loop the account to find the order by orderId
        // Find the bid order
        for (Account account: accountMap.values()) {
            if (account.findOrder(bidsQueue.peek()) == null) continue;
            bidOrder = account.findOrder(bidsQueue.peek());
            break;
        }

        // Find the ask order
        for (Account account: accountMap.values()) {
            if (account.findOrder(askQueue.peek()) == null) continue;
            askOrder = account.findOrder(askQueue.peek());
            break;
        }

        if (bidOrder == null || askOrder == null) {
            System.out.println("ERROR: Unable to match. Bid or ask order was not found.");
            return false;
        }

        if (bidOrder.quantity() == askOrder.quantity()) {
            // Match the order
            Account buyerAccount = accountMap.get(bidOrder.accountId());
            Account sellerAccount = accountMap.get(askOrder.accountId());

            // Using resting price to settle it
            double settlePrice = (bidOrder.orderId() > askOrder.orderId() ? ask : bid);
            double settleAmount =  settlePrice * bidOrder.quantity();

            buyerAccount.fillOrder(bidOrder, settleAmount);
            sellerAccount.fillOrder(askOrder, settleAmount);

            // Remove the order from the order book
            orderBook.dequeueOrder(bidOrder);
            orderBook.dequeueOrder(askOrder);

            String symbol = bidOrder.symbol();
            int qty = bidOrder.quantity();

            Trade trade = new Trade(symbol, bidOrder.orderId(), askOrder.orderId(), bidOrder.accountId(),
                    askOrder.accountId(), qty, settlePrice, System.currentTimeMillis());
            trades.add(trade);
            System.out.printf(
                    "SUCCESS: Trade #%d %s %d @ $%.2f | Buy order #%d (account #%d), sell order #%d (account #%d)%n",
                    trade.tradeId(), trade.symbol(), trade.quantity(), trade.price(),
                    trade.buyOrderId(), trade.buyerAccountId(),
                    trade.sellOrderId(), trade.sellerAccountId());

            return true;
        }

        return false;
    }

    public void printAllTrades() {
        if (trades.isEmpty()) {
            System.out.println("No trades.");
            return;
        }

        for (Trade trade : trades) {
            System.out.printf(
                    "Trade #%d %s %d @ $%.2f | Buy order #%d (account #%d), sell order #%d (account #%d)%n",
                    trade.tradeId(), trade.symbol(), trade.quantity(), trade.price(),
                    trade.buyOrderId(), trade.buyerAccountId(),
                    trade.sellOrderId(), trade.sellerAccountId());
        }
    }
}
