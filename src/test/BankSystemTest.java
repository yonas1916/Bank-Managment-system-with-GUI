package test;

import model.*;
import service.BankService;

public class BankSystemTest {
    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("  RUNNING VAULTBANK VERIFICATION TESTS   ");
        System.out.println("=========================================");

        testCheckingAccountOverdraft();
        testSavingsAccountRules();
        testFixedDepositProtection();
        testAtomicTransfer();
        testDebtClosurePrevention();

        System.out.println("=========================================");
        System.out.printf("  TEST RESULTS: %d / %d PASSED%n", passed, total);
        System.out.println("=========================================");

        if (passed != total) {
            System.exit(1);
        }
    }

    private static void check(String testName, boolean condition) {
        total++;
        if (condition) {
            System.out.printf("  [PASS] %s%n", testName);
            passed++;
        } else {
            System.out.printf("  [FAIL] %s%n", testName);
        }
    }

    private static void testCheckingAccountOverdraft() {
        CheckingAccount acc = new CheckingAccount("CUST101", 100.0);

        // Can withdraw within overdraft limit ($100 balance + $500 limit = $600 max)
        boolean ok1 = acc.withdraw(300.0);
        check("Checking account overdraft withdrawal ($300 from $100)", ok1 && acc.getBalance() == -200.0);

        // Exceeding overdraft limit must be blocked
        boolean ok2 = acc.withdraw(450.0);
        check("Checking account blocks exceeding overdraft limit", !ok2 && acc.getBalance() == -200.0);
    }

    private static void testSavingsAccountRules() {
        SavingsAccount acc = new SavingsAccount("CUST102", 200.0);

        // Can withdraw down to minimum balance (0.0)
        boolean ok1 = acc.withdraw(150.0);
        check("Savings account valid withdrawal", ok1 && acc.getBalance() == 50.0);

        // Cannot withdraw more than balance
        boolean ok2 = acc.withdraw(100.0);
        check("Savings account rejects overdraft", !ok2 && acc.getBalance() == 50.0);
    }

    private static void testFixedDepositProtection() {
        FixedDepositAccount fd = new FixedDepositAccount("CUST103", 1000.0, 12);

        // Fixed deposit cannot take ongoing deposits post-creation
        boolean depBlocked = !fd.deposit(200.0);
        check("Fixed Deposit blocks ongoing deposits", depBlocked);

        // Fixed deposit cannot withdraw before maturity
        boolean withdrawBlocked = !fd.withdraw(100.0);
        check("Fixed Deposit blocks early withdrawal before maturity", withdrawBlocked);
    }

    private static void testAtomicTransfer() {
        BankService service = new BankService();
        String c1 = service.addCustomer("Test Sender", "sender@test.com", "0900000001", "Branch 1");
        String c2 = service.addCustomer("Test Receiver", "recv@test.com", "0900000002", "Branch 2");

        String a1 = service.createSavingsAccount(c1, 500.0);
        String a2 = service.createCheckingAccount(c2, 100.0);

        boolean transferred = service.transfer(a1, a2, 200.0);
        Account sender = service.getAccount(a1);
        Account receiver = service.getAccount(a2);

        boolean balancesOk = sender.getBalance() == 300.0 && receiver.getBalance() == 300.0;
        boolean txCountOk = sender.getTransactionHistory().size() == 2 && receiver.getTransactionHistory().size() == 2;

        check("Atomic transfer updates balances correctly", transferred && balancesOk);
        check("Transfer logs exactly one record per account", txCountOk);
    }

    private static void testDebtClosurePrevention() {
        BankService service = new BankService();
        String c = service.addCustomer("Debt User", "debt@test.com", "0900000003", "Branch 3");
        String a = service.createCheckingAccount(c, 50.0);

        // Overdraw the account
        service.withdraw(a, 150.0);

        // Attempting to close debt account must fail
        boolean closed = service.closeAccount(a);
        check("Closing account with negative balance is blocked", !closed);
    }
}
