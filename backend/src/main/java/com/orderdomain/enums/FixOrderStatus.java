package com.orderdomain.enums;

public enum FixOrderStatus {

    NEW(0),
    PARTIAL_FILL(1),
    FILL(2),
    DONE_FOR_DAY(3),
    CANCELED(4);

    private final int orderStatusCode;

    FixOrderStatus(int orderStatusCode) {
        this.orderStatusCode = orderStatusCode;
    }

    public int getOrderStatusCode() {
        return orderStatusCode;
    }
}
