package com.orderdomain.dao.impl;

import com.orderdomain.dao.AccountDao;
import com.orderdomain.dao.mapper.AccountRowMapper;
import com.orderdomain.dao.mapper.OrderRowMapper;
import com.orderdomain.enums.OrderStatus;
import com.orderdomain.model.Account;
import com.orderdomain.model.Order;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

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
        String sql = "SELECT * FROM accounts";
        return jdbcTemplate.query(sql, accountRowMapper);
    }

    @Override
    public Optional<Account> get(long id) {
        String accountSql = "SELECT * FROM accounts WHERE account_id = ?";
        String ordersSql = "SELECT DISTINCT ON (order_id) * FROM orders WHERE " +
                "account_id = (?) " +
                "ORDER BY order_id, created_at DESC";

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
            return Optional.empty();
        }

    }

    @Override
    public boolean updateBalance(Account account) {
        String sql = "UPDATE accounts SET cash_balance = (?) WHERE account_id = (?)";
        int rowsAffected = jdbcTemplate.update(sql, account.getCashBalance(), account.getAccountId());
        return rowsAffected > 0;
    }
}
