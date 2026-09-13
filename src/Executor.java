public class Executor {
    private Account account;
    private String command;

    public Executor(Account account) {
        this.account = account;
    }

    public void init() {
        System.out.println("=== ORDER DOMAIN CLI v0.1 ===");
        System.out.printf("Account created: ID %d | Holder: %s | Balance: $%.2f\n",
                Account.getAccountId(), account.getHolderName(), account.getCashBalance());
        System.out.println("Type 'HELP' for available commands.");
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public void dispatchCommand() {
        String[] commandsList = command.split(" ");
        String action = commandsList[0];

        switch (action) {
            case "DEPOSIT" -> {
                double amount = Double.parseDouble(commandsList[1]);

                if (account.deposit(amount)) {
                    System.out.printf("SUCCESS: Deposited $%.2f. New Available Balance: $%.2f%n",
                            amount, account.getCashBalance());
                }
            }
            case "BALANCE" -> {
                double total = account.getCashBalance() + account.getReservedBalance();
                System.out.printf(
                        "Account #%d [%s] | Available: $%.2f | Reserved: $%.2f | Total: $%.2f%n",
                        Account.getAccountId(),
                        account.getHolderName(),
                        account.getCashBalance(),
                        account.getReservedBalance(),
                        total
                );
            }
            case "CREATE_ORDER" -> {
                String symbol = commandsList[1];
                String side = commandsList[2];
                int qty = Integer.parseInt(commandsList[3]);
                double price = Double.parseDouble(commandsList[4]);

                Order order = account.createOrder(symbol, side, qty, price);

                if (order != null) {
                    System.out.printf("SUCCESS: Order #%d Created [%s %d %s @ $%.2f] | Reserved: $%.2f%n",
                            order.orderId(), order.side(), order.quantity(),
                            order.symbol(), order.price(), account.getReservedBalance());
                }
            }
            case "HELP" -> {
                showCommandMenu();
            }
            case "EXIT" -> exitTerminal();
        }
    }

    private void showCommandMenu() {
        System.out.println("""
                Available commands:
                • DEPOSIT <amount>
                • BALANCE
                • CREATE_ORDER <symbol> <side> <qty> <price>
                • CANCEL_ORDER <orderId>
                • STATUS
                • HELP
                • EXIT""");
    }

    private void exitTerminal() {
        System.out.println("Shutting down Order Domain CLI. Goodbye!");
    }
}
