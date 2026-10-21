# Trades and status

Trades prints the session tape. Status prints the selected account's cash and orders. Help lists the commands. None of these commands changes cash or the book.

## Sub-features

- `tape-empty` prints `No trades.` before any match.
- `tape-fill` prints the trade without a `SUCCESS:` prefix.
- `status-account` prints that account's balance and order lines.
- `status-unselected` tells the user to switch accounts.
- `help-list` prints the command menu.

## How to get to it (user POV)

- Type `TRADES`.
- Type `STATUS` after `SWITCH_ACCOUNT`.
- Type `HELP`.

## Driving it with order-domain-drive

Preconditions:

- `doctor` prints `doctor OK`.
- This run has not created an order and has not selected an account.

- **Help.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- HELP`. The response contains `Available commands:`, `CREATE_ORDER <symbol> <side> <qty> <price>`, `MATCH_ORDERS <symbol>`, and `EXIT`.
- **Status with no account.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- STATUS`. The response contains `ERROR: No account selected. Use SWITCH_ACCOUNT <accountId>.`
- **Empty tape.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- TRADES`. The response contains `No trades.`
- **Empty account.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SWITCH_ACCOUNT 1001`, `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- DEPOSIT 10000`, and `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- STATUS`. The response contains `Available: $10000.00 | Reserved: $0.00 | Total: $10000.00` and `No order on this account.`
- **Fill and read both.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- CREATE_ORDER AAPL BUY 10 150`, `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SWITCH_ACCOUNT 1002`, and `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- CREATE_ORDER AAPL SELL 10 149`. Then run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- TRADES`. The tape line is `Trade #1 AAPL 10 @ $150.00 | Buy order #1 (account #1001), sell order #2 (account #1002)`.
- **Seller status.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- STATUS`. Bob shows `Available: $1500.00` and `Status: FILLED`.
- **Buyer status.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SWITCH_ACCOUNT 1001` and `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- STATUS`. Alice shows `Available: $8500.00` and `Status: FILLED`.
- **Proof.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py save-evidence --path .cursor/skills/verify-order-domain/artifacts/trades-and-status/transcript.txt`. The file contains `No trades.`, the later tape line, both filled statuses, and the help menu.

## Gotchas

- `TRADES` has no `SUCCESS:` prefix. The create response does. Assert the tape line from `TRADES`, not the create echo.
- `STATUS` without a selection is an error, not an empty account. `No order on this account.` only appears after a successful switch.
- `HELP` and `TRADES` do not select an account and do not change balances. A later `STATUS` must still match the earlier deposit and fill.
- `MATCH_ORDERS` is a separate command. This journey does not call it; `CREATE_ORDER` already printed the only trade.
