package com.orderdomain.contoller;

import com.orderdomain.dto.request.CancelOrderRequest;
import com.orderdomain.dto.request.CreateOrderRequest;
import com.orderdomain.dto.response.CreateOrderResponse;
import com.orderdomain.fix.FixParser;
import com.orderdomain.model.Order;
import com.orderdomain.service.OrderService;
import com.orderdomain.service.PlacedOrder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
public class OrdersController {

    private final OrderService orderService;
    private final FixParser fixParser;

    public OrdersController(OrderService orderService, FixParser fixParser) {
        this.orderService = orderService;
        this.fixParser = fixParser;
    }

    @PostMapping("")
    public ResponseEntity<CreateOrderResponse> createOrder(@RequestBody CreateOrderRequest request) {
        if (orderService.account(request.accountId()) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown account");
        }

        PlacedOrder placedOrder = orderService.createOrder(request.accountId(), request.symbol(), request.side(),
                request.quantity(), request.price());

        if (placedOrder.order() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unable to create order");
        }

        CreateOrderResponse response = new CreateOrderResponse(placedOrder.trades(), placedOrder.order());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/fix")
    public ResponseEntity<?> createOrder(@RequestBody String request) {
        boolean isParseSuccess = fixParser.parseRequest(request);

        return ResponseEntity.ok("success");
    }

    @DeleteMapping("/{symbol}/{orderId}")
    public ResponseEntity<Order> cancelOrder(@PathVariable String symbol, @PathVariable long orderId, @RequestBody CancelOrderRequest request) {
        if (orderService.account(request.accountId()) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown account");
        }

        Order order = orderService.cancelOrder(request.accountId(), symbol, orderId);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unable to cancel order");
        }

        return ResponseEntity.ok(order);
    }
}
