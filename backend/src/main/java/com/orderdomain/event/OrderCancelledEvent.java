package com.orderdomain.event;

public record OrderCancelledEvent(long orderId, long accountId) {}
