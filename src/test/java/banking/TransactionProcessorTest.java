package banking;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransactionProcessorTest {

    // Decision 1: status == Closed
    @Test void W01_closedRejected() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(100, 1000, "Closed", 700));
    }
    // Decision 2: amount <= 0
    @Test void W02_zeroAmountRejected() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(0, 1000, "Verified", 700));
    }
    @Test void W03_negativeAmountRejected() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(-5, 1000, "Verified", 700));
    }
    // Decision 3: Suspended && amount > 100
    @Test void W04_suspendedOver100Rejected() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(150, 1000, "Suspended", 700));
    }
    @Test void W05_suspendedExactly100Allowed() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(100, 1000, "Suspended", 700));
    }
    @Test void W06_suspendedJustOver100Rejected() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(100.01, 1000, "Suspended", 700));
    }
    @Test void W07_verifiedOver100Allowed() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(150, 1000, "Verified", 700));
    }
    // Decision 4: creditScore < 600 && amount > 500
    @Test void W08_lowCreditOver500Rejected() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(501, 1000, "Verified", 599));
    }
    @Test void W09_lowCreditExactly500Allowed() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(500, 1000, "Verified", 599));
    }
    @Test void W10_credit600Over500Allowed() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(501, 1000, "Verified", 600));
    }
    // All decisions pass
    @Test void W11_normalTransactionAllowed() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(100, 1000, "Verified", 700));
    }

    // ---- DEFECT TESTS: expected to FAIL on the original code ----
    @Tag("defect")
    @Test void D06_overdraftShouldBeRejected() {
        // balance parameter is never checked in TransactionProcessor.validateTransactionMetrics()
        assertFalse(TransactionProcessor.validateTransactionMetrics(1500, 1000, "Verified", 700));
    }
    @Tag("defect")
    @Test void D07_outOfRangeCreditScoreShouldBeRejected() {
        // creditScore < 300 is outside valid 300..850 range
        assertFalse(TransactionProcessor.validateTransactionMetrics(100, 1000, "Verified", 200));
    }
}