# Structured Test Case Documentation

**Team:** Ahmed Youssef Haggag (`24P0301`), Ali Mohamed Khalil (`24P0221`), Peter Ashraf Selim (`24P0234`), Mazen Mohamed Kandil (`24P0423`), Marwan Ashraf Attia (`24P0101`)

This document compiles the structured test case tables across all required testing methodologies: **Black-Box (EP & BVA)**, **White-Box**, **UI**, **State-Based**, **Integration**, and **Defects Found** in the instructor-provided SUT ([Account.java](../src/main/java/banking/Account.java)).

---

## Section A: Black-Box Testing (EP & BVA)

### A.1 Equivalence Partitioning — Deposits, Withdrawals & Transfers

| Feature | Partition | Valid / Invalid | Representative Input | Expected Result | Automated Test |
|---|---|---|---|---|---|
| `deposit(amount)` | `amount > 0` (Verified) | Valid | `500.0` | `true`, balance `+500` | `AccountTest.T01` |
| `deposit(amount)` | `amount == 0` | Invalid | `0.0` | `false`, balance unchanged | `AccountTest.T02` |
| `deposit(amount)` | `amount < 0` | Invalid | `-100.0` | `false`, balance unchanged | `AccountTest.T03` |
| `deposit(amount)` | `status == "Closed"` | Invalid | `100.0` (`Closed`) | `false`, balance unchanged | `AccountTest.T04` |
| `withdraw(amount)` | `0 < amount <= balance` (Verified) | Valid | `300.0` (bal `1000`) | `true`, balance `700` | `AccountTest.T05` |
| `withdraw(amount)` | `amount > balance` | Invalid | `1000.01` (bal `1000`) | `false`, balance unchanged | `AccountTest.T06` |
| `withdraw(amount)` | `status == "Suspended"` | Invalid | `100.0` (`Suspended`) | `false`, balance unchanged | `AccountTest.T07` |
| `withdraw(amount)` | `status == "Closed"` | Invalid | `100.0` (`Closed`) | `false`, balance unchanged | `AccountTest.T08` |
| `withdraw(amount)` | `amount <= 0` | Invalid | `0.0`, `-50.0` | `false`, balance unchanged | `AccountTest.T10`, `T11` |
| `transfer(dst, amt, 1000)` | `0 < amt <= min(bal, 1000)` (Verified → Verified) | Valid | `500.0` | `true`, src `-500`, dst `+500` | `TransferTest.B01` |
| `transfer(dst, amt, 1000)` | `amt > 1000` (over limit) | Invalid | `1000.01` | `false`, balances unchanged | `TransferTest.B03` |
| `transfer(dst, amt, 1000)` | `amt > balance` | Invalid | `400.0` (bal `300`) | `false`, balances unchanged | `TransferTest.B04` |
| `transfer(dst, amt, 1000)` | `amt <= 0` | Invalid | `0.0`, `-50.0` | `false`, balances unchanged | `TransferTest.B05` |
| `transfer(dst, amt, 1000)` | Source `Suspended` or `Closed` | Invalid | `100.0` | `false` | `TransferTest.B06`, `B07` |
| `transfer(dst, amt, 1000)` | Target `Closed` or `null` | Invalid | `100.0` | `false`, src unchanged | `TransferTest.B08`, `B09` |

### A.2 Boundary Value Analysis (BVA)

| Parameter / Rule | Boundary | Below Boundary | At Boundary | Above Boundary | Automated Tests |
|---|---|---|---|---|---|
| Deposit amount (`> 0`) | `0` | `-100` → `false` | `0` → `false` | `500` → `true` | `T03`, `T02`, `T01` |
| Withdraw vs Balance (`<= 1000`) | `1000.00` | `300` → `true` | `1000.00` → `true` (bal `0`) | `1000.01` → `false` | `T05`, `T09`, `T06` |
| Transfer Limit (`<= 1000`) | `1000.00` | `500` → `true` | `1000.00` → `true` | `1000.01` → `false` | `B01`, `B02`, `B03` |
| Login PIN length (`4..8`) | `4` and `8` | `3` chars → error | `4` chars → valid | `9` chars → error | `UiTest.U03`, `U07`, `U04` |
| Credit Score range (`300..850`) | `300` and `850` | `299` → throws | `300`, `850` → valid | `851` → throws | `C04`, `C06`, `C07`, `C05` |
| High-value threshold (`> 500`) | `500.00` | — | `500.00` (score `350`) → `true` | `500.01` (score `599`) → `false` | `C08`, `C10` |
| High-value min score (`>= 600`) | `600` | `599` (`500.01`) → `false` | `600` (`500.01`) → `true` | `800` (`5000`) → `true` | `C10`, `C09`, `C11` |

