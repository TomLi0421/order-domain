package com.orderdomain.contoller;

import com.orderdomain.dto.request.DepositRequest;
import com.orderdomain.model.Account;
import com.orderdomain.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountsController {

    private final OrderService orderService;

    public AccountsController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("")
    public List<Account> getAccounts() {
        return new ArrayList<>(orderService.getAccountMap().values());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getAccountById(@PathVariable long id) {
        Account account = orderService.account(id);

        if (account == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("status", 404, "message", "Unknown account"));
        }

        return ResponseEntity.ok(account);
    }

    @PostMapping("/{id}/deposits")
    public ResponseEntity<?> deposit(@PathVariable long id, @RequestBody DepositRequest request) {
        if (orderService.account(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("status", 404, "message", "Unknown account"));
        }

        if (!orderService.deposit(id, request.amount())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", 400, "message", "Amount must be positive"));
        }

        return ResponseEntity.ok(true);
    }
}
