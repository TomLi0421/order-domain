package com.orderdomain.dao;

import com.orderdomain.model.Trade;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TradeDao {

    Optional<Trade> addTrade(String symbol, UUID buyOrderId, UUID sellOrderId, UUID buyerOrderId,
                             UUID sellerOrderId, int qty, double price);
    List<Trade> getAllTrades();
}
