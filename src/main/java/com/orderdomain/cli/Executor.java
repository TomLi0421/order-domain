package com.orderdomain.cli;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.model.Account;
import com.orderdomain.model.Order;
import com.orderdomain.model.Trade;
import com.orderdomain.service.MatchingEngine;
import com.orderdomain.service.OrderBook;

import java.util.HashMap;
import java.util.Map;

public class Executor {
    // The account list should only have one buyer and one seller
    private Map<Long, Account> accountMap;
    private long selectedAccountId;
    private Map<String, OrderBook> orderBookMap; // Symbol -> OrderBook
    private MatchingEngine matchingEngine;

    public Executor(Map<Long, Account> accountMap, MatchingEngine matchingEngine) {
        this.accountMap = accountMap;
        this.selectedAccountId = -1;
        this.orderBookMap = new HashMap<>();
        this.matchingEngine = matchingEngine;
    }

    public void init() {
        System.out.println("=== ORDER DOMAIN CLI v1.0 ===");
        for (Account account: accountMap.values()) {
            System.out.printf("com.orderdomain.model.Account created: ID %d | Holder: %s | Balance: $0.00%n",
                    account.getAccountId(), account.getHolderName());
        }
        System.out.println("Type 'HELP' for available commands.");
    }

    public boolean dispatchCommand(String line) {
        if (line == null || line.isBlank()) {
            return false;
        }

        String[] commandsList = line.split("\\s+");
        String action = commandsList[0];

        try {
            switch (action) {
                case "SWITCH_ACCOUNT" -> {
                    long accountId = Long.parseLong(commandsList[1]);

                    switchAccount(accountId);
                }
                case "DEPOSIT" -> {
                    double amount = Double.parseDouble(commandsList[1]);

                    deposit(amount);
                }
                case "BALANCE" -> printBalance();
                case "CREATE_ORDER" -> {
                    OrderSide side = OrderSide.parseOrderSide(commandsList[2]);
                    String symbol = commandsList[1];
                    int qty = Integer.parseInt(commandsList[3]);
                    double price = Double.parseDouble(commandsList[4]);

                    boolean isCreateOrderSuccess = createOrder(symbol, side, qty, price);
                    if (isCreateOrderSuccess) matchingOrder(symbol);
                }
                case "CANCEL_ORDER" -> {
                    long orderId = Long.parseLong(commandsList[1]);

                    cancelOrder(orderId);
                }
                case "MATCH_ORDERS" -> {
                    String symbol = commandsList[1];

                    matchingOrder(symbol);
                }
                case "STATUS" -> accountStatus();
                case "SHOW_BOOK" -> {
                    String symbol = commandsList[1];

                    showOrderbook(symbol);
                }
                case "TRADES" -> printAllTrades();
                case "HELP" -> showCommandMenu();
                case "EXIT" -> {
                    System.out.println("Shutting down com.orderdomain.model.Order Domain CLI. Goodbye!");
                    return true;
                }
                default -> System.out.println("ERROR: Unknown command. Type 'HELP' for available commands.");
            }
        } catch (NumberFormatException e) {
            System.out.println("ERROR: Quantity and Price must be valid numbers.");
        } catch (ArrayIndexOutOfBoundsException e) {
            printUsage(action);
        }

        return false;
    }

    private void printBalance() {
        Account account = accountMap.get(selectedAccountId);
        double total = account.getCashBalance() + account.getReservedBalance();
        System.out.printf(
                "com.orderdomain.model.Account #%d [%s] | Available: $%.2f | Reserved: $%.2f | Total: $%.2f%n",
                account.getAccountId(),
                account.getHolderName(),
                account.getCashBalance(),
                account.getReservedBalance(),
                total
        );
    }

    private void printUsage(String action) {
        switch (action) {
            case "SWITCH_ACCOUNT" -> System.out.println("Usage: SWITCH_ACCOUNT <accountId>");
            case "DEPOSIT" -> System.out.println("Usage: DEPOSIT <amount>");
            case "CREATE_ORDER" -> System.out.println("Usage: CREATE_ORDER <symbol> <side> <qty> <price>");
            case "CANCEL_ORDER" -> System.out.println("Usage: CANCEL_ORDER <orderId>");
            case "MATCH_ORDERS" -> System.out.println("Usage: MATCH_ORDERS <symbol>"); // TODO: should change it to auto match
            case "SHOW_BOOK" -> System.out.println("Usage: SHOW_BOOK <symbol>");
            default -> System.out.println("ERROR: Missing arguments. Type 'HELP' for available commands.");
        }
    }

    private void showCommandMenu() {
        System.out.println("""
                Available commands:
                SWITCH_ACCOUNT <accountId>
                DEPOSIT <amount>
                BALANCE
                CREATE_ORDER <symbol> <side> <qty> <price>
                CANCEL_ORDER <orderId>
                MATCH_ORDERS <symbol>
                STATUS
                SHOW_BOOK <symbol>
                TRADES
                HELP
                EXIT""");
    }

    private void switchAccount(Long accountId) {
        if (!accountMap.containsKey(accountId)) {
            System.out.println("ERROR: Account id not exist.");
            return;
        }

        selectedAccountId = accountId;
        Account account = accountMap.get(accountId);
        System.out.printf("SUCCESS: Switched to com.orderdomain.model.Account #%d [%s]%n",
                account.getAccountId(), account.getHolderName());
    }

