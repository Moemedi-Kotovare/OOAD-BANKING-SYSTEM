package com.md.database;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class DatabaseSetup {

    public static void initialize() throws SQLException {

        String customers =
            "CREATE TABLE IF NOT EXISTS customers (" +
            "customer_id TEXT PRIMARY KEY, " +
            "first_name TEXT NOT NULL, " +
            "surname TEXT NOT NULL, " +
            "address TEXT NOT NULL, " +
            "contact TEXT NOT NULL, " +
            "employed INTEGER NOT NULL" +
            ")";

        String accounts =
            "CREATE TABLE IF NOT EXISTS accounts (" +
            "account_number TEXT PRIMARY KEY, " +
            "customer_id TEXT NOT NULL, " +
            "account_type TEXT NOT NULL, " +
            "balance REAL NOT NULL CHECK(balance >= 0), " +
            "branch TEXT NOT NULL, " +
            "employer_name TEXT, " +
            "employer_address TEXT, " +
            "last_interest_month TEXT, " +
            "FOREIGN KEY(customer_id) " +
            "REFERENCES customers(customer_id)" +
            ")";

        String transactions =
            "CREATE TABLE IF NOT EXISTS transactions (" +
            "transaction_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "account_number TEXT NOT NULL, " +
            "transaction_type TEXT NOT NULL, " +
            "amount REAL NOT NULL, " +
            "reference TEXT, " +
            "transaction_date TEXT DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY(account_number) " +
            "REFERENCES accounts(account_number)" +
            ")";

        String users =
            "CREATE TABLE IF NOT EXISTS users (" +
            "username TEXT PRIMARY KEY NOT NULL, " +
            "customer_id TEXT NOT NULL UNIQUE, " +
            "password_hash TEXT NOT NULL, " +
            "password_salt TEXT NOT NULL, " +
            "FOREIGN KEY(customer_id) " +
            "REFERENCES customers(customer_id)" +
            ")";

        try (Connection connection =
                 DatabaseConnection.getConnection();

             Statement statement =
                 connection.createStatement()) {

            statement.execute(customers);
            statement.execute(accounts);
            statement.execute(transactions);
            statement.execute(users);

            System.out.println("Database initialized successfully.");
        }
    }
}
