//Testing the stub class firstly: 9 tests failed and 4 passed
//with the class implemented actually not juts a stub that returns dummy values: all 13 tests passed
package banking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CreditScoreCheckerTest {

    // ---- Rule 1: Closed, Suspended, or Unverified is rejected immediately ----
    @Test void C01_closedRejected() {
        assertFalse(CreditScoreChecker.check(800, 100, "Closed"));
    }
    @Test void C02_suspendedRejected() {
        assertFalse(CreditScoreChecker.check(800, 100, "Suspended"));
    }
    @Test void C03_closedWithInvalidScoreStillReturnsFalse() {
        assertFalse(CreditScoreChecker.check(100, 100, "Closed"));   // no exception: status is checked first
    }

    // ---- Rule 2: score must be 300..850, otherwise exception ----
    @Test void C04_scoreBelow300Throws() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CreditScoreChecker.check(299, 100, "Verified"));
        assertEquals("Invalid credit score. Score must be between 300 and 850.", e.getMessage());
    }
    @Test void C05_scoreAbove850Throws() {
        assertThrows(IllegalArgumentException.class,
                () -> CreditScoreChecker.check(851, 100, "Verified"));
    }
    @Test void C06_score300IsValid() {
        assertTrue(CreditScoreChecker.check(300, 100, "Verified"));
    }
    @Test void C07_score850IsValid() {
        assertTrue(CreditScoreChecker.check(850, 100, "Verified"));
    }

    // ---- Rule 3: amount <= 500 allowed for any valid score ----
    @Test void C08_lowAmountLowScoreAllowed() {
        assertTrue(CreditScoreChecker.check(350, 500, "Verified"));    // exactly 500 is NOT high-value
    }

    // ---- Rule 3: amount > 500 needs score >= 600 ----
    @Test void C09_highAmountScore600Approved() {
        assertTrue(CreditScoreChecker.check(600, 500.01, "Verified"));
    }
    @Test void C10_highAmountScore599Rejected() {
        assertFalse(CreditScoreChecker.check(599, 500.01, "Verified"));
    }
    @Test void C11_highAmountHighScoreApproved() {
        assertTrue(CreditScoreChecker.check(800, 5000, "Verified"));
    }

    // ---- Messages & additional status coverage ----
    @Test void C12_denialMessage() {
        assertEquals("Transaction denied: Credit score below 600 threshold for high-value requests.",
                CreditScoreChecker.describe(599, 600, "Verified"));
    }
    @Test void C13_approvalMessage() {
        assertEquals("Transaction approved", CreditScoreChecker.describe(700, 600, "Verified"));
    }
    @Test void C14_unverifiedRejected() {
        assertFalse(CreditScoreChecker.check(800, 100, "Unverified"));
    }
    @Test void C15_suspendedDenialMessage() {
        assertEquals("Transaction denied: Account is not active.",
                CreditScoreChecker.describe(800, 100, "Suspended"));
    }
    @Test void C16_closedDenialMessage() {
        assertEquals("Transaction denied: Account is not active.",
                CreditScoreChecker.describe(800, 100, "Closed"));
    }
}
