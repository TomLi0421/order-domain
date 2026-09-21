package com.orderdomain.cli;

import com.orderdomain.enums.OrderSide;
import com.orderdomain.model.Account;
import com.orderdomain.model.Order;

import java.util.Map;

public class Executor {
    private Account account;

    public Executor(Account account) {
        this.account = account;
    }

    public void init() {
        System.out.println("=== ORDER DOMAIN CLI v0.1 ===");
        System.out.printf("com.orderdomain.model.Account created: ID %d | Holder: %s | Balance: $0.00%n",
                account.getAccountId(), account.getHolderName());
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
                case "DEPOSIT" -> {
                    double amount = Double.parseDouble(commandsList[1]);
                    if (account.deposit(amount)) {
                        System.out.printf("SUCCESS: Deposited $%.2f. New Available Balance: $%.2f%n",
                                amount, account.getCashBalance());
                    }
                }
                case "BALANCE" -> printBalance();
                case "CREATE_ORDER" -> {
                    String symbol = commandsList[1];
                    OrderSide side = OrderSide.parseOrderSide(commandsList[2]);

                    if(side == null) {
                        System.out.println("ERROR: Side must be BUY or SELL.");
                        return false;
                    }

                    int qty = Integer.parseInt(commandsList[3]);
                    double price = Double.parseDouble(commandsList[4]);

                    Order order = account.createOrder(symbol, side, qty, price);
                    if (order != null) {
                        System.out.printf("SUCCESS: com.orderdomain.model.Order #%d Created [%s %d %s @ $%.2f] | Reserved: $%.2f%n",
                                order.orderId(), order.side(), order.quantity(),
                                order.symbol(), order.price(), account.getReservedBalance());
                    }
                }
                case "FILL_ORDER" -> {
                    long orderId = Long.parseLong(commandsList[1]);
                    Order order = account.fillOrder(orderId);

                    if (order == null) {
                        System.out.println("ERROR: com.orderdomain.model.Order not found or not PENDING.");
                    } else if (order.side().equals(OrderSide.BUY)) {
                        double settle = order.quantity() * order.price();
                        System.out.printf("SUCCESS: com.orderdomain.model.Order #%d FILLED. $%.2f deduct from Reserved Balance.%n",
                                order.orderId(), settle);
                    } else if (order.side().equals(OrderSide.SELL)) {
                        System.out.printf("SUCCESS: com.orderdomain.model.Order #%d FILLED.%n", order.orderId());
                    }
                }
                case "CANCEL_ORDER" -> {
                    long orderId = Long.parseLong(commandsList[1]);
                    Order order = account.cancelOrder(orderId);
                    if (order == null) {
                        System.out.println("ERROR: com.orderdomain.model.Order not found or not PENDING.");
                    } else {
                        double refund = order.side().equals(OrderSide.BUY) ? order.quantity() * order.price() : 0;
                        System.out.printf("SUCCESS: com.orderdomain.model.Order #%d CANCELLED. $%.2f refunded to Available Balance.%n",
                                order.orderId(), refund);
                    }
                }
                case "STATUS" -> {
                    printBalance();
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
            case "DEPOSIT" -> System.out.println("Usage: DEPOSIT <amount>");
            case "CREATE_ORDER" -> System.out.println("Usage: CREATE_ORDER <symbol> <side> <qty> <price>");
            case "FILL_ORDER" -> System.out.println("Usage: FILL_ORDER <orderId>");
            case "CANCEL_ORDER" -> System.out.println("Usage: CANCEL_ORDER <orderId>");
            default -> System.out.println("ERROR: Missing arguments. Type 'HELP' for available commands.");
        }
    }

    private void showCommandMenu() {
        System.out.println("""
                Available commands:
                DEPOSIT <amount>
                BALANCE
                CREATE_ORDER <symbol> <side> <qty> <price>
                FILL_ORDER <orderId>
                CANCEL_ORDER <orderId>
                STATUS
                HELP
                EXIT""");
    }
}
