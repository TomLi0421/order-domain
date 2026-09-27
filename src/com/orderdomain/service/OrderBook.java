package com.orderdomain.service;

import java.util.Queue;
import java.util.TreeMap;

public class OrderBook {
    private String symbol;
    private TreeMap<Double, Queue<Long>> bids;
    private TreeMap<Double, Queue<Long>> asks;

    public OrderBook(String symbol, TreeMap<Double, Queue<Long>> bids, TreeMap<Double, Queue<Long>> asks) {
        this.symbol = symbol;
        this.bids = bids;
        this.asks = asks;
    }
}
