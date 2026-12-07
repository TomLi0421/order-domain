package com.orderdomain.dao.impl;

import com.orderdomain.dao.OrderDao;
import com.orderdomain.dao.mapper.OrderRowMapper;
import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;
import com.orderdomain.model.Order;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

// TODO: Remove the calculate logic and should 'BUY' order need to release reserved balance
@Repository
public class OrderDaoImpl implements OrderDao {

    private final JdbcTemplate jdbcTemplate;
    private final OrderRowMapper orderRowMapper;

    public OrderDaoImpl (JdbcTemplate jdbcTemplate, OrderRowMapper orderRowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.orderRowMapper = orderRowMapper;
    }

    @Override
    @Transactional
    public Optional<Order> createOrder(long accountId, String symbol, OrderSide side,
                                       int quantity, double price, OrderStatus status,
                                       double cashBalance, double reservedBalance) {
        String placeOrderSql = """
    INSERT INTO orders (account_id, symbol, side, quantity, price, status)
    VALUES (?, ?, ?::order_side, ?, ?, ?::order_status)
    RETURNING *
    """;

        String updateBalance = "UPDATE accounts " +
                "SET cash_balance = (?), reserved_balance = (?) " +
                "WHERE account_id = (?)";

        try {
            double totalAmount = quantity * price;
            jdbcTemplate.update(updateBalance, cashBalance - totalAmount,
                    reservedBalance + totalAmount, accountId);
            Order order = jdbcTemplate.queryForObject(placeOrderSql, orderRowMapper,
                    accountId, symbol, side.name(), quantity, price, status.name());

            return Optional.ofNullable(order);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    @Transactional
    public Optional<Order> cancelOrder(long accountId, long orderId, double cashBalance, double reservedBalance) {
        String selectOrderSql = "SELECT * FROM orders WHERE order_id = (?)";
        String insertOrderSql = """
    INSERT INTO orders (account_id, symbol, side, quantity, price, status)
    VALUES (?, ?, ?::order_side, ?, ?, ?::order_status)
    RETURNING *
    """;
        String updateAccountSql = "UPDATE accounts " +
                "SET cash_balance = (?), reserved_balance = (?) " +
                "WHERE account_id = (?)";

        try {
            Order existingOrder = jdbcTemplate.queryForObject(selectOrderSql, orderRowMapper, orderId);
            Order canceledOrder = jdbcTemplate.queryForObject(insertOrderSql, orderRowMapper,
                    accountId, existingOrder.symbol(), existingOrder.side().name(),
                    existingOrder.quantity(), existingOrder.price(), OrderStatus.CANCELLED.name());

            double totalAmount = existingOrder.quantity() * existingOrder.price();
            jdbcTemplate.update(updateAccountSql, cashBalance + totalAmount,
                    reservedBalance - totalAmount, accountId);

            return Optional.ofNullable(canceledOrder);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }
}
