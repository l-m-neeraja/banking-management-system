
package com.banking.controller;

import com.banking.Account;
import com.banking.BankService;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import com.banking.controller.DashboardController;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField accountNumberField;

    @FXML
    private PasswordField pinField;

    private final BankService bankService = new BankService();

    @FXML
    private void handleLogin() {

        String accountNumber = accountNumberField.getText().trim();
        String pin = pinField.getText();

        if (accountNumber.isEmpty() || pin.isEmpty()) {
            showAlert(
                "Validation Error",
                "Please enter both account number and PIN."
            );
            return;
        }

        Account account = bankService.login(accountNumber, pin);

        if (account != null) {

            openDashboard(account);

        } else {

            showAlert(
                "Login Failed",
                "Invalid account number or PIN."
            );
        }
    }

    @FXML
    private void openRegistration() {

        try {
            Parent root = FXMLLoader.load(
                getClass().getResource("/fxml/registration.fxml")
            );

            Stage stage = (Stage) accountNumberField.getScene().getWindow();

            Scene scene = new Scene(root, 600, 450);
            scene.getStylesheets().add(
                getClass().getResource("/css/style.css").toExternalForm()
            );

            stage.setScene(scene);
            stage.setTitle("Create Banking Account");

        } catch (IOException e) {
            showAlert(
                "Navigation Error",
                "Unable to open registration screen."
            );
        }
    }


    private void openDashboard(Account account) {

        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/dashboard.fxml")
            );

            Parent root = loader.load();

            DashboardController controller = loader.getController();

            controller.setSession(account,bankService);

            Stage stage = (Stage) accountNumberField.getScene().getWindow();

            Scene scene = new Scene(root, 700, 500);

            scene.getStylesheets().add(
                getClass().getResource("/css/style.css").toExternalForm()
            );

            stage.setScene(scene);
            stage.setTitle("Banking Dashboard");

        } catch (IOException e) {

            showAlert(
                "Navigation Error",
                "Unable to open the dashboard."
            );

            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {

        Alert.AlertType type = title.contains("Failed")
                || title.contains("Error")
                ? Alert.AlertType.ERROR
                : Alert.AlertType.INFORMATION;

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
