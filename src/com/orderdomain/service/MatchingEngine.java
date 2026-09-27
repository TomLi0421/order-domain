package com.orderdomain.service;

import com.orderdomain.model.Trade;

import java.util.ArrayList;
import java.util.List;

public class MatchingEngine {
    private List<Trade> trades;

    public MatchingEngine() {
        this.trades = new ArrayList<>();
    }
}
