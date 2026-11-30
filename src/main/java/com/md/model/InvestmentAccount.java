
package com.md.model;

public class InvestmentAccount extends Account
        implements InterestPayable {

    public InvestmentAccount(String accountNumber,
                             double balance,
                             String branch) {

        super(accountNumber, balance, branch);

        if (!Double.isFinite(balance) || balance < 500) {

            throw new IllegalArgumentException(
                "Minimum opening deposit is BWP 500"
            );
        }
    }

    // Constructor for existing database accounts
    private InvestmentAccount(String accountNumber,
                              double balance,
                              String branch,
                              boolean existingAccount) {

        super(accountNumber, balance, branch);
    }

    // Restore an existing account from the database
    public static InvestmentAccount restore(String accountNumber,
                                            double balance,
                                            String branch) {

        if (!Double.isFinite(balance) || balance < 0) {

            throw new IllegalArgumentException("Invalid balance");
        }

        return new InvestmentAccount(
            accountNumber, balance, branch, true
        );
    }

    @Override
    public void withdraw(double amount) {

        if (!Double.isFinite(amount) ||
            amount <= 0 ||
            amount > getBalance()) {

            throw new IllegalArgumentException(
                "Invalid amount or insufficient funds"
            );
        }

        setBalance(getBalance() - amount);
    }

    @Override
    public void payInterest() {

        double interest = getBalance() * 0.05;

        setBalance(getBalance() + interest);
    }
}
