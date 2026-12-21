/// Stub implementation : many will fail in the initial test class
/*package banking;
public class CreditScoreChecker {

    public boolean check(int creditScore, double amount, String accountStatus) {
        return false;   // stub: no logic yet
    }

    public String describe(int creditScore, double amount, String accountStatus) {
        return "";      // stub
    }
}*/

/// Actual Implementation of the class CreditScoreChecker
package banking;

public class CreditScoreChecker {

    public static boolean check(int creditScore, double amount, String accountStatus) {
        // Rule 1: account status first
        if (!accountStatus.equals("Verified")) {
            return false;
        }
        // Rule 2: score range
        if (creditScore < 300 || creditScore > 850) {
            throw new IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.");
        }
        // Rule 3: high-value transactions need score >= 600
        if (amount > 500.0 && creditScore < 600) {
            return false;
        }
        return true;
    }

    public static String describe(int creditScore, double amount, String accountStatus) {
        if (check(creditScore, amount, accountStatus)) {
            return "Transaction approved";
        }
        if (accountStatus.equals("Verified")) {
            return "Transaction denied: Credit score below 600 threshold for high-value requests.";
        }
        return "Transaction denied: Account is not active.";
    }
}