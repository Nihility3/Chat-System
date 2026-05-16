package chat;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class MessageStore {
    private final Path messagesFile;

    public MessageStore(Path dataDirectory) throws IOException {
        Files.createDirectories(dataDirectory);
        this.messagesFile = dataDirectory.resolve("messages.txt");
        if (!Files.exists(messagesFile)) {
            Files.createFile(messagesFile);
        }
    }

    public synchronized void add(Message message) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(
                messagesFile,
                StandardCharsets.UTF_8,
                StandardOpenOption.APPEND)) {
            writer.write(message.toStorageLine());
            writer.newLine();
        }
    }

    public synchronized List<Message> getAll() throws IOException {
        List<Message> messages = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(messagesFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                Message message = Message.fromStorageLine(line);
                if (message != null) {
                    messages.add(message);
                }
            }
        }
        return messages;
    }
}

