# order-domain

Two-account paper limit order book. Alice (`1001`) and Bob (`1002`) place orders; the book keeps price-time priority. `OrderService.createOrder` rests the order and auto-matches that symbol once. The same service backs the CLI and the Spring Boot REST API.

The backend lives in this directory; the repo root [README.md](../README.md) describes the monorepo and the `frontend/` app.

## Run

Java **25** or newer. `Executor` calls `List.getLast()`, and the Maven compiler release is **25**. The app is Spring Boot **4.1.1** (`spring-boot-starter-webmvc`). From **`backend/`**, `./mvnw` downloads Maven 3.8.7 on first use.

```bash
cd backend   # if you are at the repo root
./mvnw test
./mvnw spring-boot:run
./mvnw package
java -jar target/order-domain-1.0-SNAPSHOT.jar
```

`./mvnw test` runs `AccountTest`, `OrderBookTest`, `MatchingEngineTest`, `OrderServiceTest`, and `OrderDomainApplicationTests` (JUnit Jupiter 6 via `spring-boot-starter-webmvc-test`). It does not run the JMH benchmark. `spring-boot:run` and the packaged jar start `com.orderdomain.OrderDomainApplication` on port **8080**. The CLI remains `com.orderdomain.Main` (run that class directly for the interactive demo). Build output stays in `target/`, which is gitignored.

`AppConfig` seeds Alice and Bob and exposes `OrderService` as a bean. `MatchingEngine` is a `@Component`. Controllers and the CLI both call `OrderService`; they only parse input and print or map HTTP status.

## REST API

Base path: `/api/v1`. Seeded accounts are Alice (`1001`) and Bob (`1002`). Money is JSON numbers (`double`). Failed writes return 4xx JSON `{"status":…,"message":…}`.

| Method | Path | Behaviour |
|---|---|---|
| `GET` | `/accounts` | List Alice and Bob |
| `GET` | `/accounts/{id}` | One account (balance and orders). Unknown id → 404 |
| `POST` | `/accounts/{id}/deposits` | Body `{"amount":10000}`. Rejects non-positive amount |
| `POST` | `/orders` | Body `accountId`, `symbol`, `side`, `quantity`, `price`. Rests, auto-matches once, returns `{trades, order}` |
| `DELETE` | `/orders/{symbol}/{orderId}` | Body `{"accountId":1001}`. Cancel a PENDING order owned by that account on that symbol |
| `GET` | `/books/{symbol}` | Asks and bids. Each price maps order id → quantity. Unknown symbol → empty book |
| `POST` | `/books/{symbol}/match` | Explicit match loop (same as CLI `MATCH_ORDERS`). Returns trades from that call, possibly empty |
| `GET` | `/trades` | Session trade tape |
| `GET` | `/trades/{symbol}` | Tape filtered by symbol |

### Crossing demo (curl)

Alice rests a buy. Bob sells through that price. The second `POST /orders` matches immediately at the resting buy price, **150**.

```bash
curl -s -X POST http://localhost:8080/api/v1/accounts/1001/deposits \
  -H 'Content-Type: application/json' \
  -d '{"amount":10000}'

curl -s -X POST http://localhost:8080/api/v1/orders \
  -H 'Content-Type: application/json' \
  -d '{"accountId":1001,"symbol":"AAPL","side":"BUY","quantity":10,"price":150}'

curl -s -X POST http://localhost:8080/api/v1/orders \
  -H 'Content-Type: application/json' \
  -d '{"accountId":1002,"symbol":"AAPL","side":"SELL","quantity":10,"price":149}'

curl -s http://localhost:8080/api/v1/books/AAPL
curl -s http://localhost:8080/api/v1/trades
curl -s http://localhost:8080/api/v1/accounts/1001
curl -s http://localhost:8080/api/v1/accounts/1002
```

Expect one trade at **150**, empty bid/ask at those levels, Alice charged `1500` from reserved, Bob's available cash up by `1500`, both orders `FILLED`.

### Non-crossing demo (curl)

```bash
curl -s -X POST http://localhost:8080/api/v1/orders \
  -H 'Content-Type: application/json' \
  -d '{"accountId":1001,"symbol":"AAPL","side":"BUY","quantity":10,"price":148}'

curl -s -X POST http://localhost:8080/api/v1/orders \
  -H 'Content-Type: application/json' \
  -d '{"accountId":1002,"symbol":"AAPL","side":"SELL","quantity":10,"price":150}'

curl -s -X POST http://localhost:8080/api/v1/books/AAPL/match
curl -s http://localhost:8080/api/v1/books/AAPL
```

