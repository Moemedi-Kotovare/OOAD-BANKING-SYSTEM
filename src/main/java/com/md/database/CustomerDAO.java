
package com.md.database;

import com.md.model.Customer;
import java.sql.*;
import java.util.ArrayList;

public class CustomerDAO {

    // Insert customer using an existing connection
    public void insertCustomer(Connection connection,
                               Customer customer)
            throws SQLException {

        String sql = "INSERT INTO customers " +
            "(customer_id, first_name, surname, address, contact, employed) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, customer.getCustomerId());
            statement.setString(2, customer.getFirstName());
            statement.setString(3, customer.getSurname());
            statement.setString(4, customer.getAddress());
            statement.setString(5, customer.getContact());
            statement.setInt(6, customer.isEmployed() ? 1 : 0);

            statement.executeUpdate();
        }
    }

    // Insert customer
    public void insertCustomer(Customer customer)
            throws SQLException {

        try (Connection connection =
                 DatabaseConnection.getConnection()) {

            insertCustomer(connection, customer);
        }
    }

    // Retrieve all customers
    public ArrayList<Customer> getAllCustomers()
            throws SQLException {

        ArrayList<Customer> customers = new ArrayList<>();

        String sql = "SELECT * FROM customers";

        try (Connection connection =
                 DatabaseConnection.getConnection();

             Statement statement = connection.createStatement();

             ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {

                Customer customer = new Customer(
                    result.getString("customer_id"),
                    result.getString("first_name"),
                    result.getString("surname"),
                    result.getString("address"),
                    result.getString("contact"),
                    result.getInt("employed") == 1
                );

                customers.add(customer);
            }
        }

        return customers;
    }

    // Update customer
    public void updateCustomer(Customer customer)
            throws SQLException {

        String sql = "UPDATE customers SET " +
            "first_name = ?, surname = ?, address = ?, " +
            "contact = ?, employed = ? WHERE customer_id = ?";

        try (Connection connection =
                 DatabaseConnection.getConnection();

             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, customer.getFirstName());
            statement.setString(2, customer.getSurname());
            statement.setString(3, customer.getAddress());
            statement.setString(4, customer.getContact());
            statement.setInt(5, customer.isEmployed() ? 1 : 0);
            statement.setString(6, customer.getCustomerId());

            statement.executeUpdate();
        }
    }

    // Delete customer without dependent records
    public void deleteCustomer(String customerId)
            throws SQLException {

        String sql = "DELETE FROM customers WHERE customer_id = ?";

        try (Connection connection =
                 DatabaseConnection.getConnection();

             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, customerId);
            statement.executeUpdate();
        }
    }
}