---

## Section B: White-Box Testing (`TransactionProcessorTest.java`)

Target: `TransactionProcessor.validateTransactionMetrics(amount, balance, status, creditScore)` (see [control-flow-graphs.md](control-flow-graphs.md) for CFGs).

| Test ID | Inputs (`amt, bal, status, score`) | Branch / Path Covered | Expected |
|---|---|---|---|
| `W01` | `100, 1000, "Closed", 700` | `D1(True)` — Closed short-circuit | `false` |
| `W02` | `0, 1000, "Verified", 700` | `D1(F) → D2(T)` — Zero amount | `false` |
| `W03` | `-5, 1000, "Verified", 700` | `D1(F) → D2(T)` — Negative amount | `false` |
| `W04` | `150, 1000, "Suspended", 700` | `D3(T) → D4(T)` — Suspended & `> 100` | `false` |
| `W05` | `100, 1000, "Suspended", 700` | `D3(T) → D4(F)` — Suspended boundary `== 100` | `true` |
| `W06` | `100.01, 1000, "Suspended", 700` | `D3(T) → D4(T)` — Suspended just over `100` | `false` |
| `W07` | `150, 1000, "Verified", 700` | `D3(F) → D5(F)` — Verified over `100` | `true` |
| `W08` | `501, 1000, "Verified", 599` | `D5(T) → D6(T)` — Low score & `> 500` | `false` |
| `W09` | `500, 1000, "Verified", 599` | `D5(T) → D6(F)` — Low score boundary `== 500` | `true` |
| `W10` | `501, 1000, "Verified", 600` | `D5(F)` — Score boundary `== 600` | `true` |
| `W11` | `100, 1000, "Verified", 700` | All guards false → happy path | `true` |

---

## Section C: UI Testing (`UiTest.java`)

| Test ID | Page | Scenario | Expected UI Behavior |
|---|---|---|---|
| `U01`–`U06` | `login.html` | Blank ID, bad format (`ACC-12`), PIN `< 4`, PIN `> 8`, special char PIN, no role | Exact red error message in `#error`; login blocked |
| `U07`–`U08` | `login.html` | Valid Client login / Valid Admin login | Redirects to `dashboard.html?id=ACC-1001` / `admin.html` |
| `U09`–`U11`, `U25` | `dashboard.html` | `Verified`, `Suspended`, `Closed`, `Unverified` button states | Verified: all enabled; Suspended: only Deposit enabled; Closed/Unverified: all disabled |
| `U12`–`U14` | `dashboard.html` | Negative (`-5`), zero (`0`), non-numeric (`abc`) amount | Exact inline error in `#inlineError` |
| `U15`–`U18` | `dashboard.html` | Valid deposit, overdraft withdraw, over-limit transfer, valid transfer | Expected toast in `#toast` and updated `#balance` |
| `U19`–`U23` | `admin.html` | Suspend, Close, Appeal (valid), Appeal on Closed (blocked), Verify Unverified | Status cell updates or stays `Closed` with `BLOCKED` entry in `#log` |
| `U24` | `dashboard.html` | Dynamic status label colors | Verified=Green, Suspended=Orange, Closed=Red |
| `U26` | `admin.html` → `dashboard.html` | Suspend `ACC-1001` in Admin, then open Client Dashboard | Status shows `Suspended`; Withdraw & Transfer disabled |

---

## Section D: State-Based Testing (`StateTest.java`)

> **Note on State Diagram Discrepancy:** The graphic on page 3 of `term_project_Fall_2026.pdf` omitted the `Verified` node and misdrew `Closed --Appeal--> Suspended`. Per the text transitions and Section 3 of the 4-page specification, the authoritative lifecycle is `Unverified → Verified ↔ Suspended → Closed` (with `AdminAction`/`AdminClose` closing from any non-terminal state).

