package service;

import model.*;
import java.util.*;

public class BankService {
    private Map<String, Customer> customers;
    private Map<String, Account> accounts;
    private FileService fileService;

    public BankService() {
        this.fileService = new FileService();
        loadData();
    }

    private void loadData() {
        customers = fileService.loadCustomers();
        accounts = fileService.loadAccounts();
        sanitizeAllAccounts();
    }

    private void sanitizeAllAccounts() {
        if (accounts == null) return;
        for (Account account : accounts.values()) {
            List<Transaction> txns = account.getTransactionHistory();
            if (txns == null || txns.isEmpty()) continue;

            List<Transaction> cleaned = new ArrayList<>();
            for (int i = 0; i < txns.size(); i++) {
                Transaction current = txns.get(i);
                boolean isRedundant = false;

                // Check if this is a generic "Deposit" right before a "Transfer from..." with the same amount
                if (current.getType() == TransactionType.DEPOSIT && "Deposit".equalsIgnoreCase(current.getDescription())) {
                    if (i + 1 < txns.size()) {
                        Transaction next = txns.get(i + 1);
                        if (next.getType() == TransactionType.TRANSFER &&
                                next.getDescription() != null &&
                                next.getDescription().toLowerCase().startsWith("transfer from") &&
                                Math.abs(next.getAmount() - current.getAmount()) < 0.001) {
                            isRedundant = true;
                        }
                    }
                }
                // Check if this is a generic "Withdrawal" right before a "Transfer to..." with the same amount
                else if (current.getType() == TransactionType.WITHDRAWAL && "Withdrawal".equalsIgnoreCase(current.getDescription())) {
                    if (i + 1 < txns.size()) {
                        Transaction next = txns.get(i + 1);
                        if (next.getType() == TransactionType.TRANSFER &&
                                next.getDescription() != null &&
                                next.getDescription().toLowerCase().startsWith("transfer to") &&
                                Math.abs(next.getAmount() - current.getAmount()) < 0.001) {
                            isRedundant = true;
                        }
                    }
                }

                if (!isRedundant) {
                    cleaned.add(current);
                }
            }
            if (cleaned.size() != txns.size()) {
                account.setTransactions(cleaned);
            }
        }
    }

    public synchronized void saveData() {
        fileService.saveCustomers(customers);
        fileService.saveAccounts(accounts);
    }

    public synchronized String addCustomer(String name, String email, String phone, String address) {
        Customer customer = new Customer(name, email, phone, address);
        customers.put(customer.getCustomerId(), customer);
        saveData();
        return customer.getCustomerId();
    }

    public synchronized Customer getCustomer(String customerId) {
        if (customerId == null) return null;
        return customers.get(customerId.trim());
    }

    public synchronized List<Customer> searchCustomers(String keyword) {
        List<Customer> results = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }
        String lowerKeyword = keyword.trim().toLowerCase();

