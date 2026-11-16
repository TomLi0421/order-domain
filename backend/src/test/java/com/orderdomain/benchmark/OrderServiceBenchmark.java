package com.orderdomain.benchmark;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.model.Account;
import com.orderdomain.service.MatchingEngine;
import com.orderdomain.service.OrderService;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import org.springframework.context.ApplicationEventPublisher;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Threads(4)
@State(Scope.Benchmark)
public class OrderServiceBenchmark {
    private OrderService orderService;
    private Map<Long, Account> accountMap;
    private MatchingEngine matchingEngine;
    private Account aliceAccount;
    private Account bobAccount;

    @Setup(Level.Iteration)
    public void init() {
        ApplicationEventPublisher events = event -> {};
        aliceAccount = new Account("alice");
        bobAccount = new Account("bob");
        accountMap = new HashMap<>(Map.of(aliceAccount.getAccountId(), aliceAccount,
                bobAccount.getAccountId(), bobAccount));
        matchingEngine = new MatchingEngine(events);
        orderService = new OrderService(accountMap, matchingEngine, events);
        orderService.deposit(aliceAccount.getAccountId(), 1e12);
        orderService.deposit(bobAccount.getAccountId(), 1e12);
    }

    @Benchmark
    @BenchmarkMode(Mode.Throughput)
    @OutputTimeUnit(TimeUnit.SECONDS)
    public void measureMatchingThroughput() {
        matchingOrder();
    }

    @Benchmark
    @BenchmarkMode(Mode.SampleTime)
    @OutputTimeUnit(TimeUnit.NANOSECONDS)
    public void measureMatchingLatency() {
        matchingOrder();
    }

    private void matchingOrder() {
        orderService.createOrder(aliceAccount.getAccountId(), "AAPL", OrderSide.BUY, 5, 10);
        orderService.createOrder(bobAccount.getAccountId(), "AAPL", OrderSide.SELL, 5, 9);
    }

    static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(OrderServiceBenchmark.class.getSimpleName())
                .forks(1)
                .build();

        new Runner(opt).run();
    }
}
