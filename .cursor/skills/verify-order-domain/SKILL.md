---
name: verify-order-domain
description: Drive the order-domain paper limit-order CLI (Alice 1001 and Bob 1002) in an isolated PTY and prove deposits, orders, matches, cancels, the book, and the trade tape. Use when a change touches CLI commands, matching, balances, or printed output and needs a user-level proof.
---

# Verify order-domain

The user-facing surface is the interactive CLI `com.orderdomain.Main`. A fresh process seeds Alice (`1001`) and Bob (`1002`) at `$0.00` in memory. There is no data directory and no persistence. A second surface, `com.orderdomain.OrderDomainApplication`, serves HTTP on port 8080 (`/api/v1/accounts`, `/api/v1/orders`, `/api/v1/books`, `/api/v1/trades`) from one shared in-memory `OrderService`. Do not use that server for this skill: two servers cannot share 8080, and driving it would touch a session the user may already have open. Each CLI run is its own JVM, so two `VERIFY_RUN_ID`s can run side by side.

The harness is `order-domain-drive` (`python3 .cursor/skills/verify-order-domain/scripts/drive.py`). Run it from the repo root. `tmux` is not installed; the script owns a PTY.

## Launch

Set a run id that is unique to this verification, then compile and start the CLI:

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 25)"
export VERIFY_RUN_ID="verify-$RANDOM"
python3 .cursor/skills/verify-order-domain/scripts/drive.py launch
```

`launch` runs `./mvnw -q -DskipTests compile`, writes `target/verify-classpath.txt` (gitignored, under `target/`), and starts:

```text
java -cp "<repo>/target/classes:<that classpath>" com.orderdomain.Main
```

`Main` only loads with the Spring jars on the classpath because `MatchingEngine` references `org.springframework.stereotype.Component`. `java -cp target/classes` alone is not a usable start.

Ready means the transcript contains all of these lines, not merely that the process exists:

```text
=== ORDER DOMAIN CLI v1.0 ===
com.orderdomain.model.Account created: ID 1001 | Holder: Alice | Balance: $0.00
com.orderdomain.model.Account created: ID 1002 | Holder: Bob | Balance: $0.00
Type 'HELP' for available commands.
```

The prompt is `> `, printed without a newline and flushed only with the next line of output. Readiness is the banner plus both seed accounts, not a lone prompt.

State for the run lives in `/tmp/order-domain-verify-$VERIFY_RUN_ID` (`daemon.pid`, `java.pid`, `transcript.txt`, `control.sock`). `launch` refuses when that run's `com.orderdomain.Main` pid is still alive. A different run id is a different JVM.

## Doctor

Run this before driving whenever something looks off. It is read-only: it does not type a CLI command.

```bash
python3 .cursor/skills/verify-order-domain/scripts/drive.py doctor
```

Exit 0 prints `doctor OK` only when all of these hold:

- `daemon.pid` is alive and its command line contains `drive.py`
- `java.pid` is alive, its command line contains `com.orderdomain.Main` and this repo's path, and a socket `PING` reports that pid still running
- the transcript contains the banner, the HELP line, and both seed account lines
- `JAVA_HOME` (or `/usr/libexec/java_home -v 25`) reports Java 25

Anything else exits 1. Do not drive a process this doctor rejects.

## Drive

`Main` trims and uppercases each line, then `Executor` parses it. Send the command a user would type:

```bash
python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SWITCH_ACCOUNT 1001
```

The script writes that line to the PTY and prints the text flushed in response. The prompt stays buffered until the next output, so the first `send` prints the typed command and the response with no leading `> `, and each later response starts with `> ` plus the echoed command. Assert the `SUCCESS`, `ERROR`, book, balance, and trade text, not the prompt column.

Commands and the strings a user sees:

| Command | Usable result |
|---|---|
| `SWITCH_ACCOUNT 1001` | `SUCCESS: Switched to com.orderdomain.model.Account #1001 [Alice]` |
| `SWITCH_ACCOUNT 1002` | same shape for Bob |
| `SWITCH_ACCOUNT 9999` | `ERROR: Account id not exist.` |
| `DEPOSIT 10000` | `SUCCESS: Alice's account deposited $10000.00. New Available Balance: $10000.00` when Alice is selected |
| `DEPOSIT 0` or no account | `ERROR: Deposit failed.` |
| `BALANCE` | `com.orderdomain.model.Account #1001 [Alice] \| Available: $10000.00 \| Reserved: $0.00 \| Total: $10000.00` |
| `CREATE_ORDER AAPL BUY 10 150` | two SUCCESS lines: order created, then enqueued. A crossing book also prints `SUCCESS: Trade #...` |
| `CREATE_ORDER` with a bad side, short cash, or no account | `ERROR: Failed to create order.` or `ERROR: Side must be BUY or SELL.` |
| `CANCEL_ORDER 1` | `SUCCESS: com.orderdomain.model.Order #1 CANCELLED. $1500.00 refunded to Available Balance.` for that buy |
| `SHOW_BOOK AAPL` | `=== AAPL ORDER BOOK ===` then `ASKS` then `BIDS` |
| `SHOW_BOOK MSFT` with no book | `ERROR: No order book for MSFT.` |
| `MATCH_ORDERS AAPL` | one `SUCCESS: Trade #...` line per new trade, or no output when nothing crosses |
| `TRADES` | `Trade #1 AAPL 10 @ $150.00 \| ...` or `No trades.` |
| `STATUS` | the `BALANCE` line, then each order, or `No order on this account.` |
| `HELP` | the command list from `Available commands:` through `EXIT` |
| `EXIT` | `Shutting down com.orderdomain.model.Order Domain CLI. Goodbye!` |

`BALANCE` and `STATUS` with no selected account print `ERROR: No account selected. Use SWITCH_ACCOUNT <accountId>.`

Follow the feature file for the journey. One convenient command is not a proof of the other entry points that file lists.

## Evidence

Save the transcript before cleanup. Proof artifacts live under `.cursor/skills/verify-order-domain/artifacts/<feature>/` and are not inside `/tmp`.

```bash
python3 .cursor/skills/verify-order-domain/scripts/drive.py save-evidence --path .cursor/skills/verify-order-domain/artifacts/create-order/transcript.txt
```

A proof must:

- Type the real commands. Do not call `OrderService` or the HTTP API as a stand-in.
- Keep the command and the resulting user-visible state. A `SUCCESS` create line does not prove a fill.
- Check the side effect from a second command: `SHOW_BOOK`, `TRADES`, and `STATUS` on each account whose cash or orders changed.
- Leave the transcript at the path above. Record the feature id and `VERIFY_RUN_ID` beside it (the transcript's opening banner identifies the fresh CLI).

There is no dry-run and no test-only endpoint on this CLI. `./mvnw test` is a different surface and does not count as this proof.

## Cleanup

Kill only the pids this run recorded. The script checks the command line before signalling, and it does not delete the artifacts directory.

```bash
python3 .cursor/skills/verify-order-domain/scripts/drive.py cleanup
```

After every failed attempt, run `cleanup` for that `VERIFY_RUN_ID` so a dead daemon does not keep the state dir. Then confirm the evidence file is still at the path passed to `save-evidence`.

## Helpers

`python3 .cursor/skills/verify-order-domain/scripts/drive.py` from the repo root. Subcommands: `launch`, `doctor`, `send -- <CLI line>`, `save-evidence --path <repo-relative path>`, `cleanup`. `--run-id` overrides `VERIFY_RUN_ID`. The script is the whole harness; there is no second binary.
