package com.orderdomain.dao.impl;

import com.orderdomain.dao.AccountDao;
import com.orderdomain.dao.mapper.AccountRowMapper;
import com.orderdomain.model.Account;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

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
    public Account get(long id) {
        String sql = "SELECT * FROM accounts WHERE account_id = (?)";
        return jdbcTemplate.queryForObject(sql, accountRowMapper, id);
    }

    @Override
    public void create(Account account) {
        String sql = "INSERT INTO accounts (holder_name, cash_balance, reserved_balance) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, account.getHolderName(), account.getCashBalance(), account.getReservedBalance());
    }
}
