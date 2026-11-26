package com.orderdomain.fix;

import com.orderdomain.constant.FixTag;
import com.orderdomain.enums.FixMsgType;
import com.orderdomain.enums.FixOrderStatus;
import com.orderdomain.enums.OrderSide;
import com.orderdomain.enums.OrderStatus;
import com.orderdomain.model.Order;
import org.springframework.stereotype.Component;

@Component
public class FixBuilder {

    public String buildFixMessage(Order order, FixMsgType fixMsgType) {
        String orderSideCode = order.side() == OrderSide.BUY ? "1" : "2";
        int orderStatusCode = order.status() == OrderStatus.FILLED ?
                FixOrderStatus.FILL.getOrderStatusCode() : FixOrderStatus.NEW.getOrderStatusCode();

        return FixTag.MSG_TYPE + "=" + fixMsgType.getCode() + "|"
                + FixTag.Cl_ORD_ID + "=cl-cancel-" + order.orderId() + "|"
                + FixTag.ORIG_ClORD_ID + "=cl-" + order.orderId() + "|"
                + FixTag.ORDER_ID + "=" + order.orderId() + "|"
                + FixTag.EXEC_TYPE + "=" + orderStatusCode + "|"
                + FixTag.ORD_STATUS + "=" + orderStatusCode + "|"
                + FixTag.SYMBOL + "=" + order.symbol() + "|"
                + FixTag.SIDE + "=" + orderSideCode + "|"
                + FixTag.ORDER_QTY + "=" + order.quantity() + "|"
                + FixTag.PRICE + order.price();
    }
}
