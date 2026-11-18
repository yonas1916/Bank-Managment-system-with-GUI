package service;

import model.*;
import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class FileService {
    private static final String CUSTOMERS_FILE = "customers.dat";
    private static final String ACCOUNTS_FILE = "accounts.dat";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public void saveCustomers(Map<String, Customer> customers) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(CUSTOMERS_FILE))) {
            oos.writeObject(customers);
            System.out.println("✓ Customers saved to binary file.");
        } catch (IOException e) {
            System.out.println("Error saving customers: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Customer> loadCustomers() {
        File file = new File(CUSTOMERS_FILE);
        if (!file.exists()) {
            return new HashMap<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(CUSTOMERS_FILE))) {
            Object obj = ois.readObject();
            if (obj instanceof Map) {
                return (Map<String, Customer>) obj;
            }
            return new HashMap<>();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading customers: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public void saveAccounts(Map<String, Account> accounts) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ACCOUNTS_FILE))) {
            oos.writeObject(accounts);
            System.out.println("✓ Accounts saved to binary file.");
        } catch (IOException e) {
            System.out.println("Error saving accounts: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Account> loadAccounts() {
        File file = new File(ACCOUNTS_FILE);
        if (!file.exists()) {
            return new HashMap<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ACCOUNTS_FILE))) {
            Object obj = ois.readObject();
            if (obj instanceof Map) {
                return (Map<String, Account>) obj;
            }
            return new HashMap<>();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading accounts: " + e.getMessage());
            return new HashMap<>();
        }
    }

    // CSV Export Methods
    public void saveCustomersToCSV(Map<String, Customer> customers) {
        if (customers == null) return;
        try (PrintWriter writer = new PrintWriter("customers.csv")) {
            writer.println("CustomerID,Name,Email,Phone,Address,AccountCount");

            for (Customer customer : customers.values()) {
                writer.printf("%s,\"%s\",%s,%s,\"%s\",%d%n",
                        customer.getCustomerId(),
                        escapeCsv(customer.getName()),
                        customer.getEmail(),
                        customer.getPhone(),
                        escapeCsv(customer.getAddress()),
                        customer.getAccountNumbers().size());
            }
            System.out.println("✓ Customers exported to customers.csv");
        } catch (IOException e) {
            System.out.println("Error saving customers CSV: " + e.getMessage());
        }
    }

    public void saveAccountsToCSV(Map<String, Account> accounts) {
        if (accounts == null) return;
        try (PrintWriter writer = new PrintWriter("accounts.csv")) {
            writer.println("AccountNumber,CustomerID,AccountType,Balance,CreatedDate,IsActive,AdditionalInfo");

            for (Account account : accounts.values()) {
                String additionalInfo = "";

                if (account instanceof FixedDepositAccount) {
                    FixedDepositAccount fd = (FixedDepositAccount) account;
                    additionalInfo = String.format("Term:%d months,Maturity:%s",
                            fd.getTermMonths(), fd.getMaturityDate().format(DATE_FORMATTER));
                } else if (account instanceof SavingsAccount) {
                    SavingsAccount sa = (SavingsAccount) account;
                    additionalInfo = String.format("MinBalance:%.2f", sa.getMinimumBalance());
                } else if (account instanceof CheckingAccount) {
                    CheckingAccount ca = (CheckingAccount) account;
                    additionalInfo = String.format("OverdraftLimit:%.2f", ca.getOverdraftLimit());
                }

                writer.printf("%s,%s,%s,%.2f,%s,%b,\"%s\"%n",
                        account.getAccountNumber(),
                        account.getCustomerId(),
                        account.getAccountType(),
                        account.getBalance(),
                        account.getCreatedDate().format(DATE_FORMATTER),
                        account.isActive(),
                        additionalInfo);
            }
            System.out.println("✓ Accounts exported to accounts.csv");
        } catch (IOException e) {
            System.out.println("Error saving accounts CSV: " + e.getMessage());
        }
    }

    public void saveTransactionsToCSV(Map<String, Account> accounts) {
        if (accounts == null) return;
        try (PrintWriter writer = new PrintWriter("transactions.csv")) {
            writer.println("TransactionID,AccountNumber,Type,Amount,Timestamp,Description");

            for (Account account : accounts.values()) {
                for (Transaction transaction : account.getTransactionHistory()) {
                    writer.printf("%s,%s,%s,%.2f,%s,\"%s\"%n",
                            transaction.getTransactionId(),
                            transaction.getAccountNumber(),
                            transaction.getType(),
                            transaction.getAmount(),
                            transaction.getTimestamp().format(DATE_FORMATTER),
                            escapeCsv(transaction.getDescription()));
                }
            }
            System.out.println("✓ Transactions exported to transactions.csv");
        } catch (IOException e) {
            System.out.println("Error saving transactions CSV: " + e.getMessage());
        }
    }

    private String escapeCsv(String input) {
        if (input == null) return "";
        return input.replace("\"", "\"\"");
    }
}
