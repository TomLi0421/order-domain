package com.orderdomain.contoller;

import com.orderdomain.dto.response.OrderBookResponse;
import com.orderdomain.model.Order;
import com.orderdomain.model.Trade;
import com.orderdomain.service.MatchingEngine;
import com.orderdomain.service.OrderBook;
import com.orderdomain.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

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
    public ResponseEntity<OrderBookResponse> getOrderBook(@PathVariable String symbol) {
        OrderBook orderBook = orderService.getOrderBook(symbol);
        OrderBookResponse response = new OrderBookResponse(symbol, new ArrayList<>(), new ArrayList<>());

        if (orderBook == null) {
            return ResponseEntity.ok(response);
        }

        for (Map.Entry<Double, Queue<Long>> level: orderBook.getBids().entrySet()) {
            HashMap<Long, Integer> ordersAtPrice = new HashMap<>();
            HashMap<Double, HashMap<Long, Integer>> orderPriceAtOrderId = new HashMap<>();
            for (Long orderId: level.getValue()) {
                Order order = matchingEngine.getOrderMap().get(orderId);
                ordersAtPrice.put(orderId, order.quantity());
            }

            orderPriceAtOrderId.put(level.getKey(), ordersAtPrice);
            response.bids().add(orderPriceAtOrderId);
        }

        for (Map.Entry<Double, Queue<Long>> level: orderBook.getAsks().entrySet()) {
            HashMap<Long, Integer> ordersAtPrice = new HashMap<>();
            HashMap<Double, HashMap<Long, Integer>> orderPriceAtOrderId = new HashMap<>();
            for (Long orderId: level.getValue()) {
                Order order = matchingEngine.getOrderMap().get(orderId);
                ordersAtPrice.put(orderId, order.quantity());
            }

            orderPriceAtOrderId.put(level.getKey(), ordersAtPrice);
            response.asks().add(orderPriceAtOrderId);
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{symbol}/match")
    public ResponseEntity<List<Trade>> matchOrder(@PathVariable String symbol) {
        return ResponseEntity.ok(orderService.match(symbol));
    }
}
