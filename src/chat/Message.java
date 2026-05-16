package chat;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Message {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String timestamp;
    private final String username;
    private final String text;

    public Message(String username, String text) {
        this(LocalDateTime.now().format(FORMATTER), username, text);
    }

    public Message(String timestamp, String username, String text) {
        this.timestamp = timestamp;
        this.username = username;
        this.text = text;
    }

    public String toDisplayString() {
        return "[" + timestamp + "] " + username + ": " + text;
    }

    public String toStorageLine() {
        return escape(timestamp) + "|" + escape(username) + "|" + escape(text);
    }

    public static Message fromStorageLine(String line) {
        String[] parts = line.split("\\|", 3);
        if (parts.length != 3) {
            return null;
        }
        return new Message(unescape(parts[0]), unescape(parts[1]), unescape(parts[2]));
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("|", "\\p").replace("\n", "\\n").replace("\r", "\\r");
    }

    private static String unescape(String value) {
        StringBuilder result = new StringBuilder();
        boolean escaping = false;

        for (char current : value.toCharArray()) {
            if (escaping) {
                if (current == 'p') {
                    result.append('|');
                } else if (current == 'n') {
                    result.append('\n');
                } else if (current == 'r') {
                    result.append('\r');
                } else {
                    result.append(current);
                }
                escaping = false;
            } else if (current == '\\') {
                escaping = true;
            } else {
                result.append(current);
            }
        }

        if (escaping) {
            result.append('\\');
        }

        return result.toString();
    }
}

