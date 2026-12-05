package com.orderdomain.contoller;

import com.orderdomain.constant.FixTag;
import com.orderdomain.dto.request.CancelOrderRequest;
import com.orderdomain.dto.request.CreateOrderRequest;
import com.orderdomain.dto.response.CreateOrderResponse;
import com.orderdomain.enums.FixMsgType;
import com.orderdomain.enums.OrderSide;
import com.orderdomain.fix.FixBuilder;
import com.orderdomain.fix.FixParser;
import com.orderdomain.model.Account;
import com.orderdomain.model.Order;
import com.orderdomain.service.AccountService;
import com.orderdomain.service.OrderService;
import com.orderdomain.service.PlacedOrder;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/v1/orders")
public class OrdersController {

    private final Map<String, Long> clOrdIdToOrderId = new HashMap<>();
    private final AccountService accountService;
    private final OrderService orderService;
    private final FixParser fixParser;
    private final FixBuilder fixBuilder;

    public OrdersController(AccountService accountService, OrderService orderService, FixParser fixParser, FixBuilder fixBuilder) {
        this.accountService = accountService;
        this.orderService = orderService;
        this.fixParser = fixParser;
        this.fixBuilder = fixBuilder;
    }

    @PostMapping("")
    public ResponseEntity<CreateOrderResponse> createOrder(@RequestBody CreateOrderRequest request) {
        if (accountService.getAccountById(request.accountId()) == null) {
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

    @DeleteMapping("/{symbol}/{orderId}")
    public ResponseEntity<Order> cancelOrder(@PathVariable String symbol, @PathVariable long orderId, @RequestBody CancelOrderRequest request) {
        if (accountService.getAccountById(request.accountId()) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown account");
        }

        Order order = orderService.cancelOrder(request.accountId(), symbol, orderId);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unable to cancel order");
        }

        return ResponseEntity.ok(order);
    }

    @PostMapping("/fix")
    public ResponseEntity<String> createOrder(@RequestBody String request) {
        String response = "";
        try {
            Map<Integer, List<String>> tagValueMap = fixParser.parseFixMessage(request);
            long accountId = Long.parseLong(fixParser.getFixMessageByTag(tagValueMap, FixTag.ACCOUNT));
            if (accountService.getAccountById(accountId) == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown account");
            }

            String symbol = fixParser.getFixMessageByTag(tagValueMap, FixTag.SYMBOL);
            // Client create own order id
            String clientOrderId = fixParser.getFixMessageByTag(tagValueMap, FixTag.Cl_ORD_ID);
            String fixMsgType = fixParser.getFixMessageByTag(tagValueMap, FixTag.MSG_TYPE);

            if (Objects.equals(fixMsgType, FixMsgType.NEW_ORDER_SINGLE.getCode())) {
                OrderSide side = Integer.parseInt(fixParser.getFixMessageByTag(tagValueMap, FixTag.SIDE)) == OrderSide.BUY.getSideNum() ? OrderSide.BUY : OrderSide.SELL;
                int qty = Integer.parseInt(fixParser.getFixMessageByTag(tagValueMap, FixTag.ORDER_QTY));
                double price = Double.parseDouble(fixParser.getFixMessageByTag(tagValueMap, FixTag.PRICE));

                PlacedOrder placedOrder = orderService.createOrder(accountId, symbol, side,
                        qty, price);

                if (placedOrder.order() == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unable to create order");
                }

                // After placing new order, map the client order id with the placed order id
                clOrdIdToOrderId.put(clientOrderId, placedOrder.order().orderId());

                response = fixBuilder.buildFixMessage(clientOrderId, placedOrder.order());
            } else if (Objects.equals(fixMsgType, FixMsgType.ORDER_CANCEL_REQUEST.getCode())) {
                // The orig client order id is the last client own order id, no long passing order id to cancel order
                String origClOrdId = fixParser.getFixMessageByTag(tagValueMap, FixTag.ORIG_ClORD_ID);
                if (!clOrdIdToOrderId.containsKey(origClOrdId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown OrigClOrdID");

                long orderId = clOrdIdToOrderId.get(origClOrdId);
                Order order = orderService.cancelOrder(accountId, symbol, orderId);
                if (order == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unable to cancel order");
                }

                // Return the fix message with origClOrdId
                response = fixBuilder.buildFixMessage(clientOrderId, order) + "|" + FixTag.ORIG_ClORD_ID + "=" + origClOrdId;
            }
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }

        return ResponseEntity.ok().contentType(MediaType.TEXT_PLAIN).body(response);
    }
}
