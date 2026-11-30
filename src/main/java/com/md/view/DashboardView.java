
package com.md.view;

import com.md.controller.BankingController;
import com.md.model.Customer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class DashboardView {

    private final BankingController controller;

    private BorderPane layout;

    public DashboardView(BankingController controller) {

        this.controller = controller;
    }

    public void show(Stage stage) {

        if (!controller.isLoggedIn()) {

            new LoginView(controller).show(stage);

            return;
        }

        Customer customer = controller.getCurrentCustomer();

        layout = new BorderPane();

        layout.setStyle("-fx-background-color: white;");

        Label header = new Label("MD BANKING SYSTEM");

        header.setStyle(
            "-fx-font-size: 24px; -fx-font-weight: bold;"
        );

        Label customerName = new Label(
            customer.getFirstName() + " " +
            customer.getSurname()
        );

        Region space = new Region();

        HBox.setHgrow(space, Priority.ALWAYS);

        HBox topBar = new HBox(
            15, header, space, customerName
        );

        topBar.setAlignment(Pos.CENTER_LEFT);

        topBar.setPadding(new Insets(20));

        layout.setTop(topBar);

        VBox sidebar = new VBox(12);

        sidebar.setPadding(new Insets(20));

        sidebar.setPrefWidth(230);

        Button home = menuButton("Home");

        Button open = menuButton("Open Account");

        Button accounts = menuButton("My Accounts");

        Button deposit = menuButton("Deposit Funds");

        Button withdraw = menuButton("Withdraw Funds");

        Button history = menuButton("Transaction History");

        Button logout = menuButton("Logout");

        sidebar.getChildren().addAll(
            home,
            open,
            accounts,
            deposit,
            withdraw,
            history,
            logout
        );

        layout.setLeft(sidebar);

        home.setOnAction(e -> {

            showHome();
        });

        open.setOnAction(e -> {

            OpenAccountView view =
                new OpenAccountView(controller);

            layout.setCenter(view.getView());
        });

        accounts.setOnAction(e -> {

            MyAccountsView view =
                new MyAccountsView(controller);

            layout.setCenter(view.getView());
        });

        deposit.setOnAction(e -> {

            DepositView view =
                new DepositView(controller);

            layout.setCenter(view.getView());
        });

        withdraw.setOnAction(e -> {

            WithdrawView view =
                new WithdrawView(controller);

            layout.setCenter(view.getView());
        });

        history.setOnAction(e -> {

            TransactionHistoryView view =
                new TransactionHistoryView(controller);

            layout.setCenter(view.getView());
        });

        logout.setOnAction(e -> {

            controller.logout();

            LoginView login = new LoginView(controller);

            login.show(stage);
        });

        showHome();

        Scene scene = new Scene(layout, 1100, 700);

        stage.setTitle("MD Banking System - Dashboard");

        stage.setScene(scene);

        stage.show();
    }

    // Create sidebar button
    private Button menuButton(String text) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);

        button.setPrefHeight(42);

        button.setAlignment(Pos.CENTER_LEFT);

        return button;
    }

    // Display home page
    private void showHome() {

        Customer customer = controller.getCurrentCustomer();

        Label welcome = new Label(
            "Welcome, " + customer.getFirstName()
        );

        welcome.setStyle(
            "-fx-font-size: 28px; -fx-font-weight: bold;"
        );

        Label description = new Label(
            "Manage your bank accounts."
        );

        Label customerId = new Label(
            "Customer ID: " + customer.getCustomerId()
        );

        Label name = new Label(
            "Name: " + customer.getFirstName() +
            " " + customer.getSurname()
        );

        Label contact = new Label(
            "Contact: " + customer.getContact()
        );

        Label employment = new Label(
            "Employment: " +
            (customer.isEmployed() ? "Employed" : "Unemployed")
        );

        Label accountCount = new Label(
            "Number of accounts: " +
            customer.getAccounts().size()
        );

        VBox content = new VBox(
            15,
            welcome,
            description,
            new Separator(),
            customerId,
            name,
            contact,
            employment,
            accountCount
        );

        content.setPadding(new Insets(35));

        layout.setCenter(content);
    }
}