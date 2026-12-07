
package com.banking;

import java.io.Serializable;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Arrays;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.io.ObjectInputStream;

public class Account implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;

    private String accountNumber;
    private String accountHolderName;
    private byte[] pinSalt;
    private byte[] pinHash;
    private BigDecimal balance;
    private List<Transaction> transactions = new ArrayList<>();

    public Account(String accountNumber,
                   String accountHolderName,
                   String pin) {

        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.balance = BigDecimal.ZERO;

        this.pinSalt = generateSalt();
        this.pinHash = hashPin(pin, pinSalt);
    }

    private byte[] generateSalt() {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    private byte[] hashPin(String pin, byte[] salt) {

        PBEKeySpec spec = new PBEKeySpec(
            pin.toCharArray(),
            salt,
            ITERATIONS,
            KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();

        } catch (Exception e) {
            throw new IllegalStateException("Unable to secure PIN", e);

        } finally {
            spec.clearPassword();
        }
    }

    public boolean validatePin(String enteredPin) {

        byte[] enteredHash = hashPin(enteredPin, pinSalt);

        return MessageDigest.isEqual(pinHash, enteredHash);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void deposit(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Deposit amount must be positive."
            );
        }

        balance = balance.add(amount);
    }

    public boolean withdraw(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Withdrawal amount must be positive."
            );
        }

        if (balance.compareTo(amount) < 0) {
            return false;
        }

        balance = balance.subtract(amount);
        return true;
    }
    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public void removeTransaction(Transaction transaction) {
        transactions.remove(transaction);
    }

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }
    private void readObject(ObjectInputStream input)
        throws IOException, ClassNotFoundException {

        input.defaultReadObject();

        if (transactions == null) {
            transactions = new ArrayList<>();
        }
    }
}
