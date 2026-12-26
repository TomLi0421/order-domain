package com.orderdomain.dao.mapper;

import com.orderdomain.model.Trade;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class TradeRowMapper implements RowMapper<Trade> {

    @Override
    public Trade mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Trade(
                rs.getObject("trade_id", UUID.class),
                rs.getString("symbol"),
                rs.getObject("buy_order_id", UUID.class),
                rs.getObject("sell_order_id", UUID.class),
                rs.getObject("buyer_account_id", UUID.class),
                rs.getObject("seller_account_id", UUID.class),
                rs.getInt("quantity"),
                rs.getDouble("price"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }
}
