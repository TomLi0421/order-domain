package com.orderdomain.contoller;

import com.orderdomain.model.Trade;
import com.orderdomain.service.OrderBook;
import com.orderdomain.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/books")
public class BooksController {

    private final OrderService orderService;

    public BooksController(OrderService orderService) {
        this.orderService = orderService;
    }

    // TODO: should show Asks and bids. Each level: price, total qty, order ids in FIFO order
    @GetMapping("/{symbol}")
    public ResponseEntity<?> getOrderBook(@PathVariable String symbol) {
        OrderBook orderBook = orderService.getOrderBook(symbol);

        if (orderBook == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", 400, "message", "Order book does not exist"));
        }

        return ResponseEntity.ok(orderBook);
    }

    @PostMapping("/{symbol}/match")
    public List<Trade> matchOrder(@PathVariable String symbol) {
        return  orderService.match(symbol);
    }
}
