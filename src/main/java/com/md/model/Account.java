
package com.md.model;

public abstract class Account {

    private String accountNumber;

    private double balance;

    private String branch;

    public Account(String accountNumber,
                   double balance,
                   String branch) {

        this.accountNumber = accountNumber;
        this.balance = balance;
        this.branch = branch;
    }

    public String getAccountNumber() {

        return accountNumber;
    }

    public double getBalance() {

        return balance;
    }

    public String getBranch() {

        return branch;
    }

    protected void setBalance(double balance) {

        this.balance = balance;
    }

    // Restore balance after a failed database operation
    public void restoreBalance(double previousBalance) {

        this.balance = previousBalance;
    }

    // Deposit without reference
    public void deposit(double amount) {

        if (!Double.isFinite(amount) ||
            amount <= 0 ||
            !Double.isFinite(balance + amount)) {

            throw new IllegalArgumentException(
                "Invalid deposit amount"
            );
        }

        balance = balance + amount;
    }

    // Deposit with reference
    public void deposit(double amount, String reference) {

        deposit(amount);
    }

    // Abstract withdrawal method
    public abstract void withdraw(double amount);
}
