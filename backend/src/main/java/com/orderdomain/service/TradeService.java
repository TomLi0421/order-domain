package com.orderdomain.service;

import com.orderdomain.dao.TradeDao;
import com.orderdomain.model.Order;
import com.orderdomain.model.Trade;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TradeService {

    private final TradeDao tradeDao;
    private final List<Trade> trades = new ArrayList<>();

    public TradeService(TradeDao tradeDao) {
        this.tradeDao = tradeDao;
    }

    public List<Trade> getTrades() {
        if (!trades.isEmpty()) return trades;
        trades.addAll(tradeDao.getAllTrades());
        return trades;
    }

    public List<Trade> getTradesBySymbol(String symbol) {
        return getTrades().stream()
                .filter(trade -> trade.symbol().equals(symbol))
                .toList();
    }

    public void addTrade(Trade trade) {
        trades.add(trade);
    }
}
