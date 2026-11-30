
package com.md.database;

import com.md.model.*;

import java.sql.*;
import java.time.YearMonth;
import java.util.ArrayList;

public class AccountDAO {

    // Save a new account
    public void insertAccount(Connection connection,
                              Account account,
                              String customerId)
            throws SQLException {

        String sql = "INSERT INTO accounts " +
            "(account_number, customer_id, account_type, balance, " +
            "branch, employer_name, employer_address, last_interest_month) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, account.getAccountNumber());
            statement.setString(2, customerId);
            statement.setString(3, account.getClass().getSimpleName());
            statement.setDouble(4, account.getBalance());
            statement.setString(5, account.getBranch());

            if (account instanceof ChequeAccount) {

                ChequeAccount cheque = (ChequeAccount) account;

                statement.setString(6, cheque.getEmployerName());
                statement.setString(7, cheque.getEmployerAddress());

            } else {

                statement.setNull(6, Types.VARCHAR);
                statement.setNull(7, Types.VARCHAR);
            }

            if (account instanceof InterestPayable) {

                statement.setString(8, YearMonth.now().toString());

            } else {

                statement.setNull(8, Types.VARCHAR);
            }

            statement.executeUpdate();
        }
    }

    // Retrieve customer accounts
    public ArrayList<Account> getAccounts(String customerId)
            throws SQLException {

        ArrayList<Account> accounts = new ArrayList<>();

        String sql = "SELECT * FROM accounts WHERE customer_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();

             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, customerId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    String number = result.getString("account_number");
                    String type = result.getString("account_type");
                    double balance = result.getDouble("balance");
                    String branch = result.getString("branch");

                    Account account;

                    switch (type) {

                        case "SavingsAccount":

                            account = new SavingsAccount(
                                number, balance, branch
                            );
                            break;

                        case "InvestmentAccount":

                            account = InvestmentAccount.restore(
                                number, balance, branch
                            );
                            break;

                        case "ChequeAccount":

                            account = new ChequeAccount(
                                number,
                                balance,
                                branch,
                                result.getString("employer_name"),
                                result.getString("employer_address")
                            );
                            break;

                        default:

                            throw new SQLException("Unknown account type");
                    }

                    accounts.add(account);
                }
            }
        }

        return accounts;
    }

    // Update account balance
    public void updateBalance(Connection connection,
                              Account account)
            throws SQLException {

        String sql = "UPDATE accounts SET balance = ? " +
                     "WHERE account_number = ?";

        try (PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setDouble(1, account.getBalance());
            statement.setString(2, account.getAccountNumber());

            if (statement.executeUpdate() != 1) {

                throw new SQLException("Account not found");
            }
        }
    }

    // Retrieve the last processed interest month
    public String getLastInterestMonth(Connection connection,
                                       String accountNumber)
            throws SQLException {

        String sql = "SELECT last_interest_month FROM accounts " +
                     "WHERE account_number = ?";

        try (PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    return result.getString("last_interest_month");
                }

                throw new SQLException("Account not found");
            }
        }
    }

    // Update the last processed interest month
    public void updateInterestMonth(Connection connection,
                                    String accountNumber,
                                    String month)
            throws SQLException {

        String sql = "UPDATE accounts SET last_interest_month = ? " +
                     "WHERE account_number = ?";

        try (PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, month);
            statement.setString(2, accountNumber);

            if (statement.executeUpdate() != 1) {

                throw new SQLException("Account not found");
            }
        }
    }

    // Delete an account
    public void deleteAccount(String accountNumber)
            throws SQLException {

        String sql = "DELETE FROM accounts WHERE account_number = ?";

        try (Connection connection = DatabaseConnection.getConnection();

             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            statement.executeUpdate();
        }
    }
}
