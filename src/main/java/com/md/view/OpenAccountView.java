
package com.md.view;

import com.md.controller.BankingController;
import com.md.model.*;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class OpenAccountView {

    private final BankingController controller;

    public OpenAccountView(BankingController controller) {

        this.controller = controller;
    }

    public VBox getView() {

        Label title = new Label("Open Bank Account");

        title.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;"
        );

        ComboBox<String> accountType = new ComboBox<>();

        accountType.getItems().addAll(
            "Savings", "Investment", "Cheque"
        );

        accountType.setPromptText("Select account type");

        TextField branch = new TextField();
        branch.setPromptText("Branch");

        TextField amount = new TextField();
        amount.setPromptText("Opening deposit");

        TextField employerName = new TextField();
        employerName.setPromptText("Employer name");

        TextField employerAddress = new TextField();
        employerAddress.setPromptText("Employer address");

        VBox employerDetails = new VBox(
            10, employerName, employerAddress
        );

        employerDetails.setVisible(false);
        employerDetails.setManaged(false);

        accountType.setOnAction(e -> {

            boolean cheque =
                "Cheque".equals(accountType.getValue());

            employerDetails.setVisible(cheque);
            employerDetails.setManaged(cheque);
        });

        Button open = new Button("Open Account");

        Label message = new Label();

        open.setOnAction(e -> {

            try {

                Customer customer =
                    controller.getCurrentCustomer();

                if (customer == null) {
                    message.setText("Please register a customer first.");
                    return;
                }

                if (accountType.getValue() == null
                        || branch.getText().isBlank()
                        || amount.getText().isBlank()) {

                    message.setText("Please complete all fields.");
                    return;
                }

                double balance =
                    Double.parseDouble(amount.getText());

                if (!Double.isFinite(balance) || balance < 0) {
                    message.setText("Invalid opening deposit.");
                    return;
                }

                String accountNumber =
                    customer.getCustomerId() + "-" +
                    (customer.getAccounts().size() + 1);

                Account account;

                switch (accountType.getValue()) {

                    case "Savings":

                        account = new SavingsAccount(
                            accountNumber, balance,
                            branch.getText()
                        );

                        break;

                    case "Investment":

                        account = new InvestmentAccount(
                            accountNumber, balance,
                            branch.getText()
                        );

                        break;

                    case "Cheque":

                        account = new ChequeAccount(
                            accountNumber, balance,
                            branch.getText(),
                            employerName.getText(),
                            employerAddress.getText()
                        );

                        break;

                    default:
                        return;
                }

                controller.openAccount(account);

                message.setText(
                    "Account opened successfully. Account number: "
                    + accountNumber
                );

                branch.clear();
                amount.clear();
                employerName.clear();
                employerAddress.clear();

            } catch (NumberFormatException ex) {

                message.setText("Please enter a valid amount.");

            } catch (IllegalArgumentException ex) {

                message.setText(ex.getMessage());
            }
        });

        VBox content = new VBox(
            15, title, accountType, branch,
            amount, employerDetails, open, message
        );

        content.setPadding(new Insets(35));
        content.setFillWidth(false);

        return content;
    }
}

