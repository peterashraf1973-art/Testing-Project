# Control Flow Graphs (CFGs) & White-Box Analysis

**Team:** Ahmed Youssef Haggag (`24P0301`), Ali Mohamed Khalil (`24P0221`), Peter Ashraf Selim (`24P0234`), Mazen Mohamed Kandil (`24P0423`), Marwan Ashraf Attia (`24P0101`)

This document provides the Control Flow Graphs, cyclomatic complexity calculations, and branch-coverage mappings for the white-box testing targets in [Account.java](../src/main/java/banking/Account.java).

---

## 1. `Account.deposit(double amount)`

### Source Code (Lines 25–31)
```java
public boolean deposit(double amount) {
    if (status.equals("Closed") || amount <= 0) { // D1, D2
        return false;                              // N2
    }
    balance += amount;                             // N3
    return true;                                   // N4
}
```

### Control Flow Graph
```mermaid
flowchart TD
    S(["Entry: deposit(amount)"]) --> D1{"D1: status.equals('Closed')?"}
    D1 -- True --> RFalse(["Return false"])
    D1 -- False --> D2{"D2: amount <= 0?"}
    D2 -- True --> RFalse
    D2 -- False --> Op["balance += amount"]
    Op --> RTrue(["Return true"])
```

### Metrics & Branch Coverage Mapping
- **Decision points (short-circuit conditions):** 2 (`status.equals("Closed")`, `amount <= 0`)
- **Cyclomatic Complexity:** $V(G) = 2 + 1 = 3$ (basis paths: 3)

| Basis Path | Condition Outcome | Covering Test Case (`AccountTest`) |
|---|---|---|
| P1: `D1(T) → false` | `status == "Closed"` | `T04_depositClosed` (`Closed`, `amount=100`) |
| P2: `D1(F) → D2(T) → false` | `status != "Closed"`, `amount <= 0` | `T02_zeroDeposit` (`0`), `T03_negativeDeposit` (`-100`) |
| P3: `D1(F) → D2(F) → true` | `status != "Closed"`, `amount > 0` | `T01_validDeposit` (`Verified`, `amount=500`) |

---

## 2. `Account.withdraw(double amount)`

### Source Code (Lines 33–42)
```java
public boolean withdraw(double amount) {
    if (status.equals("Closed") || status.equals("Suspended") || amount <= 0) { // D1, D2, D3
        return false;                                                            // N2
    }
    if (amount > balance) {                                                      // D4
        return false;                                                            // N3
    }
    balance -= amount;                                                           // N4
    return true;                                                                 // N5
}
```

### Control Flow Graph
```mermaid
flowchart TD
    S(["Entry: withdraw(amount)"]) --> D1{"D1: status.equals('Closed')?"}
    D1 -- True --> RFalse(["Return false"])
    D1 -- False --> D2{"D2: status.equals('Suspended')?"}
    D2 -- True --> RFalse
    D2 -- False --> D3{"D3: amount <= 0?"}
    D3 -- True --> RFalse
    D3 -- False --> D4{"D4: amount > balance?"}
    D4 -- True --> RFalse
    D4 -- False --> Op["balance -= amount"]
    Op --> RTrue(["Return true"])
```

### Metrics & Branch Coverage Mapping
- **Decision points (short-circuit conditions):** 4 (`Closed`, `Suspended`, `amount <= 0`, `amount > balance`)
- **Cyclomatic Complexity:** $V(G) = 4 + 1 = 5$ (basis paths: 5)

| Basis Path | Condition Outcome | Covering Test Case (`AccountTest`) |
|---|---|---|
| P1: `D1(T) → false` | `status == "Closed"` | `T08_withdrawClosed` (`Closed`, `100`) |
| P2: `D1(F) → D2(T) → false` | `status == "Suspended"` | `T07_withdrawSuspended` (`Suspended`, `100`) |
| P3: `D1(F) → D2(F) → D3(T) → false` | `amount <= 0` | `T10_zeroWithdraw` (`0`), `T11_negativeWithdraw` (`-50`) |
| P4: `D1(F)..D3(F) → D4(T) → false` | `amount > balance` | `T06_withdrawMoreThanBalance` (`1000.01 > 1000`) |
| P5: `D1(F)..D4(F) → true` | Valid withdrawal | `T05_validWithdraw` (`300`), `T09_withdrawExactBalance` (`1000`) |

---

## 3. `TransactionProcessor.validateTransactionMetrics(double amount, double balance, String status, int creditScore)`

### Source Code (Lines 179–194)
```java
public static boolean validateTransactionMetrics(double amount, double balance, String status, int creditScore) {
    if (status.equals("Closed")) {              // D1
        return false;
    }
    if (amount <= 0) {                          // D2
        return false;
    }
    if (status.equals("Suspended") && amount > 100.0) { // D3, D4
        return false;
    }
    if (creditScore < 600 && amount > 500.0) {  // D5, D6
        return false;
    }
    return true;
}
```

### Control Flow Graph
```mermaid
flowchart TD
    S(["Entry: validateTransactionMetrics"]) --> D1{"D1: status == 'Closed'?"}
    D1 -- True --> RFalse(["Return false"])
    D1 -- False --> D2{"D2: amount <= 0?"}
    D2 -- True --> RFalse
    D2 -- False --> D3{"D3: status == 'Suspended'?"}
    D3 -- True --> D4{"D4: amount > 100.0?"}
    D4 -- True --> RFalse
    D4 -- False --> D5{"D5: creditScore < 600?"}
    D3 -- False --> D5
    D5 -- True --> D6{"D6: amount > 500.0?"}
    D6 -- True --> RFalse
    D6 -- False --> RTrue(["Return true"])
    D5 -- False --> RTrue
```

### Metrics & Branch Coverage Mapping
- **Decision points (short-circuit conditions):** 6 (`D1`–`D6`)
- **Cyclomatic Complexity:** $V(G) = 6 + 1 = 7$
- **Branch Coverage:** 100% achieved via `TransactionProcessorTest` (`W01`–`W11`)

| Path / Branch | Condition Outcome | Covering Test Case (`TransactionProcessorTest`) |
|---|---|---|
| `D1(T)` | `status == "Closed"` | `W01_closedRejected` |
| `D1(F) → D2(T)` | `amount <= 0` | `W02_zeroAmountRejected`, `W03_negativeAmountRejected` |
| `D3(T) → D4(T)` | `Suspended` AND `amount > 100` | `W04_suspendedOver100Rejected`, `W06_suspendedJustOver100Rejected` |
| `D3(T) → D4(F)` | `Suspended` AND `amount <= 100` | `W05_suspendedExactly100Allowed` |
| `D3(F)` | `status != "Suspended"` | `W07_verifiedOver100Allowed`, `W11_normalTransactionAllowed` |
| `D5(T) → D6(T)` | `creditScore < 600` AND `amount > 500` | `W08_lowCreditOver500Rejected` |
| `D5(T) → D6(F)` | `creditScore < 600` AND `amount <= 500` | `W09_lowCreditExactly500Allowed` |
| `D5(F)` | `creditScore >= 600` | `W10_credit600Over500Allowed`, `W11_normalTransactionAllowed` |

### White-Box Inspection Findings (Defects Identified)
- **`D06` — Unused `balance` parameter:** `validateTransactionMetrics` accepts `balance` but never checks `amount > balance`, allowing overdraft amounts to return `true`.
- **`D07` — Missing credit score range validation:** Scores outside `300..850` (e.g., `200`) are accepted when `amount <= 500`, contradicting the `300..850` credit score specification.
