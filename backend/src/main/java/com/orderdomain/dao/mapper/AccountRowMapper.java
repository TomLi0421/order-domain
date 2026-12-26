package com.orderdomain.dao.mapper;

import com.orderdomain.model.Account;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Component
public class AccountRowMapper implements RowMapper<Account> {

    @Override
    public Account mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Account(
                rs.getObject("account_id", UUID.class),
                rs.getString("holder_name"),
                rs.getDouble("cash_balance"),
                rs.getDouble("reserved_balance")
        );
    }
}
