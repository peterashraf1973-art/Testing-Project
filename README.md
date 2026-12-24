# Banking System — Software Testing Term Project

**Course:** Software Testing, Validation, and Verification (`CSE341`, `CSE338`, `CSE225`) — Fall 2026  
**Instructor:** Dr. Islam El-Maddah

### Team Members
| Name | Student ID |
|---|---|
| Ahmed Youssef Haggag | `24P0301` |
| Ali Mohamed Khalil | `24P0221` |
| Peter Ashraf Selim | `24P0234` |
| Mazen Mohamed Kandil | `24P0423` |
| Marwan Ashraf Attia | `24P0101` |

This repository contains the instructor-provided Banking System SUT, the TDD `CreditScoreChecker` feature, the HTML/JS GUI, a 116-test JUnit 5 + Selenium test suite, and all required testing deliverables.

---

## Repository Structure

```text
Testing-Project/
├── pom.xml                                  # Maven build (Java 17, JUnit 5, Selenium, JaCoCo, profiles)
├── src/
│   ├── main/java/banking/
│   │   ├── Account.java                     # Unmodified instructor SUT (Account, AccountService, ClientController, TransactionProcessor)
│   │   └── CreditScoreChecker.java          # Section E TDD feature (stub commented at top + full implementation)
│   └── test/java/banking/
│       ├── AccountTest.java                 # Unit & Mutation Testing Task 1 suite (T01–T11)
│       ├── TransferTest.java                # Black-Box / BVA transfer tests (B01–B09)
│       ├── TransactionProcessorTest.java    # White-Box branch tests (W01–W11) + defect tests (D06–D07)
│       ├── StateTest.java                   # State transitions & feature access (S01–S17, F01–F04, L01, D01–D02, D05)
│       ├── IntegrationTest.java             # Controller → Service → Account tests (I01–I14) + defect tests (D03–D04)
│       ├── CreditScoreCheckerTest.java      # TDD test suite (C01–C16)
│       └── UiTest.java                      # Selenium ChromeDriver UI tests (U01–U26)
├── ui/
│   ├── app.js                               # localStorage seed data & helpers
│   ├── login.html                           # Page 1: Login & Role Selection
│   ├── dashboard.html                       # Page 2: Client Dashboard
│   └── admin.html                           # Page 3: Admin Approval & Account Management
└── docs/
    ├── test-cases.md                        # EP/BVA, White-Box, UI, State Transition Matrix, Integration & Defects
    ├── control-flow-graphs.md               # Mermaid CFGs & cyclomatic complexity analysis
    ├── mutation-testing.md                  # Mutation Testing Tasks 1–4 (M1–M8, 100% mutation score)
    ├── ui-bug-list.md                       # UI Bug List & UX review
    ├── tdd-summary.md                       # TDD Narrative Report (Red → Green → Refactor)
    └── coverage-report/                     # Exported JaCoCo HTML & CSV coverage report
```

---

## Running Tests & Coverage

### Option 1: IntelliJ IDEA (Recommended for IDE users)
1. Open `Testing-Project` in IntelliJ IDEA (it detects `pom.xml` automatically).
2. Right-click `src/test/java/banking` → **Run 'All Tests'** (or **Run 'All Tests' with Coverage** to view IntelliJ's built-in line & branch coverage overlay).
3. Note: The 7 `@Tag("defect")` tests (`D01`–`D07`) are **intentionally expected to fail** against the unmodified instructor `Account.java` to demonstrate real specification defects.

### Option 2: Maven Profiles (CLI)
- **Run all passing unit, white-box, state, integration & TDD tests + generate JaCoCo report:**
  ```bash
  mvn test -Punit-pass
  ```
- **Run only the 7 defect-exposing tests (`D01`–`D07`):**
  ```bash
  mvn test -Pdefects
  ```
- **Run Selenium UI tests (`UiTest`, requires Chrome/ChromeDriver):**
  ```bash
  mvn test -Pui -Dheadless=true
  ```

---

## Summary of Verified Results
- **Passing non-UI tests (`-Punit-pass`):** `83 / 83` passing
- **Defect-exposing tests (`-Pdefects`):** `7 / 7` failing as expected (`D01`–`D07`)
- **Selenium UI tests (`-Pui`):** `26` tests (`U01`–`U26`)
- **Branch Coverage:** **100.0% (`81 / 81` branches)** across all 5 classes (see [docs/coverage-report/index.html](docs/coverage-report/index.html))
- **Mutation Score:** **100.0% (`8 / 8` mutants killed)** (see [docs/mutation-testing.md](docs/mutation-testing.md))
