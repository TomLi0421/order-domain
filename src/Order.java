public record Order (long orderId, long accountId, String symbol,
                     String side, int quantity, double price, String status) {
    private static long nextOrderId = 1;

    public Order(long accountId, String symbol, String side, int quantity, double price) {
        this(nextOrderId++, accountId, symbol, side, quantity, price, "PENDING");
    }
}
