
package com.md.view;

import com.md.controller.BankingController;
import com.md.model.Customer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class RegistrationView {

    private final BankingController controller;

    public RegistrationView(BankingController controller) {

        this.controller = controller;
    }

    public void show(Stage stage) {

        Label title = new Label("Customer Registration");

        title.setStyle(
            "-fx-font-size: 24px; -fx-font-weight: bold;"
        );

        TextField firstName = new TextField();
        TextField surname = new TextField();
        TextField address = new TextField();
        TextField contact = new TextField();
        TextField username = new TextField();

        PasswordField password = new PasswordField();

        PasswordField confirmPassword = new PasswordField();

        CheckBox employed = new CheckBox("Employed");

        firstName.setPromptText("First name");
        surname.setPromptText("Surname");
        address.setPromptText("Residential address");
        contact.setPromptText("Contact details");
        username.setPromptText("Choose username");
        password.setPromptText("Minimum 8 characters");
        confirmPassword.setPromptText("Confirm password");

        GridPane form = new GridPane();

        form.setHgap(15);
        form.setVgap(12);
        form.setAlignment(Pos.CENTER);

        form.add(new Label("First Name:"), 0, 0);
        form.add(firstName, 1, 0);

        form.add(new Label("Surname:"), 0, 1);
        form.add(surname, 1, 1);

        form.add(new Label("Address:"), 0, 2);
        form.add(address, 1, 2);

        form.add(new Label("Contact:"), 0, 3);
        form.add(contact, 1, 3);

        form.add(new Label("Employment:"), 0, 4);
        form.add(employed, 1, 4);

        form.add(new Label("Username:"), 0, 5);
        form.add(username, 1, 5);

        form.add(new Label("Password:"), 0, 6);
        form.add(password, 1, 6);

        form.add(new Label("Confirm Password:"), 0, 7);
        form.add(confirmPassword, 1, 7);

        Button register = new Button("Register");

        Button back = new Button("Back to Login");

        Label message = new Label();

        message.setWrapText(true);

        register.setPrefWidth(150);
        back.setPrefWidth(150);

        register.setOnAction(e -> {

            try {

                if (firstName.getText().isBlank() ||
                    surname.getText().isBlank() ||
                    address.getText().isBlank() ||
                    contact.getText().isBlank() ||
                    username.getText().isBlank() ||
                    password.getText().isEmpty()) {

                    throw new IllegalArgumentException(
                        "Please complete all fields"
                    );
                }

                if (!password.getText().equals(
                        confirmPassword.getText())) {

                    throw new IllegalArgumentException(
                        "Passwords do not match"
                    );
                }

                String customerId =
                    controller.generateCustomerId();

                Customer customer = new Customer(
                    customerId,
                    firstName.getText().trim(),
                    surname.getText().trim(),
                    address.getText().trim(),
                    contact.getText().trim(),
                    employed.isSelected()
                );

                controller.registerCustomer(
                    customer,
                    username.getText(),
                    password.getText()
                );

                Alert alert = new Alert(
                    Alert.AlertType.INFORMATION
                );

                alert.setTitle("Registration Successful");

                alert.setHeaderText("Customer registered");

                alert.setContentText(
                    "Your customer ID is " + customerId +
                    ". You can now log in."
                );

                alert.showAndWait();

                new LoginView(controller).show(stage);

            } catch (RuntimeException ex) {

                message.setText(ex.getMessage());
            }
        });

        back.setOnAction(e -> {

            new LoginView(controller).show(stage);
        });

        HBox buttons = new HBox(15, register, back);

        buttons.setAlignment(Pos.CENTER);

        VBox layout = new VBox(
            25, title, form, buttons, message
        );

        layout.setPadding(new Insets(30));

        layout.setAlignment(Pos.CENTER);

        layout.setStyle("-fx-background-color: white;");

        Scene scene = new Scene(layout, 850, 650);

        stage.setTitle("MD Banking System - Registration");

        stage.setScene(scene);

        stage.show();
    }
}