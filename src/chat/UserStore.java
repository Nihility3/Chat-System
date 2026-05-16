package chat;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

public class UserStore {
    private final Path usersFile;
    private final Map<String, String> passwordHashes = new HashMap<>();

    public UserStore(Path dataDirectory) throws IOException {
        Files.createDirectories(dataDirectory);
        this.usersFile = dataDirectory.resolve("users.txt");
        if (!Files.exists(usersFile)) {
            Files.createFile(usersFile);
        }
        loadUsers();
    }

    public synchronized boolean register(String username, String password) throws IOException {
        if (!isValidUsername(username) || password.isBlank() || passwordHashes.containsKey(username)) {
            return false;
        }

        passwordHashes.put(username, hash(password));
        saveUsers();
        return true;
    }

    public synchronized boolean login(String username, String password) {
        String expectedHash = passwordHashes.get(username);
        return expectedHash != null && expectedHash.equals(hash(password));
    }

    private void loadUsers() throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(usersFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":", 2);
                if (parts.length == 2) {
                    passwordHashes.put(parts[0], parts[1]);
                }
            }
        }
    }

    private void saveUsers() throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(usersFile, StandardCharsets.UTF_8)) {
            for (Map.Entry<String, String> entry : passwordHashes.entrySet()) {
                writer.write(entry.getKey() + ":" + entry.getValue());
                writer.newLine();
            }
        }
    }

    private boolean isValidUsername(String username) {
        return username != null && username.matches("[A-Za-z0-9_]{3,20}");
    }

    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte current : bytes) {
                result.append(String.format("%02x", current));
            }
            return result.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }
}

