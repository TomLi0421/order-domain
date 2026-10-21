# Create an order

Create order rests a limit on the selected account and immediately tries to match that symbol. A sell that crosses a resting buy prints a trade at the buy's price. The user then checks the book, the tape, and both accounts.

## Sub-features

- `create-rest` rests Alice's buy when nothing crosses.
- `create-cross` has Bob sell through that buy and prints the trade.
- `create-book` shows the bid before the cross and an empty book after it.
- `create-settle` shows Alice charged the full reserve and Bob credited the trade amount.

## How to get to it (user POV)

- Type `SWITCH_ACCOUNT`, `DEPOSIT` when the order is a buy, then `CREATE_ORDER <symbol> <side> <qty> <price>`.
- Type `SHOW_BOOK <symbol>`, `TRADES`, and `STATUS` to see the result. `STATUS` uses the selected account.

## Driving it with order-domain-drive

Preconditions:

- `doctor` prints `doctor OK`.
- This run has not created an order. The next order id a user sees is `#1`.
- Alice and Bob still have `$0.00`.

- **Fund Alice.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SWITCH_ACCOUNT 1001` and `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- DEPOSIT 10000`. The deposit response contains `New Available Balance: $10000.00`.
- **Rest a buy.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- CREATE_ORDER AAPL BUY 10 150`. The response contains `SUCCESS: com.orderdomain.model.Order #1 Created [BUY 10 AAPL @ $150.00] | Reserved: $1500.00` and `SUCCESS: Order #1 enqueued on AAPL BUY book @ $150.00`. It does not contain `Trade #`.
- **Book shows the bid.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SHOW_BOOK AAPL`. The response contains `BIDS`, `$150.00 | orders: [1]`, and `ASKS` followed by `(empty)`.
- **Bob sells through it.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SWITCH_ACCOUNT 1002` and `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- CREATE_ORDER AAPL SELL 10 149`. The response contains `SUCCESS: com.orderdomain.model.Order #2 Created [SELL 10 AAPL @ $149.00] | Reserved: $0.00` and `SUCCESS: Trade #1 AAPL 10 @ $150.00 | Buy order #1 (account #1001), sell order #2 (account #1002)`.
- **Book is empty.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SHOW_BOOK AAPL`. Both `ASKS` and `BIDS` are followed by `(empty)`.
- **Tape.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- TRADES`. The response contains `Trade #1 AAPL 10 @ $150.00 | Buy order #1 (account #1001), sell order #2 (account #1002)` and does not start that trade line with `SUCCESS:`.
- **Bob was paid.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- STATUS`. The response contains `Account #1002 [Bob] | Available: $1500.00 | Reserved: $0.00 | Total: $1500.00` and `Order #2 [SELL 10 AAPL @ $149.00] | Status: FILLED`.
- **Alice was charged.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SWITCH_ACCOUNT 1001` and `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- STATUS`. The response contains `Account #1001 [Alice] | Available: $8500.00 | Reserved: $0.00 | Total: $8500.00` and `Order #1 [BUY 10 AAPL @ $150.00] | Status: FILLED`.
- **Proof.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py save-evidence --path .cursor/skills/verify-order-domain/artifacts/create-order/transcript.txt`. The file contains the resting book, the trade at `$150.00`, Bob's `$1500.00`, and Alice's `$8500.00`.

## Gotchas

- A buy with no cash, or with no account selected, prints `ERROR: Failed to create order.` and does not enqueue. Deposit first.
- A sell does not require a deposit. Bob can sell from `$0.00`.
- The trade price is the resting buy (`$150.00`), not Bob's `$149.00` limit.
- Quantities must be equal. A different size stays on the book and prints no trade. Do not shrink this journey to unequal sizes.
- `CREATE_ORDER` already matches. A follow-up `MATCH_ORDERS AAPL` on this empty cross prints no second trade.
- `STATUS` is the selected account only. Bob's status does not show Alice's fill.
- The create `SUCCESS` lines are not proof of the fill. The tape plus both `STATUS` views are.
