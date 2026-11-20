package com.orderdomain.dto.response;

import com.orderdomain.model.Account;
import com.orderdomain.model.Order;
import com.orderdomain.service.OrderService;

import java.util.ArrayList;
import java.util.List;

public record GetAccountResponse(String holderName, long accountId, double cashBalance,
                                 double reservedBalance, List<Order> orders) {
    public static GetAccountResponse toResponse(Account account, OrderService orderService) {
        return new GetAccountResponse(account.getHolderName(), account.getAccountId(), orderService.getCashBalance(account.getAccountId()),
                orderService.getReservedBalance(account.getAccountId()), new ArrayList<>(orderService.getOrders(account.getAccountId()).values()));
    }
}
