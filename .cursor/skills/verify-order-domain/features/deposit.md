# Deposit

Deposit adds cash to the selected account. The user proves it by reading `BALANCE` afterward. Alice and Bob start at `$0.00`, and nothing is selected until `SWITCH_ACCOUNT`.

## Sub-features

- `deposit-switch` selects Alice or Bob.
- `deposit-add` adds a positive amount to the selected account.
- `deposit-read` shows available, reserved, and total cash.
- `deposit-reject` refuses a missing account, an unknown id, and a non-positive amount.

## How to get to it (user POV)

- Type `SWITCH_ACCOUNT 1001` or `SWITCH_ACCOUNT 1002`.
- Type `DEPOSIT <amount>`.
- Type `BALANCE`.

## Driving it with order-domain-drive

Preconditions:

- `doctor` prints `doctor OK`.
- No `DEPOSIT` has been sent on this run.
- Neither account has orders.

- **Reject before selection.** Deposit with nobody selected. Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- DEPOSIT 10000`. The response contains `ERROR: Deposit failed.`
- **Reject an unknown account.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SWITCH_ACCOUNT 9999`. The response contains `ERROR: Account id not exist.`
- **Select Alice.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SWITCH_ACCOUNT 1001`. The response contains `SUCCESS: Switched to com.orderdomain.model.Account #1001 [Alice]`.
- **Reject a non-positive amount.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- DEPOSIT 0`. The response contains `ERROR: Deposit failed.`
- **Deposit.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- DEPOSIT 10000`. The response contains `SUCCESS: Alice's account deposited $10000.00. New Available Balance: $10000.00`.
- **Read it back.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- BALANCE`. The response contains `Available: $10000.00 | Reserved: $0.00 | Total: $10000.00` and `Account #1001 [Alice]`.
- **Bob is unchanged.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- SWITCH_ACCOUNT 1002` and `python3 .cursor/skills/verify-order-domain/scripts/drive.py send -- BALANCE`. Bob's available balance is `$0.00`.
- **Proof.** Run `python3 .cursor/skills/verify-order-domain/scripts/drive.py save-evidence --path .cursor/skills/verify-order-domain/artifacts/deposit/transcript.txt`. The file contains the failed deposit, Alice's `$10000.00`, and Bob's `$0.00`.

## Gotchas

- `DEPOSIT` before `SWITCH_ACCOUNT` prints `ERROR: Deposit failed.`, the same string as a non-positive amount. The following `BALANCE` distinguishes them: with no selection it prints `ERROR: No account selected. Use SWITCH_ACCOUNT <accountId>.`
- The success line is not the proof. `BALANCE` after the deposit is.
- Account startup lines can appear in either order. Require both seed lines, not a fixed order.
- Amounts print with two decimal places. `$10000.00` is the asserted text.
