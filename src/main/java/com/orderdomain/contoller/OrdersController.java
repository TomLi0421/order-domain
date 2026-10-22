package com.orderdomain.contoller;

import com.orderdomain.dto.request.CancelOrderRequest;
import com.orderdomain.dto.request.CreateOrderRequest;
import com.orderdomain.dto.response.CreateOrderResponse;
import com.orderdomain.model.Order;
import com.orderdomain.service.OrderService;
import com.orderdomain.service.PlacedOrder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

        PlacedOrder placedOrder = orderService.createOrder(request.accountId(), request.symbol(), request.side(),
                request.quantity(), request.price());

        if (placedOrder.order() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", 400, "message", "Unable to create order"));
        }

        CreateOrderResponse response = new CreateOrderResponse(placedOrder.trades(), placedOrder.order());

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
