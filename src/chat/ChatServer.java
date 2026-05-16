package chat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class ChatServer {
    private static final int DEFAULT_PORT = 5000;

    private final UserStore userStore;
    private final MessageStore messageStore;
    private final Set<ClientHandler> clients = Collections.synchronizedSet(new HashSet<>());

    public ChatServer() throws IOException {
        Path dataDirectory = Path.of("data");
        this.userStore = new UserStore(dataDirectory);
        this.messageStore = new MessageStore(dataDirectory);
    }

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;

        try {
            new ChatServer().start(port);
        } catch (IOException exception) {
            System.out.println("Server error: " + exception.getMessage());
        }
    }

    public void start(int port) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Chat server started on port " + port);

            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket);
                clients.add(handler);
                new Thread(handler).start();
            }
        }
    }

    private void broadcast(String message) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                client.send(message);
            }
        }
    }

    private class ClientHandler implements Runnable {
        private final Socket socket;
        private PrintWriter writer;
        private String username;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                    PrintWriter socketWriter = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)
            ) {
                this.writer = socketWriter;
                send("Welcome to Java Chat.");

                if (!authenticate(reader)) {
                    return;
                }

                send("Logged in as " + username + ".");
                sendPreviousMessages();
                broadcast("* " + username + " joined the chat *");
                receiveMessages(reader);
            } catch (IOException exception) {
                System.out.println("Client connection error: " + exception.getMessage());
            } finally {
                clients.remove(this);
                if (username != null) {
                    broadcast("* " + username + " left the chat *");
                }
                closeSocket();
            }
        }

        private boolean authenticate(BufferedReader reader) throws IOException {
            while (true) {
                send("Type REGISTER username password or LOGIN username password");
                String line = reader.readLine();
                if (line == null || line.equalsIgnoreCase("QUIT")) {
                    return false;
                }

                String[] parts = line.trim().split("\\s+", 3);
                if (parts.length != 3) {
                    send("Invalid command.");
                    continue;
                }

                String action = parts[0].toUpperCase();
                String requestedUsername = parts[1];
                String password = parts[2];

                if (action.equals("REGISTER")) {
                    if (userStore.register(requestedUsername, password)) {
                        username = requestedUsername;
                        return true;
                    }
                    send("Registration failed. Use a unique username with 3-20 letters, numbers, or underscores.");
                } else if (action.equals("LOGIN")) {
                    if (userStore.login(requestedUsername, password)) {
                        username = requestedUsername;
                        return true;
                    }
                    send("Login failed.");
                } else {
                    send("Unknown command.");
                }
            }
        }

        private void sendPreviousMessages() throws IOException {
            send("--- Previous Messages ---");
            for (Message message : messageStore.getAll()) {
                send(message.toDisplayString());
            }
            send("--- End Previous Messages ---");
        }

        private void receiveMessages(BufferedReader reader) throws IOException {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.equalsIgnoreCase("/quit")) {
                    break;
                }
                if (line.isBlank()) {
                    continue;
                }

                Message message = new Message(username, line);
                messageStore.add(message);
                broadcast(message.toDisplayString());
            }
        }

        private void send(String message) {
            if (writer != null) {
                writer.println(message);
            }
        }

        private void closeSocket() {
            try {
                socket.close();
            } catch (IOException ignored) {
                // Socket may already be closed.
            }
        }
    }
}

