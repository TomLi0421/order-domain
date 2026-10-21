# Show the book

Show the book prints asks from high to low, then bids from high to low, with order ids in the order they were entered. A symbol that has never had an order, or whose last order was removed, is an error rather than an empty book.

## Sub-features

- `book-missing` reports a symbol with no book.
- `book-bid` shows a resting buy and an empty ask side.
- `book-empty` shows both sides empty after a full match, while the book still exists.

## How to get to it (user POV)

- Type `SHOW_BOOK <symbol>` at any time. No account needs to be selected.

## Driving it with order-domain-drive

Preconditions:

- `doctor` prints `doctor OK`.
- This run has not created an order.

- **Missing book.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SHOW_BOOK AAPL`. The response contains `ERROR: No order book for AAPL.`
- **Rest a bid.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SWITCH_ACCOUNT 1001`, `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- DEPOSIT 10000`, and `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- CREATE_ORDER AAPL BUY 10 150`.
- **Bid level.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SHOW_BOOK AAPL`. The response contains `=== AAPL ORDER BOOK ===`, then `ASKS` and `(empty)`, then `BIDS` and `$150.00 | orders: [1]`.
- **Cross it.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SWITCH_ACCOUNT 1002` and `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- CREATE_ORDER AAPL SELL 10 149`. The response contains `Trade #1 AAPL 10 @ $150.00`.
- **Empty book remains.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SHOW_BOOK AAPL`. The response contains `=== AAPL ORDER BOOK ===` and both `ASKS` and `BIDS` followed by `(empty)`. It does not contain `ERROR: No order book`.
- **Proof.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py save-evidence --path .cursor/skills/verify-order-domain/artifacts/show-book/transcript.txt`. The file contains the missing-book error, the `$150.00` bid, and the later empty book.

## Gotchas

- After a cancel of the only order, `SHOW_BOOK` errors. After a full match it prints an empty book. Those are different end states. Do not treat one as the other.
- The symbol is uppercased. `SHOW_BOOK aapl` is the same book as `SHOW_BOOK AAPL`.
- Level ids print as a bracketed list, `$150.00 | orders: [1]`. Assert that string.
- `SHOW_BOOK` does not need a selected account. A failure to switch is not a reason this command is unreachable.
