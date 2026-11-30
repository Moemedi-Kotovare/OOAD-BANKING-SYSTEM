
package com.md.controller;

import com.md.model.*;
import com.md.database.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;

public class BankingController {

    private ArrayList<Customer> customers = new ArrayList<>();

    private Customer currentCustomer;

    private final CustomerDAO customerDAO = new CustomerDAO();

    private final AccountDAO accountDAO = new AccountDAO();

    private final TransactionDAO transactionDAO = new TransactionDAO();

    private final AuthenticationDAO authenticationDAO =
        new AuthenticationDAO();

    // Constructor
    public BankingController() {

        loadCustomers();
    }

    // Load customers and accounts
    private void loadCustomers() {

        try {

            customers = customerDAO.getAllCustomers();

            for (Customer customer : customers) {

                ArrayList<Account> accounts =
                    accountDAO.getAccounts(customer.getCustomerId());

                for (Account account : accounts) {

                    customer.addAccount(account);
                }
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Could not load customer information", e
            );
        }
    }

    // Generate a unique customer ID
    public String generateCustomerId() {

        int number = 1;

        while (true) {

            String id = "C" + number;

            boolean exists = false;

            for (Customer customer : customers) {

                if (customer.getCustomerId().equals(id)) {

                    exists = true;
                    break;
                }
            }

            if (!exists) {

                return id;
            }

            number++;
        }
    }

    // Register customer and login credentials
    public void registerCustomer(Customer customer,
                                 String username,
                                 String password) {

        if (username == null || username.isBlank()) {

            throw new IllegalArgumentException(
                "Username is required"
            );
        }

        if (password == null || password.length() < 8) {

            throw new IllegalArgumentException(
                "Password must contain at least 8 characters"
            );
        }

        try (Connection connection =
                 DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                customerDAO.insertCustomer(
                    connection, customer
                );

                authenticationDAO.register(
                    connection,
                    customer.getCustomerId(),
                    username.trim(),
                    password
                );

                connection.commit();

            } catch (SQLException | RuntimeException e) {

                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalArgumentException(
                "Registration failed. Username may already exist.", e
            );
        }

        customers.add(customer);
    }

    // Customer login
    public boolean login(String username, String password) {

        currentCustomer = null;

        if (username == null || password == null ||
            username.isBlank() || password.isEmpty()) {

            return false;
        }

        try {

            String customerId =
                authenticationDAO.login(
                    username.trim(), password
                );

            if (customerId == null) {

                return false;
            }

            for (Customer customer : customers) {

                if (customer.getCustomerId().equals(customerId)) {

                    currentCustomer = customer;

                    return true;
                }
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Login failed", e
            );
        }

        return false;
    }

    // Customer logout
    public void logout() {

        currentCustomer = null;
    }

    // Check login status
    public boolean isLoggedIn() {

        return currentCustomer != null;
    }

    // Get current customer
    public Customer getCurrentCustomer() {

        return currentCustomer;
    }

    // Get registered customers
    public ArrayList<Customer> getCustomers() {

        return new ArrayList<>(customers);
    }

    // Open account
    public void openAccount(Account account) {

        if (currentCustomer == null) {

            throw new IllegalArgumentException(
                "Please log in first"
            );
        }

        if (!Double.isFinite(account.getBalance()) ||
            account.getBalance() < 0) {

            throw new IllegalArgumentException(
                "Invalid opening balance"
            );
        }

        if (account instanceof ChequeAccount &&
            !currentCustomer.isEmployed()) {

            throw new IllegalArgumentException(
                "Customer must be employed to open a Cheque Account"
            );
        }

        try (Connection connection =
                 DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                accountDAO.insertAccount(
                    connection,
                    account,
                    currentCustomer.getCustomerId()
                );

                transactionDAO.insertTransaction(
                    connection,
                    account.getAccountNumber(),
                    "Opening Deposit",
                    account.getBalance(),
                    "New account"
                );

                connection.commit();

            } catch (SQLException e) {

                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalArgumentException(
                "Could not open account", e
            );
        }

        currentCustomer.addAccount(account);
    }

