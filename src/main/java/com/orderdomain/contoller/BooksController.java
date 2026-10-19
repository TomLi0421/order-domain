package com.orderdomain.contoller;

import com.orderdomain.dto.response.OrderBookResponse;
import com.orderdomain.model.Order;
import com.orderdomain.model.Trade;
import com.orderdomain.service.MatchingEngine;
import com.orderdomain.service.OrderBook;
import com.orderdomain.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

@RestController
@RequestMapping("/api/v1/books")
public class BooksController {

    private final OrderService orderService;
    private final MatchingEngine matchingEngine;

    public BooksController(OrderService orderService, MatchingEngine matchingEngine) {
        this.orderService = orderService;
        this.matchingEngine = matchingEngine;
    }

    @GetMapping("/{symbol}")
    public ResponseEntity<?> getOrderBook(@PathVariable String symbol) {
        OrderBook orderBook = orderService.getOrderBook(symbol);

        if (orderBook == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", 400, "message", "Order book does not exist"));
        }

        OrderBookResponse response = new OrderBookResponse(symbol, new HashMap<>(), new HashMap<>());
        for (Map.Entry<Double, Queue<Long>> level: orderBook.getBids().entrySet()) {
            HashMap<Long, Integer> ordersAtPrice = new HashMap<>();
            for (Long orderId: level.getValue()) {
                Order order = matchingEngine.getOrderMap().get(orderId);
                ordersAtPrice.put(orderId, order.quantity());
            }
            response.bids().put(level.getKey(), ordersAtPrice);
        }

        for (Map.Entry<Double, Queue<Long>> level: orderBook.getAsks().entrySet()) {
            HashMap<Long, Integer> ordersAtPrice = new HashMap<>();
            for (Long orderId: level.getValue()) {
                Order order = matchingEngine.getOrderMap().get(orderId);
                ordersAtPrice.put(orderId, order.quantity());
            }
            response.asks().put(level.getKey(), ordersAtPrice);
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{symbol}/match")
    public List<Trade> matchOrder(@PathVariable String symbol) {
        return  orderService.match(symbol);
    }
}
