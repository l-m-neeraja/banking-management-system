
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

import java.io.IOException;

public class RegistrationController {

    @FXML
    private TextField nameField;

    @FXML
    private PasswordField pinField;

    @FXML
    private PasswordField confirmPinField;

    private final BankService bankService = new BankService();

    @FXML
    private void handleRegistration() {

        String name = nameField.getText().trim();
        String pin = pinField.getText();
        String confirmPin = confirmPinField.getText();

        if (name.isEmpty() || pin.isEmpty() || confirmPin.isEmpty()) {
            showAlert("Validation Error", "Please fill in all fields.");
            return;
        }

        if (!pin.equals(confirmPin)) {
            showAlert("Validation Error", "PINs do not match.");
            return;
        }

        try {
            Account account = bankService.register(name, pin);

            showAlert(
                "Registration Successful",
                "Your account has been created!\n\n"
                + "Account Number: " + account.getAccountNumber()
                + "\nPlease keep your account number safe."
            );

            loadLoginScreen();

        } catch (IllegalArgumentException e) {
            showAlert("Registration Error", e.getMessage());

        } catch (RuntimeException e) {
            showAlert(
                "Registration Error",
                "Unable to complete registration. Please try again."
            );
        }
    }

    @FXML
    private void goToLogin() {
        loadLoginScreen();
    }

    private void loadLoginScreen() {

        try {
            Parent root = FXMLLoader.load(
                getClass().getResource("/fxml/login.fxml")
            );

            Stage stage = (Stage) nameField.getScene().getWindow();

            Scene scene = new Scene(root, 600, 450);
            scene.getStylesheets().add(
                getClass().getResource("/css/style.css").toExternalForm()
            );

            stage.setScene(scene);
            stage.setTitle("Banking Management System");

        } catch (IOException e) {
            showAlert("Navigation Error", "Unable to open login screen.");
        }
    }

    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
