
package com.md.view;

import com.md.controller.BankingController;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class LoginView {

    private final BankingController controller;

    public LoginView(BankingController controller) {

        this.controller = controller;
    }

    public void show(Stage stage) {

        Label title = new Label("MD BANKING SYSTEM");

        title.setStyle(
            "-fx-font-size: 28px; -fx-font-weight: bold;"
        );

        Label subtitle = new Label("Customer Login");

        subtitle.setStyle("-fx-font-size: 18px;");

        Label usernameLabel = new Label("Username");

        TextField username = new TextField();

        username.setPromptText("Enter username");

        Label passwordLabel = new Label("Password");

        PasswordField password = new PasswordField();

        password.setPromptText("Enter password");

        Button login = new Button("Login");

        Button register = new Button("Register Customer");

        Label message = new Label();

        message.setWrapText(true);

        login.setMaxWidth(Double.MAX_VALUE);

        register.setMaxWidth(Double.MAX_VALUE);

        login.setPrefHeight(35);

        register.setPrefHeight(35);

        login.setDefaultButton(true);

        login.setOnAction(e -> {

            try {

                if (username.getText().isBlank() ||
                    password.getText().isEmpty()) {

                    message.setText(
                        "Please enter username and password"
                    );

                    return;
                }

                boolean success = controller.login(
                    username.getText(),
                    password.getText()
                );

                if (success) {

                    controller.processInterest();

                    DashboardView dashboard =
                        new DashboardView(controller);

                    dashboard.show(stage);

                } else {

                    message.setText(
                        "Incorrect username or password"
                    );

                    password.clear();
                }

            } catch (RuntimeException ex) {

                controller.logout();

                message.setText(ex.getMessage());
            }
        });

        register.setOnAction(e -> {

            RegistrationView registration =
                new RegistrationView(controller);

            registration.show(stage);
        });

        VBox form = new VBox(
            12,
            usernameLabel,
            username,
            passwordLabel,
            password,
            login,
            new Label("New customer?"),
            register,
            message
        );

        form.setMaxWidth(320);

        VBox layout = new VBox(
            20, title, subtitle, form
        );

        layout.setAlignment(Pos.CENTER);

        layout.setPadding(new Insets(30));

        layout.setStyle("-fx-background-color: white;");

        Scene scene = new Scene(layout, 850, 600);

        stage.setTitle("MD Banking System - Login");

        stage.setScene(scene);

        stage.show();
    }
}
