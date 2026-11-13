package com.orderdomain.config;

import com.orderdomain.model.Account;
import com.orderdomain.service.MatchingEngine;
import com.orderdomain.service.OrderService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class AppConfig {

    @Bean
    public OrderService orderService(MatchingEngine matchingEngine, ApplicationEventPublisher eventPublisher) {
        Account aliceAccount = new Account("Alice");
        Account bobAccount = new Account("Bob");

        Map<Long, Account> accountMap = new HashMap<>();
        accountMap.put(aliceAccount.getAccountId(), aliceAccount);
        accountMap.put(bobAccount.getAccountId(), bobAccount);

        return new OrderService(accountMap, matchingEngine, eventPublisher);
    }
}
