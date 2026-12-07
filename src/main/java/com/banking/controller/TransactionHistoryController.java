
package com.banking.controller;

import com.banking.Account;
import com.banking.BankService;
import com.banking.Transaction;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.binding.Bindings;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

public class TransactionHistoryController {

    @FXML
    private TableView<Transaction> transactionTable;

    @FXML
    private TableColumn<Transaction, String> typeColumn;

    @FXML
    private TableColumn<Transaction, String> amountColumn;

    @FXML
    private TableColumn<Transaction, String> dateColumn;

    @FXML
    private TableColumn<Transaction, String> descriptionColumn;

    private Account loggedInAccount;
    private BankService bankService;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public void setSession(Account account, BankService service) {

        this.loggedInAccount = account;
        this.bankService = service;

        if (account == null || service == null) {
            showAlert(
                "Session Error",
                "Unable to load account information."
            );
            return;
        }

        configureTable();
        loadTransactions();
    }

    private void configureTable() {

        typeColumn.setCellValueFactory(
            new PropertyValueFactory<>("type")
        );

        amountColumn.setCellValueFactory(
            cellData -> Bindings.createStringBinding(
                () -> "₹ " + cellData.getValue()
                    .getAmount().toPlainString()
            )
        );

        dateColumn.setCellValueFactory(
            cellData -> Bindings.createStringBinding(
                () -> cellData.getValue()
                    .getTimestamp()
                    .format(DATE_FORMAT)
            )
        );

        descriptionColumn.setCellValueFactory(
            new PropertyValueFactory<>("description")
        );
    }

    private void loadTransactions() {

        if (transactionTable == null ||
            loggedInAccount == null ||
            bankService == null) {

            showAlert(
                "Loading Error",
                "Transaction history could not be loaded."
            );
            return;
        }

        try {
            transactionTable.setItems(
                FXCollections.observableArrayList(
                    bankService.getTransactions(
                        loggedInAccount.getAccountNumber()
                    )
                )
            );

        } catch (RuntimeException e) {
            e.printStackTrace();

            showAlert(
                "Loading Error",
                "Unable to retrieve transaction history."
            );
        }
    }

    @FXML
    private void goBack() {

        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/dashboard.fxml")
            );

            Parent root = loader.load();

            DashboardController controller =
                loader.getController();

            controller.setSession(loggedInAccount, bankService);

            Stage stage = (Stage) transactionTable
                .getScene()
                .getWindow();

            Scene scene = new Scene(root, 700, 500);

            scene.getStylesheets().add(
                getClass()
                    .getResource("/css/style.css")
                    .toExternalForm()
            );

            stage.setScene(scene);
            stage.setTitle("Banking Dashboard");

        } catch (IOException | RuntimeException e) {

            e.printStackTrace();

            showAlert(
                "Navigation Error",
                "Unable to return to the dashboard."
            );
        }
    }

    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
