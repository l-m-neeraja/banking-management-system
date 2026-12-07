
package com.banking;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;

public class FileManager {

    private final Path dataDirectory =
        Path.of("data");

    private final Path accountsFile =
        dataDirectory.resolve("accounts.dat");

    public Map<String, Account> loadAccounts() {

        try {
            Files.createDirectories(dataDirectory);

            if (!Files.exists(accountsFile)) {
                return new HashMap<>();
            }

            try (ObjectInputStream input =
                     new ObjectInputStream(
                         Files.newInputStream(accountsFile))) {

                Object data = input.readObject();

                @SuppressWarnings("unchecked")
                Map<String, Account> accounts =
                    (Map<String, Account>) data;

                return accounts;
            }

        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException(
                "Unable to load account data.", e
            );
        }
    }

    public void saveAccounts(Map<String, Account> accounts) {
        Path temporaryFile = dataDirectory.resolve("accounts.tmp");

        try {
            Files.createDirectories(dataDirectory);

            try (ObjectOutputStream output =
                    new ObjectOutputStream(Files.newOutputStream(temporaryFile))) {
                output.writeObject(accounts);
                output.flush();
            }

            try {
                Files.move(
                    temporaryFile,
                    accountsFile,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(
                    temporaryFile,
                    accountsFile,
                    StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException e) {
            try {
                Files.deleteIfExists(temporaryFile);
            } catch (IOException cleanupError) {
                e.addSuppressed(cleanupError);
            }

            throw new IllegalStateException("Unable to save account data.", e);
        }
    }
}
