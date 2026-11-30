
package com.md.database;

import java.sql.*;

public class AuthenticationDAO {

    public void register(Connection connection,
                         String customerId,
                         String username,
                         String password)
            throws SQLException {

        String salt = PasswordUtil.generateSalt();

        String hash =
            PasswordUtil.hashPassword(password, salt);

        String sql = "INSERT INTO users " +
            "(username, customer_id, password_hash, password_salt) " +
            "VALUES (?, ?, ?, ?)";

        try (PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, customerId);
            statement.setString(3, hash);
            statement.setString(4, salt);

            statement.executeUpdate();
        }
    }

    public String login(String username, String password)
            throws SQLException {

        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection connection =
                 DatabaseConnection.getConnection();

             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    String hash =
                        result.getString("password_hash");

                    String salt =
                        result.getString("password_salt");

                    if (PasswordUtil.verifyPassword(
                            password, salt, hash)) {

                        return result.getString("customer_id");
                    }
                }
            }
        }

        return null;
    }
}