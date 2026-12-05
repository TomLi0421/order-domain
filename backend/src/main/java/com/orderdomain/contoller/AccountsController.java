package com.orderdomain.contoller;

import com.orderdomain.dto.request.CreateAccountRequest;
import com.orderdomain.dto.request.DepositRequest;
import com.orderdomain.dto.response.GetAccountResponse;
import com.orderdomain.model.Account;
import com.orderdomain.service.AccountService;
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
    private final AccountService accountService;

    public AccountsController(OrderService orderService, AccountService accountService) {
        this.orderService = orderService;
        this.accountService = accountService;
    }

    @GetMapping("")
    public ResponseEntity<List<GetAccountResponse>> getAccounts() {
        return ResponseEntity.ok(accountService.getAllAccount()
                .stream()
                .map(account -> GetAccountResponse.toResponse(account, orderService))
                .toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetAccountResponse> getAccountById(@PathVariable long id) {
        Account account = accountService.getAccountById(id);

        if (account == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown account");
        }

        return ResponseEntity.ok(GetAccountResponse.toResponse(account, orderService));
    }

    @PostMapping("/create")
    public ResponseEntity<Account> createAccount(@RequestBody CreateAccountRequest request) {
        Account account = accountService.createAccount(request.holderName());
        if (account == null) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Unable create account");
        }

        return ResponseEntity.ok(account);
    }

    @PostMapping("/{id}/deposits")
    public ResponseEntity<Boolean> deposit(@PathVariable long id, @RequestBody DepositRequest request) {
        if (accountService.getAccountById(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown account");
        }

        if (!accountService.deposit(id, request.amount())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be positive");
        }

        return ResponseEntity.ok(true);
    }
}
