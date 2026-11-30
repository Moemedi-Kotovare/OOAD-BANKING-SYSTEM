
package com.md.view;

import com.md.controller.BankingController;
import com.md.model.*;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class WithdrawView {

    private final BankingController controller;

    public WithdrawView(BankingController controller) {

        this.controller = controller;
    }

    public VBox getView() {

        Label title = new Label("Withdraw Funds");

        title.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;"
        );

        VBox content = new VBox(15);

        content.setPadding(new Insets(35));
        content.setFillWidth(false);

        content.getChildren().add(title);

        Customer customer = controller.getCurrentCustomer();

        if (customer == null) {

            content.getChildren().add(
                new Label("Please register a customer first.")
            );

            return content;
        }

        ComboBox<String> accountBox = new ComboBox<>();

        accountBox.setPromptText("Select account");

        for (Account account : customer.getAccounts()) {

            accountBox.getItems().add(
                account.getAccountNumber() + " - " +
                account.getClass().getSimpleName()
            );
        }

        Label balance = new Label("Current balance: P 0.00");

        accountBox.setOnAction(e -> {

            int index = accountBox.getSelectionModel()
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
        amount.setPromptText("Withdrawal amount");

        Button withdraw = new Button("Withdraw Funds");

        Label message = new Label();

        withdraw.setOnAction(e -> {

            try {

                int index = accountBox.getSelectionModel()
                                      .getSelectedIndex();

                if (index < 0) {

                    message.setText("Please select an account.");
                    return;
                }

                Account account = customer.getAccounts().get(index);

                double withdrawalAmount =
                    Double.parseDouble(amount.getText());

                controller.withdraw(account, withdrawalAmount);

                balance.setText(
                    "Current balance: P " +
                    String.format("%.2f", account.getBalance())
                );

                message.setText("Withdrawal successful.");

                amount.clear();

            } catch (NumberFormatException ex) {

                message.setText("Please enter a valid amount.");

            } catch (IllegalArgumentException ex) {

                message.setText(ex.getMessage());
            }
        });

        content.getChildren().addAll(
            accountBox, balance, amount,
            withdraw, message
        );

        return content;
    }
}