
package com.md.model;

public class SavingsAccount extends Account implements InterestPayable {

    public SavingsAccount(String accountNumber, double balance, String branch) {

        super(accountNumber, balance, branch);
    }

    @Override
    public void withdraw(double amount) {

        throw new IllegalArgumentException(
            "Savings accounts do not allow withdrawals"
        );
    }

    @Override
    public void payInterest() {

        double interest = getBalance() * 0.0005;

        setBalance(getBalance() + interest);
    }
}
