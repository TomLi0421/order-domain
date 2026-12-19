package com.orderdomain.dao.impl;

import com.orderdomain.dao.TradeDao;
import com.orderdomain.dao.mapper.TradeRowMapper;
import com.orderdomain.model.Trade;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
public class TradeDaoImpl implements TradeDao {

    private final JdbcTemplate jdbcTemplate;
    private final TradeRowMapper tradeRowMapper;

    public TradeDaoImpl(JdbcTemplate jdbcTemplate, TradeRowMapper tradeRowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.tradeRowMapper = tradeRowMapper;
    }

    @Override
    public Optional<Trade> addTrade(String symbol, UUID buyOrderId, UUID sellOrderId, UUID buyerOrderId,
                                    UUID sellerOrderId, int qty, double price) {
        String tradeSql = "INSERT INTO trades " +
                "(symbol, buy_order_id, sell_order_id, buyer_account_id, seller_account_id, quantity, price) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING *";

        try {
            Trade trade = jdbcTemplate.queryForObject(tradeSql, tradeRowMapper,
                    symbol, buyOrderId, sellOrderId, buyerOrderId, sellerOrderId, qty, price);
            return Optional.ofNullable(trade);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
