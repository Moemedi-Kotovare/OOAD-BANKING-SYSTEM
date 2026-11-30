
package com.md.database;

import java.sql.*;
import java.util.ArrayList;

public class TransactionDAO {

    // Save a transaction
    public void insertTransaction(
            Connection connection,
            String accountNumber,
            String type,
            double amount,
            String reference) throws SQLException {

        String sql = "INSERT INTO transactions " +
            "(account_number, transaction_type, amount, reference) " +
            "VALUES (?, ?, ?, ?)";

        try (PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);
            statement.setString(2, type);
            statement.setDouble(3, amount);
            statement.setString(4, reference);

            statement.executeUpdate();
        }
    }

    // Retrieve transactions belonging to a customer
    public ArrayList<String[]> getTransactions(String customerId)
            throws SQLException {

        ArrayList<String[]> transactions = new ArrayList<>();

        String sql = "SELECT t.* FROM transactions t " +
            "JOIN accounts a " +
            "ON t.account_number = a.account_number " +
            "WHERE a.customer_id = ? " +
            "ORDER BY t.transaction_id DESC";

        try (Connection connection =
                 DatabaseConnection.getConnection();

             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, customerId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    String[] transaction = {

                        result.getString("transaction_id"),
                        result.getString("account_number"),
                        result.getString("transaction_type"),
                        String.format("%.2f", result.getDouble("amount")),
                        result.getString("reference"),
                        result.getString("transaction_date")

                    };

                    transactions.add(transaction);
                }
            }
        }

        return transactions;
    }
}
