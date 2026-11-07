package com.orderdomain.contoller;

import com.orderdomain.model.Trade;
import com.orderdomain.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/trades")
public class TradesController {

    private final OrderService orderService;

    public TradesController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("")
    public ResponseEntity<List<Trade>> getAllTrades() {
        return ResponseEntity.ok(orderService.getAllTrades());
    }

    @GetMapping("/{symbol}")
    public ResponseEntity<List<Trade>> getAllTradesBySymbol(@PathVariable String symbol) {
        return ResponseEntity.ok(orderService.getAllTrades(symbol));
    }
}
