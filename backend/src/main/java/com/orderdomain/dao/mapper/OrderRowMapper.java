package com.orderdomain.dao.mapper;

import com.orderdomain.model.Order;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class OrderRowMapper implements RowMapper<Order> {

    @Override
    public Order mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Order(
                rs.getLong("order_id"),
                rs.getLong("account_id"),
                rs.getString("symbol"),
                rs.getString("side"),
                rs.getInt("quantity"),
                rs.getDouble("price"),
                rs.getString("status"),
                rs.getLong("created_at")
        );
    }
}
