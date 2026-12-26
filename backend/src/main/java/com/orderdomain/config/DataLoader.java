package com.orderdomain.config;

import com.orderdomain.service.TradeService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {
    private final TradeService tradeService;

    public DataLoader(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    @Override
    public void run(String... args) throws Exception {
        tradeService.getTrades();
    }
}
