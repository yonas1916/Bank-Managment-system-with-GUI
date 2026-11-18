import model.*;
import service.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Main {
    private static BankService bankService = new BankService();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("--cli")) {
            runCLI();
            return;
        }

        if (!java.awt.GraphicsEnvironment.isHeadless()) {
            try {
                javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            javax.swing.SwingUtilities.invokeLater(() -> new gui.BankGUI());
            return;
        }

        runCLI();
    }

    public static void runCLI() {
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║      WELCOME TO BANK MANAGEMENT SYSTEM               ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");

        while (true) {
            System.out.println("\n═══════════════════════════════════════════════════════");
            System.out.println("                    MAIN MENU");
            System.out.println("═══════════════════════════════════════════════════════");
            System.out.println("1.  Add New Customer");
            System.out.println("2.  Create Account");
            System.out.println("3.  Deposit Money");
            System.out.println("4.  Withdraw Money");
            System.out.println("5.  Transfer Money");
            System.out.println("6.  View Account Balance & Transactions");
            System.out.println("7.  View Customer Details");
            System.out.println("8.  Apply Interest to All Accounts");
            System.out.println("9.  View Total Bank Balance");
            System.out.println("10. Search Customers");
            System.out.println("11. Close Account");
            System.out.println("12. Print Account Statement (Simple)");
            System.out.println("13. Print Account Statement (Detailed)");
            System.out.println("14. Print Statement with Running Balance");
            System.out.println("15. Export All Data to CSV");
            System.out.println("16. View Recent Bank Transactions");
            System.out.println("17. Exit");
            System.out.println("═══════════════════════════════════════════════════════");

            int choice = readInt("Enter your choice (1-17): ", 1, 17);

            switch (choice) {
                case 1 -> addCustomer();
                case 2 -> createAccount();
                case 3 -> depositMoney();
                case 4 -> withdrawMoney();
                case 5 -> transferMoney();
                case 6 -> viewBalanceAndTransactions();
                case 7 -> viewCustomer();
                case 8 -> applyInterest();
                case 9 -> viewTotalBalance();
                case 10 -> searchCustomers();
                case 11 -> closeAccount();
                case 12 -> printSimpleStatement();
                case 13 -> printDetailedStatement();
                case 14 -> printStatementWithBalance();
                case 15 -> exportToCSV();
                case 16 -> viewRecentTransactions();
                case 17 -> {
                    System.out.println("\n╔═══════════════════════════════════════════════════════╗");
                    System.out.println("║  Thank you for using Bank Management System!         ║");
                    System.out.println("║  Data saved successfully. Goodbye!                   ║");
                    System.out.println("╚═══════════════════════════════════════════════════════╝");
                    scanner.close();
                    return;
                }
                default -> System.out.println("Invalid choice! Please enter 1-17.");
            }
        }
    }

    // Input Helper Methods to prevent crashes
    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(input);
                if (val >= min && val <= max) {
                    return val;
                }
                System.out.printf("Please enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid whole number.");
            }
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(input);
                if (val > 0) {
                    return val;
                }
                System.out.println("Please enter a positive whole number greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            }
        }
    }

    private static double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double val = Double.parseDouble(input);
                if (val > 0) {
                    return val;
                }
                System.out.println("Please enter an amount greater than $0.00.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid dollar amount.");
            }
        }
    }

    private static String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    private static void addCustomer() {
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("                ADD NEW CUSTOMER");
        System.out.println("═══════════════════════════════════════════════════════");

        String name = readNonEmptyString("Enter full name: ");
        String email = readNonEmptyString("Enter email: ");
        String phone = readNonEmptyString("Enter phone: ");
        String address = readNonEmptyString("Enter address: ");

        String customerId = bankService.addCustomer(name, email, phone, address);
        System.out.println("\n✓ Customer added successfully!");
        System.out.println("✓ Customer ID: " + customerId);
        System.out.println("✓ Keep this ID safe for all banking transactions.");
    }

    private static void createAccount() {
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("                CREATE NEW ACCOUNT");
        System.out.println("═══════════════════════════════════════════════════════");

        String customerId = readNonEmptyString("Enter Customer ID: ");

        Customer customer = bankService.getCustomer(customerId);
        if (customer == null) {
            System.out.println("✗ Customer not found! Please add customer first.");
            return;
        }

        System.out.println("✓ Customer: " + customer.getName());
        System.out.println("\nSelect Account Type:");
        System.out.println("1. Savings Account (4.5% interest, min deposit $100)");
        System.out.println("2. Checking Account (1% interest, $500 overdraft limit)");
        System.out.println("3. Fixed Deposit Account (6.5% interest, min deposit $500)");
        int typeChoice = readInt("Enter choice (1-3): ", 1, 3);

        String accountNumber = null;
        double amount = 0;

        switch (typeChoice) {
            case 1 -> {
                amount = readPositiveDouble("Enter initial deposit amount (min $100): $");
                if (amount < SavingsAccount.MINIMUM_INITIAL_DEPOSIT) {
                    System.out.println("✗ Minimum deposit for Savings Account is $" + SavingsAccount.MINIMUM_INITIAL_DEPOSIT);
                    return;
                }
                accountNumber = bankService.createSavingsAccount(customerId, amount);
            }
            case 2 -> {
                amount = readPositiveDouble("Enter initial deposit amount: $");
                accountNumber = bankService.createCheckingAccount(customerId, amount);
            }
            case 3 -> {
                amount = readPositiveDouble("Enter deposit amount (min $500): $");
                if (amount < FixedDepositAccount.MINIMUM_INITIAL_DEPOSIT) {
                    System.out.println("✗ Minimum deposit for Fixed Deposit is $" + FixedDepositAccount.MINIMUM_INITIAL_DEPOSIT);
                    return;
                }
                int months = readPositiveInt("Enter term in months: ");
                accountNumber = bankService.createFixedDepositAccount(customerId, amount, months);
            }
        }

        if (accountNumber != null) {
            System.out.println("\n═══════════════════════════════════════════════════════");
            System.out.println("          ACCOUNT CREATED SUCCESSFULLY!");
            System.out.println("═══════════════════════════════════════════════════════");
            System.out.println("✓ Account Number: " + accountNumber);
            System.out.println("✓ Account Type: " +
                    (typeChoice == 1 ? "Savings" : typeChoice == 2 ? "Checking" : "Fixed Deposit"));
            System.out.printf("✓ Initial Balance: $%.2f%n", amount);
            System.out.println("✓ Customer: " + customer.getName());
        } else {
            System.out.println("✗ Failed to create account.");
        }
    }

    private static void depositMoney() {
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("                    DEPOSIT MONEY");
        System.out.println("═══════════════════════════════════════════════════════");

        String accountNumber = readNonEmptyString("Enter Account Number: ");

        Account account = bankService.getAccount(accountNumber);
        if (account == null) {
            System.out.println("✗ Account not found!");
            return;
        }

        if (!account.isActive()) {
            System.out.println("✗ Account is closed!");
            return;
        }

        if (account instanceof FixedDepositAccount) {
            System.out.println("✗ Cannot deposit into a Fixed Deposit account after opening.");
            return;
        }

        Customer cust = bankService.getCustomer(account.getCustomerId());
        if (cust != null) {
            System.out.println("Account Holder: " + cust.getName());
        }
        System.out.printf("Current balance: $%.2f%n", account.getBalance());
        double amount = readPositiveDouble("Enter amount to deposit: $");

        if (bankService.deposit(accountNumber, amount)) {
            System.out.println("\n✓ Deposit successful!");
            System.out.printf("✓ New balance: $%.2f%n", account.getBalance());
        } else {
            System.out.println("✗ Deposit failed. Amount must be positive.");
        }
    }

    private static void withdrawMoney() {
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("                   WITHDRAW MONEY");
        System.out.println("═══════════════════════════════════════════════════════");

        String accountNumber = readNonEmptyString("Enter Account Number: ");

        Account account = bankService.getAccount(accountNumber);
        if (account == null) {
            System.out.println("✗ Account not found!");
            return;
        }

        if (!account.isActive()) {
            System.out.println("✗ Account is closed!");
            return;
        }

        if (account instanceof FixedDepositAccount) {
            FixedDepositAccount fd = (FixedDepositAccount) account;
            if (!fd.isMatured()) {
                System.out.printf("✗ Fixed Deposit has not reached maturity date yet (%s).%n", fd.getMaturityDate());
                return;
            }
        }

        System.out.println("Account Type: " + account.getAccountType());
        System.out.printf("Current balance: $%.2f%n", account.getBalance());
        if (account instanceof CheckingAccount) {
            CheckingAccount ca = (CheckingAccount) account;
            System.out.printf("Available overdraft: $%.2f (Max limit: $%.2f)%n",
                    ca.getBalance() + ca.getOverdraftLimit(), ca.getOverdraftLimit());
        }

        double amount = readPositiveDouble("Enter amount to withdraw: $");

        if (bankService.withdraw(accountNumber, amount)) {
            System.out.println("\n✓ Withdrawal successful!");
            System.out.printf("✓ New balance: $%.2f%n", account.getBalance());
        } else {
            System.out.println("✗ Withdrawal failed. Check balance or overdraft limits.");
        }
    }

    private static void transferMoney() {
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("                   TRANSFER MONEY");
        System.out.println("═══════════════════════════════════════════════════════");

        String fromAccount = readNonEmptyString("Enter Source Account Number: ");
        String toAccount = readNonEmptyString("Enter Destination Account Number: ");

        if (fromAccount.equalsIgnoreCase(toAccount)) {
            System.out.println("✗ Cannot transfer to same account!");
            return;
        }

        Account source = bankService.getAccount(fromAccount);
        if (source == null) {
            System.out.println("✗ Source account not found!");
            return;
        }

        Account dest = bankService.getAccount(toAccount);
        if (dest == null) {
            System.out.println("✗ Destination account not found!");
            return;
        }

        if (dest instanceof FixedDepositAccount) {
            System.out.println("✗ Destination cannot be a Fixed Deposit account.");
            return;
        }

        System.out.printf("From: %s ($%.2f)%n", fromAccount, source.getBalance());
        System.out.printf("To:   %s ($%.2f)%n", toAccount, dest.getBalance());
        double amount = readPositiveDouble("Enter amount to transfer: $");

        if (bankService.transfer(fromAccount, toAccount, amount)) {
            System.out.println("\n✓ Transfer successful!");
            System.out.printf("✓ Source new balance: $%.2f%n", source.getBalance());
            System.out.printf("✓ Destination new balance: $%.2f%n", dest.getBalance());
        } else {
            System.out.println("✗ Transfer failed. Check balances, overdraft limits, or account status.");
        }
    }

    private static void viewBalanceAndTransactions() {
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("          VIEW ACCOUNT & TRANSACTIONS");
        System.out.println("═══════════════════════════════════════════════════════");

        String accountNumber = readNonEmptyString("Enter Account Number: ");

        Account account = bankService.getAccount(accountNumber);
        if (account != null) {
            System.out.println("\n═══════════════════════════════════════════════════════");
            System.out.println("              ACCOUNT DETAILS");
            System.out.println("═══════════════════════════════════════════════════════");
            System.out.println("Account Number: " + account.getAccountNumber());
            System.out.println("Account Type:   " + account.getAccountType());
            System.out.println("Customer ID:    " + account.getCustomerId());
            System.out.printf("Balance:        $%.2f%n", account.getBalance());
            System.out.println("Status:         " + (account.isActive() ? "Active" : "Closed"));
            System.out.println("Created:        " + account.getCreatedDate());

            if (account instanceof FixedDepositAccount) {
                FixedDepositAccount fd = (FixedDepositAccount) account;
                System.out.println("Maturity Date:  " + fd.getMaturityDate());
                System.out.println("Term:           " + fd.getTermMonths() + " months");
            } else if (account instanceof CheckingAccount) {
                CheckingAccount ca = (CheckingAccount) account;
                System.out.printf("Overdraft Limit: $%.2f%n", ca.getOverdraftLimit());
            }

            System.out.println("\n═══════════════════════════════════════════════════════");
            System.out.println("              TRANSACTION HISTORY");
            System.out.println("═══════════════════════════════════════════════════════");

            List<Transaction> transactions = bankService.getTransactionHistory(accountNumber);
            if (transactions.isEmpty()) {
                System.out.println("No transactions yet.");
            } else {
                for (Transaction transaction : transactions) {
                    System.out.println(transaction);
                }
            }
            System.out.println("═══════════════════════════════════════════════════════");
            System.out.println("Total Transactions: " + transactions.size());
        } else {
            System.out.println("✗ Account not found.");
        }
    }

    private static void viewCustomer() {
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("            VIEW CUSTOMER DETAILS");
        System.out.println("═══════════════════════════════════════════════════════");

        String customerId = readNonEmptyString("Enter Customer ID: ");

        Customer customer = bankService.getCustomer(customerId);
        if (customer != null) {
            System.out.println("\n═══════════════════════════════════════════════════════");
            System.out.println("           CUSTOMER INFORMATION");
            System.out.println("═══════════════════════════════════════════════════════");
            System.out.println(customer);

            List<Account> accounts = bankService.getCustomerAccounts(customerId);
            if (!accounts.isEmpty()) {
                System.out.println("\n═══════════════════════════════════════════════════════");
                System.out.println("                ACCOUNTS");
                System.out.println("═══════════════════════════════════════════════════════");
                double totalBalance = 0;
                for (Account account : accounts) {
                    System.out.println(account);
                    totalBalance += account.getBalance();
                }
                System.out.println("═══════════════════════════════════════════════════════");
                System.out.printf("Total Balance Across All Accounts: $%.2f\n", totalBalance);
            } else {
                System.out.println("\nNo accounts found for this customer.");
            }
        } else {
            System.out.println("✗ Customer not found.");
        }
    }

    private static void applyInterest() {
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("          APPLY INTEREST TO ALL ACCOUNTS");
        System.out.println("═══════════════════════════════════════════════════════");

        String confirm = readNonEmptyString("Are you sure? This will apply interest to ALL active accounts. (yes/no): ");

        if (confirm.equalsIgnoreCase("yes")) {
            bankService.applyInterestToAll();
            System.out.println("✓ Interest applied to all eligible accounts.");
        } else {
            System.out.println("Interest application cancelled.");
        }
    }

    private static void viewTotalBalance() {
        double total = bankService.getTotalBankBalance();
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("            TOTAL BANK BALANCE");
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.printf("Total Bank Assets: $%.2f\n", total);
        System.out.println("═══════════════════════════════════════════════════════");
    }

    private static void searchCustomers() {
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("                SEARCH CUSTOMERS");
        System.out.println("═══════════════════════════════════════════════════════");

        String keyword = readNonEmptyString("Enter search keyword (name, email, or phone): ");

        List<Customer> results = bankService.searchCustomers(keyword);
        if (results.isEmpty()) {
            System.out.println("No customers found.");
        } else {
            System.out.println("\n═══════════════════════════════════════════════════════");
            System.out.println("SEARCH RESULTS (" + results.size() + " found)");
            System.out.println("═══════════════════════════════════════════════════════");
            for (Customer customer : results) {
                System.out.println(customer);
                System.out.println("───────────────────────────────────────────────────────");
            }
        }
    }

    private static void closeAccount() {
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("                CLOSE ACCOUNT");
        System.out.println("═══════════════════════════════════════════════════════");

        String accountNumber = readNonEmptyString("Enter Account Number to close: ");

        Account account = bankService.getAccount(accountNumber);
        if (account == null) {
            System.out.println("✗ Account not found!");
            return;
        }

        if (!account.isActive()) {
            System.out.println("✗ Account is already closed!");
            return;
        }

        System.out.printf("Account balance: $%.2f%n", account.getBalance());

        if (Math.abs(account.getBalance()) > 0.001) {
            if (account.getBalance() > 0) {
                System.out.printf("✗ Cannot close account with remaining balance ($%.2f).%n", account.getBalance());
                String choice = readNonEmptyString("Do you want to withdraw the remaining balance now? (yes/no): ");

                if (choice.equalsIgnoreCase("yes")) {
                    if (bankService.withdraw(accountNumber, account.getBalance())) {
                        System.out.println("✓ Balance withdrawn. Account balance is now $0.00.");
                    } else {
                        System.out.println("✗ Withdrawal failed. Account cannot be closed.");
                        return;
                    }
                } else {
                    System.out.println("Account closure cancelled.");
                    return;
                }
            } else {
                System.out.printf("✗ Cannot close account with negative balance / unpaid overdraft ($%.2f).%n", account.getBalance());
                System.out.println("Please deposit funds to clear the outstanding balance before closing.");
                return;
            }
        }

        String confirm = readNonEmptyString("Confirm account closure? (yes/no): ");

        if (confirm.equalsIgnoreCase("yes")) {
            if (bankService.closeAccount(accountNumber)) {
                System.out.println("✓ Account closed successfully.");
            } else {
                System.out.println("✗ Account closure failed.");
            }
        } else {
            System.out.println("Account closure cancelled.");
        }
    }

    private static void printSimpleStatement() {
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("         PRINT SIMPLE STATEMENT");
        System.out.println("═══════════════════════════════════════════════════════");

        String accountNumber = readNonEmptyString("Enter Account Number: ");

        Account account = bankService.getAccount(accountNumber);
        if (account == null) {
            System.out.println("✗ Account not found!");
            return;
        }

        List<Transaction> transactions = bankService.getTransactionHistory(accountNumber);
        String fileName = "statement_simple_" + accountNumber + "_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";

        try {
            StatementPrinter.printSimpleStatement(account, transactions, fileName);
            System.out.println("✓ Simple statement saved!");
            System.out.println("✓ File: " + fileName);
        } catch (IOException e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    private static void printDetailedStatement() {
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("         PRINT DETAILED STATEMENT");
        System.out.println("═══════════════════════════════════════════════════════");

        String accountNumber = readNonEmptyString("Enter Account Number: ");

        Account account = bankService.getAccount(accountNumber);
        if (account == null) {
            System.out.println("✗ Account not found!");
            return;
        }

        List<Transaction> transactions = bankService.getTransactionHistory(accountNumber);
        String fileName = StatementPrinter.generateStatementFileName(accountNumber);

        try {
            StatementPrinter.printAccountStatement(account, transactions, fileName);
            System.out.println("✓ Detailed statement saved!");
            System.out.println("✓ File: " + fileName);
        } catch (IOException e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    private static void printStatementWithBalance() {
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("     PRINT STATEMENT WITH RUNNING BALANCE");
        System.out.println("═══════════════════════════════════════════════════════");

        String accountNumber = readNonEmptyString("Enter Account Number: ");

        Account account = bankService.getAccount(accountNumber);
        if (account == null) {
            System.out.println("✗ Account not found!");
            return;
        }

        List<Transaction> transactions = bankService.getTransactionHistory(accountNumber);
        String fileName = "statement_running_balance_" + accountNumber + "_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";

        try {
            StatementPrinter.printStatementWithRunningBalance(account, transactions, fileName);
            System.out.println("✓ Detailed statement with running balance saved!");
            System.out.println("✓ File: " + fileName);
            System.out.println("✓ Shows balance after each transaction.");
        } catch (IOException e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    private static void exportToCSV() {
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("           EXPORT ALL DATA TO CSV");
        System.out.println("═══════════════════════════════════════════════════════");

        String confirm = readNonEmptyString("Are you sure? This will create CSV files. (yes/no): ");

        if (confirm.equalsIgnoreCase("yes")) {
            bankService.exportDataToCSV();
            System.out.println("\n✓ CSV files created in project folder:");
            System.out.println("  • customers.csv - All customer data");
            System.out.println("  • accounts.csv - All account data");
            System.out.println("  • transactions.csv - All transaction history");
        } else {
            System.out.println("CSV export cancelled.");
        }
    }

    private static void viewRecentTransactions() {
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("         RECENT BANK TRANSACTIONS");
        System.out.println("═══════════════════════════════════════════════════════");

        int count = readPositiveInt("How many recent transactions to view? ");

        List<Transaction> recentTransactions = bankService.getAllTransactions();

        if (recentTransactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("RECENT BANK TRANSACTIONS");
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println("Date & Time         | Account       | Type         | Amount");
        System.out.println("────────────────────┼───────────────┼──────────────┼─────────");

        int displayCount = Math.min(count, recentTransactions.size());
        for (int i = 0; i < displayCount; i++) {
            Transaction t = recentTransactions.get(i);
            System.out.printf("%s | %-13s | %-12s | $%9.2f%n",
                    t.getFormattedDate(),
                    t.getAccountNumber(),
                    t.getType(),
                    t.getAmount());
        }

        System.out.println("═══════════════════════════════════════════════════════");
        System.out.printf("Showing %d of %d total transactions%n",
                displayCount, recentTransactions.size());
    }
}

