
package com.banking.controller;

import com.banking.Account;
import com.banking.BankService;
import com.banking.controller.TransactionHistoryController;

import java.math.BigDecimal;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class TransactionController {

    @FXML
    private Label balanceLabel;

    @FXML
    private TextField amountField;

    @FXML
    private Label screenTitleLabel;

    @FXML
    private javafx.scene.control.Button depositButton;

    @FXML
    private javafx.scene.control.Button withdrawalButton;

    private boolean isDeposit;

    private Account loggedInAccount;
    private BankService bankService;

    public void setSession(
            Account account,
            BankService service,
            boolean isDeposit) {

        this.loggedInAccount = account;
        this.bankService = service;
        this.isDeposit = isDeposit;

        updateBalance();

        depositButton.setVisible(isDeposit);
        depositButton.setManaged(isDeposit);

        withdrawalButton.setVisible(!isDeposit);
        withdrawalButton.setManaged(!isDeposit);

        screenTitleLabel.setText(
            isDeposit ? "Deposit Money" : "Withdraw Money"
        );
    }

    @FXML
    private void handleDeposit() {
        performTransaction(true);
    }

    @FXML
    private void handleWithdrawal() {
        performTransaction(false);
    }

    
    private void performTransaction(boolean isDeposit) {

        String enteredAmount = amountField.getText().trim();

        if (enteredAmount.isEmpty()) {
            showAlert("Validation Error", "Please enter an amount.");
            return;
        }

        // Accept positive amounts with at most 2 decimal places.
        if (!enteredAmount.matches("\\d+(\\.\\d{1,2})?")) {
            showAlert(
                "Invalid Amount",
                "Enter a valid amount with up to 2 decimal places."
            );
            return;
        }

        try {
            BigDecimal amount = new BigDecimal(enteredAmount);

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                showAlert(
                    "Invalid Amount",
                    "Amount must be greater than zero."
                );
                return;
            }

            String accountNumber = loggedInAccount.getAccountNumber();

            if (isDeposit) {
                bankService.deposit(accountNumber, amount);
            } else {
                bankService.withdraw(accountNumber, amount);
            }

            updateBalance();
            amountField.clear();

            showAlert(
                "Success",
                isDeposit
                    ? "Deposit completed successfully."
                    : "Withdrawal completed successfully."
            );

        } catch (IllegalArgumentException e) {

            showAlert("Transaction Failed", e.getMessage());

        } catch (RuntimeException e) {

            showAlert(
                "Error",
                "Unable to complete the transaction. Please try again."
            );

            e.printStackTrace();
        }
    }

    private void updateBalance() {
        balanceLabel.setText(
            "₹ " + loggedInAccount.getBalance().toPlainString()
        );
    }

    @FXML
    private void goToDashboard() {

        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/dashboard.fxml")
            );

            Parent root = loader.load();

            DashboardController controller = loader.getController();

            controller.setSession(loggedInAccount, bankService);

            Stage stage = (Stage) balanceLabel.getScene().getWindow();

            Scene scene = new Scene(root, 700, 500);
            scene.getStylesheets().add(
                getClass().getResource("/css/style.css").toExternalForm()
            );

            stage.setScene(scene);
            stage.setTitle("Banking Dashboard");

        } catch (IOException e) {
            showAlert("Navigation Error", "Unable to return to dashboard.");
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {

        Alert.AlertType type = title.equals("Success")
                ? Alert.AlertType.INFORMATION
                : Alert.AlertType.ERROR;

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void openHistory() {

        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/transaction-history.fxml")
            );

            Parent root = loader.load();

            TransactionHistoryController controller = loader.getController();

            controller.setSession(loggedInAccount, bankService);

            Stage stage = (Stage) balanceLabel.getScene().getWindow();

            Scene scene = new Scene(root, 800, 500);

            scene.getStylesheets().add(
                getClass().getResource("/css/style.css").toExternalForm()
            );

            stage.setScene(scene);
            stage.setTitle("Transaction History");

        } catch (IOException e) {
            showAlert("Navigation Error", "Unable to open transaction history.");
            e.printStackTrace();
        }
    }

}
