package com.orderdomain.enums;

public enum FixMsgType {

    EXECUTION_REPORT("8"),
    NEW_ORDER_SINGLE("D"),
    ORDER_CANCEL_REQUEST("F"),
    ORDER_STATUS_REQUEST("J");

    private final String code;

    FixMsgType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
