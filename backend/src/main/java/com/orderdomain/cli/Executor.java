package com.orderdomain.cli;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.model.Account;
import com.orderdomain.model.Order;
import com.orderdomain.model.Trade;
import com.orderdomain.service.AccountService;
import com.orderdomain.service.OrderBook;
import com.orderdomain.service.OrderService;
import com.orderdomain.service.PlacedOrder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Executor {

    private final AccountService accountService;
    private final OrderService orderService;
    private UUID selectedAccountId;

    public Executor(AccountService accountService, OrderService orderService ) {
        this.selectedAccountId = null;
        this.accountService = accountService;
        this.orderService = orderService;
    }

    public void init() {
        System.out.println("=== ORDER DOMAIN CLI v1.0 ===");
        for (Account account: accountService.getAllAccount()) {
            System.out.printf("com.orderdomain.model.Account created: ID %s | Holder: %s | Balance: $0.00%n",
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
                    UUID accountId = UUID.fromString(commandsList[1]);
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

                    createOrder(symbol, side, qty, price);
                }
                case "CANCEL_ORDER" -> {
                    String symbol = commandsList[1];
                    UUID orderId = UUID.fromString(commandsList[2]);
                    cancelOrder(symbol, orderId);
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
                case "TRADES" -> {
                    List<Trade> trades = orderService.getAllTrades();
                    printAllTrades(trades);
                }
                case "HELP" -> showCommandMenu();
                case "EXIT" -> {
                    System.out.println("Shutting down com.orderdomain.model.Order Domain CLI. Goodbye!");
                    return true;
                }
                default -> System.out.println("ERROR: Unknown command. Type 'HELP' for available commands.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("ERROR: ID, Quantity, and Price must be valid values.");
        } catch (ArrayIndexOutOfBoundsException e) {
            printUsage(action);
        }

        return false;
    }

    private void printBalance() {
        Account account = accountService.getAccountById(selectedAccountId);
        if (account == null) {
            System.out.println("ERROR: No account selected. Use SWITCH_ACCOUNT <accountId>.");
            return;
        }
        double total = account.getCashBalance() + account.getReservedBalance();
        System.out.printf(
                "com.orderdomain.model.Account #%s [%s] | Available: $%.2f | Reserved: $%.2f | Total: $%.2f%n",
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
            case "CANCEL_ORDER" -> System.out.println("Usage: CANCEL_ORDER <symbol> <orderId>");
            case "MATCH_ORDERS" -> System.out.println("Usage: MATCH_ORDERS <symbol>");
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
                CANCEL_ORDER <symbol> <orderId>
                MATCH_ORDERS <symbol>
                STATUS
                SHOW_BOOK <symbol>
                TRADES
                HELP
                EXIT""");
    }

    private void switchAccount(UUID accountId) {
        Account account = accountService.getAccountById(selectedAccountId);
        if (account == null) {
            System.out.println("ERROR: Account id not exist.");
            return;
        }

        selectedAccountId = accountId;
        System.out.printf("SUCCESS: Switched to com.orderdomain.model.Account #%s [%s]%n",
                account.getAccountId(), account.getHolderName());
    }

    private void deposit(double amount) {
        boolean success = accountService.deposit(selectedAccountId, amount);
        if (success) {
            Account account = accountService.getAccountById(selectedAccountId);
            System.out.printf("SUCCESS: %s's account deposited $%.2f. New Available Balance: $%.2f%n",
                    account.getHolderName(), amount, account.getCashBalance());
        } else {
            System.out.println("ERROR: Deposit failed.");
        }
    }

    private void createOrder(String symbol, OrderSide side, int qty, double price) {
        if (side == null) {
            System.out.println("ERROR: Side must be BUY or SELL.");
            return;
        }

        PlacedOrder placedOrder = orderService.createOrder(selectedAccountId, symbol, side, qty, price);
        if (placedOrder.order() == null) {
            System.out.println("ERROR: Failed to create order.");
            return;
        }

        // TODO: fix the reserve balance
        System.out.printf("SUCCESS: com.orderdomain.model.Order #%s Created [%s %d %s @ $%.2f] | Reserved: $%.2f%n",
                placedOrder.order().orderId(), placedOrder.order().side(), placedOrder.order().quantity(),
                placedOrder.order().symbol(), placedOrder.order().price(), 100);

        System.out.printf("SUCCESS: Order #%s enqueued on %s %s book @ $%.2f%n",
                placedOrder.order().orderId(), placedOrder.order().symbol(),
                placedOrder.order().side(), placedOrder.order().price());

        for (Trade trade: placedOrder.trades()) {
            System.out.printf(
                    "SUCCESS: Trade #%s %s %d @ $%.2f | Buy order #%s (account #%s), sell order #%s (account #%s)%n",
                    trade.tradeId(), trade.symbol(), trade.quantity(), trade.price(),
                    trade.buyOrderId(), trade.buyerAccountId(),
                    trade.sellOrderId(), trade.sellerAccountId());
        }
    }

    private void cancelOrder(String symbol, UUID orderId) {
        Order order = orderService.cancelOrder(selectedAccountId, symbol, orderId);

        if (order == null) {
            System.out.println("ERROR: Order not found or not PENDING.");
            return;
        }

        double refund = order.side().equals(OrderSide.BUY) ? order.quantity() * order.price() : 0;
        System.out.printf("SUCCESS: com.orderdomain.model.Order #%s CANCELLED. $%.2f refunded to Available Balance.%n",
                order.orderId(), refund);
    }

    private void accountStatus() {
        Account account = accountService.getAccountById(selectedAccountId);
        if (account == null) {
            System.out.println("ERROR: No account selected. Use SWITCH_ACCOUNT <accountId>.");
            return;
        }

        printBalance();

        // TODO: fix the account order
//        Map<UUID, Order> orders = orderService.getOrders(account.getAccountId());
        Map<UUID, Order> orders = new HashMap<>();

        if (orders.isEmpty()) {
            System.out.println("No order on this account.");
        } else {
            for (Order order: orders.values()) {
                System.out.printf("com.orderdomain.model.Order #%s [%s %d %s @ $%.2f] | Status: %s%n",
                        order.orderId(), order.side(), order.quantity(),
                        order.symbol(), order.price(), order.status());
            }
        }
    }

    private void showOrderbook(String symbol) {
        OrderBook orderBook = orderService.getOrderBook(symbol);
        if (orderBook == null) {
            System.out.printf("ERROR: No order book for %s.%n", symbol);
            return;
        }

        System.out.println(orderBook);
    }

    private void matchingOrder(String symbol) {
        List<Trade> trades = orderService.match(symbol);

        for (Trade trade: trades) {
            System.out.printf(
                    "SUCCESS: Trade #%s %s %d @ $%.2f | Buy order #%s (account #%s), sell order #%s (account #%s)%n",
                    trade.tradeId(), trade.symbol(), trade.quantity(), trade.price(),
                    trade.buyOrderId(), trade.buyerAccountId(),
                    trade.sellOrderId(), trade.sellerAccountId());
        }
    }

    public void printAllTrades(List<Trade> trades) {
        if (trades.isEmpty()) {
            System.out.println("No trades.");
            return;
        }

        for (Trade trade : trades) {
            System.out.printf(
                    "Trade #%s %s %d @ $%.2f | Buy order #%s (account #%s), sell order #%s (account #%s)%n",
                    trade.tradeId(), trade.symbol(), trade.quantity(), trade.price(),
                    trade.buyOrderId(), trade.buyerAccountId(),
                    trade.sellOrderId(), trade.sellerAccountId());
        }
    }
}
