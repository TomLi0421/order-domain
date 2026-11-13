package com.orderdomain.listener;

import com.orderdomain.event.OrderAcceptedEvent;
import com.orderdomain.event.OrderCancelledEvent;
import com.orderdomain.event.TradeEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventLogger {

    private static final Logger log = LoggerFactory.getLogger(OrderEventLogger.class);

    @EventListener
    public void handleOrderAcceptedEvent(OrderAcceptedEvent event) {
        System.out.println("Order created " + event);
    }

    @EventListener
    public void handleOrderCancelledEvent(OrderCancelledEvent event) {
        System.out.println("Order cancelled " + event);
    }

    @EventListener
    public void handleMatchedEvent(TradeEvent event) {
        System.out.println("Matched " + event);
    }
}
