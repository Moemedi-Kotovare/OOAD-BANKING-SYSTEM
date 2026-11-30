
package com.md.view;

import com.md.controller.BankingController;
import com.md.model.*;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.beans.property.SimpleStringProperty;

public class MyAccountsView {

    private final BankingController controller;

    public MyAccountsView(BankingController controller) {

        this.controller = controller;
    }

    public VBox getView() {

        Label title = new Label("My Accounts");

        title.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;"
        );

        VBox content = new VBox(15);

        content.setPadding(new Insets(35));

        content.getChildren().add(title);

        Customer customer = controller.getCurrentCustomer();

        if (customer == null) {

            content.getChildren().add(
                new Label("Please register a customer first.")
            );

            return content;
        }

        Label customerName = new Label(
            "Customer: " + customer.getFirstName()
            + " " + customer.getSurname()
        );

        TableView<Account> table = new TableView<>();

        TableColumn<Account, String> numberColumn =
            new TableColumn<>("Account Number");

        numberColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getAccountNumber()
            )
        );

        TableColumn<Account, String> typeColumn =
            new TableColumn<>("Account Type");

        typeColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getClass().getSimpleName()
            )
        );

        TableColumn<Account, String> branchColumn =
            new TableColumn<>("Branch");

        branchColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getBranch()
            )
        );

        TableColumn<Account, String> balanceColumn =
            new TableColumn<>("Balance (BWP)");

        balanceColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                String.format("%.2f", data.getValue().getBalance())
            )
        );

        table.getColumns().addAll(
            numberColumn, typeColumn,
            branchColumn, balanceColumn
        );

        table.getItems().addAll(customer.getAccounts());

        table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        double totalBalance = 0;

        for (Account account : customer.getAccounts()) {

            totalBalance += account.getBalance();
        }

        Label total = new Label(
            "Total balance: P " +
            String.format("%.2f", totalBalance)
        );

        Label count = new Label(
            "Number of accounts: " +
            customer.getAccounts().size()
        );

        content.getChildren().addAll(
            customerName, total, count, table
        );

        return content;
    }
}
