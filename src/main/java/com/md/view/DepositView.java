
package com.md.view;

import com.md.controller.BankingController;
import com.md.model.*;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class DepositView {

    private final BankingController controller;

    public DepositView(BankingController controller) {

        this.controller = controller;
    }

    public VBox getView() {

        Label title = new Label("Deposit Funds");

        title.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;"
        );

        VBox content = new VBox(15);

        content.setPadding(new Insets(35));
        content.setFillWidth(false);

        content.getChildren().add(title);

        Customer customer = controller.getCurrentCustomer();

        if (customer == null || customer.getAccounts().isEmpty()) {

            content.getChildren().add(
                new Label("Please register and open an account first.")
            );

            return content;
        }

        ComboBox<String> accounts = new ComboBox<>();

        accounts.setPromptText("Select account");

        for (Account account : customer.getAccounts()) {

            accounts.getItems().add(
                account.getAccountNumber() + " - " +
                account.getClass().getSimpleName()
            );
        }

        Label balance = new Label("Current balance:");

        accounts.setOnAction(e -> {

            int index = accounts.getSelectionModel()
                                .getSelectedIndex();

            if (index >= 0) {

                Account account = customer.getAccounts().get(index);

                balance.setText(
                    "Current balance: P " +
                    String.format("%.2f", account.getBalance())
                );
            }
        });

        TextField amount = new TextField();
        amount.setPromptText("Deposit amount");

        TextField reference = new TextField();
        reference.setPromptText("Reference (optional)");

        Button deposit = new Button("Deposit Funds");

        Label message = new Label();

        deposit.setOnAction(e -> {

            try {

                int index = accounts.getSelectionModel()
                                    .getSelectedIndex();

                if (index < 0) {

                    message.setText("Please select an account.");
                    return;
                }

                Account account = customer.getAccounts().get(index);

                double value = Double.parseDouble(amount.getText());

                if (reference.getText().isBlank()) {

                    controller.deposit(account, value);

                } else {

                    controller.deposit(
                        account, value, reference.getText()
                    );
                }

                message.setText("Deposit successful.");

                balance.setText(
                    "Current balance: P " +
                    String.format("%.2f", account.getBalance())
                );

                amount.clear();
                reference.clear();

            } catch (NumberFormatException ex) {

                message.setText("Please enter a valid amount.");

            } catch (IllegalArgumentException ex) {

                message.setText(ex.getMessage());
            }
        });

        content.getChildren().addAll(
            accounts, balance, amount,
            reference, deposit, message
        );

        return content;
    }
}