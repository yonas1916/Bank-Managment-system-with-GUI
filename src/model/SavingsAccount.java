package model;

public class SavingsAccount extends Account {
    private static final long serialVersionUID = 7586453357324015714L;
    private static final double INTEREST_RATE = 0.045;
    private static final double MINIMUM_BALANCE = 0.0;
    public static final double MINIMUM_INITIAL_DEPOSIT = 100.0;

    public SavingsAccount(String customerId, double initialDeposit) {
        super(customerId, initialDeposit);
        this.accountType = "Savings";
    }

    @Override
    public double calculateInterest() {
        if (balance <= 0) return 0;
        return balance * INTEREST_RATE / 12;
    }

    @Override
    public boolean canWithdraw(double amount) {
        return (balance - amount) >= MINIMUM_BALANCE;
    }

    public double getMinimumBalance() {
        return MINIMUM_BALANCE;
    }

    public double getInterestRate() {
        return INTEREST_RATE;
    }
}
