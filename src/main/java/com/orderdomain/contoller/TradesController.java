package com.orderdomain.contoller;

import com.orderdomain.model.Trade;
import com.orderdomain.service.OrderService;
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
    public List<Trade> getAllTrades() {
        return orderService.getAllTrades();
    }

    // TODO: support get trade by symbol
    @GetMapping("/{symbol}")
    public List<Trade> getAllTradesBySymbol(@PathVariable String symbol) {
        return orderService.getAllTrades();
    }
}
