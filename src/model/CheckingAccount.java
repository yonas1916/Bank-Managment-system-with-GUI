package model;

public class CheckingAccount extends Account {
    private static final long serialVersionUID = -4009819612403603863L;
    private static final double INTEREST_RATE = 0.01;
    private static final double OVERDRAFT_LIMIT = 500.0;

    public CheckingAccount(String customerId, double initialDeposit) {
        super(customerId, initialDeposit);
        this.accountType = "Checking";
    }

    @Override
    public double calculateInterest() {
        if (balance <= 0) return 0;
        return balance * INTEREST_RATE / 12;
    }

    @Override
    public boolean canWithdraw(double amount) {
        return (balance - amount) >= -OVERDRAFT_LIMIT;
    }

    public double getOverdraftLimit() {
        return OVERDRAFT_LIMIT;
    }

    public double getInterestRate() {
        return INTEREST_RATE;
    }
}
