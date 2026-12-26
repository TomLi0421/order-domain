package com.orderdomain.contoller;

import com.orderdomain.model.Trade;
import com.orderdomain.service.TradeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/trades")
public class TradesController {

    private final TradeService tradeService;

    public TradesController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    @GetMapping("")
    public ResponseEntity<List<Trade>> getAllTrades() {
        return ResponseEntity.ok(tradeService.getTrades());
    }

    @GetMapping("/{symbol}")
    public ResponseEntity<List<Trade>> getAllTradesBySymbol(@PathVariable String symbol) {
        return ResponseEntity.ok(tradeService.getTradesBySymbol(symbol));
    }
}
