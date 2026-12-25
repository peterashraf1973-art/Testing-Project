package banking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransferTest {
    private static final double DELTA = 0.001;
    private static final double LIMIT = 1000.0;

    private Account src(String status, double bal) { return new Account("S1", bal, status); }
    private Account dst(String status)             { return new Account("D1", 0, status); }

    @Test void B01_validTransfer() {
        Account s = src("Verified", 5000), d = dst("Verified");
        assertTrue(s.transfer(d, 999, LIMIT));
        assertEquals(4001, s.getBalance(), DELTA);
        assertEquals(999, d.getBalance(), DELTA);
    }

    @Test void B02_transferExactlyAtLimit() {
        Account s = src("Verified", 5000), d = dst("Verified");
        assertTrue(s.transfer(d, 1000, LIMIT));
        assertEquals(4000, s.getBalance(), DELTA);
        assertEquals(1000, d.getBalance(), DELTA);
    }

    @Test void B03_transferJustOverLimit() {
        Account s = src("Verified", 5000), d = dst("Verified");
        assertFalse(s.transfer(d, 1001, LIMIT));
        assertEquals(5000, s.getBalance(), DELTA);
        assertEquals(0, d.getBalance(), DELTA);
    }

    @Test void B04_transferMoreThanBalance() {
        Account s = src("Verified", 300), d = dst("Verified");
        assertFalse(s.transfer(d, 400, LIMIT));
        assertEquals(300, s.getBalance(), DELTA);
        assertEquals(0, d.getBalance(), DELTA);
    }

    @Test void B05_transferZeroOrNegative() {
        Account s = src("Verified", 5000), d = dst("Verified");
        assertFalse(s.transfer(d, 0, LIMIT));
        assertFalse(s.transfer(d, -50, LIMIT));
        assertEquals(5000, s.getBalance(), DELTA);
        assertEquals(0, d.getBalance(), DELTA);
    }

    @Test void B06_suspendedSourceRejected() {
        Account s = src("Suspended", 5000), d = dst("Verified");
        assertFalse(s.transfer(d, 100, LIMIT));
        assertEquals(5000, s.getBalance(), DELTA);
        assertEquals(0, d.getBalance(), DELTA);
    }

    @Test void B07_closedSourceRejected() {
        Account s = src("Closed", 5000), d = dst("Verified");
        assertFalse(s.transfer(d, 100, LIMIT));
        assertEquals(5000, s.getBalance(), DELTA);
        assertEquals(0, d.getBalance(), DELTA);
    }

    @Test void B08_closedTargetRejected() {
        Account s = src("Verified", 5000), d = dst("Closed");
        assertFalse(s.transfer(d, 100, LIMIT));
        assertEquals(5000, s.getBalance(), DELTA);
        assertEquals(0, d.getBalance(), DELTA);
    }

    @Test void B09_nullTargetRejected() {
        Account s = src("Verified", 5000);
        assertFalse(s.transfer(null, 100, LIMIT));
        assertEquals(5000, s.getBalance(), DELTA);
    }
}