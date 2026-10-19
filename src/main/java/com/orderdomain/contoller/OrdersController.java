package com.orderdomain.contoller;

import com.orderdomain.dto.request.CancelOrderRequest;
import com.orderdomain.dto.request.CreateOrderRequest;
import com.orderdomain.dto.response.CreateOrderResponse;
import com.orderdomain.model.Order;
import com.orderdomain.model.Trade;
import com.orderdomain.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
public class OrdersController {

    private final OrderService orderService;

    public OrdersController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("")
    public ResponseEntity<?> createOrder(@RequestBody CreateOrderRequest request) {
        if (orderService.account(request.accountId()) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("status", 404, "message", "Unknown account"));
        }

        Order order = orderService.createOrder(request.accountId(), request.symbol(), request.side(),
                request.quantity(), request.price());

        if (order == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", 400, "message", "Unable to create order"));
        }

        // Do the auto matching
        List<Trade> trades = orderService.match(order.symbol());
        CreateOrderResponse response = new CreateOrderResponse(trades, order);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<?> cancelOrder(@PathVariable long orderId, @RequestBody CancelOrderRequest request) {
        if (orderService.account(request.accountId()) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("status", 404, "message", "Unknown account"));
        }

        Order order = orderService.cancelOrder(request.accountId(), orderId);
        if (order == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", 400, "message", "Unable to cancel order"));
        }

        return ResponseEntity.ok(order);
    }
}
