# order-domain verification map

This directory is the maintained source for verifying the user-facing behavior of the order-domain CLI. Read the index before driving the app, then use the matching feature file as the recipe.

## Baseline preconditions

- Java 25 is selected with `JAVA_HOME="$(/usr/libexec/java_home -v 25)"`.
- `VERIFY_RUN_ID` is unique. State is `/tmp/order-domain-verify-$VERIFY_RUN_ID`.
- `python3 .cursor/skills/verify-order-domain/scripts/drive.py launch` has printed the v1.0 banner and created Alice `1001` and Bob `1002` at `$0.00`.
- `python3 .cursor/skills/verify-order-domain/scripts/drive.py doctor` prints `doctor OK` for that same run id.
- Never type into a CLI this run did not start. Never point this harness at port 8080.

## Driving conventions

- Start every recipe from that fresh CLI unless its preconditions say otherwise.
- Send commands with `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- <line>`.
- Treat every command as literal. The CLI uppercases input; still send the documented spelling.
- Assert response text, not the buffered `> ` prompt prefix.
- Save the transcript with `save-evidence` before `cleanup`. Do not remove proof artifacts during cleanup.

## Proof and skip reporting

- Capture the typed command and the resulting book, tape, or balance, not only the first `SUCCESS` line.
- CLI proof is the transcript: commands, stdout mixed with the flushed prompt, and the process still passing `doctor` until `EXIT`.
- A cash or order mutation is proved by a later `BALANCE`, `STATUS`, `SHOW_BOOK`, or `TRADES` on the same process.
- Record the feature id and `VERIFY_RUN_ID` with the artifact path.
- Report an unreachable path with the command that was sent and the unmet precondition.
- Do not report a skipped entry point as verified through a different command.

## Feature entry contract

Each feature file starts with an H1 title and one paragraph describing the user-visible behavior. It then uses exactly four H2 sections in this order.

1. `Sub-features` lists short IDs with one line for each behavior.
2. `How to get to it (user POV)` lists every user entry point.
3. `Driving it with order-domain-drive` starts with `Preconditions:` and uses labeled bullets that pair each user action with an exact command and observable result.
4. `Gotchas` lists traps that can waste or invalidate a verification run.

Keep implementation details out of the map. Name only user paths, stable output strings, required state, commands, and observable proof.

## Features

- [Deposit](./deposit.md) covers selecting an account, adding cash, and reading it back with `BALANCE`.
- [Create an order](./create-order.md) covers a resting buy and a sell that crosses it at the resting price.
- [Cancel an order](./cancel-order.md) covers cancelling a pending buy and the refund a later `BALANCE` shows.
- [Show the book](./show-book.md) covers a missing book, a resting bid, and an empty book after a full match.
- [Trades and status](./trades-and-status.md) covers the tape, per-account status, and `HELP`.
