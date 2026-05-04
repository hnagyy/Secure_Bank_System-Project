package coe817.project.server;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory account store with file persistence.
 * Format per line: username:passwordHashBase64:balance
 */
public class AccountStore {
    private final ConcurrentHashMap<String, Account> accounts = new ConcurrentHashMap<>();
    private final Path dataPath;

    public static class Account {
        public final String passwordHashBase64;
        public double balance;

        public Account(String passwordHashBase64, double balance) {
            this.passwordHashBase64 = passwordHashBase64;
            this.balance = balance;
        }
    }

    public AccountStore(String dataDir) {
        this.dataPath = Paths.get(dataDir, "accounts.txt");
        load();
    }

    private void load() {
        if (!Files.exists(dataPath)) return;
        try (BufferedReader r = Files.newBufferedReader(dataPath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] parts = line.split(":", 3);
                if (parts.length == 3) {
                    double balance = Double.parseDouble(parts[2]);
                    accounts.put(parts[0], new Account(parts[1], balance));
                }
            }
        } catch (IOException e) {
            System.err.println("AccountStore load error: " + e.getMessage());
        }
    }

    private void save() {
        try {
            Files.createDirectories(dataPath.getParent());
            try (BufferedWriter w = Files.newBufferedWriter(dataPath, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                for (var e : accounts.entrySet()) {
                    w.write(e.getKey() + ":" + e.getValue().passwordHashBase64 + ":" + e.getValue().balance);
                    w.newLine();
                }
            }
        } catch (IOException ex) {
            System.err.println("AccountStore save error: " + ex.getMessage());
        }
    }

    public synchronized boolean register(String username, String passwordHashBase64) {
        if (accounts.containsKey(username)) return false;
        accounts.put(username, new Account(passwordHashBase64, 0.0));
        save();
        return true;
    }

    public synchronized boolean verifyPassword(String username, String passwordHashBase64) {
        Account a = accounts.get(username);
        return a != null && a.passwordHashBase64.equals(passwordHashBase64);
    }

    public synchronized Double getBalance(String username) {
        Account a = accounts.get(username);
        return a == null ? null : a.balance;
    }

    public synchronized boolean deposit(String username, double amount) {
        if (amount <= 0) return false;
        Account a = accounts.get(username);
        if (a == null) return false;
        a.balance += amount;
        save();
        return true;
    }

    public synchronized boolean withdraw(String username, double amount) {
        if (amount <= 0) return false;
        Account a = accounts.get(username);
        if (a == null || a.balance < amount) return false;
        a.balance -= amount;
        save();
        return true;
    }

    public boolean exists(String username) {
        return accounts.containsKey(username);
    }
}