    private void deposit(double amount) {
        Account account = accountMap.get(selectedAccountId);

        if (account.deposit(amount)) {
            System.out.printf("SUCCESS: %s's account deposited $%.2f. New Available Balance: $%.2f%n",
                    account.getHolderName(), amount, account.getCashBalance());
        }
    }

    private boolean createOrder(String symbol, OrderSide side, int qty, double price) {
        if(side == null) {
            System.out.println("ERROR: Side must be BUY or SELL.");
            return false;
        }

        Account account = accountMap.get(selectedAccountId);

        Order order = account.createOrder(symbol, side, qty, price);
        if (order == null) return false;

        System.out.printf("SUCCESS: com.orderdomain.model.Order #%d Created [%s %d %s @ $%.2f] | Reserved: $%.2f%n",
                order.orderId(), order.side(), order.quantity(),
                order.symbol(), order.price(), account.getReservedBalance());

        // Register order link with the account
        matchingEngine.getOrderMap().put(order.orderId(), order);

        if (orderBookMap.containsKey(order.symbol())) {
            // Order book exist
            OrderBook orderBook = orderBookMap.get(order.symbol());
            orderBook.enqueueOrder(order);

        } else {
            OrderBook orderBook = new OrderBook(order.symbol());
            orderBook.enqueueOrder(order);
            orderBookMap.put(order.symbol(), orderBook);
        }

        System.out.printf(
                "SUCCESS: Order #%d enqueued on %s %s book @ $%.2f%n",
                order.orderId(), order.symbol(), order.side(), order.price());

        return true;
    }

    private void cancelOrder(long orderId) {
        Account account = accountMap.get(selectedAccountId);
        Order order = account.cancelOrder(orderId);

        if (order == null) {
            System.out.println("ERROR: com.orderdomain.model.Order not found or not PENDING.");
            return;
        } else  if (!orderBookMap.containsKey(order.symbol())) {
            System.out.printf("ERROR: No order book for %s.%n", order.symbol());
            return;
        }

        double refund = order.side().equals(OrderSide.BUY) ? order.quantity() * order.price() : 0;
        System.out.printf("SUCCESS: com.orderdomain.model.Order #%d CANCELLED. $%.2f refunded to Available Balance.%n",
                order.orderId(), refund);

        OrderBook orderBook = orderBookMap.get(order.symbol());
        boolean isCancelOrderSuccess = orderBook.dequeueOrder(order);

        if (!isCancelOrderSuccess) {
            System.out.printf("ERROR: Order #%d is not on the %s %s book @ $%.2f%n",
                    order.orderId(), order.symbol(), order.side(), order.price());
            return;
        }

        boolean levelRemains = order.side().equals(OrderSide.BUY)
                ? orderBook.getBids().containsKey(order.price())
                : orderBook.getAsks().containsKey(order.price());
        if (!levelRemains) {
            System.out.printf("SUCCESS: Price $%.2f removed from the %s %s book.%n",
                    order.price(), order.symbol(), order.side());
        }

        if (orderBook.getBids().isEmpty() && orderBook.getAsks().isEmpty())
            orderBookMap.remove(order.symbol());
    }

    private void accountStatus() {
        printBalance();

        Account account = accountMap.get(selectedAccountId);
        Map<Long, Order> orders = account.getOrders();

        if (orders.isEmpty()) {
            System.out.println("No order on this account.");
        } else {
            for (Order order: orders.values()) {
                System.out.printf("com.orderdomain.model.Order #%d [%s %d %s @ $%.2f] | Status: %s%n",
                        order.orderId(), order.side(), order.quantity(),
                        order.symbol(), order.price(), order.status());
            }
        }
    }

    private void showOrderbook(String symbol) {
        if (!orderBookMap.containsKey(symbol)) {
            System.out.printf("ERROR: No order book for %s.%n", symbol);
            return;
        }

        OrderBook orderBook = orderBookMap.get(symbol);
        System.out.println(orderBook.toString());
    }

    private void matchingOrder(String symbol) {
        if (!orderBookMap.containsKey(symbol)) {
            System.out.println("Order book does not exist");
            return;
        }

        while (true) {
            OrderBook orderBook = orderBookMap.get(symbol);
            if (!matchingEngine.match(orderBook, accountMap)) {
                if (restingOrdersMissing(orderBook)) {
                    System.out.println("ERROR: Unable to match. Bid or ask order was not found.");
                }
                break;
            }

            Trade trade = matchingEngine.getTrades().getLast();
            System.out.printf(
                    "SUCCESS: Trade #%d %s %d @ $%.2f | Buy order #%d (account #%d), sell order #%d (account #%d)%n",
                    trade.tradeId(), trade.symbol(), trade.quantity(), trade.price(),
                    trade.buyOrderId(), trade.buyerAccountId(),
                    trade.sellOrderId(), trade.sellerAccountId());
        }
    }

    private boolean restingOrdersMissing(OrderBook orderBook) {
        if (orderBook.getBids().isEmpty() || orderBook.getAsks().isEmpty()) return false;

        double bid = orderBook.getBids().firstKey();
        double ask = orderBook.getAsks().firstKey();
        if (bid < ask) return false;

        Long bidOrderId = orderBook.getBids().get(bid).peek();
        Long askOrderId = orderBook.getAsks().get(ask).peek();
        if (bidOrderId == null || askOrderId == null) return true;

        Map<Long, Order> orderMap = matchingEngine.getOrderMap();
        return !orderMap.containsKey(bidOrderId) || !orderMap.containsKey(askOrderId);
    }

    private void printAllTrades() {
        matchingEngine.printAllTrades();
    }
}
