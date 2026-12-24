package banking;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StateTest {

    // ---------- Valid transitions ----------
    @Test void S01_unverified_verify_becomesVerified() {
        Account a = new Account("ACC-1001", 1000, "Unverified");
        a.updateStatus("Verify");
        assertEquals("Verified", a.getStatus());
    }
    @Test void S02_unverified_adminAction_becomesClosed() {
        Account a = new Account("ACC-1001", 1000, "Unverified");
        a.updateStatus("AdminAction");
        assertEquals("Closed", a.getStatus());
    }
    @Test void S03_verified_violation_becomesSuspended() {
        Account a = new Account("ACC-1001", 1000, "Verified");
        a.updateStatus("Violation");
        assertEquals("Suspended", a.getStatus());
    }
    @Test void S04_verified_adminAction_becomesClosed() {
        Account a = new Account("ACC-1001", 1000, "Verified");
        a.updateStatus("AdminAction");
        assertEquals("Closed", a.getStatus());
    }
    @Test void S05_suspended_appeal_becomesVerified() {
        Account a = new Account("ACC-1001", 1000, "Suspended");
        a.updateStatus("Appeal");
        assertEquals("Verified", a.getStatus());
    }
    @Test void S06_suspended_adminAction_becomesClosed() {
        Account a = new Account("ACC-1001", 1000, "Suspended");
        a.updateStatus("AdminAction");
        assertEquals("Closed", a.getStatus());
    }

    // ---------- Illegal transitions (state must not change) ----------
    @Test void S07_unverified_violation_noChange() {
        Account a = new Account("ACC-1001", 1000, "Unverified");
        a.updateStatus("Violation");
        assertEquals("Unverified", a.getStatus());
    }
    @Test void S08_unverified_appeal_noChange() {
        Account a = new Account("ACC-1001", 1000, "Unverified");
        a.updateStatus("Appeal");
        assertEquals("Unverified", a.getStatus());
    }
    @Test void S09_verified_verify_noChange() {
        Account a = new Account("ACC-1001", 1000, "Verified");
        a.updateStatus("Verify");
        assertEquals("Verified", a.getStatus());
    }
    @Test void S10_verified_appeal_noChange() {
        Account a = new Account("ACC-1001", 1000, "Verified");
        a.updateStatus("Appeal");
        assertEquals("Verified", a.getStatus());
    }
    @Test void S11_suspended_verify_noChange() {
        Account a = new Account("ACC-1001", 1000, "Suspended");
        a.updateStatus("Verify");
        assertEquals("Suspended", a.getStatus());
    }
    @Test void S12_suspended_violation_noChange() {
        Account a = new Account("ACC-1001", 1000, "Suspended");
        a.updateStatus("Violation");
        assertEquals("Suspended", a.getStatus());
    }
    @Test void S13_closed_verify_noChange() {
        Account a = new Account("ACC-1001", 1000, "Closed");
        a.updateStatus("Verify");
        assertEquals("Closed", a.getStatus());
    }
    @Test void S14_closed_violation_noChange() {
        Account a = new Account("ACC-1001", 1000, "Closed");
        a.updateStatus("Violation");
        assertEquals("Closed", a.getStatus());
    }
    @Test void S15_closed_appeal_noChange() {
        Account a = new Account("ACC-1001", 1000, "Closed");
        a.updateStatus("Appeal");
        assertEquals("Closed", a.getStatus());
    }
    @Test void S16_closed_adminAction_staysClosed() {
        Account a = new Account("ACC-1001", 1000, "Closed");
        a.updateStatus("AdminAction");
        assertEquals("Closed", a.getStatus());
    }
    @Test void S17_invalidTrigger_noChange() {
        Account a = new Account("ACC-1001", 1000, "Verified");
        a.updateStatus("Banana");
        assertEquals("Verified", a.getStatus());
    }

    // ---------- Feature access by state ----------
    @Test void F01_verified_canDepositAndWithdraw() {
        Account a = new Account("ACC-1001", 1000, "Verified");
        assertTrue(a.deposit(100));
        assertTrue(a.withdraw(100));
    }
    @Test void F02_suspended_canDeposit() {
        Account a = new Account("ACC-1001", 1000, "Suspended");
        assertTrue(a.deposit(100));
    }

    @Test void F03_suspended_cannotWithdrawOrTransfer() {
        Account a = new Account("ACC-1001", 1000, "Suspended");
        Account b = new Account("ACC-2002", 0, "Verified");
        assertFalse(a.withdraw(100));
        assertFalse(a.transfer(b, 100, 1000));
    }

    @Test void F04_closed_cannotDoAnything() {
        Account a = new Account("ACC-1001", 1000, "Closed");
        Account b = new Account("ACC-2002", 0, "Verified");
        assertFalse(a.deposit(100));
        assertFalse(a.withdraw(100));
        assertFalse(a.transfer(b, 100, 1000));
    }

    // ---------- Full lifecycle ----------
    @Test void L01_fullLifecycle() {
        Account a = new Account("ACC-1001", 1000, "Unverified");
        a.updateStatus("Verify");
        assertEquals("Verified", a.getStatus());
        a.updateStatus("Violation");
        assertEquals("Suspended", a.getStatus());
        a.updateStatus("Appeal");
        assertEquals("Verified", a.getStatus());
        a.updateStatus("AdminAction");
        assertEquals("Closed", a.getStatus());
    }

    // DEFECT TESTS: these are expected to fail on the original code
    // The docx says Unverified accounts cannot deposit, withdraw, or transfer. while the code is not implementing it so these tests will fail
    @Tag("defect")
    @Test void D01_unverified_depositShouldBeBlocked() {
        Account a = new Account("ACC-1001", 1000, "Unverified");
        assertFalse(a.deposit(100));
    }
    @Tag("defect")
    @Test void D02_unverified_withdrawShouldBeBlocked() {
        Account a = new Account("ACC-1001", 1000, "Unverified");
        assertFalse(a.withdraw(100));
    }
    @Tag("defect")
    @Test void D05_unverified_transferShouldBeBlocked() {
        Account a = new Account("ACC-1001", 1000, "Unverified");
        Account b = new Account("ACC-2002", 0, "Verified");
        assertFalse(a.transfer(b, 100, 1000));
    }
}