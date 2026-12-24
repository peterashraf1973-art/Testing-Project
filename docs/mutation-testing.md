# Mutation Testing Report (`Account.deposit()` & `Account.withdraw()`)

**Team:** Ahmed Youssef Haggag (`24P0301`), Ali Mohamed Khalil (`24P0221`), Peter Ashraf Selim (`24P0234`), Mazen Mohamed Kandil (`24P0423`), Marwan Ashraf Attia (`24P0101`)

This report fulfills **Mutation Testing Tasks 1–4** from `term_project_Fall_2026.pdf` against the original instructor-provided `Account` class in [Account.java](../src/main/java/banking/Account.java) using the JUnit 5 test suite in [AccountTest.java](../src/test/java/banking/AccountTest.java).

---

## Task 1: Original Test Suite (`AccountTest.java`)

All 11 test cases (`T01`–`T11`) run cleanly and pass (`11/11`) against the unmodified `Account.java`, verifying both return values and post-operation account balances:

| Test ID | Method | Precondition (Initial Balance, Status) | Input | Expected Return & Balance | Actual Result |
|---|---|---|---|---|---|
| `T01` | `deposit` | `1000.0`, `"Verified"` | `500` | `true`, balance = `1500.0` | PASS (`true`, `1500.0`) |
| `T02` | `deposit` | `1000.0`, `"Verified"` | `0` | `false`, balance = `1000.0` | PASS (`false`, `1000.0`) |
| `T03` | `deposit` | `1000.0`, `"Verified"` | `-100` | `false`, balance = `1000.0` | PASS (`false`, `1000.0`) |
| `T04` | `deposit` | `1000.0`, `"Closed"` | `100` | `false`, balance = `1000.0` | PASS (`false`, `1000.0`) |
| `T05` | `withdraw` | `1000.0`, `"Verified"` | `300` | `true`, balance = `700.0` | PASS (`true`, `700.0`) |
| `T06` | `withdraw` | `1000.0`, `"Verified"` | `1000.01` | `false`, balance = `1000.0` | PASS (`false`, `1000.0`) |
| `T07` | `withdraw` | `1000.0`, `"Suspended"` | `100` | `false`, balance = `1000.0` | PASS (`false`, `1000.0`) |
| `T08` | `withdraw` | `1000.0`, `"Closed"` | `100` | `false`, balance = `1000.0` | PASS (`false`, `1000.0`) |
| `T09` | `withdraw` | `1000.0`, `"Verified"` | `1000` | `true`, balance = `0.0` | PASS (`true`, `0.0`) |
| `T10` | `withdraw` | `1000.0`, `"Verified"` | `0` | `false`, balance = `1000.0` | PASS (`false`, `1000.0`) |
| `T11` | `withdraw` | `1000.0`, `"Verified"` | `-50` | `false`, balance = `1000.0` | PASS (`false`, `1000.0`) |

---

## Task 2: Manually Created Mutants (`M1`–`M8`)

Each mutant introduces a single atomic fault into `Account.java` (the 6 core mutants `M1`–`M6` from the specification plus 2 additional withdrawal mutants `M7`–`M8`):

