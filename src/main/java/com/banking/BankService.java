
package com.banking;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.List;

public class BankService {

    private final Map<String, Account> accounts;
    private final FileManager fileManager;

    public BankService() {

        fileManager = new FileManager();
        accounts = new HashMap<>(fileManager.loadAccounts());
    }

    // Register a new customer
    public Account register(String name, String pin) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Account holder name is required."
            );
        }

        if (pin == null || !pin.matches("\\d{4,6}")) {
            throw new IllegalArgumentException(
                "PIN must contain 4 to 6 digits."
            );
        }

        String accountNumber;

        do {
            accountNumber = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10)
                .toUpperCase();

        } while (accounts.containsKey(accountNumber));

        Account account = new Account(
            accountNumber,
            name.trim(),
            pin
        );

        accounts.put(accountNumber, account);

        fileManager.saveAccounts(accounts);

        return account;
    }

    // Authenticate an existing customer
    public Account login(String accountNumber, String pin) {

        if (accountNumber == null || pin == null) {
            return null;
        }

        Account account = accounts.get(
            accountNumber.trim().toUpperCase()
        );

        if (account != null && account.validatePin(pin)) {
            return account;
        }

        return null;
    }

    // Deposit money into an account
    public void deposit(String accountNumber, BigDecimal amount) {

        Account account = accounts.get(accountNumber);

        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        account.deposit(amount);

        Transaction transaction = new Transaction(
            "DEPOSIT", amount, "Money deposited"
        );

        account.addTransaction(transaction);

        try {
            fileManager.saveAccounts(accounts);

        } catch (RuntimeException e) {
            account.withdraw(amount);
            account.removeTransaction(transaction);
            throw e;
        }
    }

    // Withdraw money from an account
    public void withdraw(String accountNumber, BigDecimal amount) {

        Account account = accounts.get(accountNumber);

        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        boolean successful = account.withdraw(amount);

        if (!successful) {
            throw new IllegalArgumentException("Insufficient balance.");
        }

        Transaction transaction = new Transaction(
            "WITHDRAWAL", amount, "Money withdrawn"
        );

        account.addTransaction(transaction);

        try {
            fileManager.saveAccounts(accounts);

        } catch (RuntimeException e) {
            account.deposit(amount);
            account.removeTransaction(transaction);
            throw e;
        }
    }

    // Retrieve transaction history for an account
    public List<Transaction> getTransactions(String accountNumber) {

        Account account = accounts.get(accountNumber);

        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        return account.getTransactions();
    }
}