    // Check account ownership
    private void checkAccount(Account account) {

        if (currentCustomer == null ||
            !currentCustomer.getAccounts().contains(account)) {

            throw new IllegalArgumentException(
                "Account does not belong to current customer"
            );
        }
    }

    // Deposit without reference
    public void deposit(Account account, double amount) {

        deposit(account, amount, "");
    }

    // Deposit with reference
    public void deposit(Account account,
                        double amount,
                        String reference) {

        checkAccount(account);

        double previousBalance = account.getBalance();

        account.deposit(amount, reference);

        try {

            saveTransaction(
                account, "Deposit", amount, reference
            );

        } catch (SQLException e) {

            account.restoreBalance(previousBalance);

            throw new IllegalArgumentException(
                "Could not complete deposit", e
            );
        }
    }

    // Withdraw funds
    public void withdraw(Account account, double amount) {

        checkAccount(account);

        double previousBalance = account.getBalance();

        account.withdraw(amount);

        try {

            saveTransaction(
                account, "Withdrawal", amount, ""
            );

        } catch (SQLException e) {

            account.restoreBalance(previousBalance);

            throw new IllegalArgumentException(
                "Could not complete withdrawal", e
            );
        }
    }

    // Save balance and transaction together
    private void saveTransaction(Account account,
                                 String type,
                                 double amount,
                                 String reference)
            throws SQLException {

        try (Connection connection =
                 DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                accountDAO.updateBalance(connection, account);

                transactionDAO.insertTransaction(
                    connection,
                    account.getAccountNumber(),
                    type,
                    amount,
                    reference
                );

                connection.commit();

            } catch (SQLException e) {

                connection.rollback();
                throw e;
            }
        }
    }

    // Retrieve customer transactions
    public ArrayList<String[]> getTransactions() {

        if (currentCustomer == null) {

            return new ArrayList<>();
        }

        try {

            return transactionDAO.getTransactions(
                currentCustomer.getCustomerId()
            );

        } catch (SQLException e) {

            throw new IllegalArgumentException(
                "Could not retrieve transactions", e
            );
        }
    }

    // Process monthly interest
    public void processInterest() {

        for (Customer customer : customers) {

            for (Account account : customer.getAccounts()) {

                if (account instanceof InterestPayable) {

                    processAccountInterest(account);
                }
            }
        }
    }

    // Process interest for one account
    private void processAccountInterest(Account account) {

        double previousBalance = account.getBalance();

        YearMonth currentMonth = YearMonth.now();

        try (Connection connection =
                 DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                String storedMonth =
                    accountDAO.getLastInterestMonth(
                        connection,
                        account.getAccountNumber()
                    );

                if (storedMonth == null) {

                    accountDAO.updateInterestMonth(
                        connection,
                        account.getAccountNumber(),
                        currentMonth.toString()
                    );

                    connection.commit();

                    return;
                }

                YearMonth lastMonth =
                    YearMonth.parse(storedMonth);

                while (lastMonth.isBefore(currentMonth)) {

                    lastMonth = lastMonth.plusMonths(1);

                    double oldBalance = account.getBalance();

                    InterestPayable interestAccount =
                        (InterestPayable) account;

                    interestAccount.payInterest();

                    double interest =
                        account.getBalance() - oldBalance;

                    if (!Double.isFinite(account.getBalance())) {

                        throw new SQLException(
                            "Invalid interest calculation"
                        );
                    }

                    accountDAO.updateBalance(
                        connection, account
                    );

                    if (interest > 0) {

                        transactionDAO.insertTransaction(
                            connection,
                            account.getAccountNumber(),
                            "Interest Payment",
                            interest,
                            "Monthly interest: " + lastMonth
                        );
                    }

                    accountDAO.updateInterestMonth(
                        connection,
                        account.getAccountNumber(),
                        lastMonth.toString()
                    );
                }

                connection.commit();

            } catch (SQLException | RuntimeException e) {

                account.restoreBalance(previousBalance);

                connection.rollback();

                throw e;
            }

        } catch (SQLException | RuntimeException e) {

            throw new IllegalStateException(
                "Could not process monthly interest", e
            );
        }
    }
}