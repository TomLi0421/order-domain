package com.orderdomain.contoller;

import com.orderdomain.dto.request.DepositRequest;
import com.orderdomain.dto.response.GetAccountResponse;
import com.orderdomain.model.Account;
import com.orderdomain.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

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
    public ResponseEntity<List<GetAccountResponse>> getAccounts() {
        return ResponseEntity.ok(orderService.getAccountMap().values()
                .stream()
                .map(account -> GetAccountResponse.toResponse(account, orderService))
                .toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetAccountResponse> getAccountById(@PathVariable long id) {
        Account account = orderService.account(id);

        if (account == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown account");
        }

        return ResponseEntity.ok(GetAccountResponse.toResponse(account, orderService));
    }

    @PostMapping("/{id}/deposits")
    public ResponseEntity<Boolean> deposit(@PathVariable long id, @RequestBody DepositRequest request) {
        if (orderService.account(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown account");
        }

        if (!orderService.deposit(id, request.amount())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be positive");
        }

        return ResponseEntity.ok(true);
    }
}
