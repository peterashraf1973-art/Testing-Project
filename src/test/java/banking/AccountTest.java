package banking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    private static final double DELTA = 0.001;

    private Account make(String status) {
        return new Account("ACC-1001", 1000.0, status);
    }

    // ---------- deposit ----------
    @Test void T01_validDeposit() {
        Account a = make("Verified");
        assertTrue(a.deposit(500));
        assertEquals(1500.0, a.getBalance(), DELTA);
    }

    @Test void T02_zeroDeposit() {
        Account a = make("Verified");
        assertFalse(a.deposit(0));
        assertEquals(1000.0, a.getBalance(), DELTA);
    }

    @Test void T03_negativeDeposit() {
        Account a = make("Verified");
        assertFalse(a.deposit(-100));
        assertEquals(1000.0, a.getBalance(), DELTA);
    }

    @Test void T04_depositClosed() {
        Account a = make("Closed");
        assertFalse(a.deposit(100));
        assertEquals(1000.0, a.getBalance(), DELTA);
    }

    // ---------- withdraw ----------
    @Test void T05_validWithdraw() {
        Account a = make("Verified");
        assertTrue(a.withdraw(300));
        assertEquals(700.0, a.getBalance(), DELTA);
    }

    @Test void T06_withdrawMoreThanBalance() {
        Account a = make("Verified");
        assertFalse(a.withdraw(1000.01));
        assertEquals(1000.0, a.getBalance(), DELTA);
    }

    @Test void T07_withdrawSuspended() {
        Account a = make("Suspended");
        assertFalse(a.withdraw(100));
        assertEquals(1000.0, a.getBalance(), DELTA);
    }

    @Test void T08_withdrawClosed() {
        Account a = make("Closed");
        assertFalse(a.withdraw(100));
        assertEquals(1000.0, a.getBalance(), DELTA);
    }

    @Test void T09_withdrawExactBalance() {
        Account a = make("Verified");
        assertTrue(a.withdraw(1000));
        assertEquals(0.0, a.getBalance(), DELTA);
    }

    @Test void T10_zeroWithdraw() {
        Account a = make("Verified");
        assertFalse(a.withdraw(0));
        assertEquals(1000.0, a.getBalance(), DELTA);
    }

    @Test void T11_negativeWithdraw() {
        Account a = make("Verified");
        assertFalse(a.withdraw(-50));
        assertEquals(1000.0, a.getBalance(), DELTA);
    }
}