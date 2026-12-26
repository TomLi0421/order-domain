package com.orderdomain.dao.impl;

import com.orderdomain.dao.AccountDao;
import com.orderdomain.dao.mapper.AccountRowMapper;
import com.orderdomain.dao.mapper.OrderRowMapper;
import com.orderdomain.model.Account;
import com.orderdomain.model.Order;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AccountDaoImpl implements AccountDao {

    private final JdbcTemplate jdbcTemplate;
    private final AccountRowMapper accountRowMapper;
    private final OrderRowMapper orderRowMapper;

    public AccountDaoImpl(JdbcTemplate jdbcTemplate, AccountRowMapper accountRowMapper, OrderRowMapper orderRowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.accountRowMapper = accountRowMapper;
        this.orderRowMapper = orderRowMapper;
    }

    @Override
    public List<Account> getAllAccounts() {
        String accountsSql = "SELECT * FROM accounts";
        String ordersSql = "SELECT DISTINCT ON (o.order_id) " +
                "o.order_id, o.account_id, o.symbol, o.side, " +
                "e.quantity, e.price, e.status, e.created_at " +
                "FROM orders o " +
                "JOIN order_events e ON e.order_id = o.order_id " +
                "ORDER BY o.order_id, e.created_at DESC";

        List<Account> accounts = jdbcTemplate.query(accountsSql, accountRowMapper);
        List<Order> orders = jdbcTemplate.query(ordersSql, orderRowMapper);

        Map<UUID, List<Order>> ordersByAccountId = new HashMap<>();
        for (Order order : orders) {
            ordersByAccountId
                    .computeIfAbsent(order.accountId(), k -> new ArrayList<>())
                    .add(order);
        }

        List<Account> result = new ArrayList<>(accounts.size());
        for (Account account : accounts) {
            List<Order> accountOrders = ordersByAccountId.getOrDefault(account.getAccountId(), List.of());
            result.add(Account.restore(
                    account.getAccountId(),
                    account.getHolderName(),
                    account.getCashBalance(),
                    account.getReservedBalance(),
                    accountOrders));
        }

        return result;
    }

    @Override
    public Optional<Account> get(UUID id) {
        String accountSql = "SELECT * FROM accounts WHERE account_id = ?";
        String ordersSql = "SELECT DISTINCT ON (o.order_id) " +
                "o.order_id, o.account_id, o.symbol, o.side, " +
                "e.quantity, e.price, e.status, e.created_at " +
                "FROM orders o " +
                "JOIN order_events e ON e.order_id = o.order_id " +
                "WHERE o.account_id = ? " +
                "ORDER BY o.order_id, e.created_at DESC";

        try {
            Account account = jdbcTemplate.queryForObject(accountSql, accountRowMapper, id);
            List<Order> orders = jdbcTemplate.query(ordersSql, orderRowMapper, id);

            return Optional.of(Account.restore(
                    account.getAccountId(),
                    account.getHolderName(),
                    account.getCashBalance(),
                    account.getReservedBalance(),
                    orders));
        } catch (EmptyResultDataAccessException e) {
            System.out.println("Failed to get account by id: " + e);
            return Optional.empty();
        }
    }

    @Override
    public Optional<Account> create(Account account) {
        String sql = "INSERT INTO accounts (holder_name, cash_balance, reserved_balance) VALUES (?, ?, ?) RETURNING *";

        try {
            Account createdAccount = jdbcTemplate.queryForObject(
                    sql,
                    accountRowMapper,
                    account.getHolderName(),
                    account.getCashBalance(),
                    account.getReservedBalance());

            return Optional.ofNullable(createdAccount);
        } catch (EmptyResultDataAccessException e) {
            System.out.println("Failed to create account: " + e);
            return Optional.empty();
        }

    }

    @Override
    public boolean updateBalance(Account account) {
        String sql = "UPDATE accounts SET cash_balance = ?, reserved_balance = ? WHERE account_id = ?";
        int rowsAffected = jdbcTemplate.update(
                sql,
                account.getCashBalance(),
                account.getReservedBalance(),
                account.getAccountId());
        return rowsAffected > 0;
    }
}
