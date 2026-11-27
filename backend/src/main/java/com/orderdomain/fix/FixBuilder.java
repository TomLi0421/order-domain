package com.orderdomain.fix;

import com.orderdomain.constant.FixTag;
import com.orderdomain.enums.FixMsgType;
import com.orderdomain.enums.FixOrderStatus;
import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;
import com.orderdomain.model.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class FixBuilder {

    public String buildFixMessage(String clientOrderId, Order order) {
        String orderSideCode = order.side() == OrderSide.BUY ? "1" : "2";
        int orderStatusCode = parseOrderStatusCode(order.status());

        return FixTag.MSG_TYPE + "=" + FixMsgType.EXECUTION_REPORT + "|"
                + FixTag.Cl_ORD_ID + "=" + clientOrderId + "|"
                + FixTag.ORIG_ClORD_ID + "=" + clientOrderId + "|"
                + FixTag.ORDER_ID + "=" + order.orderId() + "|"
                + FixTag.EXEC_TYPE + "=" + orderStatusCode + "|"
                + FixTag.ORD_STATUS + "=" + orderStatusCode + "|"
                + FixTag.SYMBOL + "=" + order.symbol() + "|"
                + FixTag.SIDE + "=" + orderSideCode + "|"
                + FixTag.ORDER_QTY + "=" + order.quantity() + "|"
                + FixTag.PRICE + "=" + order.price();
    }

    private int parseOrderStatusCode(OrderStatus orderStatus) {
        return switch (orderStatus) {
            case OrderStatus.FILLED -> FixOrderStatus.FILL.getOrderStatusCode();
            case OrderStatus.CANCELLED -> FixOrderStatus.CANCELED.getOrderStatusCode();
            case OrderStatus.PENDING -> FixOrderStatus.NEW.getOrderStatusCode();
            default -> throw new IllegalStateException("Unexpected value: " + orderStatus);
        };
    }
}
