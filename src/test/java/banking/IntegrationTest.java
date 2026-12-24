package banking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class IntegrationTest {
    private AccountService service;
    private ClientController controller;

    @BeforeEach
    void setUp() {
        service = new AccountService();
        service.addAccount(new Account("ACC-1001", 5000, "Verified"));
        service.addAccount(new Account("ACC-2002", 0, "Verified"));
        service.addAccount(new Account("ACC-3003", 1000, "Suspended"));
        service.addAccount(new Account("ACC-4004", 1000, "Closed"));
        controller = new ClientController(service);
    }

    @Test void I01_depositSuccess() {
        assertEquals("Deposit successful", controller.handleDeposit("ACC-1001", 100));
        assertEquals(5100, service.findAccount("ACC-1001").getBalance(), 0.001);
    }
    @Test void I02_depositNegative() {
        assertEquals("Deposit failed: Invalid amount or account closed", controller.handleDeposit("ACC-1001", -5));
    }
    @Test void I03_depositClosed() {
        assertEquals("Deposit failed: Invalid amount or account closed", controller.handleDeposit("ACC-4004", 100));
    }
    @Test void I04_depositUnknownAccount() {
        assertEquals("Deposit failed: Invalid amount or account closed", controller.handleDeposit("ACC-9999", 100));
    }
    @Test void I05_withdrawSuccess() {
        assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-1001", 200));
        assertEquals(4800, service.findAccount("ACC-1001").getBalance(), 0.001);
    }
    @Test void I06_withdrawSuspended() {
        assertTrue(controller.handleWithdrawal("ACC-3003", 100).startsWith("Withdrawal failed"));
    }
    @Test void I07_withdrawTooMuch() {
        assertTrue(controller.handleWithdrawal("ACC-1001", 99999).startsWith("Withdrawal failed"));
    }
    @Test void I08_transferSuccess() {
        assertEquals("Transfer successful", controller.handleTransfer("ACC-1001", "ACC-2002", 500));
        assertEquals(4500, service.findAccount("ACC-1001").getBalance(), 0.001);
        assertEquals(500, service.findAccount("ACC-2002").getBalance(), 0.001);
    }
    @Test void I09_transferOverLimit() {
        assertTrue(controller.handleTransfer("ACC-1001", "ACC-2002", 1500).startsWith("Transfer failed"));
        assertEquals(5000, service.findAccount("ACC-1001").getBalance(), 0.001);
    }
    @Test void I10_transferUnknownAccount() {
        assertEquals("Transfer failed: Account not found", controller.handleTransfer("ACC-1001", "ACC-9999", 100));
    }
    @Test void I11_transferFromSuspended() {
        assertTrue(controller.handleTransfer("ACC-3003", "ACC-2002", 100).startsWith("Transfer failed"));
    }
    @Test void I12_withdrawClosed() {
        assertTrue(controller.handleWithdrawal("ACC-4004", 100).startsWith("Withdrawal failed"));
    }
    @Test void I13_withdrawUnknownAccount() {
        assertTrue(controller.handleWithdrawal("ACC-9999", 100).startsWith("Withdrawal failed"));
    }
    @Test void I14_transferUnknownSourceAccount() {
        assertEquals("Transfer failed: Account not found", controller.handleTransfer("ACC-9999", "ACC-2002", 100));
    }

    // ---- DEFECT TESTS: expected to FAIL on the original code ----
    @Tag("defect")
    @Test void D03_transferErrorMessageFormat() {
        // spec: 'Transfer failed: Check status, balance, or transfer limit ($1,000.00)'
        assertEquals("Transfer failed: Check status, balance, or transfer limit ($1,000.00)",
                controller.handleTransfer("ACC-1001", "ACC-2002", 1500));
    }
    @Tag("defect")
    @Test void D04_dailyLimitShouldBeEnforced() {
        // spec: $1,000 per transaction AND per day
        assertEquals("Transfer successful", controller.handleTransfer("ACC-1001", "ACC-2002", 800));
        assertTrue(controller.handleTransfer("ACC-1001", "ACC-2002", 800).startsWith("Transfer failed"));
    }
}