| Mutant ID | Mutation Target | Original Statement | Mutated Statement | Defect Represented | Detecting Test Input |
|---|---|---|---|---|---|
| **M1** | Deposit boundary | `if (status.equals("Closed") \|\| amount <= 0)` | `if (status.equals("Closed") \|\| amount < 0)` | Off-by-one boundary error allowing `$0` deposits | `deposit(0)` on `Verified` (`T02`) |
| **M2** | Deposit status check | `if (status.equals("Closed") \|\| amount <= 0)` | `if (amount <= 0)` | Missing `Closed` guard allowing deposits into closed accounts | `deposit(100)` on `Closed` (`T04`) |
| **M3** | Deposit calculation | `balance += amount;` | `balance -= amount;` | Arithmetic operator inversion (subtracts deposit instead of adding) | `deposit(500)` on `Verified` (`T01`) |
| **M4** | Withdrawal boundary | `if (amount > balance)` | `if (amount >= balance)` | Off-by-one boundary error blocking exact-balance withdrawals | `withdraw(1000)` with balance `1000` (`T09`) |
| **M5** | Withdrawal status check | `if (status.equals("Closed") \|\| status.equals("Suspended") \|\| amount <= 0)` | `if (status.equals("Closed") \|\| amount <= 0)` | Missing `Suspended` guard allowing withdrawals from suspended accounts | `withdraw(100)` on `Suspended` (`T07`) |
| **M6** | Withdrawal calculation | `balance -= amount;` | `balance += amount;` | Arithmetic operator inversion (adds withdrawal instead of subtracting) | `withdraw(300)` (`T05`) & `withdraw(1000)` (`T09`) |
| **M7** | Withdrawal zero boundary | `if (status.equals("Closed") \|\| status.equals("Suspended") \|\| amount <= 0)` | `if (status.equals("Closed") \|\| status.equals("Suspended") \|\| amount < 0)` | Off-by-one boundary error allowing `$0` withdrawals | `withdraw(0)` on `Verified` (`T10`) |
| **M8** | Withdrawal Closed check | `if (status.equals("Closed") \|\| status.equals("Suspended") \|\| amount <= 0)` | `if (status.equals("Suspended") \|\| amount <= 0)` | Missing `Closed` guard allowing withdrawals from closed accounts | `withdraw(100)` on `Closed` (`T08`) |

---

## Task 3: Mutant Execution Results

`mvn -q test -Dtest=AccountTest` was executed against the original `Account.java` and each single-change mutant (`M1`–`M8`):

| Mutant | Detecting Test Input | Original Result | Mutant Result | Killing Test(s) | Outcome |
|---|---|---|---|---|---|
| **M1** | `deposit(0)` (`Verified`, bal `1000`) | `false`, bal `1000.0` | `true`, bal `1000.0` | `T02_zeroDeposit` | **Killed** |
| **M2** | `deposit(100)` (`Closed`, bal `1000`) | `false`, bal `1000.0` | `true`, bal `1100.0` | `T04_depositClosed` | **Killed** |
| **M3** | `deposit(500)` (`Verified`, bal `1000`) | `true`, bal `1500.0` | `true`, bal `500.0` | `T01_validDeposit` | **Killed** |
| **M4** | `withdraw(1000)` (`Verified`, bal `1000`) | `true`, bal `0.0` | `false`, bal `1000.0` | `T09_withdrawExactBalance` | **Killed** |
| **M5** | `withdraw(100)` (`Suspended`, bal `1000`) | `false`, bal `1000.0` | `true`, bal `900.0` | `T07_withdrawSuspended` | **Killed** |
| **M6** | `withdraw(300)` (`Verified`, bal `1000`) | `true`, bal `700.0` | `true`, bal `1300.0` | `T05_validWithdraw`, `T09_withdrawExactBalance` | **Killed** |
| **M7** | `withdraw(0)` (`Verified`, bal `1000`) | `false`, bal `1000.0` | `true`, bal `1000.0` | `T10_zeroWithdraw` | **Killed** |
| **M8** | `withdraw(100)` (`Closed`, bal `1000`) | `false`, bal `1000.0` | `true`, bal `900.0` | `T08_withdrawClosed` | **Killed** |

- **Killed:** 8
- **Survived:** 0
- **Equivalent:** 0 (every mutant alters observable return value or balance on valid inputs within the specification domain)

---

## Task 4: Mutation Score Calculation

Using the project formula:

$$\text{Mutation Score} = \frac{100 \times \text{Killed Mutants}}{\text{Total Mutants} - \text{Equivalent Mutants}}$$

- **For core 6 mutants (`M1`–`M6`):**
  $$\text{Mutation Score} = \frac{100 \times 6}{6 - 0} = \mathbf{100.0\%}$$
- **For full 8 mutants (`M1`–`M8`):**
  $$\text{Mutation Score} = \frac{100 \times 8}{8 - 0} = \mathbf{100.0\%}$$

### Takeaway
Adding explicit boundary tests (`T02_zeroDeposit`, `T09_withdrawExactBalance`, `T10_zeroWithdraw`) and post-operation balance assertions (`assertEquals(..., a.getBalance())`) was essential—without balance verification, arithmetic mutants `M3` and `M6` would have survived because `deposit()` and `withdraw()` still returned `true`.
