package com.orderdomain.dao.impl;

import com.orderdomain.dao.AccountDao;
import com.orderdomain.dao.mapper.AccountRowMapper;
import com.orderdomain.model.Account;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AccountDaoImpl implements AccountDao {

    private final JdbcTemplate jdbcTemplate;
    private final AccountRowMapper accountRowMapper;

    public AccountDaoImpl(JdbcTemplate jdbcTemplate, AccountRowMapper accountRowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.accountRowMapper = accountRowMapper;
    }

    @Override
    public List<Account> getAllAccounts() {
        String sql = "SELECT * FROM accounts";
        return jdbcTemplate.query(sql, accountRowMapper);
    }

    @Override
    public Optional<Account> get(long id) {
        String sql = "SELECT * FROM accounts WHERE account_id = ?";
        try {
            Account account = jdbcTemplate.queryForObject(sql, accountRowMapper, id);
            return Optional.ofNullable(account);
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
