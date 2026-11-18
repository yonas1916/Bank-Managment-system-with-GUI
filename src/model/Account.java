package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public abstract class Account implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final AtomicLong ID_GENERATOR =
            new AtomicLong(System.currentTimeMillis());

    protected String accountNumber;
    protected String customerId;
    protected double balance;
    protected String accountType;
    protected LocalDateTime createdDate;
    protected boolean isActive;
    protected List<Transaction> transactions;

    public Account(String customerId, double initialDeposit) {
        this.accountNumber = generateAccountNumber();
        this.customerId = customerId;
        this.balance = Math.max(0, initialDeposit);
        this.createdDate = LocalDateTime.now();
        this.isActive = true;
        this.transactions = new ArrayList<>();
        if (initialDeposit > 0) {
            recordTransaction(TransactionType.DEPOSIT, initialDeposit, "Initial deposit");
        }
    }

    private String generateAccountNumber() {
        return "ACC" + ID_GENERATOR.incrementAndGet();
    }

    public abstract double calculateInterest();
    public abstract boolean canWithdraw(double amount);

    public boolean deposit(double amount) {
        if (!isActive || amount <= 0) {
            return false;
        }
        balance += amount;
        recordTransaction(TransactionType.DEPOSIT, amount, "Deposit");
        return true;
    }

    public boolean withdraw(double amount) {
        if (!isActive || amount <= 0 || !canWithdraw(amount)) {
            return false;
        }
        balance -= amount;
        recordTransaction(TransactionType.WITHDRAWAL, amount, "Withdrawal");
        return true;
    }

    public boolean transferOut(double amount, String toAccount) {
        if (!isActive || amount <= 0 || !canWithdraw(amount)) {
            return false;
        }
        balance -= amount;
        recordTransaction(TransactionType.TRANSFER_OUT, amount, "Transfer to " + toAccount);
        return true;
    }

    public boolean transferIn(double amount, String fromAccount) {
        if (!isActive || amount <= 0) {
            return false;
        }
        balance += amount;
        recordTransaction(TransactionType.TRANSFER_IN, amount, "Transfer from " + fromAccount);
        return true;
    }

    public void applyInterest() {
        if (!isActive) return;
        double interest = calculateInterest();
        if (interest > 0) {
            balance += interest;
            recordTransaction(TransactionType.INTEREST, interest, "Interest applied");
        }
    }

    public void recordTransaction(TransactionType type, double amount, String description) {
        transactions.add(new Transaction(accountNumber, type, amount, description));
    }

    public List<Transaction> getTransactionHistory() {
        return new ArrayList<>(transactions);
    }

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = new ArrayList<>(transactions);
    }

    public void closeAccount() {
        this.isActive = false;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getCustomerId() { return customerId; }
    public double getBalance() { return balance; }
    public String getAccountType() { return accountType; }
    public LocalDateTime getCreatedDate() { return createdDate; }
    public boolean isActive() { return isActive; }

    @Override
    public String toString() {
        return String.format("Account: %s | Type: %-13s | Balance: $%10.2f | Active: %-5s | Transactions: %d",
                accountNumber, accountType, balance, isActive, transactions.size());
    }
}
