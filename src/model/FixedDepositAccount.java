package model;

import java.time.LocalDateTime;

public class FixedDepositAccount extends Account {
    private static final long serialVersionUID = -4125027231803091148L;
    private static final double INTEREST_RATE = 0.065;
    public static final double MINIMUM_INITIAL_DEPOSIT = 500.0;

    private LocalDateTime maturityDate;
    private double depositAmount;
    private int termMonths;
    private boolean interestCredited = false;

    public FixedDepositAccount(String customerId, double depositAmount, int termMonths) {
        super(customerId, depositAmount);
        this.accountType = "Fixed Deposit";
        this.depositAmount = depositAmount;
        this.termMonths = termMonths;
        this.maturityDate = LocalDateTime.now().plusMonths(termMonths);
    }

    @Override
    public double calculateInterest() {
        if (!interestCredited && LocalDateTime.now().isAfter(maturityDate)) {
            return depositAmount * INTEREST_RATE * (termMonths / 12.0);
        }
        return 0;
    }

    @Override
    public void applyInterest() {
        if (!isActive || interestCredited) return;
        double interest = calculateInterest();
        if (interest > 0) {
            balance += interest;
            interestCredited = true;
            recordTransaction(TransactionType.INTEREST, interest, "FD Term Interest applied");
        }
    }

    @Override
    public boolean deposit(double amount) {
        // Fixed Deposit accounts do not permit recurring/ad-hoc deposits after opening
        return false;
    }

    @Override
    public boolean transferIn(double amount, String fromAccount) {
        // Fixed Deposit accounts cannot receive incoming transfers
        return false;
    }

    @Override
    public boolean canWithdraw(double amount) {
        return LocalDateTime.now().isAfter(maturityDate);
    }

    @Override
    public boolean withdraw(double amount) {
        if (!isActive || amount <= 0 || !canWithdraw(amount) || amount > balance) {
            return false;
        }
        balance -= amount;
        recordTransaction(TransactionType.WITHDRAWAL, amount, "FD Withdrawal at maturity");
        return true;
    }

    public LocalDateTime getMaturityDate() { return maturityDate; }
    public int getTermMonths() { return termMonths; }
    public double getDepositAmount() { return depositAmount; }
    public double getInterestRate() { return INTEREST_RATE; }
    public boolean isMatured() { return LocalDateTime.now().isAfter(maturityDate); }
}
