
package com.banking.controller;

import com.banking.Account;
import com.banking.BankService;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class DashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label accountNumberLabel;

    @FXML
    private Label balanceLabel;

    private Account loggedInAccount;
    private BankService bankService;

    public void setSession(Account account, BankService service) {

        this.loggedInAccount = account;
        this.bankService = service;

        welcomeLabel.setText(
            "Welcome, " + account.getAccountHolderName() + "!"
        );

        accountNumberLabel.setText(
            "Account Number: " + account.getAccountNumber()
        );

        updateBalance();
    }

    private void updateBalance() {

        balanceLabel.setText(
            "₹ " + loggedInAccount.getBalance().toPlainString()
        );
    }

    @FXML
    private void openDeposit() {
        openTransactionScreen(true);
    }

    @FXML
    private void openWithdrawal() {
        openTransactionScreen(false);
    }

    private void openTransactionScreen(boolean isDeposit) {

        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/transactions.fxml")
            );

            Parent root = loader.load();

            TransactionController controller = loader.getController();

            controller.setSession(
                loggedInAccount,
                bankService,
                isDeposit
            );

            showScreen(root, 700, 500, 
                isDeposit ? "Deposit Money" : "Withdraw Money");

        } catch (IOException e) {
            showError("Unable to open transaction screen.");
            e.printStackTrace();
        }
    }

    @FXML
    private void openHistory() {

        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/transaction-history.fxml")
            );

            Parent root = loader.load();

            TransactionHistoryController controller =
                loader.getController();

            controller.setSession(loggedInAccount, bankService);

            showScreen(root, 800, 500, "Transaction History");

        } catch (IOException e) {
            showError("Unable to open transaction history.");
            e.printStackTrace();
        }
    }

    @FXML
    private void logout() {

        try {
            Parent root = FXMLLoader.load(
                getClass().getResource("/fxml/login.fxml")
            );

            showScreen(root, 600, 450, "Banking Management System");

        } catch (IOException e) {
            showError("Unable to return to login screen.");
            e.printStackTrace();
        }
    }

    private void showScreen(
            Parent root, int width, int height, String title) {

        Stage stage = (Stage) welcomeLabel.getScene().getWindow();

        Scene scene = new Scene(root, width, height);

        scene.getStylesheets().add(
            getClass().getResource("/css/style.css").toExternalForm()
        );

        stage.setScene(scene);
        stage.setTitle(title);
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Navigation Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
