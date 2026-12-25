package banking;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;

@Tag("ui")
class UiTest {
    private WebDriver driver;

    // Control the speed of Selenium here
    private static final int DELAY = 2000;

    // Pause execution
    private void pause() {
        try {
            Thread.sleep(DELAY);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    private String page(String file) {
        return new File("ui/" + file).getAbsoluteFile().toURI().toString();
    }

    private String text(String id) {
        return driver.findElement(By.id(id)).getText();
    }

    private void click(String id) {
        driver.findElement(By.id(id)).click();
        pause();
    }

    private void type(String id, String v) {
        driver.findElement(By.id(id)).sendKeys(v);
        pause();
    }
    @BeforeEach void start() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        }
        driver = new ChromeDriver(options);   // fresh browser = fresh data each test
    }
    @AfterEach
    void stop() {
        if (driver != null) {
            try {
                pause();
            } finally {
                driver.quit();
            }
        }
    }

    // Login
    @Test void U01_emptyFields() {
        driver.get(page("login.html"));
        click("loginBtn");
        assertEquals("Client ID cannot be blank.", text("error"));
    }
    @Test void U02_invalidIdFormat() {
        driver.get(page("login.html"));
        type("cid", "ACC-12"); type("pin", "1234");
        click("loginBtn");
        assertEquals("Invalid format. Expected format: ACC-XXXX.", text("error"));
    }
    @Test void U03_pinTooShort() {
        driver.get(page("login.html"));
        type("cid", "ACC-1001"); type("pin", "123");
        click("loginBtn");
        assertEquals("Password must be at least 4 characters long.", text("error"));
    }
    @Test void U04_pinTooLong() {
        driver.get(page("login.html"));
        type("cid", "ACC-1001"); type("pin", "123456789");
        click("loginBtn");
        assertEquals("Password cannot exceed 8 characters.", text("error"));
    }
    @Test void U05_pinSpecialChars() {
        driver.get(page("login.html"));
        type("cid", "ACC-1001"); type("pin", "12#4");
        click("loginBtn");
        assertEquals("Password must contain alphanumeric characters only.", text("error"));
    }
    @Test void U06_noRole() {
        driver.get(page("login.html"));
        type("cid", "ACC-1001"); type("pin", "1234");
        click("loginBtn");
        assertEquals("Please select a user role.", text("error"));
    }
    @Test void U07_clientGoesToDashboard() {
        driver.get(page("login.html"));
        type("cid", "ACC-1001"); type("pin", "1234");
        click("rc"); click("loginBtn");
        assertTrue(driver.getCurrentUrl().contains("dashboard.html"));
    }
    @Test void U08_adminGoesToAdminPage() {
        driver.get(page("login.html"));
        type("cid", "ACC-1001"); type("pin", "1234");
        click("ra"); click("loginBtn");
        assertTrue(driver.getCurrentUrl().contains("admin.html"));
    }