### D.1 State Transition Matrix

| Current State | Trigger (`Account.java` / Spec) | Expected Next State | Legal? | Test ID |
|---|---|---|---|---|
| `Unverified` | `Verify` (`AdminVerify`) | `Verified` | Legal | `S01` |
| `Unverified` | `AdminAction` (`AdminReject`) | `Closed` | Legal | `S02` |
| `Unverified` | `Violation` | `Unverified` (no change) | Illegal | `S07` |
| `Unverified` | `Appeal` | `Unverified` (no change) | Illegal | `S08` |
| `Verified` | `Violation` | `Suspended` | Legal | `S03` |
| `Verified` | `AdminAction` (`AdminClose`) | `Closed` | Legal | `S04` |
| `Verified` | `Verify` | `Verified` (no change) | Illegal | `S09` |
| `Verified` | `Appeal` | `Verified` (no change) | Illegal | `S10` |
| `Suspended` | `Appeal` | `Verified` | Legal | `S05` |
| `Suspended` | `AdminAction` (`AdminClose`) | `Closed` | Legal | `S06` |
| `Suspended` | `Verify` | `Suspended` (no change) | Illegal | `S11` |
| `Suspended` | `Violation` | `Suspended` (no change) | Illegal | `S12` |
| `Closed` | `Verify` / `Violation` / `Appeal` | `Closed` (terminal) | Illegal | `S13`, `S14`, `S15` |
| `Closed` | `AdminAction` | `Closed` (terminal) | Idempotent | `S16` |
| Any (`Verified`) | Unknown (`"Banana"`) | Unchanged | Illegal | `S17` |

### D.2 State-Based Feature Access & Lifecycle
- `F01`: `Verified` → Deposit & Withdraw succeed.
- `F02`–`F03`: `Suspended` → Withdraw & Transfer blocked (`false`); Deposit currently returns `true` in SUT (see spec ambiguity note in [ui-bug-list.md](ui-bug-list.md)).
- `F04`: `Closed` → Deposit, Withdraw, and Transfer all blocked (`false`).
- `L01`: Full lifecycle `Unverified → Verified → Suspended → Verified → Closed`.

---

## Integration Testing (`IntegrationTest.java`)

Tests end-to-end controller-to-service-to-account flows (`ClientController` → `AccountService` → `Account`):
- `I01`–`I04`: Deposit success, negative amount, closed account, unknown account.
- `I05`–`I07`, `I12`–`I13`: Withdrawal success, suspended account, overdraft, closed account, unknown account.
- `I08`–`I11`, `I14`: Transfer success (balance updated on both accounts), over limit, unknown target account, suspended source, unknown source account.

---

## Defects Discovered in Provided SUT (`@Tag("defect")`)

All 7 defect tests below intentionally **FAIL** against the unmodified `BankingSystemCodePackage.java` (`Account.java`), proving real discrepancies between the provided code and the specification:

| Defect ID | Test Method | Spec Requirement | Actual SUT Behavior |
|---|---|---|---|
| `D01` | `StateTest.D01_unverified_depositShouldBeBlocked` | Section 3: `Unverified` accounts cannot deposit | `Account.deposit()` returns `true` |
| `D02` | `StateTest.D02_unverified_withdrawShouldBeBlocked` | Section 3: `Unverified` accounts cannot withdraw | `Account.withdraw()` returns `true` |
| `D03` | `IntegrationTest.D03_transferErrorMessageFormat` | Section 4: error string must show `($1,000.00)` | `ClientController` outputs `($1000.0)` |
| `D04` | `IntegrationTest.D04_dailyLimitShouldBeEnforced` | Section 4: `$1,000` limit per transaction **and per day** | Two `$800` transfers (`$1,600` total) both succeed |
| `D05` | `StateTest.D05_unverified_transferShouldBeBlocked` | Section 3: `Unverified` accounts cannot transact | `Account.transfer()` returns `true` |
| `D06` | `TransactionProcessorTest.D06_overdraftShouldBeRejected` | Overdraft (`amount > balance`) must be rejected | `balance` parameter is unused; returns `true` |
| `D07` | `TransactionProcessorTest.D07_outOfRangeCreditScoreShouldBeRejected` | Valid credit score range is `300..850` | Score `200` with `amount=100` returns `true` |
