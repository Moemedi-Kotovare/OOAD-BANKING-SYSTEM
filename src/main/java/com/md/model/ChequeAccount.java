
package com.md.model;

public class ChequeAccount extends Account {

    private String employerName;
    private String employerAddress;

    public ChequeAccount(String accountNumber, double balance,
                         String branch, String employerName,
                         String employerAddress) {

        super(accountNumber, balance, branch);

        if (employerName.isBlank() || employerAddress.isBlank()) {
            throw new IllegalArgumentException(
                "Employer details are required"
            );
        }

        this.employerName = employerName;
        this.employerAddress = employerAddress;
    }

    public String getEmployerName() {
        return employerName;
    }

    public String getEmployerAddress() {
        return employerAddress;
    }

    @Override
    public void withdraw(double amount) {

        if (!Double.isFinite(amount) || amount <= 0 || amount > getBalance()) {
            throw new IllegalArgumentException(
                "Invalid amount or insufficient funds"
            );
        }

        setBalance(getBalance() - amount);
    }
}

