# UI Bug List & UX Review

**Team:** Ahmed Youssef Haggag (`24P0301`), Ali Mohamed Khalil (`24P0221`), Peter Ashraf Selim (`24P0234`), Mazen Mohamed Kandil (`24P0423`), Marwan Ashraf Attia (`24P0101`)

This report lists functional, specification, and UX issues identified during manual inspection and automated Selenium testing (`UiTest.java`) of the HTML/JS interface (`ui/login.html`, `ui/dashboard.html`, `ui/admin.html`, `ui/app.js`).

---

## Functional & Specification Bugs

- **UI-BUG-01 — Missing "View Statement" button on Client Dashboard (`ui/dashboard.html`)**
  - **Severity:** Medium
  - **Expected:** The project specification mockup (PDF p. 2–3) includes four action buttons on the Client Dashboard: *Deposit*, *Withdraw*, *Transfer*, and *View Statement*.
  - **Actual:** `dashboard.html` only renders `Deposit`, `Withdraw`, and `Transfer`; there is no *View Statement* button or transaction history panel.
  - **Impact:** Clients cannot view past transactions or account statements from the dashboard.

- **UI-BUG-02 — Login page validates format only, not account existence or PIN (`ui/login.html`)**
  - **Severity:** High
  - **Expected:** Logging in as a Client with a non-existent ID (e.g., `ACC-9999`) or wrong PIN should be rejected on `login.html` with an authentication error.
  - **Actual:** `login.html` only checks regex (`ACC-\d{4}`) and PIN length/alphanumerics, then redirects directly to `dashboard.html?id=ACC-9999`, which replaces the entire page body with `"Account not found"` (no back link).
  - **Impact:** Poor authentication behavior and a dead-end screen when an unknown account ID is entered.

- **UI-BUG-03 — Cumulative daily transfer limit (`$1,000.00/day`) not enforced in UI (`ui/dashboard.html`)**
  - **Severity:** High
  - **Expected:** Section 4 requires a strict maximum transfer limit of `$1,000.00` per transaction **and per day**.
  - **Actual:** `dashboard.html` line 48 only checks `amt > 1000` for the current click. A user can transfer `$800` twice in a row (`$1,600` total) and both succeed.
  - **Impact:** Mirrors backend defect `D04`; violates daily transfer cap.

- **UI-BUG-04 — Self-transfer and transfer to `Unverified` accounts allowed (`ui/dashboard.html`)**
  - **Severity:** Medium
  - **Expected:** Transferring to one's own account (`ACC-1001` → `ACC-1001`) or to an `Unverified` account (`ACC-2002`) should be rejected or explicitly validated.
  - **Actual:** `dashboard.html` only checks `!t` and `t.status === "Closed"`. Self-transfers succeed with `"Transfer successful"`, and transfers into `Unverified` accounts modify their balance.

- **UI-BUG-05 — Suspended account deposit ambiguity (`ui/dashboard.html` vs. Section 3 spec)**
  - **Severity:** Low (Spec Ambiguity)
  - **Details:** Section 2 (Page 2) states *"If Suspended: Withdraw and Transfer buttons automatically disabled"*, which `dashboard.html` implements (keeping `Deposit` enabled). However, Section 3 states *"Suspended: View-only mode due to policy violation"*, and the PDF p. 8 table lists `Suspended` allowed actions as *"View only"*. Clarify with product owner whether `depositBtn` should also be disabled when `Suspended`.

---

## UX, Accessibility & Maintainability Issues

- **UI-BUG-06 — No navigation between Login, Dashboard, and Admin pages**
  - **Severity:** Low
  - **Actual:** Neither `dashboard.html` nor `admin.html` has a **Logout** or **Back to Login** link/button. Users must manually edit the URL or use browser Back.

- **UI-BUG-07 — Missing `<label for="...">` elements and form `<form>` submit support (`ui/login.html`, `ui/dashboard.html`)**
  - **Severity:** Low
  - **Actual:** Inputs use plain text nodes instead of `<label for="...">` and are not wrapped in `<form>`, so pressing `Enter` does not submit the login or transaction action, and screen readers lack accessible input names.

- **UI-BUG-08 — Implicit global DOM element references in inline JS (`ui/dashboard.html`, `ui/admin.html`)**
  - **Severity:** Low
  - **Actual:** `dashboard.html` references `inlineError`, `toast`, `amount`, `target` directly without `document.getElementById(...)`, and `admin.html` references `log` directly. Relying on browser named-access globals is brittle if variable names collide.

- **UI-BUG-09 — Client-only `localStorage` state without backend sync (`ui/app.js`)**
  - **Severity:** Informational
  - **Actual:** UI pages persist account balances/statuses in browser `localStorage` rather than calling `ClientController` / `AccountService`. On `file://` URLs, `localStorage` isolation varies across browser security policies.