Both orders rest. The match endpoint returns no trades. The book still shows both sides.

## CLI

Run `com.orderdomain.Main`. Type `HELP` for commands. Input is case-insensitive.

`OrderService.createOrder` returns a `PlacedOrder` (the new order plus trades from that one auto-match). The CLI prints those trades and does not call match again. `MATCH_ORDERS` still runs an explicit match for the non-crossing case.

| Command | Behaviour |
|---|---|
| `SWITCH_ACCOUNT <accountId>` | Choose which account the next `DEPOSIT`, `CREATE_ORDER`, `CANCEL_ORDER`, `BALANCE`, and `STATUS` use |
| `DEPOSIT <amount>` | Add cash to the selected account's available balance |
| `BALANCE` | Show available, reserved, and total cash |
| `CREATE_ORDER <symbol> <side> <qty> <price>` | Place a PENDING order, rest it, auto-match once. BUY reserves `qty × price`. SELL does not check holdings |
| `CANCEL_ORDER <symbol> <orderId>` | Cancel a PENDING order on the selected account and remove it from that symbol's book. BUY reserved cash returns to available |
| `MATCH_ORDERS <symbol>` | Run the matcher again. `CREATE_ORDER` already does this for the new order's symbol |
| `SHOW_BOOK <symbol>` | Print asks high to low, then bids high to low. Each level lists order ids in FIFO order |
| `TRADES` | Print the session trade tape |
| `STATUS` | Show the selected account's balance and orders |
| `HELP` | List commands |
| `EXIT` | Quit |

### CLI crossing demo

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

Bob's `CREATE_ORDER` prints a trade line like:

```text
SUCCESS: Trade #1 AAPL 10 @ $150.00 | Buy order #1 (account #1001), sell order #2 (account #1002)
```

`SHOW_BOOK` afterwards has an empty bid and an empty ask. `TRADES` prints the same trade without the `SUCCESS` prefix. Alice reserved `10 × 150` and is charged that full amount. Bob's available cash increases by `1500`. Both orders are `FILLED`.

If the sell had been resting and the buy arrived later, the trade price would be the sell's price. When the buyer's limit is above that price, the unused reserve returns to available cash.

### CLI non-crossing demo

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
- Unknown ids, non-positive amounts, and a missing book print an error on the CLI. Controllers map failures to 4xx JSON. The process does not crash.
- `Account` does not print. `deposit` returns `false`, and `createOrder` fails, when the amount, quantity, price, or side is invalid or cash is short. `Executor` prints the error after `OrderService` returns that result.

## Concurrency

The book, tape, and balances must stay consistent when more than one thread calls in at once (for example overlapping REST requests).

The approach is **per-symbol serialization plus per-account locks**. Each symbol has its own lock (`symbolLockMap`). `createOrder`, `cancelOrder`, `match`, and `getOrderBook` take that symbol's lock, so two symbols can proceed in parallel. Account cash, reserved cash, and fills use a separate lock per account (`accountLockMap`). `deposit`, `getCashBalance`, and `getReservedBalance` take only the account lock. When a path needs both (placing or cancelling an order, or filling two accounts in `match`), it takes the symbol lock first, then account locks in ascending `accountId` order, to avoid deadlock.

`createOrder` holds the placing account's lock only around reserve and enqueue, then releases it before `match` (it still holds the symbol lock). `MatchingEngine.match` locks both the buyer and the seller, smaller `accountId` first, and returns the `Trade` it just produced, or `null` if nothing matched. The shared tape is a `CopyOnWriteArrayList`; `getAllTrades` and `getAllTrades(symbol)` return a snapshot copy and do not use the service instance lock.

Getters return a **snapshot** or a value taken under the lock, not a live book or tape. `getOrderBook` returns `OrderBook.snapshot()` taken under the symbol lock. `getCashBalance` and `getReservedBalance` read under the account lock. The golden source stays inside the service. Changing a returned book snapshot does not change the real book; writes still go through `createOrder`, `cancelOrder`, `match`, and `deposit`.

Do not treat `MatchingEngine.getOrderMap()`, or a live `Account` from `account()` / `getAccountMap()`, as a thread-safe public API. `account()` is safe for an existence check (`null` or not). Adapters should read balances through `getCashBalance` / `getReservedBalance`, and should read and write only through `OrderService`.

