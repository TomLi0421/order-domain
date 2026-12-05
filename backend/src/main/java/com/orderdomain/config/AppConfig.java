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
        Map<Long, Account> accountMap = new HashMap<>();
        return new OrderService(accountMap, matchingEngine, eventPublisher);
    }
}
