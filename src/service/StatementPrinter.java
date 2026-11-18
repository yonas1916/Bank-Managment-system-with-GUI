package service;

import model.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class StatementPrinter {
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FILE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public static void printAccountStatement(Account account, List<Transaction> transactions,
                                             String fileName) throws IOException {
        try (PrintWriter writer = new PrintWriter(fileName)) {
            printHeader(writer, account);
            printAccountInfo(writer, account);
            printTransactions(writer, transactions);
            printSummary(writer, account, transactions);
            printFooter(writer);
        }
    }

    public static String generateStatementFileName(String accountNumber) {
        return "statement_" + accountNumber + "_" +
                LocalDateTime.now().format(FILE_FORMATTER) + ".txt";
    }

    public static void printStatementWithRunningBalance(Account account,
                                                        List<Transaction> transactions,
                                                        String fileName) throws IOException {
        try (PrintWriter writer = new PrintWriter(fileName)) {
            printEnhancedHeader(writer, account);
            printEnhancedAccountInfo(writer, account);
            printTransactionsWithBalance(writer, transactions, account.getBalance());
            printEnhancedSummary(writer, account, transactions);
            printEnhancedFooter(writer);
        }
    }

    public static void printSimpleStatement(Account account, List<Transaction> transactions,
                                            String fileName) throws IOException {
        try (PrintWriter writer = new PrintWriter(fileName)) {
            writer.println("=".repeat(60));
            writer.println("BANK ACCOUNT STATEMENT");
            writer.println("=".repeat(60));
            writer.println();
            writer.println("Account Number: " + account.getAccountNumber());
            writer.println("Account Type:   " + account.getAccountType());
            writer.println("Customer ID:    " + account.getCustomerId());
            writer.println("Statement Date: " + LocalDateTime.now().format(DATE_FORMATTER));
            writer.println("Status:         " + (account.isActive() ? "Active" : "Closed"));
            writer.println();
            writer.println("-".repeat(60));
            writer.println("TRANSACTION HISTORY");
            writer.println("-".repeat(60));
            writer.println();

            if (transactions.isEmpty()) {
                writer.println("No transactions found.");
            } else {
                writer.println("Date & Time           Type         Amount      Description");
                writer.println("-".repeat(60));

                List<Transaction> sorted = new ArrayList<>(transactions);
                sorted.sort(Comparator.comparing(Transaction::getTimestamp));

                for (Transaction t : sorted) {
                    writer.printf("%s | %-12s | $%9.2f | %s%n",
                            t.getFormattedDate(), t.getType(), t.getAmount(), t.getDescription());
                }
            }

            writer.println();
            writer.println("-".repeat(60));
            writer.println("SUMMARY");
            writer.println("-".repeat(60));
            writer.println();
            writer.printf("Current Balance: $%.2f%n", account.getBalance());
            writer.printf("Total Transactions: %d%n", transactions.size());
            writer.println();
            writer.println("=".repeat(60));
            writer.println("End of Statement");
            writer.println("=".repeat(60));
        }
    }

    // Private helper methods
    private static void printHeader(PrintWriter writer, Account account) {
        writer.println("╔══════════════════════════════════════════════════════════════════════════════╗");
        writer.println("║                           BANK ACCOUNT STATEMENT                            ║");
        writer.println("╠══════════════════════════════════════════════════════════════════════════════╣");
    }

    private static void printEnhancedHeader(PrintWriter writer, Account account) {
        writer.println("╔══════════════════════════════════════════════════════════════════════════════════════╗");
        writer.println("║                              DETAILED BANK STATEMENT                               ║");
        writer.println("╠══════════════════════════════════════════════════════════════════════════════════════╣");
    }

    private static void printAccountInfo(PrintWriter writer, Account account) {
        writer.printf("║ Account Number: %-64s ║%n", account.getAccountNumber());
        writer.printf("║ Account Type:   %-64s ║%n", account.getAccountType());
        writer.printf("║ Customer ID:    %-64s ║%n", account.getCustomerId());
        writer.printf("║ Statement Date: %-64s ║%n", LocalDateTime.now().format(DATE_FORMATTER));
        writer.printf("║ Account Status: %-64s ║%n", account.isActive() ? "ACTIVE" : "CLOSED");
        writer.println("╠══════════════════════════════════════════════════════════════════════════════╣");
    }

    private static void printEnhancedAccountInfo(PrintWriter writer, Account account) {
        writer.printf("║ Account Number: %-70s ║%n", account.getAccountNumber());
        writer.printf("║ Account Type:   %-70s ║%n", account.getAccountType());
        writer.printf("║ Customer ID:    %-70s ║%n", account.getCustomerId());
        writer.printf("║ Created Date:   %-70s ║%n", account.getCreatedDate().format(DATE_FORMATTER));
        writer.printf("║ Statement Date: %-70s ║%n", LocalDateTime.now().format(DATE_FORMATTER));
        writer.printf("║ Account Status: %-70s ║%n", account.isActive() ? "ACTIVE" : "CLOSED");

        if (account instanceof FixedDepositAccount) {
            FixedDepositAccount fd = (FixedDepositAccount) account;
            writer.printf("║ Term:           %-70s ║%n", fd.getTermMonths() + " months");
            writer.printf("║ Maturity Date:  %-70s ║%n", fd.getMaturityDate().format(DATE_FORMATTER));
        } else if (account instanceof SavingsAccount) {
            SavingsAccount sa = (SavingsAccount) account;
            writer.printf("║ Minimum Balance: %-69s ║%n", String.format("$%.2f", sa.getMinimumBalance()));
        } else if (account instanceof CheckingAccount) {
            CheckingAccount ca = (CheckingAccount) account;
            writer.printf("║ Overdraft Limit: %-69s ║%n", String.format("$%.2f", ca.getOverdraftLimit()));
        }

        writer.println("╠══════════════════════════════════════════════════════════════════════════════════════╣");
    }

    private static void printTransactions(PrintWriter writer, List<Transaction> transactions) {
        writer.println("║ Date & Time            Type           Amount        Description                    ║");
        writer.println("╠══════════════════════════════════════════════════════════════════════════════╣");

        if (transactions.isEmpty()) {
            writer.println("║ No transactions found.                                                     ║");
        } else {
            List<Transaction> sortedTransactions = new ArrayList<>(transactions);
            sortedTransactions.sort(Comparator.comparing(Transaction::getTimestamp));

            for (Transaction t : sortedTransactions) {
                String typeStr = String.format("%-12s", t.getType());
                String amountStr = String.format("$%10.2f", t.getAmount());
                String desc = t.getDescription() != null ? t.getDescription() : "";
                if (desc.length() > 28) desc = desc.substring(0, 25) + "...";

                writer.printf("║ %s │ %s │ %s │ %-28s ║%n",
                        t.getFormattedDate(), typeStr, amountStr, desc);
            }
        }
        writer.println("╠══════════════════════════════════════════════════════════════════════════════╣");
    }

    private static void printTransactionsWithBalance(PrintWriter writer,
                                                     List<Transaction> transactions,
                                                     double currentBalance) {
        writer.println("║ Date & Time            Type           Amount        Balance         Description        ║");
        writer.println("╠══════════════════════════════════════════════════════════════════════════════════════╣");

        if (transactions.isEmpty()) {
            writer.println("║ No transactions found.                                                           ║");
        } else {
            List<Transaction> sortedTransactions = new ArrayList<>(transactions);
            sortedTransactions.sort(Comparator.comparing(Transaction::getTimestamp));

            // Compute starting balance before the transactions in this list
            double totalNetChange = 0;
            for (Transaction t : sortedTransactions) {
                if (t.isInflow()) {
                    totalNetChange += t.getAmount();
                } else {
                    totalNetChange -= t.getAmount();
                }
            }

            double runningBalance = currentBalance - totalNetChange;

            for (Transaction t : sortedTransactions) {
                if (t.isInflow()) {
                    runningBalance += t.getAmount();
                } else {
                    runningBalance -= t.getAmount();
                }

                String typeStr = String.format("%-12s", t.getType());
                String amountStr = String.format("$%10.2f", t.getAmount());
                String balanceStr = String.format("$%12.2f", runningBalance);
                String desc = t.getDescription() != null ? t.getDescription() : "";
                if (desc.length() > 18) desc = desc.substring(0, 15) + "...";

                writer.printf("║ %s │ %s │ %s │ %s │ %-18s ║%n",
                        t.getFormattedDate(), typeStr, amountStr, balanceStr, desc);
            }
        }
        writer.println("╠══════════════════════════════════════════════════════════════════════════════════════╣");
    }

    private static void printSummary(PrintWriter writer, Account account, List<Transaction> transactions) {
        double totalDeposits = 0;
        double totalWithdrawals = 0;
        double totalTransfersIn = 0;
        double totalTransfersOut = 0;
        double totalInterest = 0;

        for (Transaction t : transactions) {
            switch (t.getType()) {
                case DEPOSIT -> totalDeposits += t.getAmount();
                case WITHDRAWAL -> totalWithdrawals += t.getAmount();
                case TRANSFER_IN -> totalTransfersIn += t.getAmount();
                case TRANSFER_OUT -> totalTransfersOut += t.getAmount();
                case TRANSFER -> {
                    if (t.isInflow()) totalTransfersIn += t.getAmount();
                    else totalTransfersOut += t.getAmount();
                }
                case INTEREST -> totalInterest += t.getAmount();
            }
        }

        writer.printf("║ Current Balance:     $%-54.2f ║%n", account.getBalance());
        writer.printf("║ Total Deposits:      $%-54.2f ║%n", totalDeposits);
        writer.printf("║ Total Withdrawals:   $%-54.2f ║%n", totalWithdrawals);
        writer.printf("║ Transfers Received:  $%-54.2f ║%n", totalTransfersIn);
        writer.printf("║ Transfers Sent:      $%-54.2f ║%n", totalTransfersOut);
        writer.printf("║ Total Interest:      $%-54.2f ║%n", totalInterest);
        writer.printf("║ Transaction Count:   %-56d ║%n", transactions.size());
        writer.println("╠══════════════════════════════════════════════════════════════════════════════╣");
    }

    private static void printEnhancedSummary(PrintWriter writer, Account account, List<Transaction> transactions) {
        double totalDeposits = 0;
        double totalWithdrawals = 0;
        double totalTransfersIn = 0;
        double totalTransfersOut = 0;
        double totalInterest = 0;

        for (Transaction t : transactions) {
            switch (t.getType()) {
                case DEPOSIT -> totalDeposits += t.getAmount();
                case WITHDRAWAL -> totalWithdrawals += t.getAmount();
                case TRANSFER_IN -> totalTransfersIn += t.getAmount();
                case TRANSFER_OUT -> totalTransfersOut += t.getAmount();
                case TRANSFER -> {
                    if (t.isInflow()) totalTransfersIn += t.getAmount();
                    else totalTransfersOut += t.getAmount();
                }
                case INTEREST -> totalInterest += t.getAmount();
            }
        }

        double netFlow = (totalDeposits + totalTransfersIn + totalInterest) - (totalWithdrawals + totalTransfersOut);

        writer.printf("║ Current Balance:       $%-60.2f ║%n", account.getBalance());
        writer.printf("║ Total Deposits:        $%-60.2f ║%n", totalDeposits);
        writer.printf("║ Total Withdrawals:     $%-60.2f ║%n", totalWithdrawals);
        writer.printf("║ Total Transfers In:    $%-60.2f ║%n", totalTransfersIn);
        writer.printf("║ Total Transfers Out:   $%-60.2f ║%n", totalTransfersOut);
        writer.printf("║ Total Interest Earned: $%-60.2f ║%n", totalInterest);
        writer.printf("║ Net Cash Flow:         $%-60.2f ║%n", netFlow);
        writer.printf("║ Transaction Count:     %-62d ║%n", transactions.size());
        writer.println("╠══════════════════════════════════════════════════════════════════════════════════════╣");
    }

    private static void printFooter(PrintWriter writer) {
        writer.println("║                                                                              ║");
        writer.println("║  This statement is computer generated and requires no signature.             ║");
        writer.println("║  For any queries, please contact our customer service.                       ║");
        writer.println("║                                                                              ║");
        writer.println("║  Thank you for banking with us!                                              ║");
        writer.println("║                                                                              ║");
        writer.println("╚══════════════════════════════════════════════════════════════════════════════╝");
    }

    private static void printEnhancedFooter(PrintWriter writer) {
        writer.println("║                                                                                      ║");
        writer.println("║  IMPORTANT:                                                                          ║");
        writer.println("║  • Keep this statement for your records                                              ║");
        writer.println("║  • Report any discrepancies within 30 days                                           ║");
        writer.println("║  • For queries, contact: support@ourbank.com | Phone: 1-800-123-4567                 ║");
        writer.println("║  • Visit any branch for printed copy                                                 ║");
        writer.println("║                                                                                      ║");
        writer.println("║  This is an electronically generated statement. No signature required.               ║");
        writer.println("║                                                                                      ║");
        writer.println("║  Thank you for being a valued customer!                                              ║");
        writer.println("║                                                                                      ║");
        writer.println("╚══════════════════════════════════════════════════════════════════════════════════════╝");
    }
}
