package com.orderdomain.constant;

import java.util.Set;

public class FixTag {

    public static final String FIX_4_1 = "FIX.4.1";

    // Tag
    public static final int ACCOUNT = 1;
    public static final int BEGIN_STRING = 8;
    public static final int BODY_LENGTH = 9;
    public static final int Cl_ORD_ID = 11;
    public static final int MSG_TYPE = 35;
    public static final int ORDER_ID = 37;
    public static final int ORDER_QTY = 38;
    public static final int ORD_STATUS = 39;
    public static final int ORD_TYPE = 40;
    public static final int ORIG_ClORD_ID = 41;
    public static final int PRICE = 44;
    public static final int SENDER_COMP_ID = 49;
    public static final int SENDING_TIME = 52;
    public static final int SIDE = 54;
    public static final int SYMBOL = 55;
    public static final int TARGET_COMP_ID = 56;
    public static final int EXEC_TYPE = 150;

    public static final Set<Integer> SUPPORTED_TAG = Set.of(
            ACCOUNT, BEGIN_STRING, BODY_LENGTH, Cl_ORD_ID, MSG_TYPE,
            ORDER_ID, ORDER_QTY, ORD_STATUS, ORD_TYPE, ORIG_ClORD_ID,
            PRICE, SENDER_COMP_ID, SENDING_TIME, SIDE, SYMBOL,
            TARGET_COMP_ID, EXEC_TYPE
    );
}