        for (Customer customer : customers.values()) {
            if ((customer.getName() != null && customer.getName().toLowerCase().contains(lowerKeyword)) ||
                    (customer.getEmail() != null && customer.getEmail().toLowerCase().contains(lowerKeyword)) ||
                    (customer.getPhone() != null && customer.getPhone().contains(lowerKeyword)) ||
                    (customer.getCustomerId() != null && customer.getCustomerId().toLowerCase().contains(lowerKeyword))) {
                results.add(customer);
            }
        }
        return results;
    }

    public synchronized String createSavingsAccount(String customerId, double initialDeposit) {
        if (!customers.containsKey(customerId) || initialDeposit < SavingsAccount.MINIMUM_INITIAL_DEPOSIT) {
            return null;
        }

        Account account = new SavingsAccount(customerId, initialDeposit);
        accounts.put(account.getAccountNumber(), account);

        Customer customer = customers.get(customerId);
        customer.addAccount(account.getAccountNumber());

        saveData();
        return account.getAccountNumber();
    }

    public synchronized String createCheckingAccount(String customerId, double initialDeposit) {
        if (!customers.containsKey(customerId) || initialDeposit < 0) {
            return null;
        }

        Account account = new CheckingAccount(customerId, initialDeposit);
        accounts.put(account.getAccountNumber(), account);

        Customer customer = customers.get(customerId);
        customer.addAccount(account.getAccountNumber());

        saveData();
        return account.getAccountNumber();
    }

    public synchronized String createFixedDepositAccount(String customerId, double depositAmount, int termMonths) {
        if (!customers.containsKey(customerId) ||
                depositAmount < FixedDepositAccount.MINIMUM_INITIAL_DEPOSIT ||
                termMonths <= 0) {
            return null;
        }

        Account account = new FixedDepositAccount(customerId, depositAmount, termMonths);
        accounts.put(account.getAccountNumber(), account);

        Customer customer = customers.get(customerId);
        customer.addAccount(account.getAccountNumber());

        saveData();
        return account.getAccountNumber();
    }

    public synchronized Account getAccount(String accountNumber) {
        if (accountNumber == null) return null;
        return accounts.get(accountNumber.trim());
    }

    public synchronized boolean closeAccount(String accountNumber) {
        Account account = getAccount(accountNumber);
        if (account == null || !account.isActive()) {
            return false;
        }

        // Account can only be closed if balance is exactly 0 (no debt, no remaining funds)
        if (Math.abs(account.getBalance()) > 0.001) {
            return false;
        }

        account.closeAccount();

        Customer customer = customers.get(account.getCustomerId());
        if (customer != null) {
            customer.removeAccount(account.getAccountNumber());
        }

        saveData();
        return true;
    }

    public synchronized boolean deposit(String accountNumber, double amount) {
        Account account = getAccount(accountNumber);
        if (account == null || !account.isActive() || amount <= 0) {
            return false;
        }

        boolean success = account.deposit(amount);
        if (success) {
            saveData();
        }
        return success;
    }

    public synchronized boolean withdraw(String accountNumber, double amount) {
        Account account = getAccount(accountNumber);
        if (account == null || !account.isActive() || amount <= 0) {
            return false;
        }

        boolean success = account.withdraw(amount);
        if (success) {
            saveData();
        }
        return success;
    }

    public synchronized boolean transfer(String fromAccount, String toAccount, double amount) {
        if (fromAccount == null || toAccount == null || fromAccount.trim().equalsIgnoreCase(toAccount.trim())) {
            return false;
        }
        if (amount <= 0) {
            return false;
        }

        Account source = getAccount(fromAccount);
        Account destination = getAccount(toAccount);

        if (source == null || destination == null ||
                !source.isActive() || !destination.isActive()) {
            return false;
        }

        if (!source.canWithdraw(amount)) {
            return false;
        }

        if (destination instanceof FixedDepositAccount) {
            return false; // Fixed deposit accounts cannot accept incoming transfers
        }

        if (source.transferOut(amount, destination.getAccountNumber())) {
            if (destination.transferIn(amount, source.getAccountNumber())) {
                saveData();
                return true;
            } else {
                // Rollback if destination failed
                source.deposit(amount);
                return false;
            }
        }
        return false;
    }

    public synchronized void applyInterestToAll() {
        for (Account account : accounts.values()) {
            if (account.isActive()) {
                account.applyInterest();
            }
        }
        saveData();
    }

    public synchronized List<Transaction> getTransactionHistory(String accountNumber) {
        Account account = getAccount(accountNumber);
        if (account != null) {
            return account.getTransactionHistory();
        }
        return new ArrayList<>();
    }

    public synchronized List<Account> getCustomerAccounts(String customerId) {
        List<Account> customerAccounts = new ArrayList<>();
        if (customerId == null) return customerAccounts;

        for (Account account : accounts.values()) {
            if (customerId.equals(account.getCustomerId()) && account.isActive()) {
                customerAccounts.add(account);
            }
        }
        return customerAccounts;
    }

    public synchronized double getTotalBankBalance() {
        double total = 0;
        for (Account account : accounts.values()) {
            if (account.isActive()) {
                total += account.getBalance();
            }
        }
        return total;
    }

    public synchronized Map<String, Account> getAllAccounts() {
        return new HashMap<>(accounts);
    }

    public synchronized Map<String, Customer> getAllCustomers() {
        return new HashMap<>(customers);
    }

    public synchronized List<Transaction> getAllTransactions() {
        List<Transaction> allTransactions = new ArrayList<>();
        for (Account account : accounts.values()) {
            allTransactions.addAll(account.getTransactionHistory());
        }
        allTransactions.sort((t1, t2) -> t2.getTimestamp().compareTo(t1.getTimestamp()));
        return allTransactions;
    }

    public synchronized void exportDataToCSV() {
        System.out.println("\n=== Exporting Data to CSV ===");
        fileService.saveCustomersToCSV(customers);
        fileService.saveAccountsToCSV(accounts);
        fileService.saveTransactionsToCSV(accounts);
        System.out.println("✓ All data exported to CSV files!");
    }
}
