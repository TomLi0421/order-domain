# Cancel an order

Cancel removes a pending order from the selected account and from the book. A cancelled buy returns its reserved cash. The user proves that with `BALANCE`, `STATUS`, and `SHOW_BOOK`.

## Sub-features

- `cancel-pending` cancels Alice's resting buy.
- `cancel-refund` returns `qty × price` to available cash.
- `cancel-book` drops the symbol's book when that order was the only one on it.
- `cancel-reject` refuses a filled order, an unknown id, and an order owned by the other account.

## How to get to it (user POV)

- Type `CANCEL_ORDER <orderId>` while the owning account is selected.
- Type `BALANCE`, `STATUS`, and `SHOW_BOOK <symbol>` to see the refund and the empty book.

## Driving it with order-domain-drive

Preconditions:

- `doctor` prints `doctor OK`.
- This run has not created an order.
- Alice's available cash is `$0.00`.

- **Rest a buy.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SWITCH_ACCOUNT 1001`, `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- DEPOSIT 10000`, and `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- CREATE_ORDER AAPL BUY 10 150`. `BALANCE` then contains `Available: $8500.00 | Reserved: $1500.00 | Total: $10000.00`.
- **Wrong account.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SWITCH_ACCOUNT 1002` and `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- CANCEL_ORDER 1`. The response contains `ERROR: Order not found or not PENDING.`
- **Cancel as Alice.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SWITCH_ACCOUNT 1001` and `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- CANCEL_ORDER 1`. The response contains `SUCCESS: com.orderdomain.model.Order #1 CANCELLED. $1500.00 refunded to Available Balance.`
- **Cash is back.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- BALANCE`. The response contains `Available: $10000.00 | Reserved: $0.00 | Total: $10000.00`.
- **Status.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- STATUS`. The response contains `Order #1 [BUY 10 AAPL @ $150.00] | Status: CANCELLED`.
- **Book is gone.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SHOW_BOOK AAPL`. The response contains `ERROR: No order book for AAPL.`
- **Cancel again.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- CANCEL_ORDER 1`. The response contains `ERROR: Order not found or not PENDING.`
- **Proof.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py save-evidence --path .cursor/skills/verify-order-domain/artifacts/cancel-order/transcript.txt`. The file contains the refund line, the restored `$10000.00`, `CANCELLED`, and the missing-book error.

## Gotchas

- `CANCEL_ORDER` uses the selected account. Bob cannot cancel Alice's order.
- A filled order returns the same error as an unknown id. `STATUS` shows which case it is.
- Cancelling the only resting order removes the book. The proof of removal is `ERROR: No order book for AAPL.`, not an empty `ASKS`/`BIDS` print.
- The refund line is not enough. `BALANCE` must show available `$10000.00` and reserved `$0.00`.
