package com.orderdomain.dao.impl;

import com.orderdomain.dao.OrderDao;
import com.orderdomain.enums.OrderSide;
import com.orderdomain.model.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class OrderDaoImpl implements OrderDao {

    private final JdbcTemplate jdbcTemplate;

    public OrderDaoImpl (JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Order> createOrder(long accountId, String symbol, OrderSide side, int quantity, double price) {
        String sql = "INSERT INTO orders" +
                "(account_id, symbol, side, quantity, price, status)" +
                "VALUES (?, ?, ?, ?, ?)";

//        Order order = jdbcTemplate(sql, );
        return null;
    }
}
