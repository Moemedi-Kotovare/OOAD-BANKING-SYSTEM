
package com.md.view;

import com.md.controller.BankingController;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class TransactionHistoryView {

    private final BankingController controller;

    public TransactionHistoryView(BankingController controller) {

        this.controller = controller;
    }

    public VBox getView() {

        Label title = new Label("Transaction History");

        title.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;"
        );

        VBox content = new VBox(15);

        content.setPadding(new Insets(35));

        content.getChildren().add(title);

        if (controller.getCurrentCustomer() == null) {

            content.getChildren().add(
                new Label("No customer selected.")
            );

            return content;
        }

        TableView<String[]> table = new TableView<>();

        TableColumn<String[], String> idColumn =
            createColumn("ID", 0);

        TableColumn<String[], String> accountColumn =
            createColumn("Account Number", 1);

        TableColumn<String[], String> typeColumn =
            createColumn("Transaction Type", 2);

        TableColumn<String[], String> amountColumn =
            createColumn("Amount (BWP)", 3);

        TableColumn<String[], String> referenceColumn =
            createColumn("Reference", 4);

        TableColumn<String[], String> dateColumn =
            createColumn("Date and Time (UTC)", 5);

        table.getColumns().add(idColumn);
        table.getColumns().add(accountColumn);
        table.getColumns().add(typeColumn);
        table.getColumns().add(amountColumn);
        table.getColumns().add(referenceColumn);
        table.getColumns().add(dateColumn);

        table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        table.setPlaceholder(
            new Label("No transactions found.")
        );

        table.setPrefHeight(450);

        try {

            table.getItems().addAll(
                controller.getTransactions()
            );

            Label total = new Label(
                "Total transactions: " + table.getItems().size()
            );

            content.getChildren().addAll(total, table);

        } catch (IllegalArgumentException e) {

            content.getChildren().add(
                new Label(e.getMessage())
            );
        }

        return content;
    }

    // Create a table column
    private TableColumn<String[], String> createColumn(
            String heading, int index) {

        TableColumn<String[], String> column =
            new TableColumn<>(heading);

        column.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue()[index]
            )
        );

        return column;
    }
}
