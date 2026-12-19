package com.orderdomain.dto.response;

import com.orderdomain.model.Account;
import com.orderdomain.model.Order;
import com.orderdomain.service.OrderService;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record GetAccountResponse(String holderName, UUID accountId, double cashBalance,
                                 double reservedBalance, List<Order> orders) {
    // TODO: fix the account order
    public static GetAccountResponse toResponse(Account account) {
        return new GetAccountResponse(account.getHolderName(), account.getAccountId(), account.getCashBalance(),
                account.getReservedBalance(), new ArrayList<>(account.getOrders().values()));
    }
}
