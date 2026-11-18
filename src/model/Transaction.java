package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final AtomicLong ID_GENERATOR =
            new AtomicLong(System.currentTimeMillis());

    private String transactionId;
    private String accountNumber;
    private TransactionType type;
    private double amount;
    private LocalDateTime timestamp;
    private String description;

    public Transaction(String accountNumber, TransactionType type, double amount, String description) {
        this.transactionId = "TXN" + ID_GENERATOR.incrementAndGet();
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
        this.description = description;
    }

    public Transaction(String transactionId, String accountNumber, TransactionType type,
                       double amount, LocalDateTime timestamp, String description) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
        this.description = description;
    }

    public String getTransactionId() { return transactionId; }
    public String getAccountNumber() { return accountNumber; }
    public TransactionType getType() { return type; }
    public double getAmount() { return amount; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getDescription() { return description; }

    public boolean isInflow() {
        if (type == TransactionType.DEPOSIT ||
                type == TransactionType.INTEREST ||
                type == TransactionType.TRANSFER_IN) {
            return true;
        }
        if (type == TransactionType.TRANSFER && description != null &&
                description.toLowerCase().startsWith("transfer from")) {
            return true;
        }
        return false;
    }

    public boolean isOutflow() {
        return !isInflow();
    }

    public String getFormattedDate() {
        return timestamp != null ? timestamp.format(DATE_FORMATTER) : "";
    }

    @Override
    public String toString() {
        return String.format("%s | %-12s | $%10.2f | %s",
                getFormattedDate(), type, amount, description);
    }

    public String toCSV() {
        String desc = description != null ? description.replace("\"", "\"\"") : "";
        return String.format("%s,%s,%s,%.2f,%s,\"%s\"",
                transactionId, accountNumber, type, amount,
                getFormattedDate(), desc);
    }
}
