//Testing the stub class firstly: 9 tests failed and 4 passed
//with the class implemented actually not juts a stub that returns dummy values: all 13 tests passed
package banking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CreditScoreCheckerTest {

    // ---- Rule 1: Closed or Suspended is rejected immediately ----
    @Test void C01_closedRejected() {
        CreditScoreChecker c = new CreditScoreChecker();
        assertFalse(c.check(800, 100, "Closed"));
    }
    @Test void C02_suspendedRejected() {
        CreditScoreChecker c = new CreditScoreChecker();
        assertFalse(c.check(800, 100, "Suspended"));
    }
    @Test void C03_closedWithInvalidScoreStillReturnsFalse() {
        CreditScoreChecker c = new CreditScoreChecker();
        assertFalse(c.check(100, 100, "Closed"));   // no exception: status is checked first
    }

    // ---- Rule 2: score must be 300..850, otherwise exception ----
    @Test void C04_scoreBelow300Throws() {
        CreditScoreChecker c = new CreditScoreChecker();
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> c.check(299, 100, "Verified"));
        assertEquals("Invalid credit score. Score must be between 300 and 850.", e.getMessage());
    }
    @Test void C05_scoreAbove850Throws() {
        CreditScoreChecker c = new CreditScoreChecker();
        assertThrows(IllegalArgumentException.class,
                () -> c.check(851, 100, "Verified"));
    }
    @Test void C06_score300IsValid() {
        CreditScoreChecker c = new CreditScoreChecker();
        assertTrue(c.check(300, 100, "Verified"));
    }
    @Test void C07_score850IsValid() {
        CreditScoreChecker c = new CreditScoreChecker();
        assertTrue(c.check(850, 100, "Verified"));
    }

    // ---- Rule 3: amount <= 500 allowed for any valid score ----
    @Test void C08_lowAmountLowScoreAllowed() {
        CreditScoreChecker c = new CreditScoreChecker();
        assertTrue(c.check(350, 500, "Verified"));    // exactly 500 is NOT high-value
    }

    // ---- Rule 3: amount > 500 needs score >= 600 ----
    @Test void C09_highAmountScore600Approved() {
        CreditScoreChecker c = new CreditScoreChecker();
        assertTrue(c.check(600, 500.01, "Verified"));
    }
    @Test void C10_highAmountScore599Rejected() {
        CreditScoreChecker c = new CreditScoreChecker();
        assertFalse(c.check(599, 500.01, "Verified"));
    }
    @Test void C11_highAmountHighScoreApproved() {
        CreditScoreChecker c = new CreditScoreChecker();
        assertTrue(c.check(800, 5000, "Verified"));
    }

    // ---- Messages ----
    @Test void C12_denialMessage() {
        CreditScoreChecker c = new CreditScoreChecker();
        assertEquals("Transaction denied: Credit score below 600 threshold for high-value requests.",
                c.describe(599, 600, "Verified"));
    }
    @Test void C13_approvalMessage() {
        CreditScoreChecker c = new CreditScoreChecker();
        assertEquals("Transaction approved", c.describe(700, 600, "Verified"));
    }
}
