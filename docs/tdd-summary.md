# Test-Driven Development (TDD) Summary — Client Credit Score Check

**Team:** Ahmed Youssef Haggag (`24P0301`), Ali Mohamed Khalil (`24P0221`), Peter Ashraf Selim (`24P0234`), Mazen Mohamed Kandil (`24P0423`), Marwan Ashraf Attia (`24P0101`)

## 1. Feature Overview & Requirements
For **Section E (TDD)**, we simulated adding a new feature: **Client Credit Score Check** (`banking.CreditScoreChecker`), governed by Section 7 of the project specification:

- **Inputs:**
  - `creditScore` (`int`): Client credit bureau score (`300` to `850` inclusive).
  - `amount` (`double`): Requested transaction amount.
  - `accountStatus` (`String`): Current account status (`"Verified"`, `"Suspended"`, `"Closed"`, `"Unverified"`).
- **Business Rules & Guard Conditions (in priority order):**
  1. **Account State Check:** If `accountStatus` is not `"Verified"` (e.g., `"Closed"`, `"Suspended"`, `"Unverified"`), reject immediately (`return false`) regardless of credit score (no exception thrown).
  2. **Credit Score Range Validation:** If `creditScore < 300 || creditScore > 850`, throw `IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.")`.
  3. **Threshold & Score Evaluation:**
     - Low-to-medium value (`amount <= 500.00`): Permitted (`return true`) for any valid credit score (`300..850`).
     - High value (`amount > 500.00`): Permitted (`return true`) if `creditScore >= 600`; otherwise rejected (`return false`) with message `"Transaction denied: Credit score below 600 threshold for high-value requests."`.

---

## 2. TDD Test Plan (`CreditScoreCheckerTest.java`)

| Test ID | Rule Tested | Inputs (`score, amount, status`) | Expected Output |
|---|---|---|---|
| `C01` | Rule 1 — Closed rejected | `800, 100, "Closed"` | `false` |
| `C02` | Rule 1 — Suspended rejected | `800, 100, "Suspended"` | `false` |
| `C03` | Rule 1 precedence over Rule 2 | `100, 100, "Closed"` | `false` (no exception) |
| `C04` | Rule 2 — Below minimum boundary | `299, 100, "Verified"` | Throws `IllegalArgumentException` with exact message |
| `C05` | Rule 2 — Above maximum boundary | `851, 100, "Verified"` | Throws `IllegalArgumentException` |
| `C06` | Rule 2 — Lower valid boundary | `300, 100, "Verified"` | `true` |
| `C07` | Rule 2 — Upper valid boundary | `850, 100, "Verified"` | `true` |
| `C08` | Rule 3 — Boundary `amount == 500` | `350, 500, "Verified"` | `true` |
| `C09` | Rule 3 — High value, score `== 600` | `600, 500.01, "Verified"` | `true` |
| `C10` | Rule 3 — High value, score `== 599` | `599, 500.01, "Verified"` | `false` |
| `C11` | Rule 3 — High value, high score | `800, 5000, "Verified"` | `true` |
| `C12` | Message — Credit score denial | `599, 600, "Verified"` | `"Transaction denied: Credit score below 600 threshold for high-value requests."` |
| `C13` | Message — Approval | `700, 600, "Verified"` | `"Transaction approved"` |
| `C14` | Rule 1 — Unverified rejected | `800, 100, "Unverified"` | `false` |
| `C15` | Message — Suspended inactive denial | `800, 100, "Suspended"` | `"Transaction denied: Account is not active."` |
| `C16` | Message — Closed inactive denial | `800, 100, "Closed"` | `"Transaction denied: Account is not active."` |

---

## 3. Red → Green → Refactor Progression

### Phase 1: Red (Stub First)
Before writing any business logic, we created a minimal stub of `CreditScoreChecker` (preserved as a commented reference at the top of [CreditScoreChecker.java](../src/main/java/banking/CreditScoreChecker.java)):
```java
public class CreditScoreChecker {
    public boolean check(int creditScore, double amount, String accountStatus) {
        return false; // stub: no logic yet
    }
    public String describe(int creditScore, double amount, String accountStatus) {
        return "";    // stub
    }
}
```
Running the initial 13 tests (`C01`–`C13`) against the stub produced **9 failures and 4 accidental passes** (only the `assertFalse` cases passed because the stub unconditionally returned `false`). This confirmed the test suite was capable of detecting missing logic.

### Phase 2: Green (Full Implementation)
We implemented the three ordered guard rules in `CreditScoreChecker.check()` and the message mapping in `CreditScoreChecker.describe()`:
1. Guard `!accountStatus.equals("Verified")` first so inactive accounts never throw score-range exceptions (`C03`).
2. Validate `creditScore < 300 || creditScore > 850` with the exact required exception message (`C04`, `C05`).
3. Reject when `amount > 500.0 && creditScore < 600`, otherwise approve (`C08`–`C11`).
4. Map approval/denial outcomes to exact user-facing strings in `describe()` (`C12`, `C13`).

All 13 initial tests immediately turned **Green**.

### Phase 3: Refactor & Coverage Hardening
During review and JaCoCo coverage inspection, we identified two improvements:
1. **Static invocation cleanup:** `CreditScoreChecker` methods are stateless (`static`), so `CreditScoreCheckerTest` was refactored to call `CreditScoreChecker.check(...)` / `CreditScoreChecker.describe(...)` directly instead of instantiating unused objects.
2. **Closing branch-coverage gaps:** Added `C14_unverifiedRejected`, `C15_suspendedDenialMessage`, and `C16_closedDenialMessage` to verify the `"Unverified"` status and the `"Transaction denied: Account is not active."` return path in `describe()`, achieving **100% line and branch coverage** on `CreditScoreChecker`.

---

## 4. Key Learning Points
- **Rule precedence becomes explicit early:** Writing `C03` (`score=100`, `status="Closed"`) before coding forced us to decide and lock down that Account Status is checked *before* Credit Score Range.
- **Boundary bugs are caught immediately:** Testing exact boundaries (`299/300`, `850/851`, `500.00/500.01`, `599/600`) eliminated off-by-one (`<` vs `<=`) mistakes on the first pass.
- **TDD + Coverage complement each other:** Even after all initial TDD tests passed, reviewing branch coverage revealed an untested return branch in `describe()`, proving why TDD should be paired with coverage analysis.