    // Dashboard
    @Test void U09_verified_allButtonsEnabled() {
        driver.get(page("dashboard.html") + "?id=ACC-1001");
        assertTrue(driver.findElement(By.id("depositBtn")).isEnabled());
        assertTrue(driver.findElement(By.id("withdrawBtn")).isEnabled());
        assertTrue(driver.findElement(By.id("transferBtn")).isEnabled());
        assertEquals("Verified", text("status"));
    }
    @Test void U10_suspended_withdrawAndTransferDisabled() {
        driver.get(page("dashboard.html") + "?id=ACC-3003");
        assertTrue(driver.findElement(By.id("depositBtn")).isEnabled());
        assertFalse(driver.findElement(By.id("withdrawBtn")).isEnabled());
        assertFalse(driver.findElement(By.id("transferBtn")).isEnabled());
    }
    @Test void U11_closed_allButtonsDisabled() {
        driver.get(page("dashboard.html") + "?id=ACC-4004");
        assertFalse(driver.findElement(By.id("depositBtn")).isEnabled());
        assertFalse(driver.findElement(By.id("withdrawBtn")).isEnabled());
        assertFalse(driver.findElement(By.id("transferBtn")).isEnabled());
    }
    @Test void U12_negativeAmount() {
        driver.get(page("dashboard.html") + "?id=ACC-1001");
        type("amount", "-5"); click("depositBtn");
        assertEquals("Amount must be greater than zero.", text("inlineError"));
    }
    @Test void U13_zeroAmount() {
        driver.get(page("dashboard.html") + "?id=ACC-1001");
        type("amount", "0"); click("depositBtn");
        assertEquals("Amount must be greater than zero.", text("inlineError"));
    }
    @Test void U14_nonNumericAmount() {
        driver.get(page("dashboard.html") + "?id=ACC-1001");
        type("amount", "abc"); click("depositBtn");
        assertEquals("Amount must be a number.", text("inlineError"));
    }
    @Test void U15_depositSuccess() {
        driver.get(page("dashboard.html") + "?id=ACC-1001");
        type("amount", "100"); click("depositBtn");
        assertEquals("Deposit successful", text("toast"));
        assertEquals("5100.00", text("balance"));
    }
    @Test void U16_withdrawTooMuch() {
        driver.get(page("dashboard.html") + "?id=ACC-1001");
        type("amount", "99999"); click("withdrawBtn");
        assertEquals("Withdrawal failed: Insufficient funds", text("toast"));
    }
    @Test void U17_transferOverLimit() {
        driver.get(page("dashboard.html") + "?id=ACC-1001");
        type("amount", "1500"); type("target", "ACC-2002"); click("transferBtn");
        assertEquals("Transfer failed: Check status, balance, or transfer limit ($1,000.00)", text("toast"));
    }
    @Test void U18_transferSuccess() {
        driver.get(page("dashboard.html") + "?id=ACC-1001");
        type("amount", "500"); type("target", "ACC-2002"); click("transferBtn");
        assertEquals("Transfer successful", text("toast"));
        assertEquals("4500.00", text("balance"));
    }

    // Admin
    @Test void U19_suspendUpdatesStatus() {
        driver.get(page("admin.html"));
        click("Violation-ACC-1001");
        assertEquals("Suspended", text("st-ACC-1001"));
    }
    @Test void U20_closeUpdatesStatus() {
        driver.get(page("admin.html"));
        click("AdminAction-ACC-1001");
        assertEquals("Closed", text("st-ACC-1001"));
    }
    @Test void U21_appealRestoresVerified() {
        driver.get(page("admin.html"));
        click("Violation-ACC-1001");
        click("Appeal-ACC-1001");
        assertEquals("Verified", text("st-ACC-1001"));
    }
    @Test void U22_appealOnClosedIsBlocked() {
        driver.get(page("admin.html"));
        click("Appeal-ACC-4004");
        assertEquals("Closed", text("st-ACC-4004"));
        assertTrue(driver.findElements(By.cssSelector("#log li")).get(0).getText().startsWith("BLOCKED"));
    }
    @Test void U23_verifyUnverified() {
        driver.get(page("admin.html"));
        click("Verify-ACC-2002");
        assertEquals("Verified", text("st-ACC-2002"));
    }
    @Test void U24_statusLabelColors() {
        driver.get(page("dashboard.html") + "?id=ACC-1001");
        assertEquals("rgba(0, 128, 0, 1)", driver.findElement(By.id("status")).getCssValue("color"));
        driver.get(page("dashboard.html") + "?id=ACC-3003");
        assertEquals("rgba(255, 165, 0, 1)", driver.findElement(By.id("status")).getCssValue("color"));
        driver.get(page("dashboard.html") + "?id=ACC-4004");
        assertEquals("rgba(255, 0, 0, 1)", driver.findElement(By.id("status")).getCssValue("color"));
    }
    @Test void U25_unverified_allButtonsDisabled() {
        driver.get(page("dashboard.html") + "?id=ACC-2002");
        assertFalse(driver.findElement(By.id("depositBtn")).isEnabled());
        assertFalse(driver.findElement(By.id("withdrawBtn")).isEnabled());
        assertFalse(driver.findElement(By.id("transferBtn")).isEnabled());
    }
    @Test void U26_suspendInAdminLocksDashboard() {
        driver.get(page("admin.html"));
        click("Violation-ACC-1001");
        assertEquals("Suspended", text("st-ACC-1001"));
        driver.get(page("dashboard.html") + "?id=ACC-1001");
        assertEquals("Suspended", text("status"));
        assertFalse(driver.findElement(By.id("withdrawBtn")).isEnabled());
        assertFalse(driver.findElement(By.id("transferBtn")).isEnabled());
    }
}