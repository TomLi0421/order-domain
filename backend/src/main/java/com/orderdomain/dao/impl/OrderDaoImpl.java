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

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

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
    public Optional<Order> createOrder(UUID accountId, String symbol, OrderSide side,
                                       int quantity, double price, OrderStatus status,
                                       double cashBalance, double reservedBalance) {
        String updateBalanceSql = "UPDATE accounts " +
                "SET cash_balance = ?, reserved_balance = ? " +
                "WHERE account_id = ?";

        String insertOrderSql = "INSERT INTO orders (account_id, symbol, side) " +
                "VALUES (?, ?, ?::order_side) RETURNING order_id";

        String insertEventSql = "INSERT INTO order_events (order_id, quantity, price, status) " +
                "VALUES (?, ?, ?, ?::order_status) RETURNING created_at";

        int updatedRows = jdbcTemplate.update(updateBalanceSql, cashBalance, reservedBalance, accountId);
        if (updatedRows == 0) {
            return Optional.empty();
        }

        UUID orderId = jdbcTemplate.queryForObject(
                insertOrderSql,
                UUID.class,
                accountId,
                symbol,
                side.name());
        if (orderId == null) {
            return Optional.empty();
        }

        OffsetDateTime createdAt = jdbcTemplate.queryForObject(
                insertEventSql,
                OffsetDateTime.class,
                orderId,
                quantity,
                price,
                status.name());

        return Optional.of(new Order(orderId, accountId, symbol, side, quantity, price, status, createdAt));
    }

    @Override
    @Transactional
    public Optional<Order> cancelOrder(UUID accountId, UUID orderId, double cashBalance, double reservedBalance) {
        String selectOrderSql = "SELECT o.order_id, o.account_id, o.symbol, o.side, " +
                "e.quantity, e.price, e.status, e.created_at " +
                "FROM orders o " +
                "JOIN order_events e ON e.order_id = o.order_id " +
                "WHERE o.order_id = ? " +
                "ORDER BY e.created_at DESC " +
                "LIMIT 1";
        String insertEventSql = "INSERT INTO order_events (order_id, quantity, price, status) " +
                "VALUES (?, ?, ?, ?::order_status) RETURNING created_at";
        String updateAccountSql = "UPDATE accounts " +
                "SET cash_balance = ?, reserved_balance = ? " +
                "WHERE account_id = ?";

        try {
            Order existingOrder = jdbcTemplate.queryForObject(selectOrderSql, orderRowMapper, orderId);
            if (existingOrder == null
                    || !existingOrder.accountId().equals(accountId)
                    || !existingOrder.status().equals(OrderStatus.PENDING)) {
                return Optional.empty();
            }

            OffsetDateTime createdAt = jdbcTemplate.queryForObject(
                    insertEventSql,
                    OffsetDateTime.class,
                    orderId,
                    existingOrder.quantity(),
                    existingOrder.price(),
                    OrderStatus.CANCELLED.name());

            if (existingOrder.side().equals(OrderSide.BUY)) {
                double totalAmount = existingOrder.quantity() * existingOrder.price();
                int updatedRows = jdbcTemplate.update(
                        updateAccountSql,
                        cashBalance + totalAmount,
                        reservedBalance - totalAmount,
                        accountId);

                if (updatedRows == 0) {
                    throw new IllegalStateException("Failed to refund account: " + accountId);
                }
            }

            return Optional.of(new Order(
                    existingOrder.orderId(),
                    existingOrder.accountId(),
                    existingOrder.symbol(),
                    existingOrder.side(),
                    existingOrder.quantity(),
                    existingOrder.price(),
                    OrderStatus.CANCELLED,
                    createdAt));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    // TODO
    @Override
    @Transactional
    public Optional<Order> fillOrder(UUID orderId, OrderStatus status) {
        return Optional.empty();
    }
}
