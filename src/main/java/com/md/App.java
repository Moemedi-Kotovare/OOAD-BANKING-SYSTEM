
package com.md;

import com.md.controller.BankingController;
import com.md.database.DatabaseSetup;
import com.md.view.LoginView;

import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // Initialize database
        DatabaseSetup.initialize();

        // Load customers and accounts
        BankingController controller =
            new BankingController();

        // Process monthly interest
        controller.processInterest();

        // Display login screen
        LoginView login = new LoginView(controller);

        login.show(stage);
    }

    public static void main(String[] args) {

        launch(args);
    }
}
