public class Account {
    private static long accountId = 1000;
    private String holderName;
    private double cashBalance;
    private double reservedBalance;

    public Account(String holderName) {
        accountId = accountId + 1;
        this.holderName = holderName;
    }

    public static long getAccountId() {
        return accountId;
    }

    public String getHolderName() {
        return holderName;
    }

    public double getCashBalance() {
        return cashBalance;
    }

    public double getReservedBalance() {
        return reservedBalance;
    }

    public boolean deposit(double amount) {
        // Rejects non-positive amounts
        if (amount <= 0) {
            System.out.println("ERROR: Deposit amount must be greater than zero.");
            return false;
        }

        cashBalance += amount;
        return true;
    }

    public boolean reserveFunds(double amount) {
        if (amount < 0) {
            System.out.println("Amount cannot be negative.");
            return false;
        }

        if (amount > cashBalance) {
            System.out.printf("ERROR: Insufficient available funds. Required: $%.2f, Available: $%.2f\n", amount, cashBalance);
            return false;
        }

        cashBalance -= amount;
        reservedBalance += amount;
        return true;
    }

    public boolean releaseFunds(double amount) {
        if (amount < 0) {
            System.out.println("Amount cannot be negative.");
            return false;
        }

        if (amount > reservedBalance) {
            System.out.println("Not enough amount in the reserved balance account.");
            return false;
        }

        reservedBalance -= amount;
        cashBalance += amount;

        System.out.println("Balance " + cashBalance);
        System.out.println("Reserved Balance " + reservedBalance);

        return true;
    }

    public void deductReserved(double amount) {
        if (amount < 0) {
            System.out.println("Amount cannot be negative.");
            return;
        }

        if (amount > reservedBalance) {
            System.out.println("Not enough amount in the reserved balance account.");
            return;
        }

        reservedBalance -= amount;
        System.out.println("Reserved Balance " + reservedBalance);
    }

    public Order createOrder(String symbol, String side, int qty, double price) {
        double totalCost = qty * price;
        if (!reserveFunds(totalCost)) {
            return null;
        }

        return new Order(accountId, symbol, side, qty, price);
    }
}
