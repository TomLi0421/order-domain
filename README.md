# order-domain-cli

Single-account Java CLI for a paper order domain. One account, many orders. This is the Phase A foundation for a later matching engine — not the engine itself.

## Run

Java 17+ (or any JDK that compiles this source). From the repo root:

```bash
javac -d out/production/order-domain-cli $(find src -name '*.java')
java -cp out/production/order-domain-cli com.orderdomain.Main
```

The session starts with one account (`Alice`). Type `HELP` for commands. Input is case-insensitive.

## Commands

| Command | Behaviour |
|---|---|
| `DEPOSIT <amount>` | Add cash to available balance |
| `BALANCE` | Show available, reserved, and total cash |
| `CREATE_ORDER <symbol> <side> <qty> <price>` | Place a PENDING order. BUY reserves `qty × price`. SELL is paper (no holdings check) |
| `CANCEL_ORDER <orderId>` | Cancel a PENDING order. BUY reserved cash returns to available |
| `FILL_ORDER <orderId>` | Fill a PENDING order. BUY permanently deducts reserved cash. SELL is marked FILLED only (no cash or share transfer) |
| `STATUS` | Show balance and all orders |
| `HELP` | List commands |
| `EXIT` | Quit |

Examples:

```text
DEPOSIT 10000
CREATE_ORDER AAPL BUY 10 150
CREATE_ORDER TSLA SELL 5 200
FILL_ORDER 1
CANCEL_ORDER 2
STATUS
```

## Rules

- BUY cost = quantity × price. Create is rejected if available cash is not enough.
- Only PENDING orders can be cancelled or filled.
- Unknown `orderId`, already-filled/cancelled orders, and non-positive qty/price/amount are rejected.
- Bad numbers or missing args print an error; the CLI does not crash.

## Layout

```text
src/com/orderdomain/
├── Main.java
├── cli/Executor.java
├── model/Account.java
├── model/Order.java          (record)
└── enums/OrderSide.java      (BUY, SELL)
    └── OrderStatus.java      (PENDING, FILLED, CANCELLED)
```

Orders live in `Map<Long, Order>` on the account.

## Not in this phase

Multiple accounts, portfolio / short-sell checks, LIMIT vs MARKET, partial fills, matching / order book, persistence, REST, or UI.