This is correctness first, not a lock-free book. `OrderServiceTest` covers concurrent create, double-fill, and cancel-versus-match. The repeatable JMH baseline is documented in [Benchmark](#benchmark).

## Benchmark

A basic JMH baseline, not a production performance suite. The result below was recorded under the earlier coarse lock on `OrderService`. This branch uses per-symbol and per-account locks; re-run and replace the numbers if you want a new official baseline. `./mvnw test` does not run it.

Setup in `src/test/java/com/orderdomain/benchmark/OrderServiceBenchmark.java`:

- 4 JMH threads sharing one `OrderService`
- A fresh `OrderService` and deposits at the start of each warmup and measurement iteration (`@Setup(Level.Iteration)`)
- One symbol, `AAPL`
- Each benchmark operation is one crossing pair: Alice `BUY 5 @ 10`, then Bob `SELL 5 @ 9`
- Throughput is pairs per second; latency is sample time per pair in nanoseconds (p50 / p99 come from the sample mode)
- One fork (`-f 1`); other JMH defaults apply for warmup and measurement

From `backend/`:

```bash
cd backend   # if you are at the repo root
./mvnw -DskipTests test-compile
./mvnw -DskipTests org.codehaus.mojo:exec-maven-plugin:3.5.1:java \
  -Dexec.classpathScope=test \
  -Dexec.mainClass=org.openjdk.jmh.Main \
  -Dexec.args="OrderServiceBenchmark -f 1"
```

This starts JMH's own `Main`, so it does not depend on `OrderServiceBenchmark.main`. You can also run `org.openjdk.jmh.Main` from the IDE with the same include argument. If you want to run `OrderServiceBenchmark` itself, its `main` must be `public static void main`.

Each warmup and measurement iteration starts with a fresh `OrderService`, accounts, engine, and deposits (`@Setup(Level.Iteration)`). The trade tape and account order maps can still grow within one iteration, so later samples in that iteration can drift. Treat the number as a coarse baseline. Re-run on a quiet machine and replace the result below.

### Recent result

- Date: 2026-11-16 (Hong Kong time)
- Machine: Ubuntu 26.04.1 LTS, Intel Core Ultra 5 225H × 14, JDK Temurin 25
- `measureMatchingThroughput` (`thrpt`): 1130656.187 ± 514570.274 ops/s (Cnt = 5)
- `measureMatchingLatency` sample: p50 1626.000 ns/op, p90 4400.000 ns/op, p99 96896.000 ns/op

The throughput error bar is wide; treat this as a coarse baseline, not a precise rating. p99 (~97 µs) is a long tail versus p50 / p90.

## Layout

Paths below are under `backend/`.

```text
src/main/java/com/orderdomain/
├── Main.java                      (CLI entry)
├── OrderDomainApplication.java    (Boot entry)
├── config/AppConfig.java          (seeds Alice/Bob, OrderService bean)
├── cli/Executor.java
├── contoller/                     (REST; package name as in source)
│   ├── AccountsController.java
│   ├── BooksController.java
│   ├── OrdersController.java
│   └── TradesController.java
├── dto/
│   ├── request/                   (Deposit, CreateOrder, CancelOrder)
│   └── response/                  (CreateOrderResponse, OrderBookResponse)
├── enums/OrderSide.java           (BUY, SELL)
├── enums/OrderStatus.java         (PENDING, FILLED, CANCELLED)
├── model/Account.java
├── model/Order.java               (record)
├── model/Trade.java               (record)
└── service/
    ├── OrderBook.java
    ├── MatchingEngine.java
    ├── OrderService.java          (deposit, create+auto-match, cancel, match, reads)
    └── PlacedOrder.java           (order + trades from one create)
src/test/java/com/orderdomain/
├── OrderDomainApplicationTests.java
├── benchmark/OrderServiceBenchmark.java  (JMH throughput + latency)
├── model/AccountTest.java
└── service/
    ├── OrderBookTest.java
    ├── MatchingEngineTest.java
    └── OrderServiceTest.java     (concurrent create, double-fill, cancel-vs-match)
```

Orders live on the account. The book stores price levels and order ids only. `OrderService` owns the account map, one book per symbol, and the matcher. Adapters read and write only through `OrderService` (except `BooksController`, which resolves order quantities from `MatchingEngine.getOrderMap()` when building the book response).

## Not in this phase

WebSocket fan-out, a Next.js UI wired to this API (see `frontend/` at repo root), portfolio or short-sell checks, market orders, partial fills, persistence, security, JPA, Kafka/Redis, or a third account.
