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
        testTransferValidation();
        testZeroBalanceClosure();
        testInvalidAmountsAndMinimumDeposit();
        testCustomerSearch();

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

        // Matured fixed deposit must still enforce balance and positive-amount bounds on canWithdraw/transferOut
        FixedDepositAccount maturedFd = new FixedDepositAccount("CUST103", 1000.0, -1);
        boolean overBalanceBlocked = !maturedFd.canWithdraw(1500.0) && !maturedFd.transferOut(1500.0, "ACC999");
        boolean validMaturedAllowed = maturedFd.canWithdraw(500.0);
        check("Matured Fixed Deposit blocks over-balance withdrawal and transferOut", overBalanceBlocked && validMaturedAllowed);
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

    private static void testTransferValidation() {
        BankService service = new BankService();
        String c1 = service.addCustomer("Transfer Guard", "guard@test.com", "0900000004", "Branch 4");
        String savings = service.createSavingsAccount(c1, 500.0);
        String fd = service.createFixedDepositAccount(c1, 1000.0, 6);

        boolean selfTransferBlocked = !service.transfer(savings, savings, 50.0);
        check("Self-transfer to the same account is blocked", selfTransferBlocked);

        boolean fdTransferBlocked = !service.transfer(savings, fd, 100.0);
        check("Transfer into Fixed Deposit account is blocked", fdTransferBlocked);
    }

    private static void testZeroBalanceClosure() {
        BankService service = new BankService();
        String c = service.addCustomer("Zero Close", "zero@test.com", "0900000005", "Branch 5");
        String a = service.createCheckingAccount(c, 0.0);

        boolean closed = service.closeAccount(a);
        Account acc = service.getAccount(a);
        check("Closing account with zero balance succeeds", closed && acc != null && !acc.isActive());
    }

    private static void testInvalidAmountsAndMinimumDeposit() {
        BankService service = new BankService();
        String c = service.addCustomer("Amount Guard", "amount@test.com", "0900000006", "Branch 6");

        String belowMinSavings = service.createSavingsAccount(c, SavingsAccount.MINIMUM_INITIAL_DEPOSIT - 1.0);
        check("Savings account rejects initial deposit below minimum", belowMinSavings == null);

        String a = service.createCheckingAccount(c, 100.0);
        boolean negDeposit = !service.deposit(a, -50.0);
        boolean zeroWithdraw = !service.withdraw(a, 0.0);
        check("Negative deposit and zero withdrawal are rejected", negDeposit && zeroWithdraw);
    }

    private static void testCustomerSearch() {
        BankService service = new BankService();
        String cId = service.addCustomer("Unique Searchable", "unique.search@test.com", "0999888777", "Branch 7");

        boolean foundByName = service.searchCustomers("searchable").stream()
                .anyMatch(cust -> cId.equals(cust.getCustomerId()));
        boolean emptyQueryEmpty = service.searchCustomers("   ").isEmpty() && service.searchCustomers(null).isEmpty();
        check("Customer search matches case-insensitively and ignores blank queries", foundByName && emptyQueryEmpty);
    }
}
