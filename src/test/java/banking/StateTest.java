package banking;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StateTest {

    // Valid transitions
    @Test void unverified_verify_becomesVerified() {
        Account a = new Account("ACC-1001", 1000, "Unverified");
        a.updateStatus("Verify");
        assertEquals("Verified", a.getStatus());
    }
    @Test void unverified_adminAction_becomesClosed() {
        Account a = new Account("ACC-1001", 1000, "Unverified");
        a.updateStatus("AdminAction");
        assertEquals("Closed", a.getStatus());
    }
    @Test void verified_violation_becomesSuspended() {
        Account a = new Account("ACC-1001", 1000, "Verified");
        a.updateStatus("Violation");
        assertEquals("Suspended", a.getStatus());
    }
    @Test void verified_adminAction_becomesClosed() {
        Account a = new Account("ACC-1001", 1000, "Verified");
        a.updateStatus("AdminAction");
        assertEquals("Closed", a.getStatus());
    }
    @Test void suspended_appeal_becomesVerified() {
        Account a = new Account("ACC-1001", 1000, "Suspended");
        a.updateStatus("Appeal");
        assertEquals("Verified", a.getStatus());
    }
    @Test void suspended_adminAction_becomesClosed() {
        Account a = new Account("ACC-1001", 1000, "Suspended");
        a.updateStatus("AdminAction");
        assertEquals("Closed", a.getStatus());
    }

    // Illegal transitions (state must not change)
    @Test void unverified_violation_noChange() {
        Account a = new Account("ACC-1001", 1000, "Unverified");
        a.updateStatus("Violation");
        assertEquals("Unverified", a.getStatus());
    }
    @Test void unverified_appeal_noChange() {
        Account a = new Account("ACC-1001", 1000, "Unverified");
        a.updateStatus("Appeal");
        assertEquals("Unverified", a.getStatus());
    }
    @Test void verified_verify_noChange() {
        Account a = new Account("ACC-1001", 1000, "Verified");
        a.updateStatus("Verify");
        assertEquals("Verified", a.getStatus());
    }
    @Test void verified_appeal_noChange() {
        Account a = new Account("ACC-1001", 1000, "Verified");
        a.updateStatus("Appeal");
        assertEquals("Verified", a.getStatus());
    }
    @Test void suspended_verify_noChange() {
        Account a = new Account("ACC-1001", 1000, "Suspended");
        a.updateStatus("Verify");
        assertEquals("Suspended", a.getStatus());
    }
    @Test void suspended_violation_noChange() {
        Account a = new Account("ACC-1001", 1000, "Suspended");
        a.updateStatus("Violation");
        assertEquals("Suspended", a.getStatus());
    }
    @Test void closed_verify_noChange() {
        Account a = new Account("ACC-1001", 1000, "Closed");
        a.updateStatus("Verify");
        assertEquals("Closed", a.getStatus());
    }
    @Test void closed_violation_noChange() {
        Account a = new Account("ACC-1001", 1000, "Closed");
        a.updateStatus("Violation");
        assertEquals("Closed", a.getStatus());
    }
    @Test void closed_appeal_noChange() {
        Account a = new Account("ACC-1001", 1000, "Closed");
        a.updateStatus("Appeal");
        assertEquals("Closed", a.getStatus());
    }
    @Test void closed_adminAction_staysClosed() {
        Account a = new Account("ACC-1001", 1000, "Closed");
        a.updateStatus("AdminAction");
        assertEquals("Closed", a.getStatus());
    }
    @Test void invalidTrigger_noChange() {
        Account a = new Account("ACC-1001", 1000, "Verified");
        a.updateStatus("Banana");
        assertEquals("Verified", a.getStatus());
    }

    // Feature access by state
    @Test void verified_canDepositAndWithdraw() {
        Account a = new Account("ACC-1001", 1000, "Verified");
        assertTrue(a.deposit(100));
        assertTrue(a.withdraw(100));
    }
    @Test void suspended_canDeposit() {
        Account a = new Account("ACC-1001", 1000, "Suspended");
        assertTrue(a.deposit(100));
    }

    @Test void suspended_cannotWithdrawOrTransfer() {
        Account a = new Account("ACC-1001", 1000, "Suspended");
        Account b = new Account("ACC-2002", 0, "Verified");
        assertFalse(a.withdraw(100));
        assertFalse(a.transfer(b, 100, 1000));
    }

    @Test void closed_cannotDoAnything() {
        Account a = new Account("ACC-1001", 1000, "Closed");
        Account b = new Account("ACC-2002", 0, "Verified");
        assertFalse(a.deposit(100));
        assertFalse(a.withdraw(100));
        assertFalse(a.transfer(b, 100, 1000));
    }

    //  Full lifecycle
    @Test void fullLifecycle() {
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

    // Defect tests:these are expected to fail on the original code
    // The docx says Unverified accounts cannot deposit, withdraw. while the code in Account.java class is not implementing it so these tests will fail
    @Tag("defect")
    @Test void unverified_depositShouldBeBlocked() {
        Account a = new Account("ACC-1001", 1000, "Unverified");
        assertFalse(a.deposit(100));
    }
    @Tag("defect")
    @Test void unverified_withdrawShouldBeBlocked() {
        Account a = new Account("ACC-1001", 1000, "Unverified");
        assertFalse(a.withdraw(100));
    }

}