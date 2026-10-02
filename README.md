# order-domain-cli

Two-account Java CLI for a paper limit order book. Alice and Bob place orders, the book keeps price-time priority, and each `CREATE_ORDER` runs the matcher for that symbol.

## Run

Java 17+ (or any JDK that compiles this source). From the repo root:

```bash
javac -d out/production/order-domain-cli $(find src -name '*.java' ! -name '*Test.java')
java -cp out/production/order-domain-cli com.orderdomain.Main
```

`*Test.java` is left out of that compile. `AccountTest`, `OrderBookTest`, and `MatchingEngineTest` import JUnit, so compiling every file under `src/` fails unless JUnit is on the classpath.

The session starts with two accounts: Alice (`1001`) and Bob (`1002`). Type `HELP` for commands. Input is case-insensitive.

## Commands

| Command | Behaviour |
|---|---|
| `SWITCH_ACCOUNT <accountId>` | Choose which account the next `DEPOSIT`, `CREATE_ORDER`, `CANCEL_ORDER`, `BALANCE`, and `STATUS` use |
| `DEPOSIT <amount>` | Add cash to the selected account's available balance |
| `BALANCE` | Show available, reserved, and total cash |
| `CREATE_ORDER <symbol> <side> <qty> <price>` | Place a PENDING order, rest it on that symbol's book, then match. BUY reserves `qty × price`. SELL does not check holdings |
| `CANCEL_ORDER <orderId>` | Cancel a PENDING order on the selected account and remove it from the book. BUY reserved cash returns to available |
| `MATCH_ORDERS <symbol>` | Run the matcher again. `CREATE_ORDER` already does this for the new order's symbol |
| `SHOW_BOOK <symbol>` | Print asks high to low, then bids high to low. Each level lists order ids in FIFO order |
| `TRADES` | Print the session trade tape |
| `STATUS` | Show the selected account's balance and orders |
| `HELP` | List commands |
| `EXIT` | Quit |

## Demo

Alice rests a buy. Bob then sells through that price. The second `CREATE_ORDER` matches immediately at the resting buy price, **150**.

```text
SWITCH_ACCOUNT 1001
DEPOSIT 10000
CREATE_ORDER AAPL BUY 10 150
SHOW_BOOK AAPL
SWITCH_ACCOUNT 1002
CREATE_ORDER AAPL SELL 10 149
SHOW_BOOK AAPL
TRADES
STATUS
```

`SHOW_BOOK` after Alice's order, before Bob's sell:

```text
=== AAPL ORDER BOOK ===
ASKS
  (empty)
BIDS
  $150.00 | orders: [1]
```

Bob's `CREATE_ORDER` prints:

```text
SUCCESS: Trade #1 AAPL 10 @ $150.00 | Buy order #1 (account #1001), sell order #2 (account #1002)
```

`SHOW_BOOK` afterwards has an empty bid and an empty ask. `TRADES` prints the same trade without the `SUCCESS` prefix. Alice reserved `10 × 150` and is charged that full amount. Bob's available cash increases by `1500`. Both orders are `FILLED`.

If the sell had been resting and the buy arrived later, the trade price would be the sell's price. When the buyer's limit is above that price, the unused reserve returns to available cash.

Prices that do not cross stay on the book. The automatic match on `CREATE_ORDER` changes nothing:

```text
SWITCH_ACCOUNT 1001
CREATE_ORDER AAPL BUY 10 148
SWITCH_ACCOUNT 1002
CREATE_ORDER AAPL SELL 10 150
MATCH_ORDERS AAPL
SHOW_BOOK AAPL
```

## Rules

- A match requires `best bid >= best ask` and equal quantities. Different sizes stay on the book. There are no partial fills.
- The trade price is the resting order's limit (the order that was already on the book).
- Only the front order at the best bid and the best ask is considered.
- Only PENDING orders can be cancelled or filled.
- Unknown ids, non-positive amounts, and a missing book print an error. The CLI does not crash.

## Layout

```text
src/com/orderdomain/
├── Main.java
├── cli/Executor.java
├── enums/OrderSide.java      (BUY, SELL)
├── enums/OrderStatus.java    (PENDING, FILLED, CANCELLED)
├── model/Account.java
├── model/AccountTest.java    (JUnit; not part of the CLI)
├── model/Order.java          (record)
├── model/Trade.java          (record)
└── service/
    ├── OrderBook.java
    ├── OrderBookTest.java       (JUnit; not part of the CLI)
    ├── MatchingEngine.java
    └── MatchingEngineTest.java  (JUnit; not part of the CLI)
```

Orders live on the account. The book stores price levels and order ids only.

## Not in this phase

A third account, portfolio or short-sell checks, market orders, partial fills, persistence, REST, UI, or threads.
